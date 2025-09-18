package polito.wa2.reservationservice.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import polito.wa2.reservationservice.entities.CarModel
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Page


@Repository
interface CarModelRepository : JpaRepository<CarModel, Long> {
    // methods automatically provided by Spring Data JPA
    // findById, findAll, save, deleteById, deleteAll
    fun findByModel(carModel: String): CarModel?
    fun findCarModelByModelAndBrand(model: String, brand: String): CarModel?

    @Query("""
        SELECT c FROM CarModel c
        WHERE (:brand = '' OR c.brand LIKE %:brand%)
        AND (:model= '' OR c.model LIKE %:model%)
        AND (:segment= '' OR c.segment LIKE %:segment%)
        AND (:engineType= '' OR c.engineType LIKE %:engineType%)
        AND (:transmissionType= '' OR c.transmissionType LIKE %:transmissionType%)
        AND (:minCostPerDay= -1.0 OR c.costPerDay >= :minCostPerDay)
        AND (:maxCostPerDay= -1.0 OR c.costPerDay <= :maxCostPerDay)
    """)
    fun findAllWithFilters(
        brand: String?,
        model: String?,
        segment: String?,
        engineType: String?,
        transmissionType: String?,
        minCostPerDay: Double?,
        maxCostPerDay: Double?,
        pageable: Pageable
    ): Page<CarModel>
}
