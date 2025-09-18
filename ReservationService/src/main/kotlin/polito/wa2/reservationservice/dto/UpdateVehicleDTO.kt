package polito.wa2.reservationservice.dto

import polito.wa2.reservationservice.entities.enums.VehicleStatus

class UpdateVehicleDTO (
    val status: VehicleStatus?,
    val kilometresTravelled: Int?,
    val pendingCleaningOrRepairs: Boolean?
)
