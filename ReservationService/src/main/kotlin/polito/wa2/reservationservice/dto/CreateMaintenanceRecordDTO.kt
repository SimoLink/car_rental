package polito.wa2.reservationservice.dto

import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class CreateMaintenanceRecordDTO(
    @field:NotNull
    val vehicleId: Long,
    val defectDescription: String?,
    val maintenanceDescription: String?,
    @field:NotNull
    val serviceDate: LocalDate,
    val endServiceDate: LocalDate?
)
