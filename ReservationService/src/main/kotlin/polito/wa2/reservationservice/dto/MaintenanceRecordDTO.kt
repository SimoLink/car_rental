package polito.wa2.reservationservice.dto

import polito.wa2.reservationservice.entities.MaintenanceRecord
import java.time.LocalDate
import java.time.LocalDateTime

data class MaintenanceRecordDTO(
    val maintenanceId: Long,
    val defectDescription: String?,
    val maintenanceDescription: String?,
    val serviceDate: LocalDateTime,
    val endServiceDate: LocalDateTime?
)

fun MaintenanceRecord.toDTO() = MaintenanceRecordDTO(
    maintenanceId = this.maintenanceId,
    defectDescription = this.defectDescription,
    maintenanceDescription = this.maintenanceDescription,
    serviceDate = this.serviceDate,
    endServiceDate = this.endServiceDate
)
