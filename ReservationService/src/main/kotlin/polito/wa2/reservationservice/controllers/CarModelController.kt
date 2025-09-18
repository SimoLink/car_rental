package polito.wa2.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import polito.wa2.reservationservice.dto.CarModelDTO
import polito.wa2.reservationservice.services.CarModelService
import java.net.URI
import org.springframework.security.access.prepost.PreAuthorize // Import for @PreAuthorize

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Car Models", description = "Car model catalog management API")
class CarModelController(private val carModelService: CarModelService) {

    @Operation(
        summary = "Get all car models",
        description = "Retrieve all car models, with optional filtering and sorting parameters"
    )
    @ApiResponse(responseCode = "200", description = "Car models retrieved successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request parameters")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @GetMapping("/models")
    // This endpoint is public for all users to browse car models (as defined in SecurityConfig)
    fun getAllCarModels(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "id,asc") sort: String,
        @RequestParam(defaultValue = "") brand: String,
        @RequestParam(defaultValue = "") model: String,
        @RequestParam(defaultValue = "") segment: String,
        @RequestParam(defaultValue = "") engineType: String,
        @RequestParam(defaultValue = "") transmissionType: String,
        @RequestParam(defaultValue = "-1.0") minCostPerDay: Double,
        @RequestParam(defaultValue = "-1.0") maxCostPerDay: Double
    ): List<CarModelDTO> {
        return carModelService.getAllCarsModel(
            page, size, sort, brand, model, segment,
            engineType, transmissionType, minCostPerDay, maxCostPerDay
        )
    }

    @Operation(
        summary = "Get car model by ID",
        description = "Retrieve a specific car model using its unique ID"
    )
    @ApiResponse(responseCode = "200", description = "Car model retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Car model not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @GetMapping("/models/{carModelId}")
    // This endpoint is public for all users to browse car models (as defined in SecurityConfig)
    fun getCarModel(@PathVariable carModelId: Long): CarModelDTO {
        return carModelService.getCarModelById(carModelId)
    }

    @Operation(
        summary = "Create a new car model",
        description = "Add a new car model to the catalog"
    )
    @ApiResponse(responseCode = "201", description = "Car model created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "409", description = "Duplicate car model")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @PostMapping("/models")
    @PreAuthorize("hasAnyRole('MANAGER', 'FLEET_MANAGER')") // Only Managers, Staff, and Fleet Managers can create car models
    fun createCarModel(@RequestBody carModelDTO: CarModelDTO): ResponseEntity<Long> {
        val newId = carModelService.addCarModel(carModelDTO)
        val location = URI.create("http://localhost:8080/api/v1/models/$newId")
        return ResponseEntity.created(location).body(newId)
    }

    @Operation(
        summary = "Update an existing car model",
        description = "Update the details of an existing car model using its ID"
    )
    @ApiResponse(responseCode = "202", description = "Car model updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "404", description = "Car model not found")
    @ApiResponse(responseCode = "409", description = "Duplicate car model")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @PutMapping("/models/{carModelId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasAnyRole('MANAGER', 'FLEET_MANAGER')") // Only Managers, Staff, and Fleet Managers can update car models
    fun updateCarModel(@PathVariable carModelId: Long, @RequestBody carModelDTO: CarModelDTO): CarModelDTO {
        return carModelService.updateCarModel(carModelId, carModelDTO)
    }

    @Operation(
        summary = "Delete a car model",
        description = "Remove a car model from the catalog by its ID"
    )
    @ApiResponse(responseCode = "204", description = "Car model deleted successfully")
    @ApiResponse(responseCode = "404", description = "Car model not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    @DeleteMapping("/models/{carModelId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('MANAGER', 'FLEET_MANAGER')") // Only Managers, Staff, and Fleet Managers can delete car models
    fun deleteCarModel(@PathVariable carModelId: Long) {
        carModelService.deleteCarModel(carModelId)
    }
}