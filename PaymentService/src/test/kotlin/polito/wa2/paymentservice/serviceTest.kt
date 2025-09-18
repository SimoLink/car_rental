package polito.wa2.paymentservice.services

import io.mockk.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import polito.wa2.paymentservice.controllers.PaymentNotFound
import polito.wa2.paymentservice.dto.PayDTO
import polito.wa2.paymentservice.entities.PaymentOrder
import polito.wa2.paymentservice.entities.PaymentStatus
import polito.wa2.paymentservice.outbox.OutboxService
import polito.wa2.paymentservice.paypal.PayPalService
import polito.wa2.paymentservice.repositories.PaymentRepository
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*
import com.paypal.sdk.models.Order
import com.paypal.sdk.models.LinkDescription
import polito.wa2.paymentservice.controllers.PayPalException
import polito.wa2.paymentservice.controllers.ReservationPaymentNotFound
import polito.wa2.paymentservice.dto.PaymentDTO
import polito.wa2.paymentservice.dto.toDTO

class PaymentServiceImplTest {

    private lateinit var paymentService: PaymentServiceImpl
    private val paymentRepository = mockk<PaymentRepository>()
    private val payPalService = mockk<PayPalService>()
    private val outboxService = mockk<OutboxService>()

    @BeforeEach
    fun setUp() {
        clearAllMocks()
        paymentService = PaymentServiceImpl(paymentRepository, payPalService, outboxService)
    }

    // --- createPayment Tests ---
    @Test
    fun `createPayment should save a new PaymentOrder`() {
        val reservationId = 1L
        val userId = 100L
        val amount = BigDecimal("50.00")
        val carModel = "Tesla Model 3"
        val currency = "USD"

        every { paymentRepository.save(any<PaymentOrder>()) } returnsArgument 0

        paymentService.createPayment(reservationId, userId, amount, carModel, currency)

        verify(exactly = 1) {
            paymentRepository.save(
                match<PaymentOrder> {
                    it.reservationId == reservationId &&
                            it.userId == userId &&
                            it.amount == amount &&
                            it.carModel == carModel &&
                            it.currency == currency &&
                            it.status == PaymentStatus.CREATED
                }
            )
        }
    }

    // --- getPendingPaymentByResId Tests ---
    @Test
    fun `getPendingPaymentByResId should return PaymentOrder if found`() {
        val reservationId = 1L
        val paymentOrder = PaymentOrder(
            id = 1,
            reservationId = reservationId,
            amount = BigDecimal("100.00"),
            userId = 123L,
            carModel = "BMW X5",
            currency = "EUR",
            status = PaymentStatus.CREATED
        )
        every { paymentRepository.findByPendingReservationId(reservationId) } returns paymentOrder

        val result = paymentService.getPendingPaymentByResId(reservationId)

        kotlin.test.assertNotNull(result)
        kotlin.test.assertEquals(paymentOrder.toDTO(), result)
        verify(exactly = 1) { paymentRepository.findByPendingReservationId(reservationId) }
    }

    @Test
    fun `getPendingPaymentByResId should return null if not found`() {
        val reservationId = 1L
        every { paymentRepository.findByPendingReservationId(reservationId) } returns null

        val result = paymentService.getPendingPaymentByResId(reservationId)

        kotlin.test.assertNull(result)
        verify(exactly = 1) { paymentRepository.findByPendingReservationId(reservationId) }
    }

    // --- setPaymentStatus Tests ---
    @Test
    fun `setPaymentStatus should update status and save if payment exists`() {
        val reservationId = 1L
        val paymentOrder = PaymentOrder(
            id = 1,
            reservationId = reservationId,
            amount = BigDecimal("100.00"),
            userId = 123L,
            carModel = "BMW X5",
            currency = "EUR",
            status = PaymentStatus.CREATED
        )
        every { paymentRepository.findByPendingReservationId(reservationId) } returns paymentOrder
        every { paymentRepository.save(any<PaymentOrder>()) } returns paymentOrder

        paymentService.setPaymentStatus(reservationId, PaymentStatus.PAID)

        kotlin.test.assertEquals(PaymentStatus.PAID, paymentOrder.status)
        verify(exactly = 1) { paymentRepository.findByPendingReservationId(reservationId) }
        verify(exactly = 1) { paymentRepository.save(paymentOrder) }
    }

    @Test
    fun `setPaymentStatus should throw RuntimeException if payment not found for update`() {
        val reservationId = 1L
        every { paymentRepository.findByPendingReservationId(reservationId) } returns null

        val exception = assertThrows<RuntimeException> {
            paymentService.setPaymentStatus(reservationId, PaymentStatus.PAID)
        }

        kotlin.test.assertEquals("Payment order not found for reservation ID 1", exception.message)
        verify(exactly = 1) { paymentRepository.findByPendingReservationId(reservationId) }
        verify(exactly = 0) { paymentRepository.save(any<PaymentOrder>()) }
    }


    // --- updatePayment Tests ---
    @Test
    fun `updatePayment should save the given PaymentOrder`() {
        val paymentOrder = PaymentOrder(
            id = 1,
            reservationId = 1L,
            amount = BigDecimal("100.00"),
            userId = 123L,
            carModel = "BMW X5",
            currency = "EUR",
            status = PaymentStatus.CREATED
        )
        every { paymentRepository.save(any<PaymentOrder>()) } returnsArgument 0

        paymentService.updatePayment(paymentOrder.toDTO())

        verify(exactly = 1) { paymentRepository.save(match {
            it.id == paymentOrder.id &&
                    it.reservationId == paymentOrder.reservationId &&
                    it.amount == paymentOrder.amount &&
                    it.userId == paymentOrder.userId &&
                    it.carModel == paymentOrder.carModel &&
                    it.currency == paymentOrder.currency &&
                    it.status == paymentOrder.status
        }) }
    }

    // --- initiatePaymentTransaction Tests ---
    @Test
    fun `initiatePaymentTransaction should initiate payment and return PayPal approval link`() {
        val reservationId = 1L
        val payInfo = PayDTO(
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusDays(1),
            price = 100.00
        )
        val paymentOrder = PaymentOrder(
            id = 1,
            reservationId = reservationId,
            amount = BigDecimal("100.00"),
            userId = 123L,
            carModel = "BMW X5",
            currency = "EUR",
            status = PaymentStatus.CREATED
        )
        val payPalOrder = Order().apply {
            id = "paypal-order-id"
            links = listOf(
                LinkDescription().apply { rel = "self"; href = "self-link" },
                LinkDescription().apply { rel = "approve"; href = "approval-link" }
            )
        }

        every { paymentRepository.findByReservationId(reservationId) } returns paymentOrder
        every { payPalService.createOrder(any(), any(), any(), any()) } returns payPalOrder
        every { paymentRepository.save(any<PaymentOrder>()) } returnsArgument 0
        every { outboxService.createOutboxEvent(any(), any(), any(), any()) } just Runs

        val result = paymentService.initiatePaymentTransaction(reservationId, payInfo)

        kotlin.test.assertEquals("approval-link", result)
        kotlin.test.assertEquals("paypal-order-id", paymentOrder.paypalOrderId)
        kotlin.test.assertEquals(PaymentStatus.IN_PROGRESS, paymentOrder.status)

        verify(exactly = 1) { paymentRepository.findByReservationId(reservationId) }
        verify(exactly = 1) { payPalService.createOrder(paymentOrder.amount, paymentOrder.carModel, paymentOrder.currency, payInfo) }
        verify(exactly = 1) { paymentRepository.save(paymentOrder) }
        verify(exactly = 1) {
            outboxService.createOutboxEvent(
                aggregateType = "payment",
                aggregateId = paymentOrder.id.toString(),
                payload = any(), // We can be more specific here if needed
                type = "PaymentInProgress"
            )
        }
    }

    @Test
    fun `initiatePaymentTransaction should throw PaymentNotFound if payment order not found`() {
        val reservationId = 1L
        val payInfo = PayDTO(
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusDays(1),
            price = 100.00
        )

        every { paymentRepository.findByReservationId(reservationId) } returns null

        val exception = assertThrows<ReservationPaymentNotFound> {
            paymentService.initiatePaymentTransaction(reservationId, payInfo)
        }

        kotlin.test.assertEquals("Payment order not found for reservation ID $reservationId", exception.message)
        verify(exactly = 1) { paymentRepository.findByReservationId(reservationId) }
        verify(exactly = 0) { payPalService.createOrder(any(), any(), any(), any()) }
        verify(exactly = 0) { paymentRepository.save(any<PaymentOrder>()) }
        verify(exactly = 0) { outboxService.createOutboxEvent(any(), any(), any(), any()) }
    }

    @Test
    fun `initiatePaymentTransaction should throw PaymentNotFound if payment already PAID`() {
        val reservationId = 1L
        val payInfo = PayDTO(
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusDays(1),
            price = 100.00
        )
        val paymentOrder = PaymentOrder(
            id = 1,
            reservationId = reservationId,
            amount = BigDecimal("100.00"),
            userId = 123L,
            carModel = "BMW X5",
            currency = "EUR",
            status = PaymentStatus.PAID // Already PAID
        )

        every { paymentRepository.findByReservationId(reservationId) } returns paymentOrder

        val exception = assertThrows<PaymentNotFound> {
            paymentService.initiatePaymentTransaction(reservationId, payInfo)
        }

        kotlin.test.assertEquals("Payment already completed or cancelled", exception.message)
        verify(exactly = 1) { paymentRepository.findByReservationId(reservationId) }
        verify(exactly = 0) { payPalService.createOrder(any(), any(), any(), any()) }
        verify(exactly = 0) { paymentRepository.save(any<PaymentOrder>()) }
        verify(exactly = 0) { outboxService.createOutboxEvent(any(), any(), any(), any()) }
    }

    @Test
    fun `initiatePaymentTransaction should throw PaymentNotFound if payment already CANCELED`() {
        val reservationId = 1L
        val payInfo = PayDTO(
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusDays(1),
            price = 100.00
        )
        val paymentOrder = PaymentOrder(
            id = 1,
            reservationId = reservationId,
            amount = BigDecimal("100.00"),
            userId = 123L,
            carModel = "BMW X5",
            currency = "EUR",
            status = PaymentStatus.CANCELED // Already CANCELED
        )

        every { paymentRepository.findByReservationId(reservationId) } returns paymentOrder

        val exception = assertThrows<PaymentNotFound> {
            paymentService.initiatePaymentTransaction(reservationId, payInfo)
        }

        kotlin.test.assertEquals("Payment already completed or cancelled", exception.message)
        verify(exactly = 1) { paymentRepository.findByReservationId(reservationId) }
        verify(exactly = 0) { payPalService.createOrder(any(), any(), any(), any()) }
        verify(exactly = 0) { paymentRepository.save(any<PaymentOrder>()) }
        verify(exactly = 0) { outboxService.createOutboxEvent(any(), any(), any(), any()) }
    }

    @Test
    fun `initiatePaymentTransaction should handle PayPalService returning null for order creation`() {
        val reservationId = 1L
        val payInfo = PayDTO(
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plusDays(1),
            price = 100.00
        )
        val paymentOrder = PaymentOrder(
            id = 1,
            reservationId = reservationId,
            amount = BigDecimal("100.00"),
            userId = 123L,
            carModel = "BMW X5",
            currency = "EUR",
            status = PaymentStatus.CREATED
        )

        every { paymentRepository.findByReservationId(reservationId) } returns paymentOrder
        every { payPalService.createOrder(any(), any(), any(), any()) } throws PayPalException("Error with PayPal API") // Simulate PayPal error

        val exception = assertThrows<RuntimeException> { // Assuming PayPalService can return null leading to NPE
            paymentService.initiatePaymentTransaction(reservationId, payInfo)
        }

        kotlin.test.assertTrue(exception.message!!.contains("Error with PayPal API")) // Check for NullPointerException or similar
        verify(exactly = 1) { paymentRepository.findByReservationId(reservationId) }
        verify(exactly = 1) { payPalService.createOrder(paymentOrder.amount, paymentOrder.carModel, paymentOrder.currency, payInfo) }
        verify(exactly = 0) { paymentRepository.save(any<PaymentOrder>()) } // Should not save if order creation fails
        verify(exactly = 0) { outboxService.createOutboxEvent(any(), any(), any(), any()) }
    }


    // --- getPaymentByPayPalOrderId Tests ---
    @Test
    fun `getPaymentByPayPalOrderId should return PaymentDTO if found`() {
        val paypalOrderId = "test-paypal-id"
        val paymentOrder = PaymentOrder(
            id = 1,
            reservationId = 1L,
            amount = BigDecimal("100.00"),
            userId = 123L,
            carModel = "BMW X5",
            currency = "EUR",
            status = PaymentStatus.IN_PROGRESS,
            paypalOrderId = paypalOrderId
        )
        every { paymentRepository.findByPaypalOrderId(paypalOrderId) } returns Optional.of(paymentOrder)

        val result: PaymentDTO = paymentService.getPaymentByPayPalOrderId(paypalOrderId)

        kotlin.test.assertNotNull(result)
        kotlin.test.assertEquals(paymentOrder.toDTO(), result)
        verify(exactly = 1) { paymentRepository.findByPaypalOrderId(paypalOrderId) }
    }

    @Test
    fun `getPaymentByPayPalOrderId should throw PaymentNotFound if not found`() {
        val paypalOrderId = "non-existent-id"
        every { paymentRepository.findByPaypalOrderId(paypalOrderId) } returns Optional.empty()

        val exception = assertThrows<PaymentNotFound> {
            paymentService.getPaymentByPayPalOrderId(paypalOrderId)
        }

        kotlin.test.assertEquals("Payment order not found", exception.message)
        verify(exactly = 1) { paymentRepository.findByPaypalOrderId(paypalOrderId) }
    }

    // --- setPaidStatus Tests ---
    @Test
    fun `setPaidStatus should set status to PAID if payment exists`() {
        val paypalOrderId = "test-paypal-id"
        val paymentOrder = PaymentOrder(
            id = 1,
            reservationId = 1L,
            amount = BigDecimal("100.00"),
            userId = 123L,
            carModel = "BMW X5",
            currency = "EUR",
            status = PaymentStatus.IN_PROGRESS,
            paypalOrderId = paypalOrderId
        )
        every { paymentRepository.findByPaypalOrderId(paypalOrderId) } returns Optional.of(paymentOrder)
        every { paymentRepository.save(any<PaymentOrder>()) } returnsArgument 0 // Mock save for when the status is updated

        paymentService.setPaidStatus(paypalOrderId)

        kotlin.test.assertEquals(PaymentStatus.PAID, paymentOrder.status)
        verify(exactly = 1) { paymentRepository.findByPaypalOrderId(paypalOrderId) }
        verify(exactly = 1) { paymentRepository.save(paymentOrder) }
    }

    @Test
    fun `setPaidStatus should throw PaymentNotFound if payment not found`() {
        val paypalOrderId = "non-existent-id"
        every { paymentRepository.findByPaypalOrderId(paypalOrderId) } returns Optional.empty()

        val exception = assertThrows<PaymentNotFound> {
            paymentService.setPaidStatus(paypalOrderId)
        }

        kotlin.test.assertEquals("Payment order not found", exception.message)
        verify(exactly = 1) { paymentRepository.findByPaypalOrderId(paypalOrderId) }
        verify(exactly = 0) { paymentRepository.save(any<PaymentOrder>()) }
    }

    // --- getPaymentByReservationId Tests ---
    @Test
    fun `getPaymentByReservationId should return PaymentOrder if found`() {
        val reservationId = 1L
        val paymentOrder = PaymentOrder(
            id = 1,
            reservationId = reservationId,
            amount = BigDecimal("100.00"),
            userId = 123L,
            carModel = "BMW X5",
            currency = "EUR"
        )
        every { paymentRepository.findByReservationId(reservationId) } returns paymentOrder

        val result = paymentService.getPaymentByReservationId(reservationId)

        kotlin.test.assertNotNull(result)
        kotlin.test.assertEquals(paymentOrder.toDTO(), result)
        verify(exactly = 1) { paymentRepository.findByReservationId(reservationId) }
    }

    @Test
    fun `getPaymentByReservationId should return null if not found`() {
        val reservationId = 1L
        every { paymentRepository.findByReservationId(reservationId) } returns null

        val result = paymentService.getPaymentByReservationId(reservationId)

        kotlin.test.assertNull(result)
        verify(exactly = 1) { paymentRepository.findByReservationId(reservationId) }
    }

    // --- failPayment Tests ---
    @Test
    fun `failPayment should set status to FAILED if payment exists`() {
        val paypalOrderId = "test-paypal-id"
        val paymentOrder = PaymentOrder(
            id = 1,
            reservationId = 1L,
            amount = BigDecimal("100.00"),
            userId = 123L,
            carModel = "BMW X5",
            currency = "EUR",
            status = PaymentStatus.IN_PROGRESS,
            paypalOrderId = paypalOrderId
        )
        every { paymentRepository.findByPaypalOrderId(paypalOrderId) } returns Optional.of(paymentOrder)
        every { paymentRepository.save(any<PaymentOrder>()) } returnsArgument 0

        paymentService.failPayment(paypalOrderId)

        kotlin.test.assertEquals(PaymentStatus.FAILED, paymentOrder.status)
        verify(exactly = 1) { paymentRepository.findByPaypalOrderId(paypalOrderId) }
        verify(exactly = 1) { paymentRepository.save(paymentOrder) }
    }

    @Test
    fun `failPayment should throw PaymentNotFound if payment not found`() {
        val paypalOrderId = "non-existent-id"
        every { paymentRepository.findByPaypalOrderId(paypalOrderId) } returns Optional.empty()

        val exception = assertThrows<PaymentNotFound> {
            paymentService.failPayment(paypalOrderId)
        }

        kotlin.test.assertEquals("Payment order not found", exception.message)
        verify(exactly = 1) { paymentRepository.findByPaypalOrderId(paypalOrderId) }
        verify(exactly = 0) { paymentRepository.save(any<PaymentOrder>()) }
    }
}