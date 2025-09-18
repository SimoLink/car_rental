package polito.wa2.paymentservice.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import polito.wa2.paymentservice.entities.PaymentOrder
import java.util.Optional

@Repository
interface PaymentRepository : JpaRepository<PaymentOrder, Long> {
    @Query("SELECT p FROM PaymentOrder p WHERE p.status = 'CREATED' AND p.reservationId = :reservationId")
    fun findByPendingReservationId(reservationId: Long): PaymentOrder?
    fun findByReservationId(reservationId: Long): PaymentOrder?
    fun findByPaypalOrderId(paypalOrderId: String): Optional<PaymentOrder>
}