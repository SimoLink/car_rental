package polito.wa2.paymentservice.outbox

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class OutboxService(
    private val outboxRepository: OutboxRepository
) {
    private val logger= LoggerFactory.getLogger(javaClass)

    @Transactional
    fun createOutboxEvent(
        aggregateType: String,
        aggregateId: String,
        payload: String,
        type: String,
    ){
        val outboxEvent = OutboxEntity(
            aggregateType = aggregateType,
            aggregateId = aggregateId,
            payload = payload,
            type = type,
        )
        val cdcOptimization = outboxRepository.save(outboxEvent)
        logger.info("Created outbox event for Reservation listener")

        outboxRepository.delete(cdcOptimization)
        logger.info("Deleted outbox event from Payment Service")
    }
}