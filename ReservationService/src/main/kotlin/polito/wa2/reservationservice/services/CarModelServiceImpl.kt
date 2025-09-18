package polito.wa2.reservationservice.services

import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import polito.wa2.reservationservice.dto.CarModelDTO
import polito.wa2.reservationservice.dto.toDTO
import polito.wa2.reservationservice.repositories.CarModelRepository
import org.springframework.data.domain.PageRequest
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import polito.wa2.reservationservice.dto.toEntity
import org.springframework.data.domain.Sort
import polito.wa2.reservationservice.controllers.CarModelNotFound
import polito.wa2.reservationservice.controllers.DuplicateCarModel
import polito.wa2.reservationservice.repositories.VehicleRepository


@Service
@Transactional
@Validated
class CarModelServiceImpl(private val carModelRepository: CarModelRepository, private val vehicleRepository: VehicleRepository): CarModelService{
    private val logger= LoggerFactory.getLogger(javaClass)

    override fun getAllCarsModel(
        page: Int, size: Int, sort: String, brand: String,
        model: String, segment: String, engineType: String,
        transmissionType: String, minCostPerDay: Double, maxCostPerDay: Double
    ): List<CarModelDTO>{
        if(page < 0 || size <= 0) {
            throw IllegalArgumentException("Page must be greater than or equal to 0 and size must be greater than 0")
        }

        val (column, order) = sort.split(",")

        val sortDirection = when {
            order.equals("asc", ignoreCase = true) -> Sort.Direction.ASC
            order.equals("desc", ignoreCase = true) -> Sort.Direction.DESC
            else -> throw IllegalArgumentException("Invalid sort order: $order. Allowed values are 'asc' or 'desc'.")
        }

        val validSortFields = listOf("id", "brand", "model", "modelYear", "segment",
            "numberOfDoors", "seatingCapacity", "luggageCapacity", "category",
            "engineType", "transmissionType", "drivetrain", "motorDisplacement",
            "airConditioning", "infotainmentOptions", "safetyFeatures", "costPerDay"
        )

        if(!validSortFields.contains(column)){
            throw IllegalArgumentException("Invalid sort field: $column.")
        }

        if(minCostPerDay != -1.0 && maxCostPerDay != -1.0 && (minCostPerDay< 0 || minCostPerDay > maxCostPerDay) ) {
            throw IllegalArgumentException("Invalid cost per day range: minCostPerDay must be greater than or equal to 0 and less than or equal to maxCostPerDay")
        }

        val colSort = Sort.by(sortDirection, column)
        val pageable = PageRequest.of(page, size, colSort)

        val carModels = carModelRepository.findAllWithFilters(brand, model, segment, engineType, transmissionType, minCostPerDay, maxCostPerDay, pageable)
        return carModels.content.map { it.toDTO() }
    }

    override fun getCarModelById(carModelId: Long): CarModelDTO {
        val car= carModelRepository.findByIdOrNull(carModelId) ?: throw CarModelNotFound("Car model with id: $carModelId not found")
        return car.toDTO();
    }

    override fun addCarModel(@Valid carModelDTO: CarModelDTO): Long {
        existsCarModel(carModelDTO)
        val newValue = carModelDTO.copy(carModelId = 0)
        val res= carModelRepository.save(newValue.toEntity()).toDTO()
        logger.info("Car model created: $res")
        return res.carModelId
    }

    override fun updateCarModel(carModelId: Long, carModelDTO: CarModelDTO): CarModelDTO {
        if(carModelDTO.carModelId!= carModelId){
            throw IllegalArgumentException("Car model ID mismatch")
        }

        val car= (carModelRepository.findByIdOrNull(carModelId)
            ?: throw CarModelNotFound("Car model with id: $carModelId not found")).toDTO()

        if(car.model!= carModelDTO.model || car.brand!= carModelDTO.brand){
            existsCarModel(carModelDTO)
        }

        val res= carModelRepository.save(carModelDTO.toEntity()).toDTO()
        logger.info("Car model updated: $res")
        return res
    }

    override fun deleteCarModel(carModelId: Long) {
        val car= carModelRepository.findByIdOrNull(carModelId) ?: throw CarModelNotFound("Car model with id: $carModelId not found")
        vehicleRepository.deleteVehiclesByCarModel_Id(carModelId)
        logger.info("All vehicles with car model id: $carModelId deleted")

        carModelRepository.delete(car)
        logger.info("Car model with Id correctly deleted: $carModelId")

    }

    fun existsCarModel(carModelDTO: CarModelDTO) {
        if ( carModelRepository.findCarModelByModelAndBrand(carModelDTO.model, carModelDTO.brand) != null){
            throw DuplicateCarModel("Car model with model: ${carModelDTO.model} and brand: ${carModelDTO.brand} already exists")
        }
    }

}
