package polito.wa2.reservationservice.services

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import polito.wa2.reservationservice.dto.CreateMaintenanceRecordDTO
import polito.wa2.reservationservice.dto.MaintenanceRecordDTO
import polito.wa2.reservationservice.entities.MaintenanceRecord
import polito.wa2.reservationservice.entities.enums.VehicleStatus
import polito.wa2.reservationservice.repositories.MaintenanceRecordRepository
import polito.wa2.reservationservice.repositories.VehicleRepository
import java.time.LocalDate
import org.springframework.data.domain.Pageable
import polito.wa2.reservationservice.dto.toDTO
import polito.wa2.reservationservice.repositories.MaintenanceSpecification
import java.time.LocalDateTime

@Service
class MaintenanceService(
    private val maintenanceRepo: MaintenanceRecordRepository,
    private val vehicleRepo: VehicleRepository
) {
    private val logger = LoggerFactory.getLogger(MaintenanceService::class.java)

    fun getFilteredMaintenances(
        vehicleId: Long?,
        from: LocalDateTime?,
        to: LocalDateTime?,
        pageable: Pageable
    ): List<MaintenanceRecordDTO> {

        logger.info("Fetching maintenances with filters")

        if (from != null && to != null && from.isAfter(to)) {
            throw IllegalArgumentException("'from' date cannot be after 'to' date.")
        }

        if (pageable.pageSize > 100) {
            throw IllegalArgumentException("Invalid page size. Must be between 1 and 100.")
        }
        if(vehicleId != null)
            vehicleRepo.findById(vehicleId).orElseThrow {
                NoSuchElementException("Vehicle with id $vehicleId not found")
            }

        val spec = MaintenanceSpecification.buildMaintenanceSpecification(vehicleId, from, to)
        val page = maintenanceRepo.findAll(spec, pageable)

        return page.content.map { it.toDTO() }
    }




    fun createMaintenance(dto: CreateMaintenanceRecordDTO): MaintenanceRecordDTO {
        logger.info("Creating maintenance record for vehicleId=${dto.vehicleId}")

        if (dto.endServiceDate != null && !dto.endServiceDate.isAfter(dto.serviceDate)) {
            throw IllegalArgumentException("End service date must be after service date.")
        }

        if (dto.serviceDate.isBefore(LocalDateTime.now())) {
            throw IllegalArgumentException("Service date cannot be in the past.")
        }

        if(!maintenanceRepo.isCarAvailable(dto.vehicleId,dto.serviceDate,dto.endServiceDate ?: dto.serviceDate)){
            throw IllegalArgumentException("Vehicle is not available for maintenance in the given date range.")
        }

        val vehicle = vehicleRepo.findById(dto.vehicleId).orElseThrow {
            NoSuchElementException("Vehicle with id ${dto.vehicleId} not found")
        }

        val maintenance = MaintenanceRecord(
            vehicle = vehicle,
            defectDescription = dto.defectDescription,
            maintenanceDescription = dto.maintenanceDescription,
            serviceDate = dto.serviceDate,
            endServiceDate = dto.endServiceDate
        )

        logger.info("Saving maintenance record for vehicleId=${dto.vehicleId}")

        vehicle.addMaintenanceRecord(maintenance)
        vehicleRepo.save(vehicle)

        logger.info("Maintenance record created with id=${maintenance.maintenanceId}")
        return maintenance.toDTO()
    }

    fun getMaintenanceById(maintenanceId: Long): MaintenanceRecordDTO {
        logger.info("Fetching maintenanceId=$maintenanceId")


        val maintenance = maintenanceRepo.findById(maintenanceId).orElseThrow {
            NoSuchElementException("Maintenance record with id $maintenanceId not found")
        }

        return maintenance.toDTO()
    }

    fun updateMaintenance(maintenanceId: Long, dto: CreateMaintenanceRecordDTO): MaintenanceRecordDTO {
        logger.info("Updating maintenanceId=$maintenanceId for vehicleId=${dto.vehicleId}")

        if (dto.endServiceDate != null && !dto.endServiceDate.isAfter(dto.serviceDate)) {
            throw IllegalArgumentException("End service date must be after service date.")
        }

        if (dto.serviceDate.isBefore(LocalDateTime.now())) {
            throw IllegalArgumentException("Service date cannot be in the past.")
        }

        if(maintenanceRepo.isCarAvailable(dto.vehicleId,dto.serviceDate,dto.endServiceDate ?: dto.serviceDate)){
            throw IllegalArgumentException("Vehicle is not available for maintenance in the given date range.")
        }

        val vehicle = vehicleRepo.findById(dto.vehicleId).orElseThrow {
            NoSuchElementException("Vehicle with id $dto.vehicleId not found")
        }

        val maintenance = maintenanceRepo.findById(maintenanceId).orElseThrow {
            NoSuchElementException("Maintenance record with id $maintenanceId not found")
        }

        if (maintenance.vehicle.vehicleId != vehicle.vehicleId) {
            throw IllegalArgumentException("Maintenance record does not belong to vehicle $dto.vehicleId")
        }

        maintenance.defectDescription = dto.defectDescription
        maintenance.maintenanceDescription = dto.maintenanceDescription
        maintenance.serviceDate = dto.serviceDate
        maintenance.endServiceDate = dto.endServiceDate

        return maintenanceRepo.save(maintenance).toDTO()
    }

    fun changeVehicleStatus(vehicleId: Long, status: String): String {
        logger.info("Changing status for vehicleId=$vehicleId")

        val vehicle = vehicleRepo.findById(vehicleId).orElseThrow {
            NoSuchElementException("Vehicle with id $vehicleId not found")
        }

        vehicle.status = VehicleStatus.valueOf(status)
        vehicleRepo.save(vehicle)

        return "Vehicle status changed"
    }

}
