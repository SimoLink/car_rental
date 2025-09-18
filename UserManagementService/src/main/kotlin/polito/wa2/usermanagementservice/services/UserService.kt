package polito.wa2.usermanagementservice.services

import jakarta.validation.Valid
import polito.wa2.usermanagementservice.dtos.UserDTO
import polito.wa2.usermanagementservice.entities.enums.RoleType

interface UserService {
    fun getAllUsers(): List<UserDTO>
    fun getUserById(userId: Long): UserDTO
    fun createUser(@Valid userDTO: UserDTO): Long
    fun updateUser(userId: Long,@Valid userDTO: UserDTO): UserDTO
    fun deleteUser(userId: Long)
    fun getAllUsersByRole(role: RoleType): List<UserDTO>
    fun getAllCustomers(): List<UserDTO>
    fun getAllFleetManagers(): List<UserDTO>
    fun getAllStaff(): List<UserDTO>
    fun updateReliabilityScore(userId: Long, delta: Int): Int
}