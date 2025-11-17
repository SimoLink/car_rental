package polito.wa2.reservationservice.repositories

import org.springframework.data.jpa.domain.Specification
import polito.wa2.reservationservice.entities.Reservation
import java.time.LocalDateTime
import jakarta.persistence.criteria.Predicate
import polito.wa2.reservationservice.entities.Vehicle

object ReservationSpecification {
    fun buildReservationSpecification(
        userId: String?,
        vehicleId: Long?,
        startDate: LocalDateTime?,
        endDate: LocalDateTime?
    ): Specification<Reservation> {
        return Specification { root, query, cb ->
            val predicates = mutableListOf<Predicate>()

            userId?.let {
                predicates.add(cb.equal(root.get<String>("userId"), it))
            }

            vehicleId?.let {
                predicates.add(cb.equal(root.get<Vehicle>("vehicle").get<Long>("id"), it))
            }

            startDate?.let {
                predicates.add(cb.greaterThanOrEqualTo(root.get<LocalDateTime>("startDate"), it))
            }

            endDate?.let {
                predicates.add(cb.lessThanOrEqualTo(root.get<LocalDateTime>("endDate"), it))
            }

            if (predicates.isEmpty()) cb.conjunction()
            else cb.and(*predicates.toTypedArray())
        }
    }
}