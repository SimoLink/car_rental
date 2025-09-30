package polito.wa2.paymentservice.services

import polito.wa2.paymentservice.dto.PayDTO
import polito.wa2.paymentservice.dto.PaymentDTO
import polito.wa2.paymentservice.entities.PaymentStatus
import java.math.BigDecimal
import java.util.Optional


interface PaymentService {
    fun createPayment(
        reservationId: Long,
        userId: String,
        amount: BigDecimal,
        carModel: String,
        currency: String)
    fun getPendingPaymentByResId(id: Long): PaymentDTO?
    fun setPaymentStatus(id: Long, status: PaymentStatus)
    fun updatePayment(paymentOrder: PaymentDTO)
    fun initiatePaymentTransaction(reservationId: Long,payInfo: PayDTO) : String
    fun getPaymentByPayPalOrderId(paypalOrderId: String): PaymentDTO
    fun setPaidStatus(paypalOrderId: String)
    fun getPaymentByReservationId(reservationId: Long): PaymentDTO?
    fun failPayment(paypalOrderId: String)
    fun isReservationOwnedBy(reservationId: Long, userId: String): Boolean
}