package polito.wa2.reservationservice.repositories

import jakarta.persistence.criteria.Predicate
import org.springframework.data.jpa.domain.Specification
import polito.wa2.reservationservice.entities.Note
import java.time.LocalDateTime

object NoteSpecification {
    fun buildNoteSpecification(
        vehicleId: Long,
        author: String?,
        from: LocalDateTime?,
        to: LocalDateTime?
    ): Specification<Note> {
        return Specification { root, _, cb ->
            val predicates = mutableListOf<Predicate>()

            predicates.add(cb.equal(root.get<Any>("vehicle").get<Long>("vehicleId"), vehicleId))

            author?.let {
                predicates.add(cb.equal(root.get<String>("author"), it))
            }

            from?.let {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), it))
            }

            to?.let {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), it))
            }

            if (predicates.isEmpty()) cb.conjunction()
            else cb.and(*predicates.toTypedArray())
        }
    }
}
