package it.polito.wa2.analyticsreportingservice.services

import it.polito.wa2.analyticsreportingservice.dto.AnalyticsReportingDTO
import it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO
import it.polito.wa2.analyticsreportingservice.dto.UsageDTO
import java.time.LocalDate
import java.time.LocalDateTime

interface AnalyticsReportingService {
    fun addReservationEvent(analyticsReportingDTO: AnalyticsReportingDTO)
    fun deleteReservationEvent(reservationId: Long)
    fun updateReservationEvent(reservationId: Long, userId: String, brand: String, carModel: String,
                               modelYear: Int, segment: String, airConditioning: Boolean,
                               usb: Boolean, radio: Boolean, bluetooth: Boolean,
                               category: String, engineType: String,
                               transmissionType: String, costPerDay: Double,
                               vin: String)
    fun returnReservationEvent(reservationId: Long, returnDate: LocalDateTime, kmDriven: Int)
    fun getReservationsWithFilters(
        airConditioning: Boolean?,
        usb: Boolean?,
        radio: Boolean?,
        bluetooth: Boolean?,
        startDate: LocalDate?,
        endDate: LocalDate?
    ): List<AnalyticsReportingDTO>

//    fun getStatistics(
//        startDate: LocalDate?,
//        endDate: LocalDate?
//    ): Map<String, Any>
    
    fun getCarModelStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>
    fun getBrandStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>
    fun getModelYearStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>
    fun getEngineTypeStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>
    fun getTransmissionTypeStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>
    fun getCategoryStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>
    fun getSegmentStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>
    fun getStatusStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>
    fun getUpdateReservationStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>
    fun getReturnDateStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>
    fun getKmDrivenBySegment(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>
    fun getStatistics(startDate: LocalDateTime, endDate: LocalDateTime): Map<String, List<StatisticsDTO>>
    fun getVehicleUsage(startDate: LocalDateTime, endDate: LocalDateTime):  Map<String, UsageDTO>
}