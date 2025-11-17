package polito.wa2.reservationservice.externals

import polito.wa2.reservationservice.dto.VehicleDTO
import polito.wa2.reservationservice.entities.Vehicle


data class AnalyticsDTO (
    val vin: String,
    val brand: String,
    val carModel: String,
    val modelYear: Int,
    val segment: String,

    val category: String,
    val engineType: String,
    val transmissionType: String,
)

fun Vehicle.toAnalyticsDTO()=  AnalyticsDTO (
    this.vin, this.carModel.brand, this.carModel.model,
    this.carModel.modelYear, this.carModel.segment, this.carModel.category,
    this.carModel.engineType, this.carModel.transmissionType
)
