package polito.wa2.paymentservice.dto

import java.time.LocalDateTime

class PayDTO (
    val startDate: LocalDateTime,
    val endDate: LocalDateTime,
    val price: Double
)