package polito.wa2.reservationservice.dto

import java.time.LocalDate

data class ReturnReservationRequest(
    val damage: List<Int>,
    val returnDate: LocalDate,
    val kmDriven: Int
)