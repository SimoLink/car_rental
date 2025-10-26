package it.polito.wa2.analyticsreportingservice.repositories

import it.polito.wa2.analyticsreportingservice.entities.AnalyticsReportingEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

@Repository
interface AnalyticsReportingRepository: JpaRepository<AnalyticsReportingEntity, Long>,
    JpaSpecificationExecutor<AnalyticsReportingEntity> {
    fun findByReservationId(reservationId: Long): AnalyticsReportingEntity?
}