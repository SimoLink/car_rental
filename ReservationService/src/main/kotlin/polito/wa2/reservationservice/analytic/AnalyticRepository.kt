package polito.wa2.reservationservice.analytic

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AnalyticRepository: JpaRepository<AnalyticEntity, Long> {
}