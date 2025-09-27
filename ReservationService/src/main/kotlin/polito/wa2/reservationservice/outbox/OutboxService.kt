package polito.wa2.reservationservice.outbox

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional


@Service
class OutboxService(
    private val outboxRepository: OutboxRepository
) {
    private val logger = LoggerFactory.getLogger(OutboxService::class.java)


    @Transactional
    fun createOutboxEvent(
        aggregateType: String,
        aggregateId: String,
        payload: String,
        type: String,
    ) {

        val outboxEvent = OutboxEntity(
            aggregateType = aggregateType,
            aggregateId = aggregateId,
            payload = payload,
            type = type,
        )

        val cdcOptimization = outboxRepository.save(outboxEvent)

        logger.info(
            "createOutboxEvent: Received aggregateType='{}', aggregateId='{}', type='{}'",
            aggregateType,
            aggregateId,
            type
        )

        outboxRepository.delete(cdcOptimization)
        logger.info("Deleted outbox event from Reservation Service")
    }

}
