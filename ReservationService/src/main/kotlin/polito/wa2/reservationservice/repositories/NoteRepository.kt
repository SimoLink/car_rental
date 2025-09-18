package polito.wa2.reservationservice.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository
import polito.wa2.reservationservice.entities.Note

@Repository
interface NoteRepository : JpaRepository<Note, Long>, JpaSpecificationExecutor<Note>
