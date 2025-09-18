package polito.wa2.reservationservice.dto

import jakarta.validation.constraints.NotNull

data class CreateVehicleRequest(
    @field:NotNull
    val carModelId: Long,
    @field:NotNull
    val vehicleLicencePlate: String,
    @field:NotNull
    val vin: String,
    @field:NotNull
    val pendingCleaningOrRepairs: Boolean,
    @field:NotNull
    val kilometresTravelled: Int
)

