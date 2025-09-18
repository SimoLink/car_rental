package polito.wa2.reservationservice.listener

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.transaction.Transactional
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import polito.wa2.reservationservice.outbox.OutboxEntity
import polito.wa2.reservationservice.repositories.ReservationRepository
import polito.wa2.reservationservice.services.ReservationService
import org.slf4j.LoggerFactory
import java.time.Duration
import java.time.LocalDateTime


@Component
class PaymentListener(
    private val objectMapper: ObjectMapper,
    private val reservationService: ReservationService,
    private val reservationRepository: ReservationRepository
){

    private val logger= LoggerFactory.getLogger(javaClass)

    @KafkaListener(
        topics = ["payment.public.payment_outbox_events"],
        groupId = "reservation-service"
    )
    @Transactional
    fun processPaymentEvent(
        message: String,
        @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment
    ) {
        try{
            if(message.isEmpty()){
                ack.acknowledge()
                return
            }

            val eventData = objectMapper.readValue(message, OutboxEntity::class.java)
            val payload = objectMapper.readValue(eventData.payload, Map::class.java) as Map<String, Any>
            val reservationId = (payload["reservationId"] as Number).toLong()
            val type = eventData.type

            when (type){
                "PaymentCompleted" -> {
                    val existingReservation = reservationRepository.findInProgressById(reservationId)
                    if(existingReservation == null) {
                        logger.warn("In-progress reservation not found for ID $reservationId during payment completion")
                        ack.acknowledge()
                        return
                    }
                    reservationService.updateReservationStatus(reservationId, "CONFIRMED")
                    logger.info("Payment completed for reservation $reservationId")
                    ack.acknowledge()
                }

                "PaymentCancelled" -> {
                    val existingReservation = reservationRepository.findInProgressById(reservationId)
                    if(existingReservation == null) {
                        logger.warn("In-progress reservation not found for ID $reservationId during payment cancellation")
                        ack.acknowledge()
                        return
                    }
                    reservationService.updateReservationStatus(reservationId, "PENDING_PAYMENT")
                    logger.info("Payment failed for reservation $reservationId")
                    ack.acknowledge()
                }

                "PaymentInProgress" -> {
                    val existingReservation = reservationRepository.findPendingById(reservationId)
                    if(existingReservation == null) {
                        logger.warn("Pending reservation not found for ID $reservationId")
                        ack.acknowledge()
                        return
                    }
                    reservationService.updateReservationStatus(reservationId, "PAYMENT_IN_PROGRESS")
                    logger.info("Payment in progress for reservation $reservationId")
                    ack.acknowledge()
                }
            }

        } catch (e: Exception) {
            logger.error("Error processing payment event: ${e.message}")
            ack.nack(Duration.ofSeconds(5))
        }
    }
}