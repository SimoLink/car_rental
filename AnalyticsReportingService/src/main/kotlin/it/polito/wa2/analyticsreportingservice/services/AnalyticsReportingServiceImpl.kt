package it.polito.wa2.analyticsreportingservice.services

import it.polito.wa2.analyticsreportingservice.dto.AnalyticsReportingDTO
import it.polito.wa2.analyticsreportingservice.dto.OutboxDTO
import it.polito.wa2.analyticsreportingservice.dto.toDTO
import it.polito.wa2.analyticsreportingservice.repositories.AnalyticsReportingRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import it.polito.wa2.analyticsreportingservice.dto.toEntity
import it.polito.wa2.analyticsreportingservice.repositories.AnalyticsReportingSpecifications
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

    override fun getReservationsWithFilters(
        airConditioning: Boolean?,
        usb: Boolean?,
        radio: Boolean?,
        bluetooth: Boolean?,
        startDate: LocalDate?,
        endDate: LocalDate?
    ): List<AnalyticsReportingDTO> {
        logger.info("Fetching reservations with filters")

        val spec = AnalyticsReportingSpecifications.withFilters(
            airConditioning, usb, radio, bluetooth, startDate, endDate
        )

        return analyticsReportingRepository.findAll(spec).map { it.toDTO() }
    }

    override fun getStatistics(
        startDate: LocalDate?,
        endDate: LocalDate?
    ): Map<String, Any> {
        logger.info("Calculating statistics")

        val spec = AnalyticsReportingSpecifications.withDateRange(startDate, endDate)
        val reservations = analyticsReportingRepository.findAll(spec)

        val totalReservations = reservations.size

        if (totalReservations == 0) {
            return mapOf(
                "totalReservations" to 0,
                "brand" to emptyMap<String, Map<String, Any>>(),
                "carModel" to emptyMap<String, Map<String, Any>>(),
                "modelYear" to emptyMap<String, Map<String, Any>>(),
                "engineType" to emptyMap<String, Map<String, Any>>(),
                "transmissionType" to emptyMap<String, Map<String, Any>>(),
                "category" to emptyMap<String, Map<String, Any>>(),
                "segment" to emptyMap<String, Map<String, Any>>()
            )
        }

        return mapOf(
            "totalReservations" to totalReservations,
            "brand" to calculatePercentages(reservations.groupingBy { it.brand }.eachCount(), totalReservations),
            "carModel" to calculatePercentages(reservations.groupingBy { it.carModel }.eachCount(), totalReservations),
            "modelYear" to calculatePercentages(reservations.groupingBy { it.modelYear }.eachCount(), totalReservations),
            "engineType" to calculatePercentages(reservations.groupingBy { it.engineType }.eachCount(), totalReservations),
            "transmissionType" to calculatePercentages(reservations.groupingBy { it.transmissionType }.eachCount(), totalReservations),
            "category" to calculatePercentages(reservations.groupingBy { it.category }.eachCount(), totalReservations),
            "segment" to calculatePercentages(reservations.groupingBy { it.segment }.eachCount(), totalReservations)
        )
    }

    private fun <T> calculatePercentages(
        countMap: Map<T, Int>,
        total: Int
    ): Map<T, Map<String, Any>> {
        return countMap.mapValues { (_, count) ->
            mapOf(
                "count" to count,
                "percentage" to String.format("%.2f", (count.toDouble() / total) * 100).toDouble()
            )
        }
    }
}