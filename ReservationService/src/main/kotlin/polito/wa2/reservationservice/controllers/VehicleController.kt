package polito.wa2.reservationservice.controllers

import com.github.fge.jsonpatch.JsonPatch
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import polito.wa2.reservationservice.dto.*
import polito.wa2.reservationservice.services.MaintenanceService
import polito.wa2.reservationservice.services.NoteService
import polito.wa2.reservationservice.services.VehicleService
import java.time.LocalDate
import java.time.LocalDateTime
import org.springframework.security.access.prepost.PreAuthorize // Import for @PreAuthorize
import polito.wa2.reservationservice.externals.AnalyticsDTO

@RestController
@RequestMapping("/api/v1/vehicles")
@Tag(name = "Vehicles", description = "Vehicle management and maintenance API")
class VehicleController(
    private val noteService: NoteService,
    private val vehicleService: VehicleService
) {

    @Operation(
        summary = "Get all vehicles",
        description = "Retrieve all vehicles with optional filters and sorting"
    )
    @ApiResponse(responseCode = "200", description = "Vehicles retrieved successfully")
    @ApiResponse(responseCode = "400", description = "Invalid sort or filter parameters")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @GetMapping("")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER', 'CUSTOMER')") // Staff, Fleet Managers, and Managers can view all vehicles
    fun getVehicles(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(required = false) status: String?,
        @RequestParam(required = false) carModelId: Long?,
        @RequestParam(required = false) pendingCleaningOrRepairs: Boolean?,
        @RequestParam(defaultValue = "licensePlate") sortBy: String,
        @RequestParam(defaultValue = "ASC") sortDirection: String
    ): List<VehicleDTO> {
        if (sortDirection != "ASC" && sortDirection != "DESC") {
            throw IllegalArgumentException("Invalid sort direction: $sortDirection. Allowed values are 'ASC' or 'DESC'.")
        }
        val list = listOf("licensePlate","vin", "status", "kilometresTravelled", "pendingCleaningOrRepairs")
        if (!list.contains(sortBy)) {
            throw IllegalArgumentException("Invalid sort field: $sortBy.")
        }
        val pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Order(Sort.Direction.valueOf(sortDirection.uppercase()), sortBy))
        )
        return vehicleService.getAllVehicles(pageable, status, carModelId, pendingCleaningOrRepairs)
    }


    @Operation(
        summary = "Get all vehicles for analytics",
        description = "Retrieve all vehicles for analytics"
    )
    @ApiResponse(responseCode = "200", description = "Vehicles retrieved successfully")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @GetMapping("/analytics")
    @PreAuthorize("hasAnyRole('ANALYTICS_ROLE')")
    fun getVehiclesAnalytics(): List<AnalyticsDTO> {
        return vehicleService.getVehiclesAnalytics()
    }

    @Operation(
        summary = "Get a vehicle by ID",
        description = "Retrieve vehicle details using the vehicle's unique ID"
    )
    @ApiResponse(responseCode = "200", description = "Vehicle retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @GetMapping("/{vehicleId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER', 'TRACKING_SYSTEM')") // Staff, Fleet Managers, and Managers can view specific vehicles
    fun getVehicleById(@PathVariable vehicleId: Long): VehicleDTO? {
        return vehicleService.getVehicleById(vehicleId)
    }

    @Operation(
        summary = "Create a new vehicle",
        description = "Create a new vehicle associated with a car model"
    )
    @ApiResponse(responseCode = "201", description = "Vehicle created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "404", description = "Car model not found")
    @ApiResponse(responseCode = "409", description = "Duplicate VIN or license plate")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @PostMapping("")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('FLEET_MANAGER')") // Only Managers and Fleet Managers can create new vehicles
    fun createVehicle(@RequestBody request: CreateVehicleRequest): VehicleDTO {
        return vehicleService.createVehicle(
            carModelId = request.carModelId,
            licensePlate = request.vehicleLicencePlate,
            vin = request.vin,
            pendingCleaningOrRepairs = request.pendingCleaningOrRepairs,
            kilometresTravelled = request.kilometresTravelled,
        )
    }

    @Operation(
        summary = "Update an existing vehicle",
        description = "Update the details of an existing vehicle using its ID"
    )
    @ApiResponse(responseCode = "200", description = "Vehicle updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @PutMapping("/{vehicleId}")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER')") // Fleet Managers can update vehicles
    fun updateVehicle(
        @PathVariable vehicleId: Long,
        @RequestBody @Valid vehicleDTO: UpdateVehicleDTO
    ): VehicleDTO {
        return vehicleService.updateVehicle(vehicleId, vehicleDTO)
    }

    @Operation(
        summary = "Delete a vehicle",
        description = "Remove a vehicle from the system using its ID"
    )
    @ApiResponse(responseCode = "204", description = "Vehicle deleted successfully")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @DeleteMapping("/{vehicleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('FLEET_MANAGER')") // Only Fleet Managers can delete vehicles
    fun deleteVehicle(@PathVariable vehicleId: Long) {
        vehicleService.deleteVehicle(vehicleId)
    }


    @Operation(
        summary = "Partially update a vehicle using JSON Patch",
        description = "Apply a set of changes to a vehicle's fields using JSON Patch format"
    )
    @ApiResponse(responseCode = "200", description = "Vehicle updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid patch format or data")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @PatchMapping("/{vehicleId}", consumes = ["application/json-patch+json"])
    @PreAuthorize("hasAnyRole('FLEET_MANAGER')") // Only Fleet Managers can patch vehicles
    fun patchVehicle(
        @PathVariable vehicleId: Long,
        @RequestBody patch: JsonPatch
    ): VehicleDTO {
        return vehicleService.updatePatchedVehicle(vehicleId, patch)
    }

    @Operation(
        summary = "Get vehicle notes",
        description = "Retrieve notes associated with a specific vehicle, optionally filtered by author and date range"
    )
    @ApiResponse(responseCode = "200", description = "Notes retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @GetMapping("/{vehicleId}/notes")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER')") // Managers, Staff, and Fleet Managers can view notes
    fun getNotes(
        @PathVariable vehicleId: Long,
        @RequestParam(required = false) author: String?,
        @RequestParam(required = false) from: LocalDateTime?,
        @RequestParam(required = false) to: LocalDateTime?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "ASC") sortDirection: String
    ): List<NoteDTO> {
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.valueOf(sortDirection), sortBy))
        return noteService.getFilteredNotes(vehicleId, author, from, to, pageable)
    }



    @Operation(
        summary = "Add a note to a vehicle",
        description = "Create a new note associated with a vehicle"
    )
    @ApiResponse(responseCode = "201", description = "Note created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @PostMapping("/{vehicleId}/notes")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER')") // Managers, Staff, and Fleet Managers can add notes
    fun addNote(
        @PathVariable vehicleId: Long,
        @RequestBody @Valid noteDTO: CreateNoteDTO
    ): ResponseEntity<NoteDTO> {
        val createdNote = noteService.createNote(vehicleId, noteDTO)
        val location = "/api/v1/vehicles/$vehicleId/notes/${createdNote.id}"
        return ResponseEntity.status(HttpStatus.CREATED)
            .header("Location", location)
            .body(createdNote)
    }



    @Operation(
        summary = "Get available vehicles",
        description = "Search for available vehicles in a specific time period"
    )
    @ApiResponse(responseCode = "200", description = "Available vehicles retrieved successfully")
    @ApiResponse(responseCode = "400", description = "Invalid date or parameters")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @GetMapping("/available")
    // This endpoint is public for all users to search for available vehicles (as defined in SecurityConfig)
    fun getAvailableVehicles(
        @RequestParam startDate: LocalDateTime,
        @RequestParam endDate: LocalDateTime,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "ASC") sortDirection: String,
        @RequestParam(defaultValue = "licensePlate") sortBy: String
    ): List<VehicleDTO> {
        return vehicleService.getAvailableVehicles(page, size, sortBy, sortDirection, startDate, endDate)
    }
}