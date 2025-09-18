package polito.wa2.reservationservice.services

import jakarta.validation.Valid
import polito.wa2.reservationservice.dto.CarModelDTO

interface CarModelService {
    fun getAllCarsModel(
        page: Int, size: Int, sort: String, brand: String, model: String, segment: String,
        engineType: String, transmissionType: String, minCostPerDay: Double, maxCostPerDay: Double
    ): List<CarModelDTO>
    fun getCarModelById(carModelId: Long): CarModelDTO
    fun addCarModel(@Valid carModelDTO: CarModelDTO): Long
    fun updateCarModel(carModelId: Long, @Valid carModelDTO: CarModelDTO): CarModelDTO
    fun deleteCarModel(carModelId: Long)
}