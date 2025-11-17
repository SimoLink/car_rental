package polito.wa2.trackingservice.services

import org.springframework.stereotype.Service
import polito.wa2.trackingservice.controllers.VehicleNotFound
import polito.wa2.trackingservice.dto.CoordinateDTO
import polito.wa2.trackingservice.dto.toDTO
import polito.wa2.trackingservice.externals.ReservationServiceClient
import polito.wa2.trackingservice.repositories.CoordinateRepository

@Service
class CoordinateService(
    private val reservationServiceClient: ReservationServiceClient,
    private val coordinateRepository: CoordinateRepository
) {

    fun getAllCoordinatesByVehicle(vehicleId: Long): Map<Long,List<CoordinateDTO>> {
        if(!reservationServiceClient.getVehicleById(vehicleId)) {
            throw VehicleNotFound("Vehicle with id $vehicleId not found")
        }
        val coordinates = coordinateRepository.getAllByVehicleId(vehicleId).map { it.toDTO() }
        val groupedCoordinates = coordinates.groupBy { it.reservationId ?: 0L }
        return groupedCoordinates
    }

    fun getAllCoordinatesByReservation(reservationId: Long): List<CoordinateDTO> {
        if(!reservationServiceClient.getReservationById(reservationId)) {
            throw VehicleNotFound("Reservation with id $reservationId not found")
        }
        return coordinateRepository.getAllByReservationId(reservationId).map { it.toDTO() }
    }

    fun getLatestCoordinatesForAllVehicles(): List<CoordinateDTO> {
        return coordinateRepository.getLatestCoordinatesForAllVehicles().map { it.toDTO() }
    }

    fun getLatestCoordinateForVehicle(vehicleId: Long): CoordinateDTO? {
        if(!reservationServiceClient.getVehicleById(vehicleId)) {
            throw VehicleNotFound("Vehicle with id $vehicleId not found")
        }
        return coordinateRepository.getLatestCoordinateForVehicle(vehicleId)?.toDTO()
    }
}