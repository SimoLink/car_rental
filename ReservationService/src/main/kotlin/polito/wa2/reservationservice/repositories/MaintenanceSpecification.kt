package polito.wa2.reservationservice.repositories

import jakarta.persistence.criteria.Predicate
import org.springframework.data.jpa.domain.Specification
import polito.wa2.reservationservice.entities.MaintenanceRecord
import java.time.LocalDate
import java.time.LocalDateTime

object MaintenanceSpecification {
    fun buildMaintenanceSpecification(
        vehicleId: Long?,
        from: LocalDateTime?,
        to: LocalDateTime?
    ): Specification<MaintenanceRecord> {
        return Specification { root, _, cb ->
            val predicates = mutableListOf<Predicate>()
            vehicleId?.let {
                predicates.add(cb.equal(root.get<Any>("vehicle").get<Long>("vehicleId"), vehicleId))
            }


            from?.let {
                predicates.add(cb.greaterThanOrEqualTo(root.get("serviceDate"), it))
            }

            to?.let {
                predicates.add(cb.lessThanOrEqualTo(root.get("serviceDate"), it))
            }

            if (predicates.isEmpty()) cb.conjunction()
            else cb.and(*predicates.toTypedArray())
        }
    }
}
