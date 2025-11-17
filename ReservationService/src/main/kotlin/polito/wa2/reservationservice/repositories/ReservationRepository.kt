package polito.wa2.reservationservice.repositories

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import polito.wa2.reservationservice.entities.Reservation
import polito.wa2.reservationservice.entities.Vehicle
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Lock
import java.time.LocalDateTime

@Repository
interface ReservationRepository: JpaRepository<Reservation, Long>, JpaSpecificationExecutor<Reservation> {
    @Query("""
    SELECT v FROM Vehicle v WHERE v.vehicleId NOT IN (
        SELECT r.vehicle.vehicleId FROM Reservation r
        WHERE r.startDate < :endDate AND r.endDate > :startDate
    )
    AND v.vehicleId NOT IN (
        SELECT m.vehicle.vehicleId FROM MaintenanceRecord m
        WHERE m.serviceDate < :endDate AND m.endServiceDate > :startDate
    )
""")
    fun findAvailableVehicle(startDate: LocalDateTime,
                             endDate: LocalDateTime,
                             pageable: Pageable
    ): List<Vehicle>

    @Query("""
    SELECT CASE WHEN COUNT(r) = 0 THEN true ELSE false END
    FROM Reservation r
    WHERE r.vehicle.vehicleId = :vehicleId
    AND r.startDate < :endDate
    AND r.endDate > :startDate
    AND r.id <> :reservationId
""")
    fun isCarAvailable(
        vehicleId: Long,
        startDate: LocalDateTime,
        endDate: LocalDateTime,
        reservationId: Long,
    ): Boolean

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT r FROM Reservation r
    WHERE r.id = :reservationId
    """)
    fun lockReservationByReservationId(
        reservationId: Long
    ) : Reservation?

    @Query("""
    SELECT r FROM Reservation r
    WHERE r.id = :id
    AND r.status = 'PENDING_PAYMENT'
    """)
    fun findPendingById(id: Long): Reservation?

    @Query("""
    SELECT r FROM Reservation r
    WHERE r.id = :id
    AND r.status = 'PAYMENT_IN_PROGRESS'
    """)
    fun findInProgressById(id: Long): Reservation?
}