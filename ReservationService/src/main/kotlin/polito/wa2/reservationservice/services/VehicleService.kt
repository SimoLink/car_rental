package polito.wa2.reservationservice.services

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.github.fge.jsonpatch.JsonPatch
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import polito.wa2.reservationservice.controllers.DuplicateLicensePlate
import polito.wa2.reservationservice.controllers.DuplicateVIN
import polito.wa2.reservationservice.controllers.VehicleController
import polito.wa2.reservationservice.dto.UpdateVehicleDTO
import polito.wa2.reservationservice.dto.VehicleDTO
import polito.wa2.reservationservice.dto.toDTO
import polito.wa2.reservationservice.dto.toEntity
import polito.wa2.reservationservice.entities.Vehicle
import polito.wa2.reservationservice.entities.enums.VehicleStatus
import polito.wa2.reservationservice.externals.AnalyticsDTO
import polito.wa2.reservationservice.externals.toAnalyticsDTO
import polito.wa2.reservationservice.repositories.CarModelRepository
import polito.wa2.reservationservice.repositories.ReservationRepository
import polito.wa2.reservationservice.repositories.VehicleRepository
import polito.wa2.reservationservice.repositories.VehicleSpecification
import java.time.LocalDateTime


@Service
@Transactional
class VehicleService(
    private val vehicleRepo: VehicleRepository,
    private val carModelRepo: CarModelRepository,
    private val reservationRepo: ReservationRepository,
) {
    private val logger = LoggerFactory.getLogger(VehicleController::class.java)
    fun getAllVehicles(
        pageable: Pageable,
        status: String?,
        carModelId: Long?,
        pendingCleaningOrRepairs: Boolean?
    ): List<VehicleDTO> {
        val vehicleStatus = status?.let {
            runCatching { VehicleStatus.valueOf(it.uppercase()) }.getOrNull()
        }

        val spec = VehicleSpecification.buildVehicleSpecification(vehicleStatus, carModelId, pendingCleaningOrRepairs)

        val vehiclesPage = vehicleRepo.findAll(spec, pageable)

        println("Total vehicles found: ${vehiclesPage.totalElements}")

        return vehiclesPage.content.map { it.toDTO() }
    }

    fun getVehiclesAnalytics(): List<AnalyticsDTO> {
        val vehicles = vehicleRepo.findAll()
        return vehicles.map { it.toAnalyticsDTO() }
    }


    fun getVehicleById(vehicleId: Long): VehicleDTO? {
        return (vehicleRepo.findByIdOrNull(vehicleId)
            ?: throw NoSuchElementException("Vehicle with id $vehicleId not found")
                ).toDTO()
    }

    fun createVehicle(carModelId: Long, licensePlate: String, vin:String, pendingCleaningOrRepairs: Boolean?, kilometresTravelled: Int?): VehicleDTO {
        if (vehicleRepo.existsVehiclesByLicensePlate(licensePlate)) {
            throw DuplicateLicensePlate("Vehicle with license plate $licensePlate already exists")
        }
        if (vehicleRepo.existsVehiclesByVin(vin)) {
            throw DuplicateVIN("Vehicle with vin $vin already exists")
        }

        val carModel = carModelRepo.findByIdOrNull(carModelId)
            ?: throw NoSuchElementException("Car model with id $carModelId not found")

        if (kilometresTravelled!= null && kilometresTravelled < 0) {
            throw IllegalArgumentException("Kilometres travelled cannot be negative")
        }

        val vehicle = Vehicle(
            licensePlate = licensePlate,
            vin = vin ,
            status = VehicleStatus.AVAILABLE,
            kilometresTravelled = kilometresTravelled?:0,
            pendingCleaningOrRepairs = pendingCleaningOrRepairs?:false,
            carModel = carModel
        )
        val vehicleSaved = vehicleRepo.save(vehicle).toDTO()
        logger.info("Created new vehicle with license plate ${vehicleSaved.licensePlate}")
        return vehicleSaved
    }


    fun updateVehicle(vehicleId: Long, vehicleDTO: UpdateVehicleDTO): VehicleDTO {
        val vehicle = vehicleRepo.findByIdOrNull(vehicleId)
            ?: throw NoSuchElementException("Vehicle with id $vehicleId not found")

        vehicle.status = vehicleDTO.status ?: vehicle.status
        vehicle.kilometresTravelled = vehicleDTO.kilometresTravelled ?: vehicle.kilometresTravelled
        vehicle.pendingCleaningOrRepairs = vehicleDTO.pendingCleaningOrRepairs ?: vehicle.pendingCleaningOrRepairs

        val saved = vehicleRepo.save(vehicle).toDTO()

        return saved
    }

    fun deleteVehicle(vehicleId: Long) {
        if (vehicleRepo.findByIdOrNull(vehicleId) == null) {
            throw NoSuchElementException("Vehicle with id $vehicleId not found")
        }
        vehicleRepo.deleteById(vehicleId)
    }

    fun updatePatchedVehicle(vehicleId: Long, patch: JsonPatch): VehicleDTO {
        val vehicleDTO =  (vehicleRepo.findByIdOrNull(vehicleId)
            ?: throw NoSuchElementException("Vehicle with id $vehicleId not found")
                ).toDTO()

        val patchedVehicle = applyPatchToVehicle(patch, vehicleDTO)
        val vehicleSaved = vehicleRepo.save(patchedVehicle.toEntity(carModelRepo)).toDTO()
        logger.info("Patched vehicle with license plate ${vehicleSaved.licensePlate}")
        return vehicleSaved
    }

    fun getAvailableVehicles(
        page: Int,
        size: Int,
        sortBy: String,
        sortDirection: String,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): List<VehicleDTO> {

        if (sortDirection != "ASC" && sortDirection != "DESC") {
            throw IllegalArgumentException("Invalid sort direction: $sortDirection. Allowed values are 'ASC' or 'DESC'.")
        }
        val list = listOf("licensePlate","vin", "status", "kilometresTravelled", "pendingCleaningOrRepairs")
        if (!list.contains(sortBy)) {
            throw IllegalArgumentException("Invalid sort field: $sortBy.")
        }
        if (page < 0 || size <= 0) {
            throw IllegalArgumentException("Page must be greater than or equal to 0 and size must be greater than 0")
        }
        if(startDate > endDate) {
            throw IllegalArgumentException("Start date must be before end date")
        }

        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.valueOf(sortDirection), sortBy))
        val vehicles = reservationRepo.findAvailableVehicle(startDate, endDate, pageable)
        return vehicles.map { it.toDTO() }
    }

    @Autowired
    lateinit var objectMapper: ObjectMapper

    fun applyPatchToVehicle(patch: JsonPatch, targetVehicle: VehicleDTO): VehicleDTO {
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
        val targetNode = objectMapper.convertValue(targetVehicle, JsonNode::class.java)
        val patchedNode = patch.apply(targetNode)
        return objectMapper.treeToValue(patchedNode, targetVehicle::class.java)
    }
}
