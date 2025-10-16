package polito.wa2.trackingservice.entities

import jakarta.persistence.*
import java.time.LocalDateTime


@Entity
@Table(name = "tracking_records")
class Coordinate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
     val trackingId: Long? = null

    @Column(name = "vehicle_id", nullable = false)
     val vehicleId: Long? = null

    @Column(name = "reservation_id", nullable = false)
     val reservationId: Long? = null

    @Column(nullable = false)
     val latitude: Double? = null

    @Column(nullable = false)
     val longitude: Double? = null

    @Column(nullable = false, name = "timestamp_")
     val timestamp: LocalDateTime? = null
}