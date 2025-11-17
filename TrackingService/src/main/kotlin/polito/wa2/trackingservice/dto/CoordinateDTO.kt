package polito.wa2.trackingservice.dto

import polito.wa2.trackingservice.entities.Coordinate
import java.time.LocalDateTime

data class CoordinateDTO (
    var trackingId: Long? = null,
    var vehicleId: Long? = null,
    var reservationId: Long? = null,
    var latitude: Double? = null,
    var longitude: Double? = null,
    var timestamp: LocalDateTime? = null
)


fun Coordinate.toDTO() = CoordinateDTO(
    trackingId = this.trackingId,
    vehicleId = this.vehicleId,
    reservationId = this.reservationId,
    latitude = this.latitude,
    longitude = this.longitude,
    timestamp = this.timestamp
)