package polito.wa2.reservationservice.dto

import jakarta.validation.constraints.NotBlank

data class CreateNoteDTO(
    @field:NotBlank(message = "Content cannot be blank")
    val content: String,

    @field:NotBlank(message = "Author cannot be blank")
    val author: String
)
