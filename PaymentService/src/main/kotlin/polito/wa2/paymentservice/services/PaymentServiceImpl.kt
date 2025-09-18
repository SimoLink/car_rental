package polito.wa2.paymentservice.services

import jakarta.transaction.Transactional
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import polito.wa2.paymentservice.dto.PayDTO
import polito.wa2.paymentservice.controllers.payload
import polito.wa2.paymentservice.entities.PaymentOrder
import polito.wa2.paymentservice.entities.PaymentStatus
import polito.wa2.paymentservice.outbox.OutboxService
import polito.wa2.paymentservice.paypal.PayPalService
import polito.wa2.paymentservice.repositories.PaymentRepository
import java.math.BigDecimal
import polito.wa2.paymentservice.controllers.PaymentNotFound
import polito.wa2.paymentservice.controllers.ReservationPaymentNotFound
import polito.wa2.paymentservice.dto.PaymentDTO
import polito.wa2.paymentservice.dto.toDTO
import polito.wa2.paymentservice.dto.toEntity
import java.time.LocalDateTime

@Service
class PaymentServiceImpl(
    private val paymentRepository: PaymentRepository,
    private val payPalService: PayPalService,
    private val outboxService: OutboxService
): PaymentService {

    private val logger= LoggerFactory.getLogger(javaClass)

    override fun createPayment(
        reservationId: Long,
        userId: Long,
        amount: BigDecimal,
        carModel: String,
        currency: String
    ) {
        val payment = PaymentOrder(
            reservationId = reservationId,
            amount = amount,
            userId = userId,
            carModel = carModel,
            currency = currency
        )

        logger.info("Creating payment order for reservation ID $reservationId")

        paymentRepository.save(payment)
    }

    override fun getPendingPaymentByResId(id: Long): PaymentDTO? {
        return paymentRepository.findByPendingReservationId(id)?.toDTO()
    }

    @Transactional
    override fun setPaymentStatus(id: Long, status: PaymentStatus) {
        val paymentOrder = paymentRepository.findByPendingReservationId(id)
            ?: run {
                logger.warn("Payment order not found for reservation ID $id")
                throw ReservationPaymentNotFound("Payment order not found for reservation ID $id")
            }
        paymentOrder.status = status
        paymentRepository.save(paymentOrder)
        logger.info("Updated payment order status to $status for reservation ID $id")
    }

    override fun updatePayment(paymentOrder: PaymentDTO) {
        val newValue= paymentOrder.toEntity()
        paymentRepository.save(newValue)
        logger.info("Updated Payment order with ID ${newValue.id}")
    }

    @Transactional
    override fun initiatePaymentTransaction(reservationId: Long, payInfo: PayDTO): String {
        val paymentOrder = paymentRepository.findByReservationId(reservationId)
            ?: run{
                logger.warn("Payment order not found during payment transaction $reservationId")
                throw ReservationPaymentNotFound("Payment order not found for reservation ID $reservationId")
            }

        if (paymentOrder.status != PaymentStatus.PAID && paymentOrder.status != PaymentStatus.CANCELED) {


            val order = payPalService.createOrder(
                paymentOrder.amount,
                paymentOrder.carModel,
                paymentOrder.currency,
                payInfo
            ) // order or PayPalException

            paymentOrder.paypalOrderId = order.id
            paymentOrder.status = PaymentStatus.IN_PROGRESS

            paymentRepository.save(paymentOrder)

            val payload = payload(reservationId)
            outboxService.createOutboxEvent(
                aggregateType = "payment",
                aggregateId = paymentOrder.id.toString(),
                payload = Json.encodeToString(payload),
                type = "PaymentInProgress"
            )

            return order.links[1].href
        }

        logger.warn("Payment order with ID ${paymentOrder.id} is already completed or cancelled")

        throw PaymentNotFound("Payment already completed or cancelled")
    }


    override fun getPaymentByPayPalOrderId(paypalOrderId: String): PaymentDTO {
        val res = paymentRepository.findByPaypalOrderId(paypalOrderId)
            .orElseThrow {
                logger.warn("Payment with PayPal ID not found")
                PaymentNotFound("Payment order not found")
            }

        return res.toDTO()
    }

    @Transactional
    override fun setPaidStatus(paypalOrderId: String) {
        val res = paymentRepository.findByPaypalOrderId(paypalOrderId)
            .orElseThrow {
                logger.warn("Payment with PayPal ID not found during payment completion")
                PaymentNotFound("Payment order not found")
            }
        res.status = PaymentStatus.PAID

        paymentRepository.save(res)
        logger.info("Payment order with ID ${res.id} set to PAID")
    }


    override fun getPaymentByReservationId(reservationId: Long): PaymentDTO? {
        return paymentRepository.findByReservationId(reservationId)?.toDTO()
    }

    @Transactional
    override fun failPayment(paypalOrderId: String) {
        val res = paymentRepository.findByPaypalOrderId(paypalOrderId)
            .orElseThrow {
                logger.warn("Payment with PayPal ID not found during payment failure")
                PaymentNotFound("Payment order not found")
            }
        res.status = PaymentStatus.FAILED

        paymentRepository.save(res)
        logger.info("Payment order with ID ${res.id} set to FAILED")
    }

    override fun isReservationOwnedBy(reservationId: Long, userId: String): Boolean {
        val payment = paymentRepository.findByReservationId(reservationId)
            ?: return false // No payment found for this reservation

        return payment.userId.toString() == userId
    }

}