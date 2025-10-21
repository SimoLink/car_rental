package it.polito.wa2.analyticsreportingservice.dto

import java.time.OffsetDateTime

data class OutboxDTO (
    val id: Long = 0,
    val aggregate_type: String,
    val aggregate_id: String,
    val type: String,
    val payload: String,
    val created_at:OffsetDateTime,
    val processed: Boolean = false
)