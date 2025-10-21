package it.polito.wa2.analyticsreportingservice.services

import it.polito.wa2.analyticsreportingservice.dto.AnalyticsReportingDTO
import java.time.LocalDate

interface AnalyticsReportingService {
    fun addReservationEvent(analyticsReportingDTO: AnalyticsReportingDTO)
    fun deleteReservationEvent(reservationId: Long)
    fun updateReservationEvent(reservationId: Long, userId: String, brand: String, carModel: String,
                               modelYear: Int, segment: String, numberOfDoors: Int,
                               seatingCapacity: Int, luggageCapacity: Int, category: String,
                               engineType: String, transmissionType: String, costPerDay: Double,
                               vin: String)
    fun returnReservationEvent(reservationId: Long, returnDate: LocalDate)
}