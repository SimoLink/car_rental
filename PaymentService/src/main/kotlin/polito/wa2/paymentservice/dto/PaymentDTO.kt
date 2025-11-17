package polito.wa2.paymentservice.dto

import polito.wa2.paymentservice.entities.PaymentOrder
import polito.wa2.paymentservice.entities.PaymentStatus
import java.math.BigDecimal
import java.time.LocalDateTime

data class PaymentDTO (
    var id: Long = 0,
    var reservationId: Long,
    var paypalOrderId: String? = null,
    var userId: String,
    var carModel: String,
    var status: PaymentStatus,
    var amount: BigDecimal,
    val currency: String,
    val createdAt: LocalDateTime,
    var updatedAt: LocalDateTime
)

fun PaymentOrder.toDTO()= PaymentDTO(
        id = this.id,
        reservationId = this.reservationId,
        paypalOrderId = this.paypalOrderId,
        userId = this.userId,
        carModel = this.carModel,
        status = this.status,
        amount = this.amount,
        currency = this.currency,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
)


fun PaymentDTO.toEntity()= PaymentOrder(
        id = this.id,
        reservationId = this.reservationId,
        paypalOrderId = this.paypalOrderId,
        userId = this.userId,
        carModel = this.carModel,
        status = this.status,
        amount = this.amount,
        currency = this.currency,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
)
