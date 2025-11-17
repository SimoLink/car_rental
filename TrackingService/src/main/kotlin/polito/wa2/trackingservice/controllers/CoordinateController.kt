package polito.wa2.trackingservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import polito.wa2.trackingservice.dto.CoordinateDTO
import polito.wa2.trackingservice.services.CoordinateService

@RestController
@RequestMapping("/api/v1/coordinates")
@Tag(name = "Coordinates", description = "The coordinates related to Vehicles")
class CoordinateController(
    private val coordinateService: CoordinateService
) {

    @Operation(summary = "Get all coordinates by vehicleId", description = "Get all coordinates filtered by vehicleId")
    @ApiResponse(responseCode = "200", description = "List of coordinates")
    @GetMapping("/vehicle/{vehicleId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER')")
    fun getAllCoordinatesByVehicle(
        @PathVariable vehicleId: Long
    ): Map<Long,List<CoordinateDTO>> {
        return coordinateService.getAllCoordinatesByVehicle(vehicleId);
    }

    @Operation(summary = "get coordinates filtered by reservationId", description = "Get all coordinates filtered reservationId")
    @ApiResponse(responseCode = "200", description = "List of coordinates")
    @GetMapping("/reservation/{reservationId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER')")
    fun getAllCoordinatesByReservation(
        @PathVariable reservationId: Long
    ): List<CoordinateDTO> {
        return coordinateService.getAllCoordinatesByReservation(reservationId)
    }

    @Operation(summary = "get last coordinates of all vehicles", description = "Get last coordinates of all vehicles")
    @ApiResponse(responseCode = "200", description = "List of coordinates")
    @GetMapping("/latest")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER')")
    fun getLatestCoordinatesForAllVehicles(): List<CoordinateDTO> {
        return coordinateService.getLatestCoordinatesForAllVehicles()
    }

    @Operation(summary = "get last coordinate of a vehicle", description = "Get last coordinate of a vehicle")
    @ApiResponse(responseCode = "200", description = "point")
    @GetMapping("/latest/{vehicleId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER')")
    fun getLatestCoordinateForVehicle(
        @PathVariable vehicleId: Long
    ): CoordinateDTO? {
        return coordinateService.getLatestCoordinateForVehicle(vehicleId)
    }

}