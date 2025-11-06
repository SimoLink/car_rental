package it.polito.wa2.analyticsreportingservice.repositories

import it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO
import it.polito.wa2.analyticsreportingservice.dto.VehicleUsageDTO
import it.polito.wa2.analyticsreportingservice.entities.AnalyticsReportingEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.Duration
import java.time.LocalDateTime

@Repository
interface AnalyticsReportingRepository: JpaRepository<AnalyticsReportingEntity, Long>,
    JpaSpecificationExecutor<AnalyticsReportingEntity> {
    fun findByReservationId(reservationId: Long): AnalyticsReportingEntity?

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO(
            a.carModel,(COUNT(a) * 1.0) / total.totalCount,
            COUNT(a)
        )
        FROM AnalyticsReportingEntity a, 
            (SELECT COUNT(b) as totalCount FROM AnalyticsReportingEntity b WHERE b.startDate>= :startDate AND b.endDate<=:endDate) total
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate
        GROUP BY a.carModel, total.totalCount
    """)
    fun getCarModelStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO(
            a.brand,(COUNT(a) * 1.0) / total.totalCount,
            COUNT(a)
        )
        FROM AnalyticsReportingEntity a, 
            (SELECT COUNT(b) as totalCount FROM AnalyticsReportingEntity b WHERE b.startDate>= :startDate AND b.endDate<=:endDate) total
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate
        GROUP BY a.brand, total.totalCount
    """)
    fun getBrandStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO(
            CONCAT(a.modelYear, ''),(COUNT(a) * 1.0) / total.totalCount,
            COUNT(a)
        )
        FROM AnalyticsReportingEntity a, 
            (SELECT COUNT(b) as totalCount FROM AnalyticsReportingEntity b WHERE b.startDate>= :startDate AND b.endDate<=:endDate) total
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate
        GROUP BY a.modelYear, total.totalCount
    """)
    fun getModelYearStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO(
            a.engineType,(COUNT(a) * 1.0) / total.totalCount,
            COUNT(a)
        )
        FROM AnalyticsReportingEntity a, 
            (SELECT COUNT(b) as totalCount FROM AnalyticsReportingEntity b WHERE b.startDate>= :startDate AND b.endDate<=:endDate) total
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate
        GROUP BY a.engineType, total.totalCount
    """)
    fun getEngineTypeStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO(
            a.transmissionType,(COUNT(a) * 1.0) / total.totalCount,
            COUNT(a)
        )
        FROM AnalyticsReportingEntity a, 
            (SELECT COUNT(b) as totalCount FROM AnalyticsReportingEntity b WHERE b.startDate>= :startDate AND b.endDate<=:endDate) total
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate
        GROUP BY a.transmissionType, total.totalCount
    """)
    fun getTransmissionTypeStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO(
            a.category,(COUNT(a) * 1.0) / total.totalCount,
            COUNT(a)
        )
        FROM AnalyticsReportingEntity a, 
            (SELECT COUNT(b) as totalCount FROM AnalyticsReportingEntity b WHERE b.startDate>= :startDate AND b.endDate<=:endDate) total
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate
        GROUP BY a.category, total.totalCount
    """)
    fun getCategoryStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO(
            a.segment,(COUNT(a) * 1.0) / total.totalCount,
            COUNT(a)
        )
        FROM AnalyticsReportingEntity a, 
            (SELECT COUNT(b) as totalCount FROM AnalyticsReportingEntity b WHERE b.startDate>= :startDate AND b.endDate<=:endDate) total
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate
        GROUP BY a.segment, total.totalCount
    """)
    fun getSegmentStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO(
            a.status,(COUNT(a) * 1.0) / total.totalCount,
            COUNT(a)
        )
        FROM AnalyticsReportingEntity a, 
            (SELECT COUNT(b) as totalCount FROM AnalyticsReportingEntity b WHERE b.startDate>= :startDate AND b.endDate<=:endDate) total
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate
        GROUP BY a.status, total.totalCount
    """)
    fun getStatusStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO(
            "updated",
            (SELECT COUNT(b) as totalCount FROM AnalyticsReportingEntity b WHERE b.startDate>= :startDate AND b.endDate<=:endDate),
            COUNT(a)
        )
        FROM AnalyticsReportingEntity a 
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate AND a.changedCar= true
    """)
    fun getUpdateReservationStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO(
            "returnedDate",
            (SELECT COUNT(b) as totalCount FROM AnalyticsReportingEntity b WHERE b.startDate>= :startDate AND b.endDate<=:endDate AND b.returnDate IS NOT NULL),
            COUNT(a)
        )
        FROM AnalyticsReportingEntity a 
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate AND FUNCTION('DATE', a.endDate) <> FUNCTION('DATE', a.returnDate)
    """)
    fun getReturnDateStatistics(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO(
            a.segment,
            SUM(a.kmDriven),
            COUNT(a)
        )
        FROM AnalyticsReportingEntity a
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate AND a.kmDriven IS NOT NULL
        GROUP BY a.segment
    """)
    fun getKmDrivenBySegment(startDate: LocalDateTime, endDate: LocalDateTime): List<StatisticsDTO>

    @Query("""
        SELECT new it.polito.wa2.analyticsreportingservice.dto.VehicleUsageDTO(
            a.brand,
            a.carModel,
            a.modelYear,
            a.segment,
            a.category,
            a.engineType,
            a.transmissionType,
            a.vin,
            sum(a.returnDate - a.startDate),
            SUM(a.kmDriven),
            COUNT(*)
        )
        FROM AnalyticsReportingEntity a
        WHERE a.startDate>= :startDate AND a.endDate<= :endDate AND a.status= 'USED' AND a.kmDriven IS NOT NULL AND a.returnDate IS NOT NULL
        GROUP BY a.brand, a.carModel, a.modelYear, a.segment, a.category, a.engineType, a.transmissionType, a.vin
    """)
    fun getVehicleUsage(startDate: LocalDateTime, endDate: LocalDateTime): List<VehicleUsageDTO>
}