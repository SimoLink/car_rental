package it.polito.wa2.analyticsreportingservice.listener

import com.fasterxml.jackson.databind.ObjectMapper
import it.polito.wa2.analyticsreportingservice.dto.AnalyticsReportingDTO
import it.polito.wa2.analyticsreportingservice.dto.OutboxDTO
import it.polito.wa2.analyticsreportingservice.services.AnalyticsReportingService
import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.collections.get

@Component
class ReservationListener (private val objectMapper: ObjectMapper,
                           private val analyticsReportingService: AnalyticsReportingService) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @KafkaListener(
        topics = ["reservation.public.reservation_outbox_events"],
        groupId = "analytics-reporting-service"
    )
    @Transactional
    fun processReservationEvent(message: String, @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment){
        try {
            if(message.isEmpty()){
                ack.acknowledge()
                return
            }
            println("Received message: $message")
            val eventData = objectMapper.readValue(message, OutboxDTO::class.java)
            println("Event data: $eventData")

            val payload = objectMapper.readValue(eventData.payload, Map::class.java)
            println("Payload: $payload")

            val reservationId = (payload["reservationId"] as Number).toLong()


            when (eventData.type) {
                "ReservationCreation" -> {
                    val res= AnalyticsReportingDTO(
                        id= 0,
                        reservationId = reservationId,
                        status = "BOOKED",
                        userId = payload["userId"] as String,
                        brand = payload["brand"] as String,
                        carModel = payload["carModel"] as String,
                        modelYear = (payload["modelYear"] as Number).toInt(),
                        segment = payload["segment"] as String,
                        airConditioning = payload["airConditioning"] as Boolean,
                        usb = payload["usb"] as Boolean,
                        radio = payload["radio"] as Boolean,
                        bluetooth = payload["bluetooth"] as Boolean,
                        category = payload["category"] as String,
                        engineType = payload["engineType"] as String,
                        transmissionType = payload["transmissionType"] as String,
                        costPerDay = (payload["costPerDay"] as Number).toDouble(),
                        vin = payload["vin"] as String,
                        startDate = LocalDateTime.parse(payload["startDate"] as String),
                        endDate = LocalDateTime.parse(payload["endDate"] as String),
                        returnDate = null,
                        price = (payload["price"] as Number).toDouble(),
                        changedCar = false,
                        kmDriven = null
                    )
                    analyticsReportingService.addReservationEvent(res)
                    ack.acknowledge()
                }
                "ReservationDeletion" -> {
                    analyticsReportingService.deleteReservationEvent(reservationId)
                    ack.acknowledge()
                }
                "ReservationUpdate" -> {
                    val userId = payload["userId"] as String
                    val brand = payload["brand"] as String
                    val carModel = payload["carModel"] as String
                    val modelYear = (payload["modelYear"] as Number).toInt()
                    val segment = payload["segment"] as String
                    val airConditioning = payload["airConditioning"] as Boolean
                    val usb = payload["usb"] as Boolean
                    val radio = payload["radio"] as Boolean
                    val bluetooth = payload["bluetooth"] as Boolean
                    val category = payload["category"] as String
                    val engineType = payload["engineType"] as String
                    val transmissionType = payload["transmissionType"] as String
                    val costPerDay = (payload["costPerDay"] as Number).toDouble()
                    val vin = payload["vin"] as String

                    analyticsReportingService.updateReservationEvent(
                        reservationId,
                        userId,
                        brand,
                        carModel,
                        modelYear,
                        segment,
                        airConditioning,
                        usb,
                        radio,
                        bluetooth,
                        category,
                        engineType,
                        transmissionType,
                        costPerDay,
                        vin
                    )
                    ack.acknowledge()
                }
                "ReservationReturn" -> {
                    val returnDate = LocalDate.parse(payload["returnDate"] as String)
                    val kmDriven= (payload["kmDriven"] as Number).toInt()
                    analyticsReportingService.returnReservationEvent(reservationId, returnDate, kmDriven)
                    ack.acknowledge()
                }
                else -> {
                    throw IllegalArgumentException("Unknown type: ${eventData.type} for reservation ID: $reservationId")
                }
            }
        }catch (e: Exception){
            logger.error("Error processing reservation event: ${e.message}")
            ack.nack(Duration.ofSeconds(5))
        }
    }
}