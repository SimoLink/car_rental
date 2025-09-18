package polito.wa2.reservationservice.dto

import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class CreateMaintenanceRecordDTO(
    val defectDescription: String?,
    val maintenanceDescription: String?,
    @field:NotNull
    val serviceDate: LocalDate,
    val nextServiceDate: LocalDate?
)
