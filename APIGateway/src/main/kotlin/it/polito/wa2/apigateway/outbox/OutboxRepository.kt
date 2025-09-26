package it.polito.wa2.apigateway.outbox

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface OutboxRepository: JpaRepository<OutboxEntity, Long> {
}