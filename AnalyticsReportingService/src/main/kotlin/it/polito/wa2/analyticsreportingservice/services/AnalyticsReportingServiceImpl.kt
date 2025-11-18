package it.polito.wa2.analyticsreportingservice.services

import it.polito.wa2.analyticsreportingservice.controllers.UserIdMismatchException
import it.polito.wa2.analyticsreportingservice.dto.AnalyticsReportingDTO
import it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO
import it.polito.wa2.analyticsreportingservice.dto.UsageDTO
import it.polito.wa2.analyticsreportingservice.dto.toDTO
import it.polito.wa2.analyticsreportingservice.repositories.AnalyticsReportingRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import it.polito.wa2.analyticsreportingservice.dto.toEntity
import it.polito.wa2.analyticsreportingservice.dto.toUsageDTO
import it.polito.wa2.analyticsreportingservice.externals.ServiceClient
import it.polito.wa2.analyticsreportingservice.repositories.AnalyticsReportingSpecifications
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime


@Service
@Transactional
class AnalyticsReportingServiceImpl  (
    private val analyticsReportingRepository: AnalyticsReportingRepository,
    private val serviceClient: ServiceClient
) : AnalyticsReportingService {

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
            throw UserIdMismatchException("User ID mismatch: cannot update reservation for a different user")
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

    override fun returnReservationEvent(reservationId: Long, returnDate: LocalDateTime, kmDriven: Int) {
        val event= analyticsReportingRepository.findByReservationId(reservationId)
            ?: throw NoSuchElementException("Reservation with ID $reservationId not found")

        val updateReservation= event.toDTO()
        updateReservation.status= "USED"
        updateReservation.returnDate= returnDate
        updateReservation.kmDriven= kmDriven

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

//    override fun getStatistics(
//        startDate: LocalDate?,
//        endDate: LocalDate?
//    ): Map<String, Any> {
//        logger.info("Calculating statistics")
//
//        val spec = AnalyticsReportingSpecifications.withDateRange(startDate, endDate)
//        val reservations = analyticsReportingRepository.findAll(spec)
//
//        val totalReservations = reservations.size
//
//        if (totalReservations == 0) {
//            return mapOf(
//                "totalReservations" to 0,
//                "brand" to emptyMap<String, Map<String, Any>>(),
//                "carModel" to emptyMap<String, Map<String, Any>>(),
//                "modelYear" to emptyMap<String, Map<String, Any>>(),
//                "engineType" to emptyMap<String, Map<String, Any>>(),
//                "transmissionType" to emptyMap<String, Map<String, Any>>(),
//                "category" to emptyMap<String, Map<String, Any>>(),
//                "segment" to emptyMap<String, Map<String, Any>>()
//            )
//        }
//
//        return mapOf(
//            "totalReservations" to totalReservations,
//            "brand" to calculatePercentages(reservations.groupingBy { it.brand }.eachCount(), totalReservations),
//            "carModel" to calculatePercentages(reservations.groupingBy { it.carModel }.eachCount(), totalReservations),
//            "modelYear" to calculatePercentages(reservations.groupingBy { it.modelYear }.eachCount(), totalReservations),
//            "engineType" to calculatePercentages(reservations.groupingBy { it.engineType }.eachCount(), totalReservations),
//            "transmissionType" to calculatePercentages(reservations.groupingBy { it.transmissionType }.eachCount(), totalReservations),
//            "category" to calculatePercentages(reservations.groupingBy { it.category }.eachCount(), totalReservations),
//            "segment" to calculatePercentages(reservations.groupingBy { it.segment }.eachCount(), totalReservations)
//        )
//    }
//
//    private fun <T> calculatePercentages(
//        countMap: Map<T, Int>,
//        total: Int
//    ): Map<T, Map<String, Any>> {
//        return countMap.mapValues { (_, count) ->
//            mapOf(
//                "count" to count,
//                "percentage" to String.format("%.2f", (count.toDouble() / total) * 100).toDouble()
//            )
//        }
//    }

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

    override fun getKmDrivenBySegment(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO> {
        return analyticsReportingRepository.getKmDrivenBySegment(startDate, endDate)
    }

    override fun getStatistics(startDate: LocalDateTime, endDate: LocalDateTime): Map<String, List<StatisticsDTO>> {
        if(startDate.isAfter(endDate)){
            throw IllegalArgumentException("Start date must be before end date")
        }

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

        val listKmDriven= getKmDrivenBySegment(startDate, endDate)
        if(listKmDriven.isNotEmpty()){
            map["kmDriven"]= listKmDriven
        }

        val listUpdateReservation= getUpdateReservationStatistics(startDate, endDate)
        map["changedCar"]= listUpdateReservation

        val listReturnDate= getReturnDateStatistics(startDate, endDate)
        map["returnDate"]= listReturnDate


        return map
    }

    override fun getVehicleUsage(startDate: LocalDateTime, endDate: LocalDateTime): Map<String, UsageDTO> {
        if(startDate.isAfter(endDate)){
            throw IllegalArgumentException("Start date must be before end date")
        }

        logger.info("Calculating vehicle usage statistics")

        val vehicles= serviceClient.getAllVehicles()
        val usageList= analyticsReportingRepository.getVehicleUsage(startDate, endDate)

        val mapUsage= mutableMapOf<String, UsageDTO>()
        usageList.forEach { mapUsage[it.vin]= it.toUsageDTO() }

        println(vehicles)
        for(vehicle in vehicles){
            if(!mapUsage.containsKey(vehicle.vin) && (vehicle.modelYear <= startDate.year || vehicle.modelYear <= endDate.year)) {

                val usageDTO= UsageDTO(
                    brand= vehicle.brand,
                    carModel= vehicle.carModel,
                    modelYear= vehicle.modelYear,
                    segment= vehicle.segment,
                    category= vehicle.category,
                    engineType= vehicle.engineType,
                    transmissionType= vehicle.transmissionType,
                    hours = Duration.ZERO,
                    kmDriven= 0L,
                    totalReservation= 0L
                )
                mapUsage[vehicle.vin]= usageDTO
            }
        }
        return mapUsage
    }
}