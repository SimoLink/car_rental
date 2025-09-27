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

@Service
class MaintenanceService(
    private val maintenanceRepo: MaintenanceRecordRepository,
    private val vehicleRepo: VehicleRepository
) {
    private val logger = LoggerFactory.getLogger(MaintenanceService::class.java)

    fun getFilteredMaintenances(
        vehicleId: Long,
        from: LocalDate?,
        to: LocalDate?,
        pageable: Pageable
    ): List<MaintenanceRecordDTO> {

        logger.info("Fetching maintenances with filters for vehicleId=$vehicleId")

        if (from != null && to != null && from.isAfter(to)) {
            throw IllegalArgumentException("'from' date cannot be after 'to' date.")
        }

        if (pageable.pageSize > 100) {
            throw IllegalArgumentException("Invalid page size. Must be between 1 and 100.")
        }

        vehicleRepo.findById(vehicleId).orElseThrow {
            NoSuchElementException("Vehicle with id $vehicleId not found")
        }

        val spec = MaintenanceSpecification.buildMaintenanceSpecification(vehicleId, from, to)
        val page = maintenanceRepo.findAll(spec, pageable)

        return page.content.map { it.toDTO() }
    }




    fun createMaintenance(vehicleId: Long, dto: CreateMaintenanceRecordDTO): MaintenanceRecordDTO {
        logger.info("Creating maintenance record for vehicleId=$vehicleId")

        if (dto.endServiceDate != null && !dto.endServiceDate.isAfter(dto.serviceDate)) {
            throw IllegalArgumentException("End service date must be after service date.")
        }

        if (dto.serviceDate.isBefore(LocalDate.now())) {
            throw IllegalArgumentException("Service date cannot be in the past.")
        }

        if(maintenanceRepo.isCarAvailable(vehicleId,dto.serviceDate,dto.endServiceDate ?: dto.serviceDate)){
            throw IllegalArgumentException("Vehicle is not available for maintenance in the given date range.")
        }

        val vehicle = vehicleRepo.findById(vehicleId).orElseThrow {
            NoSuchElementException("Vehicle with id $vehicleId not found")
        }

        if (vehicle.status != VehicleStatus.UNDER_MAINTENANCE) {
            vehicle.status = VehicleStatus.UNDER_MAINTENANCE
        }

        val maintenance = MaintenanceRecord(
            vehicle = vehicle,
            defectDescription = dto.defectDescription,
            maintenanceDescription = dto.maintenanceDescription,
            serviceDate = dto.serviceDate,
            endServiceDate = dto.endServiceDate
        )

        vehicle.addMaintenanceRecord(maintenance)
        vehicleRepo.save(vehicle)

        logger.info("Maintenance record created with id=${maintenance.maintenanceId}")
        return maintenance.toDTO()
    }

    fun getMaintenanceById(vehicleId: Long, maintenanceId: Long): MaintenanceRecordDTO {
        logger.info("Fetching maintenanceId=$maintenanceId for vehicleId=$vehicleId")

        val vehicle = vehicleRepo.findById(vehicleId).orElseThrow {
            NoSuchElementException("Vehicle with id $vehicleId not found")
        }

        val maintenance = maintenanceRepo.findById(maintenanceId).orElseThrow {
            NoSuchElementException("Maintenance record with id $maintenanceId not found")
        }

        if (maintenance.vehicle.vehicleId != vehicle.vehicleId) {
            throw IllegalArgumentException("Maintenance record does not belong to vehicle $vehicleId")
        }

        return maintenance.toDTO()
    }

    fun updateMaintenance(vehicleId: Long, maintenanceId: Long, dto: CreateMaintenanceRecordDTO): MaintenanceRecordDTO {
        logger.info("Updating maintenanceId=$maintenanceId for vehicleId=$vehicleId")

        if (dto.endServiceDate != null && !dto.endServiceDate.isAfter(dto.serviceDate)) {
            throw IllegalArgumentException("End service date must be after service date.")
        }

        if (dto.serviceDate.isBefore(LocalDate.now())) {
            throw IllegalArgumentException("Service date cannot be in the past.")
        }

        if(maintenanceRepo.isCarAvailable(vehicleId,dto.serviceDate,dto.endServiceDate ?: dto.serviceDate)){
            throw IllegalArgumentException("Vehicle is not available for maintenance in the given date range.")
        }

        val vehicle = vehicleRepo.findById(vehicleId).orElseThrow {
            NoSuchElementException("Vehicle with id $vehicleId not found")
        }

        val maintenance = maintenanceRepo.findById(maintenanceId).orElseThrow {
            NoSuchElementException("Maintenance record with id $maintenanceId not found")
        }

        if (maintenance.vehicle.vehicleId != vehicle.vehicleId) {
            throw IllegalArgumentException("Maintenance record does not belong to vehicle $vehicleId")
        }

        maintenance.defectDescription = dto.defectDescription
        maintenance.maintenanceDescription = dto.maintenanceDescription
        maintenance.serviceDate = dto.serviceDate
        maintenance.endServiceDate = dto.endServiceDate

        return maintenanceRepo.save(maintenance).toDTO()
    }

}
