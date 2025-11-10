package polito.wa2.reservationservice.dto

import java.time.LocalDateTime

data class ReturnReservationRequest(
    val damage: List<Int>,
    val returnDate: LocalDateTime,
    val kmDriven: Int
)