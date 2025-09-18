package polito.wa2.reservationservice.outbox

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface OutboxRepository: JpaRepository<OutboxEntity, Long> {
    fun findByAggregateId(aggregateIdValue: String): List<OutboxEntity> // <-- Cambia QUESTO nel tuo codice sorgente
}