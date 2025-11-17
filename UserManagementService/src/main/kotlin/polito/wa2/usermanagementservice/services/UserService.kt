package polito.wa2.usermanagementservice.services

import jakarta.validation.Valid
import polito.wa2.usermanagementservice.dtos.UserDTO
import polito.wa2.usermanagementservice.entities.enums.RoleType

interface UserService {
    fun getAllUsers(): List<UserDTO>
    fun getUserById(userId: String): UserDTO
//    fun createUser(@Valid userDTO: UserDTO): String
    fun createKeycloakUser(userId: String, email: String)
    fun updateUser(userId: String,@Valid userDTO: UserDTO): UserDTO
//    fun deleteUser(userId: String)
    fun getAllUsersByRole(role: RoleType): List<UserDTO>
    fun getAllCustomers(): List<UserDTO>
    fun getAllFleetManagers(): List<UserDTO>
    fun getAllStaff(): List<UserDTO>
    fun updateReliabilityScore(userId: String, delta: Int): Int
}