package polito.wa2.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import polito.wa2.reservationservice.dto.CreateMaintenanceRecordDTO
import polito.wa2.reservationservice.dto.MaintenanceRecordDTO
import polito.wa2.reservationservice.services.MaintenanceService
import java.time.LocalDate
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/v1/maintenance")
@Tag(name = "Maintenances", description = "Maintenance API")
class MaintenanceController(
    private val maintenanceService: MaintenanceService,
) {
    @Operation(
        summary = "Get all maintenance records",
        description = "Retrieve all maintenance records optionally filtered by date range or vehicle ID"
    )
    @ApiResponse(responseCode = "200", description = "Maintenance records retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @GetMapping("")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER')") // Managers, Staff, and Fleet Managers can view maintenance records
    fun getMaintenances(
        @RequestParam(required = false) vehicleId: Long?,
        @RequestParam(required = false) from: LocalDateTime?,
        @RequestParam(required = false) to: LocalDateTime?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "serviceDate") sortBy: String,
        @RequestParam(defaultValue = "ASC") sortDirection: String
    ): List<MaintenanceRecordDTO> {
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.valueOf(sortDirection), sortBy))
        return maintenanceService.getFilteredMaintenances(vehicleId, from, to, pageable)
    }



    @Operation(
        summary = "Create a maintenance record",
        description = "Add a new maintenance record for a specific vehicle"
    )
    @ApiResponse(responseCode = "201", description = "Maintenance record created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @PostMapping("")
    @PreAuthorize("hasAnyRole('MANAGER', 'FLEET_MANAGER')") // Only Managers and Fleet Managers can create maintenance records
    fun createMaintenance(
        @RequestBody @Valid dto: CreateMaintenanceRecordDTO
    ): ResponseEntity<MaintenanceRecordDTO> {
        val created = maintenanceService.createMaintenance(dto)
        val location = "/api/v1/vehicles/maintenances/${created.maintenanceId}"
        return ResponseEntity.status(HttpStatus.CREATED)
            .header("Location", location)
            .body(created)
    }

    @Operation(
        summary = "Get a maintenance record by ID",
        description = "Retrieve a specific maintenance record for a vehicle by maintenance ID"
    )
    @ApiResponse(responseCode = "200", description = "Maintenance record retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Vehicle or maintenance record not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @GetMapping("/{maintenanceId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER')") // Managers, Staff, and Fleet Managers can view specific maintenance records
    fun getMaintenance(
        @PathVariable maintenanceId: Long
    ): ResponseEntity<MaintenanceRecordDTO> {
        val result = maintenanceService.getMaintenanceById(maintenanceId)
        return ResponseEntity.ok(result)
    }

    @Operation(
        summary = "Update a maintenance record",
        description = "Update an existing maintenance record for a vehicle"
    )
    @ApiResponse(responseCode = "200", description = "Maintenance record updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "404", description = "Vehicle or maintenance record not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @PutMapping("/{maintenanceId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'FLEET_MANAGER')") // Only Managers and Fleet Managers can update maintenance records
    fun updateMaintenance(
        @PathVariable maintenanceId: Long,
        @RequestBody @Valid dto: CreateMaintenanceRecordDTO
    ): ResponseEntity<MaintenanceRecordDTO> {
        val result = maintenanceService.updateMaintenance(maintenanceId, dto)
        return ResponseEntity.ok(result)
    }

    @Operation(
        summary = "Change vehicle status to available",
        description = "Change the status of a vehicle to available follow maintenance"
    )
    @ApiResponse(responseCode = "200", description = "Vehicle status changed successfully")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @PutMapping("/updateStatus/{vehicleId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'FLEET_MANAGER')") // Only Managers and Fleet Managers can change vehicle status
    fun changeVehicleStatus(
        @PathVariable vehicleId: Long,
        @RequestParam status: String) {
        maintenanceService.changeVehicleStatus(vehicleId, status)
    }
}