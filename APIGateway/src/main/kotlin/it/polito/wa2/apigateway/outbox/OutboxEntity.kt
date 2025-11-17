package it.polito.wa2.apigateway.outbox

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.SequenceGenerator
import jakarta.persistence.Table

@Entity
@Table(name = "users_outbox_events")
class OutboxEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "outbox_id_seq")
    @SequenceGenerator(name = "outbox_id_seq", sequenceName = "outbox_id_seq", allocationSize = 1)
    val id: Long = 0,

    @Column(name= "user_id", nullable = false)
    var userId: String,

    @Column(name= "user_name", nullable = false)
    var userName: String
)