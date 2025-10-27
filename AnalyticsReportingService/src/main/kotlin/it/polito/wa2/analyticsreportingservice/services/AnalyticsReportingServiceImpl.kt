package it.polito.wa2.analyticsreportingservice.services

import it.polito.wa2.analyticsreportingservice.dto.AnalyticsReportingDTO
import it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO
import it.polito.wa2.analyticsreportingservice.dto.toDTO
import it.polito.wa2.analyticsreportingservice.repositories.AnalyticsReportingRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import it.polito.wa2.analyticsreportingservice.dto.toEntity
import java.time.LocalDate
import java.time.LocalDateTime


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

    override fun getCarModelStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO> {
        return analyticsReportingRepository.getCarModelStatistics(startDate, endDate)
    }

    override fun getBrandStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO> {
        return analyticsReportingRepository.getBrandStatistics(startDate, endDate)
    }

    override fun getModelYearStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO> {
        return analyticsReportingRepository.getModelYearStatistics(startDate, endDate)
    }

    override fun getEngineTypeStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO> {
        return analyticsReportingRepository.getEngineTypeStatistics(startDate, endDate)
    }

    override fun getTransmissionTypeStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO> {
        return analyticsReportingRepository.getTransmissionTypeStatistics(startDate, endDate)
    }

    override fun getCategoryStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO> {
        return analyticsReportingRepository.getCategoryStatistics(startDate, endDate)
    }

    override fun getSegmentStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO> {
        return analyticsReportingRepository.getSegmentStatistics(startDate, endDate)
    }

    override fun getStatusStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO> {
        return analyticsReportingRepository.getStatusStatistics(startDate, endDate)
    }

    override fun getUpdateReservationStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO> {
        return analyticsReportingRepository.getUpdateReservationStatistics(startDate, endDate)
    }

    override fun getReturnDateStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO> {
        return analyticsReportingRepository.getReturnDateStatistics(startDate, endDate)
    }

    override fun getStatistics(startDate: LocalDateTime, endDate: LocalDateTime): Map<String, List<StatisticsDTO>> {
        logger.info("Fetching all statistics")

        val map= mutableMapOf<String, List<StatisticsDTO>>()

        val listCarModel= getCarModelStatistics(startDate, endDate)
        if(listCarModel.isNotEmpty()){
            map["carModel"]= listCarModel
        }

        val listBrand= getBrandStatistics(startDate, endDate)
        if(listBrand.isNotEmpty()){
            map["brand"]= listBrand
        }

        val listModelYear= getModelYearStatistics(startDate, endDate)
        if(listModelYear.isNotEmpty()){
            map["modelYear"]= listModelYear
        }

        val listEngineType= getEngineTypeStatistics(startDate, endDate)
        if(listEngineType.isNotEmpty()){
            map["engineType"]= listEngineType
        }

        val listTransmissionType= getTransmissionTypeStatistics(startDate, endDate)
        if(listTransmissionType.isNotEmpty()){
            map["transmissionType"]= listTransmissionType
        }

        val listCategory= getCategoryStatistics(startDate, endDate)
        if(listCategory.isNotEmpty()){
            map["category"]= listCategory
        }

        val listSegment= getSegmentStatistics(startDate, endDate)
        if(listSegment.isNotEmpty()){
            map["segment"]= listSegment
        }

        val listStatus= getStatusStatistics(startDate, endDate)
        if(listStatus.isNotEmpty()){
            map["status"]= listStatus
        }

        val listUpdateReservation= getUpdateReservationStatistics(startDate, endDate)
        map["changedCar"]= listUpdateReservation

        val listReturnDate= getReturnDateStatistics(startDate, endDate)
        map["returnDate"]= listReturnDate


        return map
    }
}