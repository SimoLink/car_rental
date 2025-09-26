package it.polito.wa2.apigateway.outbox

import org.springframework.stereotype.Service
import org.slf4j.LoggerFactory
import org.springframework.transaction.annotation.Transactional

@Service
open class OutboxService(private val outboxRepository: OutboxRepository) {

    private val logger = LoggerFactory.getLogger(javaClass)

    @Transactional
    open fun createOutboxEvent(userId: String, userName: String) {
        val outboxEvent = OutboxEntity(userId = userId, userName = userName)

        val cdcOptimization= outboxRepository.save(outboxEvent)
        logger.info("Created new outbox event from API Gateway")

        outboxRepository.delete(cdcOptimization)
        logger.info("Deleted outbox event from API Gateway")
    }
}