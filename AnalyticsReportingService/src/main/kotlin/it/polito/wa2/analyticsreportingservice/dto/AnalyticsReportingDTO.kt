package it.polito.wa2.analyticsreportingservice.dto

import java.time.LocalDate
import java.time.LocalDateTime
import it.polito.wa2.analyticsreportingservice.entities.AnalyticsReportingEntity


data class AnalyticsReportingDTO (
    val id: Long,
    val reservationId: Long,
    var status: String,
    val userId: String,

    // CAR MODEL
    var brand: String,
    var carModel: String,
    var modelYear: Int,
    var segment: String,
    var numberOfDoors: Int,
    var seatingCapacity: Int,
    var luggageCapacity: Int,
    var category: String,
    var engineType: String,
    var transmissionType: String,
    var costPerDay: Double,

    // VEHICLE
    var vin: String,

    val startDate: LocalDateTime,
    val endDate: LocalDateTime,

    var returnDate: LocalDate?,

    val price: Double,
    var changedCar: Boolean
)

fun AnalyticsReportingDTO.toEntity()= AnalyticsReportingEntity(
    this.id, this.reservationId, this.status, this.userId,
    this.brand, this.carModel, this.modelYear, this.segment, this.numberOfDoors,
    this.seatingCapacity, this.luggageCapacity, this.category, this.engineType,
    this.transmissionType, this.costPerDay, this.vin,
    this.startDate, this.endDate, this.returnDate, this.price, this.changedCar
)

fun AnalyticsReportingEntity.toDTO()= AnalyticsReportingDTO(
    this.id, this.reservationId, this.status, this.userId,
    this.brand, this.carModel, this.modelYear, this.segment, this.numberOfDoors,
    this.seatingCapacity, this.luggageCapacity, this.category, this.engineType,
    this.transmissionType, this.costPerDay, this.vin,
    this.startDate, this.endDate, this.returnDate, this.price, this.changedCar
)
