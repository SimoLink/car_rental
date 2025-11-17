package polito.wa2.reservationservice.repositories

import org.springframework.cglib.core.Local
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import polito.wa2.reservationservice.entities.MaintenanceRecord
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
interface MaintenanceRecordRepository : JpaRepository<MaintenanceRecord, Long>, JpaSpecificationExecutor<MaintenanceRecord>{
    @Query("""
        SELECT CASE WHEN COUNT(m) = 0 THEN true ELSE false END
        FROM MaintenanceRecord m
        WHERE m.vehicle.vehicleId = :vehicleId
        AND m.serviceDate < :to
        AND m.endServiceDate > :from
    """)
    fun isCarAvailable(
        vehicleId: Long,
        from: LocalDateTime,
        to: LocalDateTime
    ): Boolean
}
