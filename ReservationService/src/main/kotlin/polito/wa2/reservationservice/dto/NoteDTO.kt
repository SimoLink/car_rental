package polito.wa2.reservationservice.dto

import polito.wa2.reservationservice.entities.Note
import java.time.LocalDateTime

data class NoteDTO(
    val id: Long,
    val content: String,
    val author: String,
    val createdAt: LocalDateTime
)
fun Note.toDTO() = NoteDTO(
    id = this.id,
    content = this.content,
    author = this.author,
    createdAt = this.createdAt
)
