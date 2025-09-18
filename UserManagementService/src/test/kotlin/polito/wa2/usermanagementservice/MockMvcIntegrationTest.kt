package polito.wa2.usermanagementservice

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication
import org.springframework.test.annotation.Rollback
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.transaction.annotation.Transactional
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put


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
class MockMvcIntegrationTest: IntegrationTest() {
    @Autowired
    private lateinit var mockMvc: MockMvc

    /* getAllUsers */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getAllUsers with valid data`() {
        mockMvc.get("/api/v1/users") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(5) }
        }
    }
    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `getAllUsers as FLEET_MANAGER user expects forbidden`() {
        mockMvc.get("/api/v1/users") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }
    @Test
    @WithMockUser(roles = ["CUSTOMER"]) // Customer role is not authorized
    fun `getAllUsers as CUSTOMER user expects forbidden`() {
        mockMvc.get("/api/v1/users") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }
    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `getAllUsers as STAFF user expects forbidden`() {
        mockMvc.get("/api/v1/users") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    /* getAllCustomers */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getAllCustomers with valid data`() {
        mockMvc.get("/api/v1/customers") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(3) }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `getAllCustomers as FLEET_MANAGER user expects forbidden`() {
        mockMvc.get("/api/v1/customers") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["CUSTOMER"]) // Customer role is not authorized
    fun `getAllCustomers as CUSTOMER user expects forbidden`() {
        mockMvc.get("/api/v1/customers") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `getAllCustomers as STAFF user with valid data`() {
        mockMvc.get("/api/v1/customers") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(3) } // Assuming there are 3 customers
        }
    }


    /* getAllStaff */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getAllStaff with valid data`() {
        mockMvc.get("/api/v1/staff") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(1) }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `getAllStaff as FLEET_MANAGER user expects forbidden`() {
        mockMvc.get("/api/v1/staff") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["CUSTOMER"]) // Customer role is not authorized
    fun `getAllStaff as CUSTOMER user expects forbidden`() {
        mockMvc.get("/api/v1/staff") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `getAllStaff as STAFF user expects forbidden`() {
        mockMvc.get("/api/v1/staff") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    /* getAllFleetManagers */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getAllFleetManagers with valid data`() {
        mockMvc.get("/api/v1/fleet-managers") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(1) }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `getAllFleetManagers as FLEET_MANAGER user expects forbidden`() {
        mockMvc.get("/api/v1/fleet-managers") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["CUSTOMER"]) // Customer role is not authorized
    fun `getAllFleetManagers as CUSTOMER user expects forbidden`() {
        mockMvc.get("/api/v1/fleet-managers") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `getAllFleetManagers as STAFF user expects forbidden`() {
        mockMvc.get("/api/v1/fleet-managers") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    /* getUserById */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getUserById with valid ID`() {
        mockMvc.get("/api/v1/users/101") {
            accept = MediaType.APPLICATION_JSON
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.name") { value("John Doe") }
            jsonPath("$.email") { value("john.doe@example.com") }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is NOT explicitly authorized by default
    fun `getUserById as FLEET_MANAGER user expects forbidden`() {
        mockMvc.get("/api/v1/users/101") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `getUserById as STAFF user with valid ID`() {
        mockMvc.get("/api/v1/users/101") {
            accept = MediaType.APPLICATION_JSON
            with(authentication(jwtAuthToken("staff-user-id", "STAFF")))
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.name") { value("John Doe") }
        }
    }

    @Test
    @WithMockUser(roles = ["RESERVATION_SYSTEM"]) // RESERVATION_SYSTEM role is authorized
    fun `getUserById as RESERVATION_SYSTEM user with valid ID`() {
        mockMvc.get("/api/v1/users/101") {
            accept = MediaType.APPLICATION_JSON
            with(authentication(jwtAuthToken("reservation-system-user-id", "RESERVATION_SYSTEM")))
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.name") { value("John Doe") }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `getUserById with invalid ID`() {
        mockMvc.get("/api/v1/users/9999") {
            accept = MediaType.APPLICATION_JSON
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isNotFound() }
        }
    }

    /* createUser */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createUser with valid input`() {
        val userJson = """
            {
                "id": 0,
                "name": "New User",
                "email": "new.user@example.com",
                "phoneNumber": "1234567890",
                "address": "123 New St, Springfield",
                "dateOfBirth": "1990-01-01",
                "role": "CUSTOMER",
                "reliabilityScore": 80,
                "preferences": "eco-friendly"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/users") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
        }.andExpect {
            status { isCreated() }
            header { exists("Location") }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `createUser as FLEET_MANAGER user expects forbidden`() {
        val userJson = """
            {
                "id": 0,
                "name": "Fleet New User",
                "email": "fleet.new.user@example.com",
                "phoneNumber": "3333333333",
                "address": "Fleet Blvd",
                "dateOfBirth": "1977-07-07",
                "role": "CUSTOMER",
                "reliabilityScore": 80,
                "preferences": "economy"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/users") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["CUSTOMER"]) // Customer role is not authorized
    fun `createUser as CUSTOMER user expects forbidden`() {
        val userJson = """
            {
                "id": 0,
                "name": "Customer New User",
                "email": "customer.new.user@example.com",
                "phoneNumber": "2222222222",
                "address": "Customer Ave",
                "dateOfBirth": "1988-08-08",
                "role": "CUSTOMER",
                "reliabilityScore": 80,
                "preferences": "premium"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/users") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `createUser as STAFF user expects forbidden`() {
        val userJson = """
            {
                "id": 0,
                "name": "Staff New User",
                "email": "staff.new.user@example.com",
                "phoneNumber": "1111111111",
                "address": "Staff St",
                "dateOfBirth": "1995-05-05",
                "role": "CUSTOMER",
                "reliabilityScore": 80,
                "preferences": "standard"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/users") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }



    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createUser with duplicate email`() {
        val userJson = """
            {
                "id": 0,
                "name": "Duplicate User",
                "email": "john.doe@example.com",
                "phoneNumber": "1234567890",
                "address": "123 New St, Springfield",
                "dateOfBirth": "1990-01-01",
                "role": "CUSTOMER",
                "reliabilityScore": 80,
                "preferences": "eco-friendly"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/users") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
        }.andExpect {
            status { isConflict() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `createUser with invalid input`() {
        val userJson = """
            {
                "id": 0,
                "name": "",
                "email": "invalid.email",
                "phoneNumber": "",
                "address": "",
                "dateOfBirth": "invalid-date",
                "role": "",
                "reliabilityScore": 80,
                "preferences": "eco-friendly"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/users") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
        }.andExpect {
            status { isBadRequest() }
        }
    }

    /* updateUser */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateUser with valid input`() {
        val userJson = """
            {
                "id": 101,
                "name": "Updated John Doe",
                "email": "updated.john.doe@example.com",
                "phoneNumber": "1234567890",
                "address": "123 Updated St, Springfield",
                "dateOfBirth": "1990-01-01",
                "role": "CUSTOMER",
                "reliabilityScore": 90,
                "preferences": "luxury"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/users/101") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isOk() }
            jsonPath("$.name") { value("Updated John Doe") }
            jsonPath("$.email") { value("updated.john.doe@example.com") }
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `updateUser as FLEET_MANAGER user expects forbidden`() {
        val userJson = """
            {
                "id": 101,
                "name": "Fleet Manager Updated John",
                "email": "john.doe@example.com",
                "phoneNumber": "0987654321",
                "address": "Fleet Manager Updated St",
                "dateOfBirth": "1990-01-01",
                "role": "CUSTOMER",
                "reliabilityScore": 92,
                "preferences": "updated"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/users/101") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is authorized
    fun `updateUser as STAFF user with valid input`() {
        val userJson = """
            {
                "id": 101,
                "name": "Staff Updated John",
                "email": "john.doe@example.com",
                "phoneNumber": "0987654321",
                "address": "Staff Updated St",
                "dateOfBirth": "1990-01-01",
                "role": "CUSTOMER",
                "reliabilityScore": 92,
                "preferences": "updated"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/users/101") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
            with(authentication(jwtAuthToken("staff-user-id", "STAFF")))
        }.andExpect {
            status { isOk() }
            jsonPath("$.name") { value("Staff Updated John") }
            jsonPath("$.reliabilityScore") { value(92) }
        }
    }



    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateUser with invalid ID`() {
        val userJson = """
            {
                "id": 9999,
                "name": "Nonexistent User",
                "email": "nonexistent.user@example.com",
                "phoneNumber": "1234567890",
                "address": "123 New St, Springfield",
                "dateOfBirth": "1990-01-01",
                "role": "CUSTOMER",
                "reliabilityScore": 80,
                "preferences": "eco-friendly"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/users/9999") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateUser with invalid input`() {
        val userJson = """
            {
                "id": 101,
                "name": "",
                "email": "invalid.email",
                "phoneNumber": "",
                "address": "",
                "dateOfBirth": "invalid-date",
                "role": "",
                "reliabilityScore": 80,
                "preferences": "eco-friendly"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/users/101") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateUser with duplicate email`() {
        val userJson = """
            {
                "id": 101,
                "name": "Updated John Doe",
                "email": "jane.smith@example.com",
                "phoneNumber": "1234567890",
                "address": "123 Updated St, Springfield",
                "dateOfBirth": "1990-01-01",
                "role": "CUSTOMER",
                "reliabilityScore": 90,
                "preferences": "luxury"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/users/101") {
            contentType = MediaType.APPLICATION_JSON
            content = userJson
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER")))
        }.andExpect {
            status { isConflict() }
        }
    }

    /* deleteUser */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `deleteUser with valid ID`() {
        mockMvc.delete("/api/v1/users/101").andExpect {
            status { isNoContent() }
        }
    }
    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `deleteUser as FLEET_MANAGER user expects forbidden`() {
        mockMvc.delete("/api/v1/users/101").andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["CUSTOMER"]) // Customer role is not authorized
    fun `deleteUser as CUSTOMER user expects forbidden`() {
        mockMvc.delete("/api/v1/users/101").andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `deleteUser as STAFF user expects forbidden`() {
        mockMvc.delete("/api/v1/users/101").andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `deleteUser with invalid ID`() {
        mockMvc.delete("/api/v1/users/9999").andExpect {
            status { isNotFound() }
        }
    }

    /* updateReliabilityScore */
    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateReliabilityScore with valid input`() {
        val deltaJson = "10"

        mockMvc.put("/api/v1/users/101/reliability") {
            contentType = MediaType.APPLICATION_JSON
            content = deltaJson
        }.andExpect {
            status { isOk() }
            content { json("95") }
        }
    }

    @Test
    @WithMockUser(roles = ["RESERVATION_SYSTEM"]) // RESERVATION_SYSTEM role is authorized
    fun `updateReliabilityScore as RESERVATION_SYSTEM user with valid input`() {
        val deltaJson = "10"

        mockMvc.put("/api/v1/users/101/reliability") {
            contentType = MediaType.APPLICATION_JSON
            content = deltaJson
        }.andExpect {
            status { isOk() }
            // Depending on your service implementation, you might assert the new reliability score
            // For example, if initial is 85, and delta is 10, new should be 95
            content { json("95") } // This assumes the service returns the updated score
        }
    }

    @Test
    @WithMockUser(roles = ["FLEET_MANAGER"]) // Fleet Manager role is not authorized
    fun `updateReliabilityScore as FLEET_MANAGER user expects forbidden`() {
        val deltaJson = "5"

        mockMvc.put("/api/v1/users/101/reliability") {
            contentType = MediaType.APPLICATION_JSON
            content = deltaJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["CUSTOMER"]) // Customer role is not authorized
    fun `updateReliabilityScore as CUSTOMER user expects forbidden`() {
        val deltaJson = "5"

        mockMvc.put("/api/v1/users/101/reliability") {
            contentType = MediaType.APPLICATION_JSON
            content = deltaJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["STAFF"]) // Staff role is not authorized
    fun `updateReliabilityScore as STAFF user expects forbidden`() {
        val deltaJson = "5"

        mockMvc.put("/api/v1/users/101/reliability") {
            contentType = MediaType.APPLICATION_JSON
            content = deltaJson
        }.andExpect {
            status { isForbidden() } // Expect 403 Forbidden
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateReliabilityScore with invalid user ID`() {
        val deltaJson = "10"

        mockMvc.put("/api/v1/users/9999/reliability") {
            contentType = MediaType.APPLICATION_JSON
            content = deltaJson
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `updateReliabilityScore with invalid input`() {
        val deltaJson = "invalid"

        mockMvc.put("/api/v1/users/101/reliability") {
            contentType = MediaType.APPLICATION_JSON
            content = deltaJson
        }.andExpect {
            status { isBadRequest() }
        }
    }
}
