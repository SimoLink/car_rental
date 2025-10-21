package polito.wa2.reservationservice.analytic

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AnalyticService(private val analyticRepository: AnalyticRepository) {
    private val logger= LoggerFactory.getLogger(javaClass)

    @Transactional
    fun createAnalyticEvent(analyticEntity: AnalyticEntity) {
        val cdcOptimization= analyticRepository.save(analyticEntity)
        logger.info("Created new analytic event from Reservation Service")

        analyticRepository.delete(cdcOptimization)
        logger.info("Deleted analytic event from Reservation Service")
    }
}