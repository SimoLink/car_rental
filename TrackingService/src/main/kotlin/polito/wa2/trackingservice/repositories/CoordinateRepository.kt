package polito.wa2.trackingservice.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import polito.wa2.trackingservice.entities.Coordinate

@Repository
interface CoordinateRepository: JpaRepository<Coordinate, Long> {
    fun getAllByVehicleId(vehicleId: Long): List<Coordinate>
    fun getAllByReservationId(reservationId: Long): List<Coordinate>

    @Query(
        value = """
            SELECT DISTINCT ON (vehicle_id)
                tracking_id,
                vehicle_id,
                reservation_id,
                latitude,
                longitude,
                timestamp_
            FROM tracking_records
            ORDER BY vehicle_id, timestamp_ DESC
        """,
        nativeQuery = true
    )
    fun getLatestCoordinatesForAllVehicles(): List<Coordinate>

    @Query(
        value = """
            SELECT *
            FROM tracking_records
            WHERE vehicle_id = :vehicleId
            ORDER BY timestamp_ DESC
            LIMIT 1
        """,
        nativeQuery = true
    )
    fun getLatestCoordinateForVehicle(@Param("vehicleId") vehicleId: Long): Coordinate?
}