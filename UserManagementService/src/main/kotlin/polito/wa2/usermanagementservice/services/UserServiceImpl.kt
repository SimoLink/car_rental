package polito.wa2.usermanagementservice.services

import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import polito.wa2.usermanagementservice.config.DuplicateEmail
import polito.wa2.usermanagementservice.dtos.UserDTO
import polito.wa2.usermanagementservice.dtos.toDTO
import polito.wa2.usermanagementservice.dtos.toEntity
import polito.wa2.usermanagementservice.repositories.UserRepository
import java.util.NoSuchElementException
import polito.wa2.usermanagementservice.entities.enums.RoleType
import polito.wa2.usermanagementservice.entities.UserEntity

@Service
@Transactional
@Validated
class UserServiceImpl (private val userRepository: UserRepository) : UserService {
    private val logger= LoggerFactory.getLogger(javaClass)

    override fun getAllUsers(): List<UserDTO> {
        logger.info("Fetching all users")
        return userRepository.findAll().map { user-> user.toDTO() }
    }

    override fun getAllUsersByRole(role: RoleType): List<UserDTO> {
        logger.info("Fetching all users with role: {}", role)
        return userRepository.findByRole(role.toString()).map { user -> user.toDTO() }
    }

    override fun getAllCustomers(): List<UserDTO> {
        return getAllUsersByRole(RoleType.CUSTOMER)
    }

    override fun getAllStaff(): List<UserDTO> {
        return getAllUsersByRole(RoleType.STAFF)
    }

    override fun getAllFleetManagers(): List<UserDTO> {
        return getAllUsersByRole(RoleType.FLEET_MANAGER)
    }

    override fun getUserById(userId: String): UserDTO {
        logger.info("Fetching user with ID: {}", userId)
        val user = userRepository.findByIdOrNull(userId)
            ?: throw NoSuchElementException("User with ID $userId not found")

        return user.toDTO()
    }
//    override fun createUser(@Valid userDTO: UserDTO): String {
//        if (userDTO.name.isBlank() || userDTO.email.isBlank() || !userDTO.email.contains("@") || !userDTO.email.contains(".") ||
//            userDTO.phoneNumber.isBlank() || userDTO.address.isBlank() || userDTO.dateOfBirth.isBlank()) {
//            logger.warn("Basic validation failed for user creation: {}", userDTO.email)
//            throw IllegalArgumentException("Required fields or format incorrect")
//        }
//
//        val roleType = try {
//            RoleType.valueOf(userDTO.role)
//        } catch (e: IllegalArgumentException) {
//            logger.warn("Attempted to create user with invalid role: {}", userDTO.role)
//            throw IllegalArgumentException("Invalid role specified: ${userDTO.role}. Valid roles are: ${RoleType.entries.joinToString()}")
//        }
//
//        if (roleType != RoleType.CUSTOMER) {
//            if (userDTO.preferences?.isNotBlank() == true) {
//                logger.warn("Provided preferences for non-CUSTOMER role: {}", userDTO.role)
//                throw IllegalArgumentException("preferences are only applicable for CUSTOMER role")
//            }
//        }else{
//            userDTO.reliabilityScore = 50
//        }
//
//        // Check for duplicate email
//        if (userRepository.existsByEmail(userDTO.email)) {
//            logger.warn("Attempted to create user with duplicate email: {}", userDTO.email)
//            throw DuplicateEmail("User with email ${userDTO.email} already exists")
//        }
//
//        val user = userDTO.toEntity()
//
//        val savedUser = userRepository.save(user)
//        logger.info("User created successfully with ID: ${savedUser.id}, email: {}, role: {}", savedUser.email, savedUser.role)
//        return savedUser.id
//    }

    override fun createKeycloakUser(userId: String, email: String) {
        val spy= userRepository.findByIdOrNull(userId)

        if (spy== null) {
            if (userRepository.existsByEmail(email)) {
                logger.warn("Attempted to create Keycloak user with duplicate email: {}", email)
                throw DuplicateEmail("User with email $email already exists")
            }

            val user= UserEntity(
                id = userId,
                name = "",
                email = email,
                phoneNumber = "",
                address = "",
                dateOfBirth = "",
                role = RoleType.CUSTOMER.toString(),
                reliabilityScore = 50,
                preferences = ""
            )
            userRepository.save(user)
            logger.info("User created successfully with ID: {}, email: {}", userId, email)
        }
    }

    override fun updateUser(
        userId: String,
        @Valid userDTO: UserDTO
    ): UserDTO {
        logger.info("Attempting to update user with ID: {}", userId)
        if (userDTO.id != userId){
            logger.warn("User ID in DTO does not match the provided user ID: {} vs {}", userDTO.id, userId)
            throw IllegalArgumentException("User ID in DTO does not match the provided user ID")
        }
        val user = userRepository.findByIdOrNull(userId)
            ?: throw NoSuchElementException("User with ID $userId not found")

        if (userDTO.name.isBlank() || userDTO.email.isBlank() || !userDTO.email.contains("@") || !userDTO.email.contains(".") ||
            userDTO.phoneNumber.isBlank() || userDTO.address.isBlank() || userDTO.dateOfBirth.isBlank()) {
            logger.warn("Basic validation failed for user ID {}: {}", userId, userDTO.email)
            throw IllegalArgumentException("Required fields or format incorrect")
        }

        val roleType = try {
            RoleType.valueOf(userDTO.role)
        } catch (e: IllegalArgumentException) {
            logger.warn("Attempted to update user ID {} with invalid role: {}", userId, userDTO.role)
            throw IllegalArgumentException("Invalid role specified: ${userDTO.role}. Valid roles are: ${RoleType.entries.joinToString()}. For 'CUSTOMER' role, reliabilityScore and preferences are optional; they are not allowed for other roles.")
        }

        if (roleType != RoleType.CUSTOMER) {
            if (userDTO.reliabilityScore != null || userDTO.preferences?.isNotBlank() == true) {
                logger.warn("Provided reliabilityScore or preferences for non-CUSTOMER role for user ID {}: {}", userId, userDTO.role)
                throw IllegalArgumentException("reliabilityScore and preferences are only applicable for CUSTOMER role")
            }
        }

        val existingUserWithEmail = userRepository.findByEmail(userDTO.email)
        if (existingUserWithEmail != null && existingUserWithEmail.id != userId) {
            logger.warn("Attempted to update user ID {} with duplicate email: {}", userId, userDTO.email)
            throw DuplicateEmail("Another user with email ${userDTO.email} already exists")
        }

        user.apply {
            name = userDTO.name
            email = userDTO.email
            phoneNumber = userDTO.phoneNumber
            address = userDTO.address
            dateOfBirth = userDTO.dateOfBirth
            role = userDTO.role
            reliabilityScore = userDTO.reliabilityScore
            preferences = userDTO.preferences
        }

        val updatedUser = userRepository.save(user)
        logger.info("User updated successfully with ID: {}, email: {}, role: {}", updatedUser.id, updatedUser.email, updatedUser.role)
        return updatedUser.toDTO()
    }
//    override fun deleteUser(userId: String) {
//        logger.info("Deleting user with ID: {}", userId)
//        val user = userRepository.findByIdOrNull(userId)
//            ?: throw NoSuchElementException("User with ID $userId not found")
//
//        userRepository.delete(user)
//        logger.info("User deleted successfully with ID: {}", userId)
//    }

    override fun updateReliabilityScore(userId: String, delta: Int): Int {
        logger.info("Updating reliability score for user with ID: {} by delta: {}", userId, delta)
        val user = userRepository.findByIdOrNull(userId)
            ?: throw NoSuchElementException("User with ID $userId not found")

        if (user.role != RoleType.CUSTOMER.toString()) {
            logger.warn("Attempted to update reliability score for non-customer user ID: {}", userId)
            throw IllegalArgumentException("Reliability score can only be updated for customers")
        }

        val currentScore = user.reliabilityScore ?: 0
        val updatedScore = (currentScore + delta).coerceIn(0, 100) // Manteniamo il punteggio tra 0 e 100

        user.reliabilityScore = updatedScore
        userRepository.save(user)

        logger.info("Reliability score updated successfully for user ID {}: new score = {}", userId, updatedScore)
        return updatedScore
    }


}