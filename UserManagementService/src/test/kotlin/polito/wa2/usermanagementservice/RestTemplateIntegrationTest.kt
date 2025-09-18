package polito.wa2.usermanagementservice

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.context.annotation.Import
import org.springframework.http.*
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import polito.wa2.usermanagementservice.dtos.UserDTO

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)  // Importa config di sicurezza che disabilita i controlli
@Transactional
@Rollback
class RestTemplateIntegrationTest: IntegrationTest() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    /* getAllUsers */
    @Test
    fun `getAllUsers with valid data`() {
        val response: ResponseEntity<Array<UserDTO>> =
            restTemplate.getForEntity("/api/v1/users", Array<UserDTO>::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.isNotEmpty())
    }

    /* getAllCustomers */
    @Test
    fun `getAllCustomers with valid data`() {
        val response: ResponseEntity<Array<UserDTO>> =
            restTemplate.getForEntity("/api/v1/customers", Array<UserDTO>::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.isNotEmpty())
    }

    /* getAllStaff */
    @Test
    fun `getAllStaff with valid data`() {
        val response: ResponseEntity<Array<UserDTO>> =
            restTemplate.getForEntity("/api/v1/staff", Array<UserDTO>::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.isNotEmpty())
    }

    /* getAllFleetManagers */
    @Test
    fun `getAllFleetManagers with valid data`() {
        val response: ResponseEntity<Array<UserDTO>> =
            restTemplate.getForEntity("/api/v1/fleet-managers", Array<UserDTO>::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.isNotEmpty())
    }


    /* getUserById */
    @Test
    fun `getUserById with valid ID`() {
        val response: ResponseEntity<UserDTO> =
            restTemplate.getForEntity("/api/v1/users/101", UserDTO::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.name == "John Doe")
    }

    @Test
    fun `getUserById with invalid ID`() {
        val response: ResponseEntity<String> =
            restTemplate.getForEntity("/api/v1/users/9999", String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* createUser */
    @Test
    fun `createUser with valid input`() {
        val newUser = UserDTO(
            id = 0,
            name = "New User",
            email = "new.user@example.com",
            phoneNumber = "1234567890",
            address = "123 New St, Springfield",
            dateOfBirth = "1990-01-01",
            role = "CUSTOMER",
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )

        val response: ResponseEntity<Long> =
            restTemplate.postForEntity("/api/v1/users", newUser, Long::class.java)

        assert(response.statusCode == HttpStatus.CREATED)
        assert(response.body != null)
    }

    @Test
    fun `createUser with duplicate email`() {
        val duplicateUser = UserDTO(
            id = 0,
            name = "Duplicate User",
            email = "charlie.white@example.com",
            phoneNumber = "1234567890",
            address = "123 New St, Springfield",
            dateOfBirth = "1990-01-01",
            role = "CUSTOMER",
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )

        val response: ResponseEntity<String> =
            restTemplate.postForEntity("/api/v1/users", duplicateUser, String::class.java)

        assert(response.statusCode == HttpStatus.CONFLICT)
    }

    @Test
    fun `createUser with invalid input`() {
        val invalidUser = UserDTO(
            id = 0,
            name = "",
            email = "invalid.email",
            phoneNumber = "",
            address = "",
            dateOfBirth = "invalid-date",
            role = "",
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )

        val response: ResponseEntity<String> =
            restTemplate.postForEntity("/api/v1/users", invalidUser, String::class.java)

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    /* updateUser */
    @Test
    fun `updateUser with valid input`() {
        val updatedUser = UserDTO(
            id = 101,
            name = "Updated John Doe",
            email = "updated.john.doe@example.com",
            phoneNumber = "1234567890",
            address = "123 Updated St, Springfield",
            dateOfBirth = "1990-01-01",
            role = "CUSTOMER",
            reliabilityScore = 90,
            preferences = "luxury"
        )

        restTemplate.put("/api/v1/users/101", updatedUser)

        val response: ResponseEntity<UserDTO> =
            restTemplate.getForEntity("/api/v1/users/101", UserDTO::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.name == "Updated John Doe")
    }

    @Test
    fun `updateUser with invalid ID`() {
        val updatedUser = UserDTO(
            id = 9999,
            name = "Nonexistent User",
            email = "nonexistent.user@example.com",
            phoneNumber = "1234567890",
            address = "123 New St, Springfield",
            dateOfBirth = "1990-01-01",
            role = "CUSTOMER",
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val requestEntity = HttpEntity(updatedUser, headers)

        val response: ResponseEntity<String> =
            restTemplate.exchange("/api/v1/users/9999",
                HttpMethod.PUT,
                requestEntity,
                String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `updateUser with invalid input`() {
        val updatedUser = UserDTO(
            id = 101,
            name = "",
            email = "invalid.email",
            phoneNumber = "",
            address = "",
            dateOfBirth = "invalid-date",
            role = "",
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val requestEntity = HttpEntity(updatedUser, headers)

        val response: ResponseEntity<String> =
        restTemplate.exchange("/api/v1/users/101",
            HttpMethod.PUT,
            requestEntity,
            String::class.java)

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `updateUser with duplicate email`() {
        val updatedUser = UserDTO(
            id = 101,
            name = "Updated John Doe",
            email = "jane.smith@example.com",
            phoneNumber = "1234567890",
            address = "123 Updated St, Springfield",
            dateOfBirth = "1990-01-01",
            role = "CUSTOMER",
            reliabilityScore = 90,
            preferences = "luxury"
        )
        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val requestEntity = HttpEntity(updatedUser, headers)

        val response: ResponseEntity<String> =
            restTemplate.exchange("/api/v1/users/101",
                HttpMethod.PUT,
                requestEntity,
                String::class.java)

        assert(response.statusCode == HttpStatus.CONFLICT)
    }

    /* deleteUser */
    @Test
    fun `deleteUser with valid ID`() {
        restTemplate.delete("/api/v1/users/101")

        val response: ResponseEntity<String> =
            restTemplate.getForEntity("/api/v1/users/101", String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `deleteUser with invalid ID`() {
        val response: ResponseEntity<String> =
            restTemplate.getForEntity("/api/v1/users/9999", String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    /* updateReliabilityScore */
    @Test
    fun `updateReliabilityScore with valid input`() {
        val delta = 10

        restTemplate.put("/api/v1/users/101/reliability", delta)

        val response: ResponseEntity<UserDTO> =
            restTemplate.getForEntity("/api/v1/users/101", UserDTO::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body != null)
        assert(response.body!!.reliabilityScore == 95)
    }

    @Test
    fun `updateReliabilityScore with invalid user ID`() {
        val delta = 10

        val response: ResponseEntity<String> =
            restTemplate.exchange("/api/v1/users/9999/reliability",
                HttpMethod.PUT,
                HttpEntity(delta),
                String::class.java)

        assert(response.statusCode == HttpStatus.NOT_FOUND)
    }

    @Test
    fun `updateReliabilityScore with invalid input`() {
        val delta = "invalid"

        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val requestEntity = HttpEntity(delta, headers)

        val response: ResponseEntity<String> =
            restTemplate.exchange("/api/v1/users/101/reliability",
                HttpMethod.PUT,
                requestEntity,
                String::class.java)

        assert(response.statusCode == HttpStatus.BAD_REQUEST)
    }
}