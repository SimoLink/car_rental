package polito.wa2.reservationservice.dto

import polito.wa2.reservationservice.entities.MaintenanceRecord
import polito.wa2.reservationservice.entities.Note
import polito.wa2.reservationservice.entities.Vehicle
import polito.wa2.reservationservice.entities.enums.VehicleStatus
import polito.wa2.reservationservice.repositories.CarModelRepository

data class VehicleDTO(
    val vehicleId: Long,
    val licensePlate: String,
    val vin: String,
    val status: VehicleStatus,
    val kilometresTravelled: Int,
    val pendingCleaningOrRepairs: Boolean,
    val carModel: String,
    val maintenanceHistory: List<MaintenanceRecord> = mutableListOf(),
    val notes: List<Note> = mutableListOf()
)


fun VehicleDTO.toEntity(carModelRepo: CarModelRepository): Vehicle {
    val carModel = carModelRepo.findByModel(carModel)
        ?: throw IllegalArgumentException("Car model with name $carModel not found")

    return Vehicle(
        vehicleId = this.vehicleId,
        licensePlate = this.licensePlate,
        vin = this.vin,
        status = this.status,
        kilometresTravelled = this.kilometresTravelled,
        pendingCleaningOrRepairs = this.pendingCleaningOrRepairs,
        carModel = carModel,
        maintenanceHistory = this.maintenanceHistory.toMutableList(),
        notes = this.notes.toMutableList()    )
}

fun Vehicle.toDTO(): VehicleDTO {
    return VehicleDTO(
        vehicleId = this.vehicleId,
        licensePlate = this.licensePlate,
        vin = this.vin,
        status = this.status,
        kilometresTravelled = this.kilometresTravelled,
        pendingCleaningOrRepairs = this.pendingCleaningOrRepairs,
        carModel = this.carModel.model
    )
}
