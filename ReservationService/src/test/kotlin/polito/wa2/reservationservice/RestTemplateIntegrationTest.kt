package polito.wa2.reservationservice

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.fge.jsonpatch.JsonPatch
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.context.annotation.Import
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.*
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import polito.wa2.reservationservice.dto.CarModelDTO
import polito.wa2.reservationservice.entities.enums.EngineType
import polito.wa2.reservationservice.entities.enums.TransmissionType
import polito.wa2.reservationservice.entities.enums.Drivetrain
import polito.wa2.reservationservice.dto.ReservationDTO
import java.time.LocalDateTime
import polito.wa2.reservationservice.dto.*
import polito.wa2.reservationservice.entities.enums.VehicleStatus
import java.time.LocalDate


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(polito.wa2.reservationservice.TestSecurityConfig::class)  // Importa config di sicurezza che disabilita i controlli
@Transactional
@Rollback
class RestTemplateIntegrationTestCarModel : IntegrationTest() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    /* getAllCarModels */
    @Test
    fun `getAllCarModels with valid data`() {
        val response: ResponseEntity<Array<CarModelDTO>> =
            restTemplate.getForEntity("/api/v1/models", Array<CarModelDTO>::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.isNotEmpty())
    }

    @Test
    fun `getAllCarModels with invalid page parameter`() {
        val response: ResponseEntity<String> =
            restTemplate.getForEntity("/api/v1/models?page=-1", String::class.java)

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    /* getCarModel */
    @Test
    fun `getCarModel with valid ID`() {
        val response: ResponseEntity<CarModelDTO> =
            restTemplate.getForEntity("/api/v1/models/1", CarModelDTO::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.brand == "Toyota")
    }

    @Test
    fun `getCarModel with invalid ID`() {
        val response: ResponseEntity<String> =
            restTemplate.getForEntity("/api/v1/models/9999", String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* createCarModel */
    @Test
    fun `createCarModel with valid input`() {
        val newCarModel = CarModelDTO(
            carModelId = 10,
            brand = "BMW",
            model = "X5",
            modelYear = 2022,
            segment = "Compact",
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = "Sedan",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1800,
            airConditioning = true,
            infotainmentOptions = listOf(),
            safetyFeatures = listOf(),
            costPerDay = 50.0
        )


        val response: ResponseEntity<Long> =
            restTemplate.postForEntity("/api/v1/models", newCarModel, Long::class.java)

        assert(response.statusCode == HttpStatus.CREATED)
        assert(response.body != null)
    }

    @Test
    fun `createCarModel with duplicate model and brand`() {
        val duplicateCarModel = CarModelDTO(
            carModelId = 0,
            brand = "Ford",
            model = "Focus",
            modelYear = 2022,
            segment = "Compact",
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = "Sedan",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1800,
            airConditioning = true,
            infotainmentOptions = listOf("Bluetooth", "Navigation"),
            safetyFeatures = listOf("Airbags", "ABS"),
            costPerDay = 50.0
        )

        val response: ResponseEntity<String> =
            restTemplate.postForEntity("/api/v1/models", duplicateCarModel, String::class.java)

        assert(response.statusCode == HttpStatus.CONFLICT)
    }

    @Test
    fun `createCarModel with invalid input`() {
        val invalidCarModel = CarModelDTO(
            carModelId = 0,
            brand = "",
            model = "",
            modelYear = 1800,
            segment = "",
            numberOfDoors = 0,
            seatingCapacity = 0,
            luggageCapacity = -1,
            category = "",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = -1,
            airConditioning = true,
            infotainmentOptions = listOf(),
            safetyFeatures = listOf(),
            costPerDay = -10.0
        )

        val response: ResponseEntity<String> =
            restTemplate.postForEntity("/api/v1/models", invalidCarModel, String::class.java)

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    /* updateCarModel */
    @Test
    fun `updateCarModel with valid input`() {
        val updatedCarModel = CarModelDTO(
            carModelId = 1,
            brand = "Toyota",
            model = "Corolla Updated",
            modelYear = 2022,
            segment = "Compact",
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = "Sedan",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1800,
            airConditioning = true,
            infotainmentOptions = listOf("Bluetooth", "Navigation"),
            safetyFeatures = listOf("Airbags", "ABS"),
            costPerDay = 55.0
        )

        restTemplate.put("/api/v1/models/1", updatedCarModel)

        val response: ResponseEntity<CarModelDTO> =
            restTemplate.getForEntity("/api/v1/models/1", CarModelDTO::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.model == "Corolla Updated")
    }

    @Test
    fun `updateCarModel with invalid ID`() {
        val updatedCarModel = CarModelDTO(
            carModelId = 9999,
            brand = "Toyota",
            model = "Corolla Updated",
            modelYear = 2022,
            segment = "Compact",
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = "Sedan",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1800,
            airConditioning = true,
            infotainmentOptions = listOf("Bluetooth", "Navigation"),
            safetyFeatures = listOf("Airbags", "ABS"),
            costPerDay = 55.0
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val requestEntity = HttpEntity(updatedCarModel, headers)

        val response: ResponseEntity<String> =
            restTemplate.exchange("/api/v1/models/9999", HttpMethod.PUT, requestEntity, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* deleteCarModel */
    @Test
    fun `deleteCarModel with valid ID`() {
        restTemplate.delete("/api/v1/models/2")

        val response: ResponseEntity<String> =
            restTemplate.getForEntity("/api/v1/models/2", String::class.java)


        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `deleteCarModel with invalid ID`() {
        val response: ResponseEntity<String> =
            restTemplate.exchange("/api/v1/models/9999", HttpMethod.DELETE, null, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }
}


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(polito.wa2.reservationservice.TestSecurityConfig::class)
@Transactional
@Rollback
class RestTemplateIntegrationTestReservation : IntegrationTest() {

    @Autowired
    lateinit var testRestTemplate: TestRestTemplate


    /* getAllReservations */
    @Test
    fun `getAllReservations with valid filters`() {
        val response: ResponseEntity<List<ReservationDTO>> =
            testRestTemplate.exchange(
                "/api/v1/reservations?page=0&size=10",
                HttpMethod.GET,
                null,
                object : ParameterizedTypeReference<List<ReservationDTO>>() {}
            )
        println(response.statusCode)
        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.isNotEmpty())
    }

    @Test
    fun `getAllReservations with invalid sort direction`() {
        val response: ResponseEntity<String> =
            testRestTemplate.getForEntity("/api/v1/reservations?sortDirection=INVALID", String::class.java)

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    /* getReservationById */
    @Test
    fun `getReservationById with valid ID`() {
        val response: ResponseEntity<ReservationDTO> =
            testRestTemplate.getForEntity("/api/v1/reservations/1", ReservationDTO::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.reservationId == 1L)
    }

    @Test
    fun `getReservationById with invalid ID`() {
        val response: ResponseEntity<String> =
            testRestTemplate.getForEntity("/api/v1/reservations/9999", String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* createReservation */
    @Test
    fun `createReservation with unavailable vehicle`() {
        val reservation = ReservationDTO(
            reservationId = 0,
            startDate = LocalDateTime.of(2025, 8, 12, 10, 0),
            endDate = LocalDateTime.of(2025, 8, 14, 10, 0),
            vehicleId = 2,
            userId = 101,
            status = polito.wa2.reservationservice.entities.enums.ReservationStatus.CONFIRMED
        )

        val response: ResponseEntity<String> =
            testRestTemplate.postForEntity("/api/v1/reservations", reservation, String::class.java)

        assert(response.statusCode == HttpStatus.CONFLICT)
    }

    @Test
    fun `createReservation with invalid user ID`() {
        val reservation = ReservationDTO(
            reservationId = 0,
            startDate = LocalDateTime.of(2025, 10, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 10, 5, 10, 0),
            vehicleId = 1,
            userId = 9999,
            status = polito.wa2.reservationservice.entities.enums.ReservationStatus.CONFIRMED
        )

        val response: ResponseEntity<String> =
            testRestTemplate.postForEntity("/api/v1/reservations", reservation, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* updateReservation */
    @Test
    fun `updateReservation with invalid ID`() {
        val reservation = ReservationDTO(
            reservationId = 9999,
            startDate = LocalDateTime.of(2025, 8, 2, 10, 0),
            endDate = LocalDateTime.of(2025, 8, 6, 10, 0),
            vehicleId = 1,
            userId = 101,
            status = polito.wa2.reservationservice.entities.enums.ReservationStatus.CONFIRMED
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val requestEntity = HttpEntity(reservation, headers)

        val response: ResponseEntity<String> =
            testRestTemplate.exchange("/api/v1/reservations/9999", HttpMethod.PUT, requestEntity, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* deleteReservation */
    @Test
    fun `deleteReservation with valid ID`() {
        testRestTemplate.delete("/api/v1/reservations/4")

        val response: ResponseEntity<String> =
            testRestTemplate.getForEntity("/api/v1/reservations/4", String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `deleteReservation with invalid ID`() {
        val response: ResponseEntity<String> =
            testRestTemplate.exchange("/api/v1/reservations/9999", HttpMethod.DELETE, null, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* pickupReservation */
    @Test
    fun `pickupReservation with valid ID`() {
        val response: ResponseEntity<Void> =
            testRestTemplate.exchange("/api/v1/reservations/4/pickup", HttpMethod.PUT, null, Void::class.java)

        assert(response.statusCode == HttpStatus.OK)
    }

    @Test
    fun `pickupReservation with invalid ID`() {
        val response: ResponseEntity<String> =
            testRestTemplate.exchange("/api/v1/reservations/9999/pickup", HttpMethod.PUT, null, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* returnReservation */
    @Test
    fun `returnReservation with invalid ID`() {
        val damage = listOf(0)

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val requestEntity = HttpEntity(damage, headers)

        val response: ResponseEntity<String> =
            testRestTemplate.exchange("/api/v1/reservations/9999/return", HttpMethod.PUT, requestEntity, String::class.java)
        println(response.statusCode)
        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }
}


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
@ActiveProfiles("test")
@Import(polito.wa2.reservationservice.TestSecurityConfig::class)
@Rollback
class RestTemplateIntegrationTestVehicle : IntegrationTest() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    /* getVehicles */
    @Test
    fun `getVehicles with valid filters`() {
        val response: ResponseEntity<Array<VehicleDTO>> =
            restTemplate.getForEntity("/api/v1/vehicles?status=UNDER_MAINTENANCE&page=0&size=10", Array<VehicleDTO>::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.isNotEmpty())
    }

    @Test
    fun `getVehicles with invalid sort direction`() {
        val response: ResponseEntity<String> =
            restTemplate.getForEntity("/api/v1/vehicles?sortDirection=INVALID", String::class.java)

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    /* getVehicleById */
    @Test
    fun `getVehicleById with valid ID`() {
        val response: ResponseEntity<VehicleDTO> =
            restTemplate.getForEntity("/api/v1/vehicles/1", VehicleDTO::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.licensePlate == "ABC123")
    }

    @Test
    fun `getVehicleById with invalid ID`() {
        val response: ResponseEntity<String> =
            restTemplate.getForEntity("/api/v1/vehicles/9999", String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* createVehicle */
    @Test
    fun `createVehicle with valid input`() {
        val newVehicle = CreateVehicleRequest(
            carModelId = 1,
            vehicleLicencePlate = "NEW123",
            vin = "NEWVIN123456",
            pendingCleaningOrRepairs = false,
            kilometresTravelled = 1000
        )

        val response: ResponseEntity<VehicleDTO> =
            restTemplate.postForEntity("/api/v1/vehicles", newVehicle, VehicleDTO::class.java)

        assert(response.statusCode == HttpStatus.CREATED)
        assert(response.body != null)
        assert(response.body!!.licensePlate == "NEW123")
    }

    @Test
    fun `createVehicle with duplicate license plate`() {
        val duplicateVehicle = CreateVehicleRequest(
            carModelId = 1,
            vehicleLicencePlate = "ABC123",
            vin = "NEWVIN123456",
            pendingCleaningOrRepairs = false,
            kilometresTravelled = 1000
        )

        val response: ResponseEntity<String> =
            restTemplate.postForEntity("/api/v1/vehicles", duplicateVehicle, String::class.java)

        assert(response.statusCode == HttpStatus.CONFLICT)
    }

    @Test
    fun `createVehicle with invalid car model ID`() {
        val invalidVehicle = CreateVehicleRequest(
            carModelId = 9999,
            vehicleLicencePlate = "NEW123",
            vin = "NEWVIN123456",
            pendingCleaningOrRepairs = false,
            kilometresTravelled = 1000
        )

        val response: ResponseEntity<String> =
            restTemplate.postForEntity("/api/v1/vehicles", invalidVehicle, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* updateVehicle */
    @Test
    fun `updateVehicle with valid input`() {
        val updateVehicle = UpdateVehicleDTO(
            status = polito.wa2.reservationservice.entities.enums.VehicleStatus.RENTED,
            kilometresTravelled = 20000,
            pendingCleaningOrRepairs = true
        )

        restTemplate.put("/api/v1/vehicles/1", updateVehicle)

        val response: ResponseEntity<VehicleDTO> =
            restTemplate.getForEntity("/api/v1/vehicles/1", VehicleDTO::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.status == polito.wa2.reservationservice.entities.enums.VehicleStatus.RENTED)
    }

    @Test
    fun `updateVehicle with invalid ID`() {
        val updateVehicle = UpdateVehicleDTO(
            status = VehicleStatus.RENTED,
            kilometresTravelled = 20000,
            pendingCleaningOrRepairs = true
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val requestEntity = HttpEntity(updateVehicle, headers)

        val response: ResponseEntity<String> =
            restTemplate.exchange("/api/v1/vehicles/9999", HttpMethod.PUT, requestEntity, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* deleteVehicle */
    @Test
    fun `deleteVehicle with valid ID`() {
        restTemplate.delete("/api/v1/vehicles/2")

        val response: ResponseEntity<String> =
            restTemplate.getForEntity("/api/v1/vehicles/2", String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `deleteVehicle with invalid ID`() {
        val response: ResponseEntity<String> =
            restTemplate.exchange("/api/v1/vehicles/9999", HttpMethod.DELETE, null, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* patchVehicle */
    @Test
    fun `patchVehicle with valid input`() {
        val patchVehicle = """
            [
                { "op": "replace", "path": "/status", "value": "RENTED" },
                { "op": "replace", "path": "/kilometresTravelled", "value": 20000 }
            ]
        """.trimIndent()

        val objectMapper = ObjectMapper()
        val jsonPatch = objectMapper.readValue(patchVehicle, JsonPatch::class.java)

        val headers = HttpHeaders()
        headers.contentType = MediaType.valueOf("application/json-patch+json")
        val requestEntity = HttpEntity(jsonPatch, headers)

        val response: ResponseEntity<VehicleDTO> =
            restTemplate.exchange("/api/v1/vehicles/1", HttpMethod.PATCH, requestEntity, VehicleDTO::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.status == polito.wa2.reservationservice.entities.enums.VehicleStatus.RENTED)
        assert(response.body!!.kilometresTravelled == 20000)
    }

    @Test
    fun `patchVehicle with invalid vehicle ID`() {
        val patchVehicle = """
            [
                { "op": "replace", "path": "/status", "value": "RENTED" }
            ]
        """.trimIndent()

        val objectMapper = ObjectMapper()
        val jsonPatch = objectMapper.readValue(patchVehicle, JsonPatch::class.java)

        val headers = HttpHeaders()
        headers.contentType = MediaType.valueOf("application/json-patch+json")
        val requestEntity = HttpEntity(jsonPatch, headers)

        val response: ResponseEntity<String> =
            restTemplate.exchange("/api/v1/vehicles/9999", HttpMethod.PATCH, requestEntity, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }


    /* getAvailableVehicles */
    @Test
    fun `getAvailableVehicles with valid input`() {
        val response: ResponseEntity<Array<VehicleDTO>> =
            restTemplate.getForEntity(
                "/api/v1/vehicles/available?startDate=2025-08-01T10:00:00&endDate=2025-08-05T10:00:00&page=0&size=10",
                Array<VehicleDTO>::class.java
            )

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.isNotEmpty())
    }

    @Test
    fun `getAvailableVehicles with invalid date range`() {
        val response: ResponseEntity<String> =
            restTemplate.getForEntity(
                "/api/v1/vehicles/available?startDate=2025-08-05T10:00:00&endDate=2025-08-01T10:00:00",
                String::class.java
            )

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }
}


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
@ActiveProfiles("test")
@Import(polito.wa2.reservationservice.TestSecurityConfig::class)
@Rollback
class RestTemplateIntegrationTestNotes : IntegrationTest() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    /* getNotes */
    @Test
    fun `getNotes with valid vehicle ID`() {
        val response: ResponseEntity<Array<NoteDTO>> =
            restTemplate.getForEntity("/api/v1/vehicles/1/notes", Array<NoteDTO>::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.isNotEmpty())
    }

    @Test
    fun `getNotes with invalid vehicle ID`() {
        val response: ResponseEntity<String> =
            restTemplate.getForEntity("/api/v1/vehicles/9999/notes", String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* addNote */
    @Test
    fun `addNote with valid input`() {
        val newNote = CreateNoteDTO(
            content = "This is a test note.",
            author = "TestUser"
        )

        val response: ResponseEntity<NoteDTO> =
            restTemplate.postForEntity("/api/v1/vehicles/1/notes", newNote, NoteDTO::class.java)

        assert(response.statusCode == HttpStatus.CREATED)
        assert(response.body != null)
        assert(response.body!!.content == "This is a test note.")
    }

    @Test
    fun `addNote with invalid vehicle ID`() {
        val newNote = CreateNoteDTO(
            content = "This is a test note.",
            author = "TestUser"
        )

        val response: ResponseEntity<String> =
            restTemplate.postForEntity("/api/v1/vehicles/9999/notes", newNote, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `addNote with empty content`() {
        val newNote = CreateNoteDTO(
            content = "",
            author = "TestUser"
        )

        val response: ResponseEntity<String> =
            restTemplate.postForEntity("/api/v1/vehicles/1/notes", newNote, String::class.java)

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }
}


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
@ActiveProfiles("test")
@Import(polito.wa2.reservationservice.TestSecurityConfig::class)
@Rollback
class RestTemplateIntegrationTestMaintenance : IntegrationTest() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    /* getMaintenances */
    @Test
    fun `getMaintenances with valid vehicle ID`() {
        val response: ResponseEntity<Array<MaintenanceRecordDTO>> =
            restTemplate.getForEntity("/api/v1/vehicles/3/maintenances", Array<MaintenanceRecordDTO>::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.isNotEmpty())
    }

    @Test
    fun `getMaintenances with invalid vehicle ID`() {
        val response: ResponseEntity<String> =
            restTemplate.getForEntity("/api/v1/vehicles/9999/maintenances", String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* createMaintenance */
    @Test
    fun `createMaintenance with valid input`() {
        val newMaintenance = CreateMaintenanceRecordDTO(
            defectDescription = "Brake issue",
            maintenanceDescription = "Brake pads replaced",
            serviceDate = LocalDate.of(2025, 8, 1),
            nextServiceDate = LocalDate.of(2025, 12, 1)
        )

        val response: ResponseEntity<MaintenanceRecordDTO> =
            restTemplate.postForEntity("/api/v1/vehicles/1/maintenances", newMaintenance, MaintenanceRecordDTO::class.java)

        assert(response.statusCode == HttpStatus.CREATED)
        assert(response.body != null)
        assert(response.body!!.defectDescription == "Brake issue")
    }

    @Test
    fun `createMaintenance with invalid vehicle ID`() {
        val newMaintenance = CreateMaintenanceRecordDTO(
            defectDescription = "Brake issue",
            maintenanceDescription = "Brake pads replaced",
            serviceDate = LocalDate.of(2025, 8, 1),
            nextServiceDate = LocalDate.of(2025, 12, 1)
        )

        val response: ResponseEntity<String> =
            restTemplate.postForEntity("/api/v1/vehicles/9999/maintenances", newMaintenance, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `createMaintenance with invalid input`() {
        val invalidMaintenance = CreateMaintenanceRecordDTO(
            defectDescription = "Brakes",
            maintenanceDescription = "Brake pads replaced",
            serviceDate = LocalDate.of(2025, 8, 1),
            nextServiceDate = LocalDate.of(2025, 4, 1)
        )

        val response: ResponseEntity<String> =
            restTemplate.postForEntity("/api/v1/vehicles/1/maintenances", invalidMaintenance, String::class.java)

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    /* updateMaintenance */
    @Test
    fun `updateMaintenance with valid input`() {
        val updatedMaintenance = CreateMaintenanceRecordDTO(
            defectDescription = "Updated defect",
            maintenanceDescription = "Updated maintenance",
            serviceDate = LocalDate.of(2025, 8, 1),
            nextServiceDate = LocalDate.of(2025, 12, 1)
        )

        restTemplate.put("/api/v1/vehicles/3/maintenances/1", updatedMaintenance)

        val response: ResponseEntity<MaintenanceRecordDTO> =
            restTemplate.getForEntity("/api/v1/vehicles/3/maintenances/1", MaintenanceRecordDTO::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.defectDescription == "Updated defect")
    }

    @Test
    fun `updateMaintenance with invalid vehicle ID`() {
        val updatedMaintenance = CreateMaintenanceRecordDTO(
            defectDescription = "Updated defect",
            maintenanceDescription = "Updated maintenance",
            serviceDate = LocalDate.of(2025, 8, 1),
            nextServiceDate = LocalDate.of(2025, 12, 1)
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val requestEntity = HttpEntity(updatedMaintenance, headers)

        val response: ResponseEntity<String> =
            restTemplate.exchange("/api/v1/vehicles/9999/maintenances/1", HttpMethod.PUT, requestEntity, String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `updateMaintenance with invalid input`() {
        val invalidMaintenance = CreateMaintenanceRecordDTO(
            defectDescription = "",
            maintenanceDescription = "Updated maintenance",
            serviceDate = LocalDate.of(2025, 8, 1),
            nextServiceDate = LocalDate.of(2025, 4, 1)
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val requestEntity = HttpEntity(invalidMaintenance, headers)

        val response: ResponseEntity<String> =
            restTemplate.exchange("/api/v1/vehicles/3/maintenances/2", HttpMethod.PUT, requestEntity, String::class.java)

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }
}