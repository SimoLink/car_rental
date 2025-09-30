package polito.wa2.usermanagementservice.dtos

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import polito.wa2.usermanagementservice.entities.UserEntity

data class UserDTO(
    val id: String,
    @field:NotBlank(message = "Name cannot be blank")
    @field:Size(max = 100, message = "Name cannot exceed 100 characters")
    var name: String,

    @field:NotBlank(message = "Email cannot be blank")
    @field:Email(message = "Invalid email format")
    @field:Size(max = 100, message = "Email cannot exceed 100 characters")
    var email: String,

    @field:NotBlank(message = "Phone number cannot be blank")
    @field:Size(max = 20, message = "Phone number cannot exceed 20 characters")
    var phoneNumber: String,

    @field:NotBlank(message = "Address cannot be blank")
    @field:Size(max = 255, message = "Address cannot exceed 255 characters")
    var address: String,

    @field:NotNull(message = "Date of birth cannot be null")
    @field:NotBlank(message = "Date of birth cannot be blank")
    @field:Pattern(
        regexp = "^\\d{4}-\\d{2}-\\d{2}$",
        message = "Date of birth must be in YYYY-MM-DD format"
    )
    var dateOfBirth: String,

    @field:NotBlank(message = "Role cannot be blank")
    @field:Size(max = 50, message = "Role cannot exceed 50 characters")
    var role: String,

    var reliabilityScore: Int? = null,

    var preferences: String? = null
)

fun UserDTO.toEntity(): UserEntity {
    return UserEntity(
        id = this.id,
        name = this.name,
        email = this.email,
        phoneNumber = this.phoneNumber,
        address = this.address,
        dateOfBirth = this.dateOfBirth,
        role = this.role,
        reliabilityScore = this.reliabilityScore,
        preferences = this.preferences
    )
}

fun UserEntity.toDTO(): UserDTO {
    return UserDTO(
        id = this.id,
        name = this.name,
        email = this.email,
        phoneNumber = this.phoneNumber,
        address = this.address,
        dateOfBirth = this.dateOfBirth,
        role = this.role,
        reliabilityScore = this.reliabilityScore,
        preferences = this.preferences
    )
}