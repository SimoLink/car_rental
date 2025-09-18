package polito.wa2.reservationservice.dto

import polito.wa2.reservationservice.entities.MaintenanceRecord
import java.time.LocalDate

data class MaintenanceRecordDTO(
    val maintenanceId: Long,
    val defectDescription: String?,
    val maintenanceDescription: String?,
    val serviceDate: LocalDate,
    val nextServiceDate: LocalDate?
)

fun MaintenanceRecord.toDTO() = MaintenanceRecordDTO(
    maintenanceId = this.maintenanceId,
    defectDescription = this.defectDescription,
    maintenanceDescription = this.maintenanceDescription,
    serviceDate = this.serviceDate,
    nextServiceDate = this.nextServiceDate
)
