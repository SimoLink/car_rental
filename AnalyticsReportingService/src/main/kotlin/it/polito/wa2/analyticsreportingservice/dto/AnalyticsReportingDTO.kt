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
    var airConditioning: Boolean,
    var usb: Boolean,
    var radio: Boolean,
    var bluetooth: Boolean,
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
    this.brand, this.carModel, this.modelYear, this.segment, this.airConditioning,
    this.usb, this.radio, this.bluetooth,  this.category, this.engineType,
    this.transmissionType, this.costPerDay, this.vin,
    this.startDate, this.endDate, this.returnDate, this.price, this.changedCar
)

fun AnalyticsReportingEntity.toDTO()= AnalyticsReportingDTO(
    this.id, this.reservationId, this.status, this.userId,
    this.brand, this.carModel, this.modelYear, this.segment, this.airConditioning,
    this.usb, this.radio, this.bluetooth,this.category, this.engineType,
    this.transmissionType, this.costPerDay, this.vin,
    this.startDate, this.endDate, this.returnDate, this.price, this.changedCar
)

data class StatisticsDTO(
    val carModel: String,
    val percentual: Double,
    val totalCount: Long
)
