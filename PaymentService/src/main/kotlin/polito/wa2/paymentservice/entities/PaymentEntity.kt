package polito.wa2.paymentservice.entities

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "payment_management")
class PaymentOrder(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0,

    @Column(name = "reservation_id", nullable = false, unique = true)
    var reservationId: Long,

    @Column(name = "paypal_order_id")
    var paypalOrderId: String? = null,

    @Column(name = "user_id", nullable = false)
    var userId: String,

    @Column(name = "car_model", nullable = false)
    var carModel: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: PaymentStatus = PaymentStatus.CREATED,

    @Column(nullable = false)
    var amount: BigDecimal,

    @Column(nullable = false)
    var currency: String,

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class PaymentStatus {
    CREATED,
    FAILED,
    CANCELED,
    IN_PROGRESS,
    PAID
}

