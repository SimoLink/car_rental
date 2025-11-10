package it.polito.wa2.analyticsreportingservice.dto

import java.time.LocalDate
import java.time.LocalDateTime
import it.polito.wa2.analyticsreportingservice.entities.AnalyticsReportingEntity
import java.time.Duration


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

    var returnDate: LocalDateTime?,

    val price: Double,
    var changedCar: Boolean,

    var kmDriven: Int?
)

fun AnalyticsReportingDTO.toEntity()= AnalyticsReportingEntity(
    this.id, this.reservationId, this.status, this.userId,
    this.brand, this.carModel, this.modelYear, this.segment, this.airConditioning,
    this.usb, this.radio, this.bluetooth,  this.category, this.engineType,
    this.transmissionType, this.costPerDay, this.vin,
    this.startDate, this.endDate, this.returnDate, this.price, this.changedCar, this.kmDriven
)

fun AnalyticsReportingEntity.toDTO()= AnalyticsReportingDTO(
    this.id, this.reservationId, this.status, this.userId,
    this.brand, this.carModel, this.modelYear, this.segment, this.airConditioning,
    this.usb, this.radio, this.bluetooth,this.category, this.engineType,
    this.transmissionType, this.costPerDay, this.vin,
    this.startDate, this.endDate, this.returnDate, this.price, this.changedCar, this.kmDriven
)

data class StatisticsDTO(
    val description: String,
    val firstValue: Double,
    val secondValue: Long
)

data class VehicleUsageDTO(
    val brand: String,
    val carModel: String,
    val modelYear: Int,
    val segment: String,

    val category: String,
    val engineType: String,
    val transmissionType: String,

    // VEHICLE
    val vin: String,

    val totalHours: Any,
    val kmDriven: Long,
    val totalReservation: Long
)

data class UsageDTO(
    val brand: String,
    val carModel: String,
    val modelYear: Int,
    val segment: String,

    val category: String,
    val engineType: String,
    val transmissionType: String,

    val hours: Duration,
    val kmDriven: Long,
    val totalReservation: Long
)

fun VehicleUsageDTO.toUsageDTO() = UsageDTO(
    this.brand, this.carModel, this.modelYear, this.segment,
    this.category, this.engineType, this.transmissionType,
    Duration.ofNanos((this.totalHours as Number).toLong()),
    this.kmDriven, this.totalReservation
)