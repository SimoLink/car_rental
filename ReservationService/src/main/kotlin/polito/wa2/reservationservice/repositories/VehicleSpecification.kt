package polito.wa2.reservationservice.repositories

import jakarta.persistence.criteria.Predicate
import org.springframework.data.jpa.domain.Specification
import polito.wa2.reservationservice.entities.Vehicle
import polito.wa2.reservationservice.entities.enums.VehicleStatus

object VehicleSpecification {
    fun buildVehicleSpecification(
        status: VehicleStatus?,
        carModelId: Long?,
        pendingCleaningOrRepairs: Boolean?
    ): Specification<Vehicle> {
        return Specification { root, query, cb ->
            val predicates = mutableListOf<Predicate>()

            status?.let {
                predicates.add(cb.equal(root.get<VehicleStatus>("status"), it))
            }

            carModelId?.let {
                predicates.add(cb.equal(root.get<Vehicle>("carModel").get<Long>("id"), it))
            }

            pendingCleaningOrRepairs?.let {
                predicates.add(cb.equal(root.get<Boolean>("pendingCleaningOrRepairs"), it))
            }

            if (predicates.isEmpty()) cb.conjunction()
            else cb.and(*predicates.toTypedArray())
        }
    }
}
