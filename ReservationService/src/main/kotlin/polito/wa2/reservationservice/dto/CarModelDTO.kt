package polito.wa2.reservationservice.dto

import jakarta.validation.constraints.NotBlank
import polito.wa2.reservationservice.entities.CarModel
import polito.wa2.reservationservice.entities.enums.EngineType
import polito.wa2.reservationservice.entities.enums.TransmissionType
import polito.wa2.reservationservice.entities.enums.Drivetrain

import jakarta.validation.constraints.*

data class CarModelDTO(
    @field: Min(value = 0, message = "Car model ID must be greater than or equal to 0")
    val carModelId: Long,

    @field: NotBlank(message = "Brand cannot be blank")
    val brand: String,
    @field: NotBlank(message = "Model cannot be blank")
    val model: String,

    @field: Min(value = 1886, message = "Model year must be greater than or equal to 1886")
    val modelYear: Int,

    @field: NotBlank(message = "Segment cannot be blank")
    val segment: String,

    @field: Min(value = 1, message = "Number of doors must be at least 1")
    val numberOfDoors: Int,
    @field: Min(value = 1, message = "Seating capacity must be at least 1")
    val seatingCapacity: Int,
    @field: Min(value = 0, message = "Luggage capacity must be non-negative")
    val luggageCapacity: Int,

    @field: NotBlank(message = "Category cannot be blank")
    val category: String,

    @field: NotNull(message = "Engine type cannot be null")
    val engineType: EngineType,
    @field: NotNull(message = "Transmission type cannot be null")
    val transmissionType: TransmissionType,
    @field: NotNull(message = "Drivetrain cannot be null")
    val drivetrain: Drivetrain,

    @field: Min(value = 0, message = "Motor displacement must be non-negative")
    val motorDisplacement: Int,
    val airConditioning: Boolean,
    val infotainmentOptions: List<String>,
    val safetyFeatures: List<String>,

    @field: DecimalMin(value = "0.0", inclusive = false, message = "Cost per day must be greater than 0")
    val costPerDay: Double
)

fun CarModel.toDTO()= CarModelDTO(
    this.id, this.brand, this.model,this.modelYear, this.segment,
    this.numberOfDoors, this.seatingCapacity, this.luggageCapacity, this.category,
    EngineType.valueOf(this.engineType), TransmissionType.valueOf(this.transmissionType), Drivetrain.valueOf(this.drivetrain),
    this.motorDisplacement, this.airConditioning, this.infotainmentOptions, this.safetyFeatures, this.costPerDay
)

fun CarModelDTO.toEntity()= CarModel(
    this.carModelId, this.brand, this.model,this.modelYear, this.segment,
    this.numberOfDoors, this.seatingCapacity, this.luggageCapacity, this.category,
    this.engineType.name, this.transmissionType.name, this.drivetrain.name, this.motorDisplacement,
    this.airConditioning, this.infotainmentOptions, this.safetyFeatures, this.costPerDay
)