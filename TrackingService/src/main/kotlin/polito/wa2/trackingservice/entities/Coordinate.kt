package polito.wa2.trackingservice.entities

import jakarta.persistence.*
import java.time.LocalDateTime


@Entity
@Table(name = "coordinates")
class Coordinate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private val trackingId: Long? = null

    @JoinColumn(name = "vehicle_id", nullable = false)
    private val vehicleId: Long? = null

    @Column(nullable = false)
    private val latitude: Double? = null

    @Column(nullable = false)
    private val longitude: Double? = null

    @Column(nullable = false)
    private val timestamp: LocalDateTime? = null
}