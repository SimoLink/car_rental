package polito.wa2.reservationservice.services

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import polito.wa2.reservationservice.dto.CreateNoteDTO
import polito.wa2.reservationservice.dto.NoteDTO
import polito.wa2.reservationservice.entities.Note
import polito.wa2.reservationservice.repositories.NoteRepository
import polito.wa2.reservationservice.repositories.VehicleRepository
import java.time.LocalDateTime
import org.springframework.data.domain.Pageable
import polito.wa2.reservationservice.dto.toDTO
import polito.wa2.reservationservice.repositories.NoteSpecification


@Service
class NoteService(
    private val noteRepository: NoteRepository,
    private val vehicleRepository: VehicleRepository
) {
    private val logger = LoggerFactory.getLogger(NoteService::class.java)

    fun createNote(vehicleId: Long, dto: CreateNoteDTO): NoteDTO {
        logger.info("Creating note for vehicleId=$vehicleId: author=${dto.author}")

        val vehicle = vehicleRepository.findById(vehicleId).orElseThrow {
            logger.warn("Vehicle with id=$vehicleId not found")
            NoSuchElementException("Vehicle with id $vehicleId not found")
        }

        val note = Note(
            content = dto.content,
            author = dto.author,
            createdAt = LocalDateTime.now(),
            vehicle = vehicle
        )

        vehicle.addNote(note)
        val res= vehicleRepository.save(vehicle).notes.last()

        logger.info("Note created with id=${res.id}")
        return res.toDTO()
    }

    fun getFilteredNotes(
        vehicleId: Long,
        author: String?,
        from: LocalDateTime?,
        to: LocalDateTime?,
        pageable: Pageable
    ): List<NoteDTO> {
        logger.info("Fetching notes with filters for vehicleId=$vehicleId")

        if (from != null && to != null && from.isAfter(to)) {
            throw IllegalArgumentException("'from' datetime cannot be after 'to' datetime.")
        }


        if (pageable.pageSize > 100) {
            throw IllegalArgumentException("Invalid page size. Must be between 1 and 100.")
        }

        vehicleRepository.findById(vehicleId).orElseThrow {
            NoSuchElementException("Vehicle with id $vehicleId not found")
        }

        val spec = NoteSpecification.buildNoteSpecification(vehicleId, author, from, to)
        val notesPage = noteRepository.findAll(spec, pageable)

        return notesPage.content.map { it.toDTO() }
    }


}
