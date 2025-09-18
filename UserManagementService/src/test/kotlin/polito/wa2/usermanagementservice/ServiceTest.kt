package polito.wa2.usermanagementservice

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import org.springframework.test.annotation.Rollback
import polito.wa2.usermanagementservice.dtos.UserDTO
import polito.wa2.usermanagementservice.entities.enums.RoleType
import polito.wa2.usermanagementservice.services.UserService
import java.util.NoSuchElementException

@Transactional
@Rollback
class ServiceTestUser : IntegrationTest() {
    @Autowired
    private lateinit var userService: UserService

    /* getAllUsers */
    @Test
    fun `getAllUsers with valid data`() {
        val result = userService.getAllUsers()
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
    }

    /* getAllUsersByRole */
    @Test
    fun `getAllUsersByRole with valid role`() {
        val result = userService.getAllUsersByRole(RoleType.CUSTOMER)
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.role == RoleType.CUSTOMER.name })
    }

    @Test
    fun `getAllUsersByRole with invalid role`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            userService.getAllUsersByRole(RoleType.valueOf("INVALID_ROLE"))
        }
        assertTrue(exception.message!!.contains("No enum constant"))
    }

    /* getAllCustomers */
    @Test
    fun `getAllCustomers with valid data`() {
        val result = userService.getAllCustomers()
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.role == RoleType.CUSTOMER.name })
    }

    /* getAllStaff */
    @Test
    fun `getAllStaff with valid data`() {
        val result = userService.getAllStaff()
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.role == RoleType.STAFF.name })
    }

    /* getAllFleetManagers */
    @Test
    fun `getAllFleetManagers with valid data`() {
        val result = userService.getAllFleetManagers()
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.role == RoleType.FLEET_MANAGER.name })
    }

    /* getUserById */
    @Test
    fun `getUserById with valid ID`() {
        val result = userService.getUserById(101L)
        assertNotNull(result)
        assertEquals("John Doe", result.name)
    }

    @Test
    fun `getUserById with invalid ID`() {
        val exception = assertThrows(NoSuchElementException::class.java) {
            userService.getUserById(9999L)
        }
        assertEquals("User with ID 9999 not found", exception.message)
    }

    /* createUser */
    @Test
    fun `createUser with valid input (CUSTOMER)`() {
        val userDTO = UserDTO(
            id = 0L,
            name = "New User",
            email = "new.user@example.com",
            phoneNumber = "1234567890",
            address = "123 New St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )
        val userId = userService.createUser(userDTO)
        assertTrue(userId > 0)
        val createdUser = userService.getUserById(userId)
        assertNotNull(createdUser)
        assertEquals(50, createdUser.reliabilityScore)
        assertEquals("eco-friendly", createdUser.preferences)
    }

    @Test
    fun `createUser with valid input (STAFF)`() {
        val userDTO = UserDTO(
            id = 0L,
            name = "New User",
            email = "new.user@example.com",
            phoneNumber = "1234567890",
            address = "123 New St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.STAFF.name,
            reliabilityScore = null,
            preferences = null
        )
        val userId = userService.createUser(userDTO)
        assertTrue(userId > 0)
        val createdUser = userService.getUserById(userId)
        assertNotNull(createdUser)
        assertEquals(null, createdUser.reliabilityScore)
        assertEquals(null, createdUser.preferences)

    }

    @Test
    fun `createUser with invalid input (name blank)`() {
        val userDTO = UserDTO(
            id = 0L,
            name = "",
            email = "test@example.com",
            phoneNumber = "1234567890",
            address = "123 Main St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 50,
            preferences = "eco-friendly"
        )

        val exception = assertThrows(Exception::class.java) {
            userService.createUser(userDTO)
        }
        assertEquals("createUser.userDTO.name: Name cannot be blank", exception.message)
    }

    @Test
    fun `createUser with invalid input (email blank)`() {
        val userDTO = UserDTO(
            id = 0L,
            name = "Test User",
            email = "",
            phoneNumber = "1234567890",
            address = "123 Main St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 50,
            preferences = "eco-friendly"
        )

        val exception = assertThrows(Exception::class.java) {
            userService.createUser(userDTO)
        }
        assertEquals("createUser.userDTO.email: Email cannot be blank", exception.message)
    }

    @Test
    fun `createUser with invalid input (email format)`() {
        val userDTO = UserDTO(
            id = 0L,
            name = "Test User",
            email = "invalid-email",
            phoneNumber = "1234567890",
            address = "123 Main St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 50,
            preferences = "eco-friendly"
        )

        val exception = assertThrows(Exception::class.java) {
            userService.createUser(userDTO)
        }
        assertEquals("createUser.userDTO.email: Invalid email format", exception.message)
    }

    @Test
    fun `createUser with invalid input (phoneNumber blank)`() {
        val userDTO = UserDTO(
            id = 0L,
            name = "Test User",
            email = "test@example.com",
            phoneNumber = "",
            address = "123 Main St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 50,
            preferences = "eco-friendly"
        )

        val exception = assertThrows(Exception::class.java) {
            userService.createUser(userDTO)
        }
        assertEquals("createUser.userDTO.phoneNumber: Phone number cannot be blank", exception.message)
    }

    @Test
    fun `createUser with invalid input (address blank)`() {
        val userDTO = UserDTO(
            id = 0L,
            name = "Test User",
            email = "test@example.com",
            phoneNumber = "1234567890",
            address = "",
            dateOfBirth = "1990-01-01",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 50,
            preferences = "eco-friendly"
        )

        val exception = assertThrows(Exception::class.java) {
            userService.createUser(userDTO)
        }
        assertEquals("createUser.userDTO.address: Address cannot be blank", exception.message)
    }

    @Test
    fun `createUser with invalid input (dateOfBirth blank)`() {
        val userDTO = UserDTO(
            id = 0L,
            name = "Test User",
            email = "test@example.com",
            phoneNumber = "1234567890",
            address = "123 Main St, Springfield",
            dateOfBirth = "",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 50,
            preferences = "eco-friendly"
        )

        val exception = assertThrows(Exception::class.java) {
            userService.createUser(userDTO)
        }
        assertTrue(exception.message!!.contains("Date of birth cannot be blank"))
    }

    @Test
    fun `createUser with duplicate email`() {
        val userDTO = UserDTO(
            id = 0L,
            name = "Duplicate User",
            email = "john.doe@example.com",
            phoneNumber = "1234567890",
            address = "123 New St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )
        val exception = assertThrows(Exception::class.java) {
            userService.createUser(userDTO)
        }
        assertTrue(exception.message!!.contains("User with email john.doe@example.com already exists"))
    }

    @Test
    fun `createUser with invalid role`() {
        val userDTO = UserDTO(
            id = 0L,
            name = "Invalid Role User",
            email = "invalid.role@example.com",
            phoneNumber = "1234567890",
            address = "123 New St, Springfield",
            dateOfBirth = "1990-01-01",
            role = "INVALID_ROLE",
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )
        val exception = assertThrows(IllegalArgumentException::class.java) {
            userService.createUser(userDTO)
        }
        assertTrue(exception.message!!.contains("Invalid role specified"))
    }

    @Test
    fun `createUser with non-customer role and preferences`() {
        val userDTO = UserDTO(
            id= 0L,
            name = "Invalid User",
            email = "invalid.role@example.com",
            phoneNumber = "1234567890",
            address = "123 New St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.STAFF.name,
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )
        val exception = assertThrows(IllegalArgumentException::class.java) {
            userService.createUser(userDTO)
        }

        assertEquals("preferences are only applicable for CUSTOMER role", exception.message)
    }

    /* updateUser */
    @Test
    fun `updateUser with valid input`() {
        val userDTO = UserDTO(
            id = 101L,
            name = "Updated John Doe",
            email = "updated.john.doe@example.com",
            phoneNumber = "1234567890",
            address = "123 Updated St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 90,
            preferences = "luxury"
        )
        val updatedUser = userService.updateUser(101L, userDTO)
        assertNotNull(updatedUser)
        assertEquals("Updated John Doe", updatedUser.name)
        assertEquals("updated.john.doe@example.com", updatedUser.email)
    }

    @Test
    fun `updateUser with id mismatch`() {
        val userDTO = UserDTO(
            id = 9999L,
            name = "Updated John Doe",
            email = "updated.john.doe@example.com",
            phoneNumber = "1234567890",
            address = "123 Updated St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 90,
            preferences = "luxury"
        )
        val exception = assertThrows(IllegalArgumentException::class.java) {
            userService.updateUser(101L, userDTO)
        }
        assertEquals("User ID in DTO does not match the provided user ID", exception.message)
    }

    @Test
    fun `updateUser with invalid ID`() {
        val userDTO = UserDTO(
            id = 9999L,
            name = "Nonexistent User",
            email = "nonexistent.user@example.com",
            phoneNumber = "1234567890",
            address = "123 New St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )
        val exception = assertThrows(NoSuchElementException::class.java) {
            userService.updateUser(9999L, userDTO)
        }
        assertEquals("User with ID 9999 not found", exception.message)
    }

    @Test
    fun `updateUser with invalid role type`() {
        val userDTO = UserDTO(
            id = 101L,
            name = "New User",
            email = "new.user@example.com",
            phoneNumber = "1234567890",
            address = "123 New St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.STAFF.name,
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )

        val exception = assertThrows(IllegalArgumentException::class.java) {
            userService.updateUser(101L, userDTO)
        }

        assertEquals("reliabilityScore and preferences are only applicable for CUSTOMER role", exception.message)
    }

    @Test
    fun `updateUser with existing email`() {
        val userDTO = UserDTO( id = 101L,
            name = "New User",
            email = "jane.smith@example.com",
            phoneNumber = "1234567890",
            address = "123 New St, Springfield",
            dateOfBirth = "1990-01-01",
            role = RoleType.CUSTOMER.name,
            reliabilityScore = 80,
            preferences = "eco-friendly"
        )
        val exception = assertThrows(Exception::class.java) {
            userService.updateUser(101L, userDTO)
        }
        assertTrue(exception.message!!.contains("Another user with email jane.smith@example.com already exists"))
    }


    /* deleteUser */
    @Test
    fun `deleteUser with valid ID`() {
        userService.deleteUser(101L)
        val exception = assertThrows(NoSuchElementException::class.java) {
            userService.getUserById(101L)
        }
        assertEquals("User with ID 101 not found", exception.message)
    }

    @Test
    fun `deleteUser with invalid ID`() {
        val exception = assertThrows(NoSuchElementException::class.java) {
            userService.deleteUser(9999L)
        }
        assertEquals("User with ID 9999 not found", exception.message)
    }

    /* updateReliabilityScore */
    @Test
    fun `updateReliabilityScore with valid input`() {
        val newScore = userService.updateReliabilityScore(101L, 10)
        assertEquals(95, newScore)
    }

    @Test
    fun `updateReliabilityScore with valid input (max)`() {
        val newScore = userService.updateReliabilityScore(101L, 16)
        assertEquals(100, newScore)
    }

    @Test
    fun `updateReliabilityScore with valid input (min)`() {
        val newScore = userService.updateReliabilityScore(101L, -100)
        assertEquals(0, newScore)
    }

    @Test
    fun `updateReliabilityScore with invalid customer ID`() {
        val exception = assertThrows(NoSuchElementException::class.java) {
            userService.updateReliabilityScore(9999L, 10)
        }
        assertEquals("User with ID 9999 not found", exception.message)
    }

    @Test
    fun `updateReliabilityScore with non-customer`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            userService.updateReliabilityScore(102L, 10)
        }
        assertEquals("Reliability score can only be updated for customers", exception.message)
    }
}