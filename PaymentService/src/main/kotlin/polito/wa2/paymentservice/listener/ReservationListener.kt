package polito.wa2.paymentservice.listener


import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import polito.wa2.paymentservice.entities.PaymentStatus
import polito.wa2.paymentservice.outbox.OutboxEntity
import polito.wa2.paymentservice.services.PaymentService
import java.time.LocalDateTime
import java.time.Duration

@Component
class ReservationListener(
                                private val objectMapper: ObjectMapper,
                                private val paymentService: PaymentService
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @KafkaListener(
        topics = ["reservation.public.reservation_outbox_events"],
        groupId = "payment-service"
    )
    @Transactional
    fun processReservationEvent(
        message: String,
        @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment
    ) {
        try {
            if(message.isEmpty()){
                ack.acknowledge()
                return
            }
            println("Received message: $message")
            val eventData = objectMapper.readValue(message, OutboxEntity::class.java)
            println("Event data: $eventData")
            val payload = objectMapper.readValue(eventData.payload, Map::class.java)
            println("Payload: $payload")
            val reservationId = (payload["reservationId"] as Number).toLong()

            val type = eventData.type

            when (type) {
                "ReservationCreation" -> {
                    val existing = paymentService.getPendingPaymentByResId(reservationId)
                    if (existing != null) {
                        logger.warn("Payment pending already exists for reservation $reservationId")
                        ack.acknowledge()
                        return
                    }

                    logger.info("Creating payment for reservation $reservationId")

                    val carModel = payload["carModel"] as String
                    val userId = (payload["userId"] as String)
                    val price = (payload["price"] as Number).toDouble()
                    paymentService.createPayment(
                        reservationId = reservationId,
                        userId = userId,
                        amount = price.toBigDecimal(),
                        carModel = carModel,
                        currency = "EUR"
                    )
                    ack.acknowledge()
                }
                "ReservationDeletion" -> {
                    val existing = paymentService.getPendingPaymentByResId(reservationId)
                    if (existing == null) {
                        logger.warn("Payment pending not found for reservation cancellation $reservationId")
                        ack.acknowledge()
                        return
                    }
                    paymentService.setPaymentStatus(existing.id, PaymentStatus.CANCELED)
                    ack.acknowledge()
                }
                "ReservationUpdate" -> {
                    val existing = paymentService.getPendingPaymentByResId(reservationId)
                    if (existing == null) {
                        logger.warn("Payment pending not found for reservation update $reservationId")
                        ack.acknowledge()
                        return
                    }
                    val carModel = payload["carModel"] as String
                    existing.carModel = carModel
                    existing.updatedAt = LocalDateTime.now()
                    paymentService.updatePayment(existing)
                    ack.acknowledge()
                }
                "ReservationReturn" -> {
                    ack.acknowledge()
                }
                else -> {
                    throw IllegalArgumentException("Unknown type: $type for reservation ID: $reservationId")
                }
            }
        }catch (e: Exception){
            logger.error("Error processing reservation event: ${e.message}")
            ack.nack(Duration.ofSeconds(5))
        }
    }
}