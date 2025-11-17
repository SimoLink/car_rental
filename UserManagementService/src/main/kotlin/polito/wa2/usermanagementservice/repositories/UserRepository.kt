package polito.wa2.usermanagementservice.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import polito.wa2.usermanagementservice.entities.UserEntity

@Repository
interface UserRepository: JpaRepository<UserEntity, String> {
    fun findByRole(role: String) : List<UserEntity>
    fun existsByEmail(email: String): Boolean
    fun findByEmail(email: String) : UserEntity?
//    fun findById(id: String): UserEntity?
}