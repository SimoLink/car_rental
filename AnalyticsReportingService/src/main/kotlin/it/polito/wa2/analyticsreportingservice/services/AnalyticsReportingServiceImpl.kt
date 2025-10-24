package it.polito.wa2.analyticsreportingservice.services

import it.polito.wa2.analyticsreportingservice.dto.AnalyticsReportingDTO
import it.polito.wa2.analyticsreportingservice.dto.OutboxDTO
import it.polito.wa2.analyticsreportingservice.dto.toDTO
import it.polito.wa2.analyticsreportingservice.repositories.AnalyticsReportingRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import it.polito.wa2.analyticsreportingservice.dto.toEntity
import java.time.LocalDate


@Service
@Transactional
class AnalyticsReportingServiceImpl  (private val analyticsReportingRepository: AnalyticsReportingRepository) : AnalyticsReportingService {
    private val logger = LoggerFactory.getLogger(javaClass)

    override fun addReservationEvent(analyticsReportingDTO: AnalyticsReportingDTO) {
        logger.info("Adding reservation event with id: ${analyticsReportingDTO.reservationId}")
        val analyticsReportingEntity = analyticsReportingDTO.toEntity()
        analyticsReportingRepository.save(analyticsReportingEntity)
        logger.info("Reservation event added successfully")
    }

    override fun deleteReservationEvent(reservationId: Long) {
        val event= analyticsReportingRepository.findByReservationId(reservationId)
            ?: throw NoSuchElementException("Reservation with ID $reservationId not found")

        val updateReservation= event.toDTO()
        updateReservation.status= "CANCELLED"

        analyticsReportingRepository.save(updateReservation.toEntity())
        logger.info("Updated reservation event to CANCELLED for reservation ID: $reservationId")
    }

    override fun updateReservationEvent(
        reservationId: Long,
        userId: String,
        brand: String,
        carModel: String,
        modelYear: Int,
        segment: String,
        airConditioning: Boolean,
        usb: Boolean,
        radio: Boolean,
        bluetooth: Boolean,
        category: String,
        engineType: String,
        transmissionType: String,
        costPerDay: Double,
        vin: String
    ) {
        val event= analyticsReportingRepository.findByReservationId(reservationId)
            ?: throw NoSuchElementException("Reservation with ID $reservationId not found")

        if (event.userId != userId) {
            throw Exception("User ID mismatch: cannot update reservation for a different user") // da creare l'eccezione apposita
        }
        val updateReservation= event.toDTO()
        updateReservation.brand= brand
        updateReservation.carModel= carModel
        updateReservation.modelYear= modelYear
        updateReservation.segment= segment
        updateReservation.airConditioning= airConditioning
        updateReservation.usb= usb
        updateReservation.radio= radio
        updateReservation.bluetooth= bluetooth
        updateReservation.category= category
        updateReservation.engineType= engineType
        updateReservation.transmissionType= transmissionType
        updateReservation.costPerDay= costPerDay
        updateReservation.vin= vin
        updateReservation.changedCar= true

        analyticsReportingRepository.save(updateReservation.toEntity())
        logger.info("Updated reservation event for reservation ID: $reservationId")
    }

    override fun returnReservationEvent(reservationId: Long, returnDate: LocalDate) {
        val event= analyticsReportingRepository.findByReservationId(reservationId)
            ?: throw NoSuchElementException("Reservation with ID $reservationId not found")

        val updateReservation= event.toDTO()
        updateReservation.status= "USED"
        updateReservation.returnDate= returnDate

        analyticsReportingRepository.save(updateReservation.toEntity())
        logger.info("Updated reservation event with return date for reservation ID: $reservationId")
    }

}