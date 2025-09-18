package polito.wa2.reservationservice.outbox

import com.fasterxml.jackson.annotation.JsonAlias
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.SequenceGenerator
import jakarta.persistence.Table
import java.time.OffsetDateTime

@Entity
@Table(name = "reservation_outbox_events")
class OutboxEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "outbox_id_seq")
    @SequenceGenerator(name = "outbox_id_seq", sequenceName = "outbox_id_seq", allocationSize = 1)
    val id: Long = 0,

    @Column(name = "aggregate_type", nullable = false)
    @JsonAlias("aggregateType", "aggregate_type")
    var aggregateType: String,

    @Column(name = "aggregate_id", nullable = false)
    @JsonAlias("aggregateId", "aggregate_id")
    var aggregateId: String,

    @Column(name = "type", nullable = false)
    var type: String,

    @Column( nullable = false)
    var payload: String,

    @Column(name = "created_at", nullable = false)
    @JsonAlias("createdAt", "created_at")
    var createdAt:OffsetDateTime = OffsetDateTime.now(),

    @Column(nullable = false)
    var processed: Boolean = false
)