package polito.wa2.usermanagementservice.entities

import jakarta.persistence.*

@Entity
@Table(name = "user_management")
class UserEntity (
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long,

    @Column(nullable = false, name = "name")
    var name: String,
    @Column(nullable = false, unique = true, name = "email")
    var email: String,
    @Column(nullable = false, name = "phone_number")
    var phoneNumber: String,

    @Column(name = "address")
    var address: String,

    @Column(name = "date_of_birth")
    var dateOfBirth: String,

    @Column(nullable = false, name = "role")
    var role: String,

    @Column(name = "reliability_score")
    var reliabilityScore: Int?,

    @Column(name = "preferences")
    var preferences: String?
)