package polito.wa2.reservationservice

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import org.springframework.transaction.annotation.Transactional
import org.springframework.test.annotation.Rollback
import org.springframework.test.web.client.ExpectedCount.once
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withStatus
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.test.web.servlet.patch
import org.springframework.web.client.RestTemplate

fun jwtAuthToken(userId: String, role: String): JwtAuthenticationToken {
    val jwt = Jwt.withTokenValue("fake-token")
        .header("alg", "none")
        .claim("sub", userId)
        .claim("scope", role.lowercase())
        .claim("realm_access", mapOf("roles" to listOf(role)))
        .build()
    return JwtAuthenticationToken(jwt, listOf(SimpleGrantedAuthority("ROLE_$role")))
}

@AutoConfigureMockMvc
@Transactional
@Rollback
class MockMvcIntegrationTestCarModel : IntegrationTest() {
    @Autowired
    private lateinit var mockMvc: MockMvc

    /* getAllCarModels */
    @Test
    fun `getAllCarModels with valid data`() {
        mockMvc.get("/api/v1/models") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(3) }
            jsonPath("$[0].brand") { value("Toyota") }
            jsonPath("$[0].model") { value("Corolla") }
            jsonPath("$[0].costPerDay") { value(50.0) }
        }
    }

    @Test
    fun `getAllCarModels with invalid page parameter`() {
        mockMvc.get("/api/v1/models?page=-1") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    /* getCarModel */
    @Test
    fun `getCarModel with valid ID`() {
        mockMvc.get("/api/v1/models/1") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.brand") { value("Toyota") }
            jsonPath("$.model") { value("Corolla") }
        }
    }

    @Test
    fun `getCarModel with invalid ID`() {
        mockMvc.get("/api/v1/models/9999") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    /* createCarModel */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createCarModel with valid input`() {
        val carModelJson = """
            {
                "carModelId": 0,
                "brand": "Honda",
                "model": "Civic",
                "modelYear": 2023,
                "segment": "Compact",
                "numberOfDoors": 4,
                "seatingCapacity": 5,
                "luggageCapacity": 400,
                "category": "Sedan",
                "engineType": "PETROL",
                "transmissionType": "AUTOMATIC",
                "drivetrain": "FWD",
                "motorDisplacement": 1800,
                "airConditioning": true,
                "infotainmentOptions": ["Bluetooth", "Navigation"],
                "safetyFeatures": ["Airbags", "ABS"],
                "costPerDay": 60.0
            }
        """.trimIndent()

        mockMvc.post("/api/v1/models") {
            contentType = MediaType.APPLICATION_JSON
            content = carModelJson
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `createCarModel as STAFF user expects forbidden`() {
        val carModelJson = """
            {
                "carModelId": 0,
                "brand": "Ford",
                "model": "Fiesta",
                "modelYear": 2024,
                "segment": "Subcompact",
                "numberOfDoors": 5,
                "seatingCapacity": 5,
                "luggageCapacity": 300,
                "category": "Hatchback",
                "engineType": "PETROL",
                "transmissionType": "MANUAL",
                "drivetrain": "FWD",
                "motorDisplacement": 1000,
                "airConditioning": true,
                "infotainmentOptions": ["Radio"],
                "safetyFeatures": ["ABS"],
                "costPerDay": 45.0
            }
        """.trimIndent()

        mockMvc.post("/api/v1/models") {
            contentType = MediaType.APPLICATION_JSON
            content = carModelJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createCarModel with duplicate model and brand`() {
        val carModelJson = """
            {
                "carModelId": 0,
                "brand": "Toyota",
                "model": "Corolla",
                "modelYear": 2022,
                "segment": "Compact",
                "numberOfDoors": 4,
                "seatingCapacity": 5,
                "luggageCapacity": 400,
                "category": "Sedan",
                "engineType": "PETROL",
                "transmissionType": "AUTOMATIC",
                "drivetrain": "FWD",
                "motorDisplacement": 1800,
                "airConditioning": true,
                "infotainmentOptions": ["Bluetooth", "Navigation"],
                "safetyFeatures": ["Airbags", "ABS"],
                "costPerDay": 50.0
            }
        """.trimIndent()

        mockMvc.post("/api/v1/models") {
            contentType = MediaType.APPLICATION_JSON
            content = carModelJson
        }.andExpect {
            status { isConflict() }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `createCarModel as FLEET_MANAGER user with valid input`() {
        val carModelJson = """
            {
                "carModelId": 0,
                "brand": "Nissan",
                "model": "Juke",
                "modelYear": 2023,
                "segment": "Compact SUV",
                "numberOfDoors": 5,
                "seatingCapacity": 5,
                "luggageCapacity": 350,
                "category": "SUV",
                "engineType": "PETROL",
                "transmissionType": "AUTOMATIC",
                "drivetrain": "FWD",
                "motorDisplacement": 1600,
                "airConditioning": true,
                "infotainmentOptions": ["Bluetooth"],
                "safetyFeatures": ["Airbags"],
                "costPerDay": 70.0
            }
        """.trimIndent()

        mockMvc.post("/api/v1/models") {
            contentType = MediaType.APPLICATION_JSON
            content = carModelJson
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createCarModel with invalid input`() {
        val carModelJson = """
            {
                "brand": "",
                "model": "Civic",
                "modelYear": 2023,
                "segment": "Compact",
                "numberOfDoors": 4,
                "seatingCapacity": 5,
                "luggageCapacity": 400,
                "category": "Sedan",
                "engineType": "PETROL",
                "transmissionType": "AUTOMATIC",
                "drivetrain": "FWD",
                "motorDisplacement": 1800,
                "airConditioning": true,
                "costPerDay": 60.0
            }
        """.trimIndent()

        mockMvc.post("/api/v1/models") {
            contentType = MediaType.APPLICATION_JSON
            content = carModelJson
        }.andExpect {
            status { isBadRequest() }
        }
    }

    /* updateCarModel */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateCarModel with valid input`() {
        val carModelJson = """
            {
                "carModelId": 1,
                "brand": "Toyota",
                "model": "Corolla Updated",
                "modelYear": 2022,
                "segment": "Compact",
                "numberOfDoors": 4,
                "seatingCapacity": 5,
                "luggageCapacity": 400,
                "category": "Sedan",
                "engineType": "PETROL",
                "transmissionType": "AUTOMATIC",
                "drivetrain": "FWD",
                "motorDisplacement": 1800,
                "airConditioning": true,
                "infotainmentOptions": ["Bluetooth", "Navigation"],
                "safetyFeatures": ["Airbags", "ABS"],
                "costPerDay": 55.0
            }
        """.trimIndent()

        mockMvc.put("/api/v1/models/1") {
            contentType = MediaType.APPLICATION_JSON
            content = carModelJson
        }.andExpect {
            status { isAccepted() }
            jsonPath("$.model") { value("Corolla Updated") }
            jsonPath("$.costPerDay") { value(55.0) }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `updateCarModel as STAFF user expects forbidden`() {
        val carModelJson = """
            {
                "carModelId": 1,
                "brand": "Toyota",
                "model": "Corolla Updated by Staff",
                "modelYear": 2022,
                "segment": "Compact",
                "numberOfDoors": 4,
                "seatingCapacity": 5,
                "luggageCapacity": 400,
                "category": "Sedan",
                "engineType": "PETROL",
                "transmissionType": "AUTOMATIC",
                "drivetrain": "FWD",
                "motorDisplacement": 1800,
                "airConditioning": true,
                "infotainmentOptions": ["Bluetooth", "Navigation"],
                "safetyFeatures": ["Airbags", "ABS"],
                "costPerDay": 55.0
            }
        """.trimIndent()

        mockMvc.put("/api/v1/models/1") {
            contentType = MediaType.APPLICATION_JSON
            content = carModelJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `updateCarModel as FLEET_MANAGER user with valid input`() {
        val carModelJson = """
            {
                "carModelId": 1,
                "brand": "Toyota",
                "model": "Corolla Updated by FM",
                "modelYear": 2022,
                "segment": "Compact",
                "numberOfDoors": 4,
                "seatingCapacity": 5,
                "luggageCapacity": 400,
                "category": "Sedan",
                "engineType": "PETROL",
                "transmissionType": "AUTOMATIC",
                "drivetrain": "FWD",
                "motorDisplacement": 1800,
                "airConditioning": true,
                "infotainmentOptions": ["Bluetooth", "Navigation"],
                "safetyFeatures": ["Airbags", "ABS"],
                "costPerDay": 58.0
            }
        """.trimIndent()

        mockMvc.put("/api/v1/models/1") {
            contentType = MediaType.APPLICATION_JSON
            content = carModelJson
        }.andExpect {
            status { isAccepted() }
            jsonPath("$.model") { value("Corolla Updated by FM") }
            jsonPath("$.costPerDay") { value(58.0) }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateCarModel with invalid ID`() {
        val carModelJson = """
            {
                "carModelId": 9999,
                "brand": "Toyota",
                "model": "Corolla Updated",
                "modelYear": 2022,
                "segment": "Compact",
                "numberOfDoors": 4,
                "seatingCapacity": 5,
                "luggageCapacity": 400,
                "category": "Sedan",
                "engineType": "PETROL",
                "transmissionType": "AUTOMATIC",
                "drivetrain": "FWD",
                "motorDisplacement": 1800,
                "airConditioning": true,
                "infotainmentOptions": ["Bluetooth", "Navigation"],
                "safetyFeatures": ["Airbags", "ABS"],
                "costPerDay": 55.0
            }
        """.trimIndent()

        mockMvc.put("/api/v1/models/9999") {
            contentType = MediaType.APPLICATION_JSON
            content = carModelJson
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateCarModel with duplicate model and brand`() {
        val carModelJson = """
            {
                "carModelId": 3,
                "brand": "Toyota",
                "model": "Corolla",
                "modelYear": 2022,
                "segment": "Compact",
                "numberOfDoors": 4,
                "seatingCapacity": 5,
                "luggageCapacity": 400,
                "category": "Sedan",
                "engineType": "PETROL",
                "transmissionType": "AUTOMATIC",
                "drivetrain": "FWD",
                "motorDisplacement": 1800,
                "airConditioning": true,
                "infotainmentOptions": ["Bluetooth", "Navigation"],
                "safetyFeatures": ["Airbags", "ABS"],
                "costPerDay": 55.0
            }
        """.trimIndent()

        mockMvc.put("/api/v1/models/3") {
            contentType = MediaType.APPLICATION_JSON
            content = carModelJson
        }.andExpect {
            status { isConflict() }
        }
    }

    /* deleteCarModel */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `deleteCarModel with valid ID`() {
        mockMvc.delete("/api/v1/models/1").andExpect {
            status { isNoContent() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `deleteCarModel with invalid ID`() {
        mockMvc.delete("/api/v1/models/9999").andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `deleteCarModel as FLEET_MANAGER user with valid ID`() {
        mockMvc.delete("/api/v1/models/2").andExpect { // Assuming ID 2 exists for testing deletion
            status { isNoContent() }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `deleteCarModel as STAFF user expects forbidden`() {
        mockMvc.delete("/api/v1/models/1").andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }
}


@AutoConfigureMockMvc
@Transactional
@Rollback
class MockMvcIntegrationTestVehicle : IntegrationTest() {
    @Autowired
    private lateinit var mockMvc: MockMvc

    /* getVehicles */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getVehicles with valid filters`() {
        mockMvc.get("/api/v1/vehicles") {
            param("status", "AVAILABLE")
            param("page", "0")
            param("size", "10")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].status") { value("AVAILABLE") }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `getVehicles as FLEET_MANAGER user with valid filters`() {
        mockMvc.get("/api/v1/vehicles") {
            param("status", "UNDER_MAINTENANCE")
            param("page", "0")
            param("size", "10")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            // Add assertions for expected content if specific data for FLEET_MANAGER is available
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].status") { value("UNDER_MAINTENANCE") }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `getVehicles as STAFF user with valid filters`() {
        mockMvc.get("/api/v1/vehicles") {
            param("status", "AVAILABLE")
            param("page", "0")
            param("size", "10")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            // Add assertions for expected content if specific data for STAFF is available
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].status") { value("AVAILABLE") }
        }
    }


    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getVehicles with invalid sort direction`() {
        mockMvc.get("/api/v1/vehicles") {
            param("sortDirection", "INVALID")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getVehicles with invalid sort field`() {
        mockMvc.get("/api/v1/vehicles") {
            param("status", "AVAILABLE")
            param("page", "0")
            param("size", "10")
            param("sortBy", "INVALID_FIELD")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

    /* getVehicleById */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getVehicleById with valid ID`() {
        mockMvc.get("/api/v1/vehicles/1") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.licensePlate") { value("ABC123") }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `getVehicleById as FLEET_MANAGER user with valid ID`() {
        mockMvc.get("/api/v1/vehicles/1") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.licensePlate") { value("ABC123") }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `getVehicleById as STAFF user with valid ID`() {
        mockMvc.get("/api/v1/vehicles/1") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.licensePlate") { value("ABC123") }
        }
    }


    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getVehicleById with invalid ID`() {
        mockMvc.get("/api/v1/vehicles/9999") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    /* createVehicle */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createVehicle with valid input`() {
        val vehicleJson = """
            {
                "carModelId": 1,
                "vehicleLicencePlate": "NEW123",
                "vin": "NEWVIN123456",
                "pendingCleaningOrRepairs": false,
                "kilometresTravelled": 1000
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles") {
            contentType = MediaType.APPLICATION_JSON
            content = vehicleJson
        }.andExpect {
            status { isCreated() }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `createVehicle as FLEET_MANAGER user with valid input`() {
        val vehicleJson = """
            {
                "carModelId": 1,
                "vehicleLicencePlate": "FM789",
                "vin": "FMVIN789012",
                "pendingCleaningOrRepairs": false,
                "kilometresTravelled": 200
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles") {
            contentType = MediaType.APPLICATION_JSON
            content = vehicleJson
        }.andExpect {
            status { isCreated() }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `createVehicle as STAFF user expects forbidden`() {
        val vehicleJson = """
            {
                "carModelId": 1,
                "vehicleLicencePlate": "STAFF456",
                "vin": "STAFFVIN123456",
                "pendingCleaningOrRepairs": false,
                "kilometresTravelled": 500
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles") {
            contentType = MediaType.APPLICATION_JSON
            content = vehicleJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }



    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createVehicle with duplicate license plate`() {
        val vehicleJson = """
            {
                "carModelId": 1,
                "vehicleLicencePlate": "ABC123",
                "vin": "NEWVIN123456",
                "pendingCleaningOrRepairs": false,
                "kilometresTravelled": 1000
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles") {
            contentType = MediaType.APPLICATION_JSON
            content = vehicleJson
        }.andExpect {
            status { isConflict() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createVehicle with invalid car model ID`() {
        val vehicleJson = """
            {
                "carModelId": 9999,
                "vehicleLicencePlate": "NEW123",
                "vin": "NEWVIN123456",
                "pendingCleaningOrRepairs": false,
                "kilometresTravelled": 1000
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles") {
            contentType = MediaType.APPLICATION_JSON
            content = vehicleJson
        }.andExpect {
            status { isNotFound() }
        }
    }

    /* updateVehicle */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateVehicle with valid input`() {
        val vehicleJson = """
            {
                "status": "RENTED",
                "kilometresTravelled": 20000,
                "pendingCleaningOrRepairs": true
            }
        """.trimIndent()

        mockMvc.put("/api/v1/vehicles/1") {
            contentType = MediaType.APPLICATION_JSON
            content = vehicleJson
        }.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("RENTED") }
            jsonPath("$.kilometresTravelled") { value(20000) }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `updateVehicle as FLEET_MANAGER user with valid input`() {
        val vehicleJson = """
            {
                "status": "AVAILABLE",
                "kilometresTravelled": 22000,
                "pendingCleaningOrRepairs": false
            }
        """.trimIndent()

        mockMvc.put("/api/v1/vehicles/1") {
            contentType = MediaType.APPLICATION_JSON
            content = vehicleJson
        }.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("AVAILABLE") }
            jsonPath("$.kilometresTravelled") { value(22000) }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `updateVehicle as STAFF user expects forbidden`() {
        val vehicleJson = """
            {
                "status": "AVAILABLE",
                "kilometresTravelled": 15000,
                "pendingCleaningOrRepairs": false
            }
        """.trimIndent()

        mockMvc.put("/api/v1/vehicles/1") {
            contentType = MediaType.APPLICATION_JSON
            content = vehicleJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateVehicle with invalid ID`() {
        val vehicleJson = """
            {
                "status": "RENTED",
                "kilometresTravelled": 20000,
                "pendingCleaningOrRepairs": true
            }
        """.trimIndent()

        mockMvc.put("/api/v1/vehicles/9999") {
            contentType = MediaType.APPLICATION_JSON
            content = vehicleJson
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateVehicle with invalid input`() {
        val vehicleJson = """
            {
                "status": "INVALID_STATUS",
                "kilometresTravelled": -1000,
                "pendingCleaningOrRepairs": true
            }
        """.trimIndent()

        mockMvc.put("/api/v1/vehicles/1") {
            contentType = MediaType.APPLICATION_JSON
            content = vehicleJson
        }.andExpect {
            status { isBadRequest() }
        }
    }

    /* deleteVehicle */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `deleteVehicle with valid ID`() {
        mockMvc.delete("/api/v1/vehicles/1").andExpect {
            status { isNoContent() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `deleteVehicle with invalid ID`() {
        mockMvc.delete("/api/v1/vehicles/9999").andExpect {
            status { isNotFound() }
        }
    }
    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `deleteVehicle as FLEET_MANAGER user with valid ID`() {
        mockMvc.delete("/api/v1/vehicles/2").andExpect { // Assuming ID 2 exists for testing deletion
            status { isNoContent() }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `deleteVehicle as STAFF user expects forbidden`() {
        mockMvc.delete("/api/v1/vehicles/1").andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }


    /* patchVehicle */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `patchVehicle with valid input`() {
        val patchJson = """
            [
                { "op": "replace", "path": "/status", "value": "UNDER_MAINTENANCE" },
                { "op": "replace", "path": "/kilometresTravelled", "value": 25000 }
            ]
        """.trimIndent()

        mockMvc.patch("/api/v1/vehicles/1") {
            contentType = MediaType.valueOf("application/json-patch+json")
            content = patchJson
        }.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("UNDER_MAINTENANCE") }
            jsonPath("$.kilometresTravelled") { value(25000) }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `patchVehicle with invalid ID`() {
        val patchJson = """
            [
                { "op": "replace", "path": "/status", "value": "UNDER_MAINTENANCE" }
            ]
        """.trimIndent()

        mockMvc.patch("/api/v1/vehicles/9999") {
            contentType = MediaType.valueOf("application/json-patch+json")
            content = patchJson
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `patchVehicle as STAFF user expects forbidden`() {
        val patchJson = """
            [
                { "op": "replace", "path": "/status", "value": "IN_REPAIR" }
            ]
        """.trimIndent()

        mockMvc.patch("/api/v1/vehicles/1") {
            contentType = MediaType.valueOf("application/json-patch+json")
            content = patchJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `patchVehicle as FLEET_MANAGER user with valid input`() {
        val patchJson = """
            [
                { "op": "replace", "path": "/status", "value": "RENTED" }
            ]
        """.trimIndent()

        mockMvc.patch("/api/v1/vehicles/1") {
            contentType = MediaType.valueOf("application/json-patch+json")
            content = patchJson
        }.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("RENTED") }
        }
    }

    /* getAvailableVehicles */
    @Test
    fun `getAvailableVehicles with valid input`() {
        mockMvc.get("/api/v1/vehicles/available") {
            param("startDate", "2025-08-01T10:00:00")
            param("endDate", "2025-08-05T10:00:00")
            param("page", "0")
            param("size", "10")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(2) }
        }
    }

    @Test
    fun `getAvailableVehicles with invalid date range`() {
        mockMvc.get("/api/v1/vehicles/available") {
            param("startDate", "2025-08-05T10:00:00")
            param("endDate", "2025-08-01T10:00:00")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }
}


@AutoConfigureMockMvc
@Transactional
@Rollback
class MockMvcIntegrationTestNote : IntegrationTest() {
    @Autowired
    private lateinit var mockMvc: MockMvc

    /* getNotes */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getNotes with valid vehicle ID`() {
        mockMvc.get("/api/v1/vehicles/1/notes") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(1) }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `getNotes as FLEET_MANAGER user with valid vehicle ID`() {
        mockMvc.get("/api/v1/vehicles/1/notes") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(1) } // Assuming there's at least one note for vehicle 1
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `getNotes as STAFF user with valid vehicle ID`() {
        mockMvc.get("/api/v1/vehicles/1/notes") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(1) } // Assuming there's at least one note for vehicle 1
        }
    }


    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getNotes with invalid vehicle ID`() {
        mockMvc.get("/api/v1/vehicles/9999/notes") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    /* addNote */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `addNote with valid input`() {
        val noteJson = """
            {
                "content": "This is a test note.",
                "author": "TestUser"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles/1/notes") {
            contentType = MediaType.APPLICATION_JSON
            content = noteJson
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `addNote with invalid vehicle ID`() {
        val noteJson = """
            {
                "content": "This is a test note.",
                "author": "TestUser"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles/9999/notes") {
            contentType = MediaType.APPLICATION_JSON
            content = noteJson
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `addNote as FLEET_MANAGER user with valid input`() {
        val noteJson = """
            {
                "content": "Fleet Manager reviewed vehicle documents.",
                "author": "FleetManagerUser"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles/1/notes") {
            contentType = MediaType.APPLICATION_JSON
            content = noteJson
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `addNote as STAFF user with valid input`() {
        val noteJson = """
            {
                "content": "Staff added a note about routine inspection.",
                "author": "StaffUser"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles/1/notes") {
            contentType = MediaType.APPLICATION_JSON
            content = noteJson
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `addNote with empty content`() {
        val noteJson = """
            {
                "content": "",
                "author": "TestUser"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles/1/notes") {
            contentType = MediaType.APPLICATION_JSON
            content = noteJson
        }.andExpect {
            status { isBadRequest() }
        }
    }
}


@AutoConfigureMockMvc
@Transactional
@Rollback
class MockMvcIntegrationTestMaintenance : IntegrationTest() {
    @Autowired
    private lateinit var mockMvc: MockMvc

    /* getMaintenances */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getMaintenances with valid vehicle ID`() {
        mockMvc.get("/api/v1/vehicles/3/maintenances") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(2) }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `getMaintenances as FLEET_MANAGER user with valid vehicle ID`() {
        mockMvc.get("/api/v1/vehicles/3/maintenances") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(2) } // Assuming there are maintenance records for vehicle 3
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `getMaintenances as STAFF user with valid vehicle ID`() {
        mockMvc.get("/api/v1/vehicles/3/maintenances") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(2) } // Assuming there are maintenance records for vehicle 3
        }
    }


    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getMaintenances with invalid vehicle ID`() {
        mockMvc.get("/api/v1/vehicles/9999/maintenances") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    /* createMaintenance */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createMaintenance with valid input`() {
        val maintenanceJson = """
            {
                "defectDescription": "Brake issue",
                "maintenanceDescription": "Brake pads replaced",
                "serviceDate": "2025-08-01",
                "nextServiceDate": "2025-12-01"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles/1/maintenances") {
            contentType = MediaType.APPLICATION_JSON
            content = maintenanceJson
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `createMaintenance as FLEET_MANAGER user with valid input`() {
        val maintenanceJson = """
            {
                "defectDescription": "Tire wear",
                "maintenanceDescription": "Replaced all four tires",
                "serviceDate": "2025-06-20",
                "nextServiceDate": "2025-12-20"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles/1/maintenances") {
            contentType = MediaType.APPLICATION_JSON
            content = maintenanceJson
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `createMaintenance as STAFF user expects forbidden`() {
        val maintenanceJson = """
            {
                "defectDescription": "Engine noise",
                "maintenanceDescription": "Diagnosed and repaired",
                "serviceDate": "2025-07-15",
                "nextServiceDate": "2026-01-15"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles/1/maintenances") {
            contentType = MediaType.APPLICATION_JSON
            content = maintenanceJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }


    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createMaintenance with invalid vehicle ID`() {
        val maintenanceJson = """
            {
                "defectDescription": "Brake issue",
                "maintenanceDescription": "Brake pads replaced",
                "serviceDate": "2025-08-01",
                "nextServiceDate": "2025-12-01"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles/9999/maintenances") {
            contentType = MediaType.APPLICATION_JSON
            content = maintenanceJson
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createMaintenance with invalid input`() {
        val maintenanceJson = """
            {
                "defectDescription": "Brake issue",
                "maintenanceDescription": "Brake pads replaced",
                "serviceDate": "",
                "nextServiceDate": "2025-12-01"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/vehicles/1/maintenances") {
            contentType = MediaType.APPLICATION_JSON
            content = maintenanceJson
        }.andExpect {
            status { isBadRequest() }
        }
    }

    /* updateMaintenance */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateMaintenance with valid input`() {
        val maintenanceJson = """
            {
                "defectDescription": "Updated defect",
                "maintenanceDescription": "Updated maintenance",
                "serviceDate": "2025-08-01",
                "nextServiceDate": "2025-12-01"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/vehicles/3/maintenances/1") {
            contentType = MediaType.APPLICATION_JSON
            content = maintenanceJson
        }.andExpect {
            status { isOk() }
            jsonPath("$.defectDescription") { value("Updated defect") }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `updateMaintenance as FLEET_MANAGER user with valid input`() {
        val maintenanceJson = """
            {
                "defectDescription": "Routine check completed",
                "maintenanceDescription": "All systems nominal",
                "serviceDate": "2025-08-01",
                "nextServiceDate": "2025-12-01"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/vehicles/3/maintenances/1") { // Assuming maintenance ID 1 exists for vehicle 3
            contentType = MediaType.APPLICATION_JSON
            content = maintenanceJson
        }.andExpect {
            status { isOk() }
            jsonPath("$.defectDescription") { value("Routine check completed") }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `updateMaintenance as STAFF user expects forbidden`() {
        val maintenanceJson = """
            {
                "defectDescription": "Minor scratch",
                "maintenanceDescription": "Paint touch-up",
                "serviceDate": "2025-08-05",
                "nextServiceDate": "2025-12-05"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/vehicles/3/maintenances/1") { // Assuming maintenance ID 1 exists for vehicle 3
            contentType = MediaType.APPLICATION_JSON
            content = maintenanceJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }


    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateMaintenance with invalid vehicle ID`() {
        val maintenanceJson = """
            {
                "defectDescription": "Updated defect",
                "maintenanceDescription": "Updated maintenance",
                "serviceDate": "2025-08-01",
                "nextServiceDate": "2025-12-01"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/vehicles/9999/maintenances/1") {
            contentType = MediaType.APPLICATION_JSON
            content = maintenanceJson
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateMaintenance with invalid input`() {
        val maintenanceJson = """
            {
                "defectDescription": "",
                "maintenanceDescription": "Updated maintenance",
                "serviceDate": "2025-08-01",
                "nextServiceDate": "2025-12-01"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/vehicles/1/maintenances/1") {
            contentType = MediaType.APPLICATION_JSON
            content = maintenanceJson
        }.andExpect {
            status { isBadRequest() }
        }
    }
}


@AutoConfigureMockMvc
@Transactional
@Rollback
class MockMvcIntegrationTestReservation : IntegrationTest() {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var restTemplate: RestTemplate

    private lateinit var mockServer: MockRestServiceServer

    @BeforeEach
    fun setup() {
        mockServer = MockRestServiceServer.createServer(restTemplate)
    }

    /* getAllReservations */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getAllReservations with valid filters`() {
        mockMvc.get("/api/v1/reservations") {
            param("page", "0")
            param("size", "10")
            param("sortBy", "startDate")
            param("sortDirection", "ASC")
            accept = MediaType.APPLICATION_JSON
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(4) }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `getAllReservations as STAFF user with valid filters`() {
        mockMvc.get("/api/v1/reservations") {
            param("page", "0")
            param("size", "10")
            param("sortBy", "startDate")
            param("sortDirection", "ASC")
            accept = MediaType.APPLICATION_JSON
            with(authentication(jwtAuthToken("staff-user-id", "STAFF")))
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(4) } // Assuming there are reservations to retrieve
        }
    }


    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getAllReservations with invalid sort direction`() {
        mockMvc.get("/api/v1/reservations") {
            param("sortDirection", "INVALID")
            accept = MediaType.APPLICATION_JSON
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isBadRequest() }
        }
    }

    /* getReservationById */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getReservationById with valid ID`() {
        mockMvc.get("/api/v1/reservations/1") {
            accept = MediaType.APPLICATION_JSON
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.reservationId") { value(1) }
            jsonPath("$.status") { value("PENDING_PAYMENT") }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getReservationById with invalid ID`() {
        mockMvc.get("/api/v1/reservations/9999") {
            accept = MediaType.APPLICATION_JSON
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is authorized
    fun `getReservationById as FLEET_MANAGER user with valid ID`() {
        mockMvc.get("/api/v1/reservations/1") {
            accept = MediaType.APPLICATION_JSON
            with(authentication(jwtAuthToken("fleet-manager-user-id", "FLEET_MANAGER")))
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.reservationId") { value(1) }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `getReservationById as STAFF user with valid ID`() {
        mockMvc.get("/api/v1/reservations/1") {
            accept = MediaType.APPLICATION_JSON
            with(authentication(jwtAuthToken("staff-user-id", "STAFF")))
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.reservationId") { value(1) }
        }
    }

    /* createReservation */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createReservation with valid input`() {
        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/101")
        ).andRespond(
            withSuccess("""{"id":101, "reliabilityScore":91}""", MediaType.APPLICATION_JSON)
        )

        val reservationJson = """
            {
                "reservationId": 0,
                "startDate": "2099-06-01T10:00:00",
                "endDate": "2099-06-05T10:00:00",
                "vehicleId": 1,
                "userId": 101,
                "status": "PENDING_PAYMENT"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/reservations") {
            contentType = MediaType.APPLICATION_JSON
            content = reservationJson
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `createReservation as STAFF user with valid input`() {
        // You'll need to mock the external calls to user service if they are triggered
        // by the createReservation service method
        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/103") // Assuming a new user ID
        ).andRespond(
            withSuccess("""{"id":103, "reliabilityScore":85}""", MediaType.APPLICATION_JSON)
        )

        val reservationJson = """
            {
                "reservationId": 0,
                "startDate": "2099-07-01T10:00:00",
                "endDate": "2099-07-05T10:00:00",
                "vehicleId": 2,
                "userId": 103,
                "status": "PENDING_PAYMENT"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/reservations") {
            contentType = MediaType.APPLICATION_JSON
            content = reservationJson
            with(authentication(jwtAuthToken("staff-user-id", "STAFF")))
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `createReservation as FLEET_MANAGER user expects forbidden`() {
        val reservationJson = """
            {
                "reservationId": 0,
                "startDate": "2099-08-01T10:00:00",
                "endDate": "2099-08-05T10:00:00",
                "vehicleId": 3,
                "userId": 104,
                "status": "PENDING_PAYMENT"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/reservations") {
            contentType = MediaType.APPLICATION_JSON
            content = reservationJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createReservation with unavailable vehicle`() {
        val reservationJson = """
            {
                "reservationId": 0,
                "startDate": "2025-08-01T10:00:00",
                "endDate": "2025-08-05T10:00:00",
                "vehicleId": 1,
                "userId": 101,
                "status": "CONFIRMED"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/reservations") {
            contentType = MediaType.APPLICATION_JSON
            content = reservationJson
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isConflict() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createReservation with invalid user ID`() {
        mockServer.expect(once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token"))
            .andRespond(
                withSuccess(
                    """{"access_token":"fake-token","token_type":"bearer","expires_in":3600}""",
                    MediaType.APPLICATION_JSON
                )
            )
        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/9999")
        ).andRespond(
            withStatus(HttpStatus.NOT_FOUND).body("""{"error":"User with id 9999 not found"}""").contentType(MediaType.APPLICATION_JSON)
        )

        val reservationJson = """
            {
                "reservationId": 0,
                "startDate": "2099-06-01T10:00:00",
                "endDate": "2099-06-05T10:00:00",
                "vehicleId": 1,
                "userId": 9999,
                "status": "CONFIRMED"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/reservations") {
            contentType = MediaType.APPLICATION_JSON
            content = reservationJson
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createReservation with invalid input`() {
        val reservationJson = """
            {
                "reservationId": 0,
                "startDate": "",
                "endDate": "2025-06-05T10:00:00",
                "vehicleId": 1,
                "userId": 101,
                "status": "CONFIRMED"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/reservations") {
            contentType = MediaType.APPLICATION_JSON
            content = reservationJson
        }.andExpect {
            status { isBadRequest() }
        }
    }

    /* updateReservation */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateReservation with valid input`() {
        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/101")
        ).andRespond(
            withSuccess("""{"id":101, "reliabilityScore":91}""", MediaType.APPLICATION_JSON)
        )

        val reservationJson = """
            {
                "reservationId": 1,
                "startDate": "2025-08-02T10:00:00",
                "endDate": "2025-08-06T10:00:00",
                "vehicleId": 1,
                "userId": 101,
                "status": "CONFIRMED"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/reservations/1") {
            contentType = MediaType.APPLICATION_JSON
            content = reservationJson
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isOk() }
            jsonPath("$.startDate") { value("2025-08-02T10:00:00") }
            jsonPath("$.endDate") { value("2025-08-06T10:00:00") }
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `updateReservation as STAFF user with valid input`() {
        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/101")
        ).andRespond(
            withSuccess("""{"id":101, "reliabilityScore":91}""", MediaType.APPLICATION_JSON)
        )

        val reservationJson = """
            {
                "reservationId": 1,
                "startDate": "2025-08-03T10:00:00",
                "endDate": "2025-08-07T10:00:00",
                "vehicleId": 1,
                "userId": 101,
                "status": "CONFIRMED"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/reservations/1") {
            contentType = MediaType.APPLICATION_JSON
            content = reservationJson
            with(authentication(jwtAuthToken("staff-user-id", "STAFF")))
        }.andExpect {
            status { isOk() }
            jsonPath("$.startDate") { value("2025-08-03T10:00:00") }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `updateReservation as FLEET_MANAGER user expects forbidden`() {
        val reservationJson = """
            {
                "reservationId": 1,
                "startDate": "2025-08-02T10:00:00",
                "endDate": "2025-08-06T10:00:00",
                "vehicleId": 1,
                "userId": 101,
                "status": "CONFIRMED"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/reservations/1") {
            contentType = MediaType.APPLICATION_JSON
            content = reservationJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }


    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateReservation with invalid ID`() {
        val reservationJson = """
            {
                "reservationId": 9999,
                "startDate": "2025-08-02T10:00:00",
                "endDate": "2025-08-06T10:00:00",
                "vehicleId": 1,
                "userId": 101,
                "status": "CONFIRMED"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/reservations/9999") {
            contentType = MediaType.APPLICATION_JSON
            content = reservationJson
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateReservation with invalid input`() {
        val reservationJson = """
            {
                "reservationId": 1,
                "startDate": "",
                "endDate": "2025-08-06T10:00:00",
                "vehicleId": 1,
                "userId": 101,
                "status": "CONFIRMED"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/reservations/1") {
            contentType = MediaType.APPLICATION_JSON
            content = reservationJson
        }.andExpect {
            status { isBadRequest() }
        }
    }

    /* deleteReservation */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `deleteReservation with valid ID`() {
        mockMvc.delete("/api/v1/reservations/1") {
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.
        andExpect {
            status { isNoContent() }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `deleteReservation as FLEET_MANAGER user expects forbidden`() {
        mockMvc.delete("/api/v1/reservations/1").andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `deleteReservation as STAFF user with valid ID`() {
        mockMvc.delete("/api/v1/reservations/3"){
            with(authentication(jwtAuthToken("staff-user-id", "STAFF")))
        }.andExpect { // Assuming ID 3 exists and can be deleted
            status { isNoContent() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `deleteReservation with invalid ID`() {
        mockMvc.delete("/api/v1/reservations/9999"){
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isNotFound() }
        }
    }

    /* pickupReservation */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `pickupReservation with valid ID`() {
        mockMvc.put("/api/v1/reservations/4/pickup"){
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isOk() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `pickupReservation with invalid ID`() {
        mockMvc.put("/api/v1/reservations/9999/pickup").andExpect {
            status { isNotFound() }
        }
    }

    /* returnReservation */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `returnReservation with valid input`() {
        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )
        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/102")
        ).andRespond(
            withSuccess("""{"id":102, "reliabilityScore":91}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/102/reliability")
        ).andRespond(
            withSuccess("""""", MediaType.APPLICATION_JSON)
        )

        val damageJson = "[0]"

        mockMvc.put("/api/v1/reservations/2/return") {
            contentType = MediaType.APPLICATION_JSON
            content = damageJson
        }.andExpect {
            status { isOk() }
        }
    }

    @Test
    @WithMockUser(roles = ["CUSTOMER"]) // Customer role is not authorized
    fun `returnReservation as CUSTOMER user expects forbidden`() {
        val damageJson = "[0]"

        mockMvc.put("/api/v1/reservations/2/return") {
            contentType = MediaType.APPLICATION_JSON
            content = damageJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `returnReservation as FLEET_MANAGER user expects forbidden`() {
        val damageJson = "[0]"

        mockMvc.put("/api/v1/reservations/2/return") {
            contentType = MediaType.APPLICATION_JSON
            content = damageJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `returnReservation as STAFF user with valid input`() {
        // Mock external calls if triggered by the returnReservation service method
        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )
        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/102")
        ).andRespond(
            withSuccess("""{"id":102, "reliabilityScore":91}""", MediaType.APPLICATION_JSON)
        )
        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )
        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/102/reliability")
        ).andRespond(
            withSuccess("""""", MediaType.APPLICATION_JSON)
        )

        val damageJson = "[0]"

        mockMvc.put("/api/v1/reservations/2/return") { // Assuming reservation 2 can be returned
            contentType = MediaType.APPLICATION_JSON
            content = damageJson
        }.andExpect {
            status { isOk() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `returnReservation with invalid ID`() {
        val damageJson = "[0]"

        mockMvc.put("/api/v1/reservations/9999/return") {
            contentType = MediaType.APPLICATION_JSON
            content = damageJson
        }.andExpect {
            status { isNotFound() }
        }
    }


}