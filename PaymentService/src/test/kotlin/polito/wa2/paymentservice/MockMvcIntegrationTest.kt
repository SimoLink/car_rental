package polito.wa2.paymentservice

import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.jdbc.Sql
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.put
import org.springframework.transaction.annotation.Transactional
import polito.wa2.paymentservice.dto.PayDTO
import polito.wa2.paymentservice.dto.PaymentDTO
import polito.wa2.paymentservice.entities.PaymentStatus
import polito.wa2.paymentservice.paypal.PayPalService
import polito.wa2.paymentservice.services.PaymentService
import com.paypal.sdk.models.Order
import com.paypal.sdk.models.OrderStatus
import org.junit.jupiter.api.BeforeEach
import org.mockito.ArgumentMatchers.anyLong
import org.mockito.ArgumentMatchers.eq
import org.mockito.Mockito
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.NoSuchElementException

fun jwtAuthToken(userId: String, role: String): JwtAuthenticationToken {
    val jwt = Jwt.withTokenValue("fake-token")
        .header("alg", "none")
        .claim("sub", userId)
        .claim("scope", role.lowercase())
        .claim("realm_access", mapOf("roles" to listOf(role)))
        .build()
    return JwtAuthenticationToken(jwt, listOf(SimpleGrantedAuthority("ROLE_$role")))
}

@AutoConfigureMockMvc
@Transactional
@Rollback
@Sql("/schema.sql")
open class PaymentControllerIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockBean
    private lateinit var paymentService: PaymentService

    @MockBean
    private lateinit var payPalService: PayPalService

    private val RESERVATION_ID = 1L
    private val PAY_DTO = PayDTO(
        startDate = LocalDateTime.parse("2025-05-16T10:00:00"),
        endDate = LocalDateTime.parse("2025-05-17T10:00:00"),
        price = 150.0
    )
    private val PAYPAL_APPROVAL_URL = "https://paypal.com/approval-url"
    private val CUSTOMER_USER_ID = "test-customer-id"

    @BeforeEach
    fun setup() {
        SecurityContextHolder.clearContext()
    }

    private fun setupJwtAuthentication(userId: String?, roles: List<String>) {
        val claims = mutableMapOf<String, Any>()
        userId?.let { claims["sub"] = it }
        claims["realm_access"] = mapOf("roles" to roles)

        val mockJwt = mock(Jwt::class.java)
        `when`(mockJwt.claims).thenReturn(claims)
        `when`(mockJwt.getClaimAsMap("realm_access")).thenReturn(claims["realm_access"] as Map<String, Any>)
        userId?.let { `when`(mockJwt.getClaim<String>("sub")).thenReturn(it) }

        val authorities = roles.map { SimpleGrantedAuthority("ROLE_${it.uppercase()}") }
        val jwtAuthenticationToken = JwtAuthenticationToken(mockJwt, authorities)
        SecurityContextHolder.getContext().authentication = jwtAuthenticationToken
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `initiate payment order for manager should return token`() {
        val payDTO = PayDTO(
            startDate = LocalDateTime.parse("2025-05-16T10:00:00"),
            endDate = LocalDateTime.parse("2025-05-17T10:00:00"),
            price = 150.0
        )
        mockMvc.put("/api/v1/orders/create/1") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(payDTO)
            with(authentication(jwtAuthToken("manager-user-id", "MANAGER"))) // <-- questa è la parte importante
        }.andExpect {
            status { isOk() }
            content { string(org.hamcrest.Matchers.notNullValue()) }
        }
    }

    @Test
    fun `initiate payment order for staff should return token`() {

        val payDTO = PayDTO(
            startDate = LocalDateTime.parse("2025-05-16T10:00:00"),
            endDate = LocalDateTime.parse("2025-05-17T10:00:00"),
            price = 150.0
        )

        mockMvc.put("/api/v1/orders/create/1") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(payDTO)
            with(authentication(jwtAuthToken("staff-user-id", "STAFF"))) // <-- questa è la parte importante
        }.andExpect {
            status { isOk() }
            content { string(org.hamcrest.Matchers.notNullValue()) }
        }
    }

    @Test
    @WithMockUser(roles = ["MANAGER"])
    fun `initiate payment order with null PayDTO should return internal server error due to !!`() {
        mockMvc.put("/api/v1/orders/create/2") {
            contentType = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }



    @Test
    fun `initiatePayOrder should return 401 Unauthorized if no authentication provided`() {
        // When & Then
        mockMvc.put("/api/v1/orders/create/$RESERVATION_ID") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(PAY_DTO)
        }
            .andExpect {
                status { isUnauthorized() }
            }
        verifyNoInteractions(paymentService)
    }


    // --- Test per GET /api/v1/orders/{token} ---

    @Test
    fun `get order by token should for manager return payment order`() {
        val token = "get-test-token-manager"
        val managerUserId = "manager123"
        setupJwtAuthentication(managerUserId, listOf("MANAGER"))

        val expectedPayment = PaymentDTO(
            paypalOrderId = token,
            amount = BigDecimal(250.00),
            status = PaymentStatus.PAID,
            userId = 101L, // Questo userId è associato al pagamento, non necessariamente l'id del manager
            reservationId = 456L,
            carModel = "Another Car",
            currency = "USD",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        `when`(paymentService.getPaymentByPayPalOrderId(token)).thenReturn(expectedPayment)

        mockMvc.get("/api/v1/orders/$token") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.paypalOrderId") { value(token) }
            jsonPath("$.amount") { value(250.00) }
            jsonPath("$.status") { value("PAID") }
            jsonPath("$.userId") { value(101) }
            jsonPath("$.reservationId") { value(456) }
            jsonPath("$.carModel") { value("Another Car") }
            jsonPath("$.currency") { value("USD") }
        }

        verify(paymentService, times(1)).getPaymentByPayPalOrderId(token)
    }

    @Test
    fun `get order by token should for staff return payment order`() {
        val token = "get-test-token-staff"
        val staffUserId = "staff456"
        setupJwtAuthentication(staffUserId, listOf("STAFF"))

        val expectedPayment = PaymentDTO(
            paypalOrderId = token,
            amount = BigDecimal(250.00),
            status = PaymentStatus.PAID,
            userId = 101L,
            reservationId = 456L,
            carModel = "Another Car",
            currency = "USD",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        `when`(paymentService.getPaymentByPayPalOrderId(token)).thenReturn(expectedPayment)

        mockMvc.get("/api/v1/orders/$token") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.paypalOrderId") { value(token) }
            jsonPath("$.amount") { value(250.00) }
            jsonPath("$.status") { value("PAID") }
            jsonPath("$.userId") { value(101) }
            jsonPath("$.reservationId") { value(456) }
            jsonPath("$.carModel") { value("Another Car") }
            jsonPath("$.currency") { value("USD") }
        }

        verify(paymentService, times(1)).getPaymentByPayPalOrderId(token)
    }

    @Test
    fun `get order by token should for fleet_manager return payment order`() {
        val token = "get-test-token-fleetmanager"
        val fleetManagerUserId = "fleetmanager789"
        setupJwtAuthentication(fleetManagerUserId, listOf("FLEET_MANAGER"))

        val expectedPayment = PaymentDTO(
            paypalOrderId = token,
            amount = BigDecimal(250.00),
            status = PaymentStatus.PAID,
            userId = 101L,
            reservationId = 456L,
            carModel = "Another Car",
            currency = "USD",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        `when`(paymentService.getPaymentByPayPalOrderId(token)).thenReturn(expectedPayment)

        mockMvc.get("/api/v1/orders/$token") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.paypalOrderId") { value(token) }
            jsonPath("$.amount") { value(250.00) }
            jsonPath("$.status") { value("PAID") }
            jsonPath("$.userId") { value(101) }
            jsonPath("$.reservationId") { value(456) }
            jsonPath("$.carModel") { value("Another Car") }
            jsonPath("$.currency") { value("USD") }
        }

        verify(paymentService, times(1)).getPaymentByPayPalOrderId(token)
    }

    @Test
    fun `get order by token for CUSTOMER when found and owner should return payment order`() {
        val customerUserId = "101"
        val paypalToken = "some-paypal-token-123"
        val expectedPayment = PaymentDTO(
            paypalOrderId = paypalToken,
            amount = BigDecimal(50.0),
            status = PaymentStatus.PAID,
            userId = customerUserId.toLong(),
            reservationId = 123L,
            carModel = "Fiat Panda",
            currency = "EUR",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        setupJwtAuthentication(customerUserId, listOf("CUSTOMER"))

        `when`(paymentService.getPaymentByPayPalOrderId(paypalToken)).thenReturn(expectedPayment)

        mockMvc.get("/api/v1/orders/$paypalToken") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.paypalOrderId") { value(paypalToken) }
            jsonPath("$.userId") { value(customerUserId.toLong()) }
        }

        verify(paymentService, times(1)).getPaymentByPayPalOrderId(paypalToken)
    }

    @Test
    fun `get order by token for CUSTOMER when not owner should return 403`() {
        val customerUserId = "101"
        val paypalToken = "some-other-paypal-token-456"
        val otherUserPayment = PaymentDTO(
            paypalOrderId = paypalToken,
            amount = BigDecimal(75.0),
            status = PaymentStatus.IN_PROGRESS,
            userId = 999L, // ID utente diverso
            reservationId = 456L,
            carModel = "BMW M3",
            currency = "EUR",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        setupJwtAuthentication(customerUserId, listOf("CUSTOMER"))

        `when`(paymentService.getPaymentByPayPalOrderId(paypalToken)).thenReturn(otherUserPayment)

        mockMvc.get("/api/v1/orders/$paypalToken") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() }
        }

        verify(paymentService, times(1)).getPaymentByPayPalOrderId(paypalToken)
    }

    @Test
    fun `get order by token for CUSTOMER when not found should return 404`() {
        val customerUserId = "101"
        val nonExistentPaypalToken = "non-existent-token-customer"

        setupJwtAuthentication(customerUserId, listOf("CUSTOMER"))

        `when`(paymentService.getPaymentByPayPalOrderId(nonExistentPaypalToken)).thenReturn(null)

        mockMvc.get("/api/v1/orders/$nonExistentPaypalToken") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }

        verify(paymentService, times(1)).getPaymentByPayPalOrderId(nonExistentPaypalToken)
    }

    @Test
    fun `get order by token for STAFF when not found should return 404`() {
        val staffUserId = "staff456"
        val token = "non-existent-token-staff"
        setupJwtAuthentication(staffUserId, listOf("STAFF"))

        `when`(paymentService.getPaymentByPayPalOrderId(token)).thenReturn(null)

        mockMvc.get("/api/v1/orders/$token") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
        verify(paymentService, times(1)).getPaymentByPayPalOrderId(token)
    }

    // --- Test per GET /api/v1/orders/by-reservation/{reservationId} ---

    @Test
    fun `get payment by reservationId for manager when found should return payment order`() {
        val managerUserId = "manager123"
        setupJwtAuthentication(managerUserId, listOf("MANAGER"))
        val reservationId = 789L
        val expectedPayment = PaymentDTO(
            paypalOrderId = "order-by-res-manager",
            amount = BigDecimal(100.0),
            status = PaymentStatus.IN_PROGRESS,
            userId = 101L,
            reservationId = reservationId,
            carModel = "Manager Car",
            currency = "EUR",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        `when`(paymentService.getPaymentByReservationId(reservationId)).thenReturn(expectedPayment)

        mockMvc.get("/api/v1/orders/by-reservation/$reservationId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.reservationId") { value(reservationId.toInt()) }
            jsonPath("$.status") { value("IN_PROGRESS") }
        }
        verify(paymentService, never()).isReservationOwnedBy(Mockito.anyLong(), Mockito.anyString()) // Non dovrebbe essere chiamato per MANAGER
        verify(paymentService, times(1)).getPaymentByReservationId(reservationId)
    }

    @Test
    fun `get payment by reservationId for staff when found should return payment order`() {
        val staffUserId = "staff456"
        setupJwtAuthentication(staffUserId, listOf("STAFF"))
        val reservationId = 789L
        val expectedPayment = PaymentDTO(
            paypalOrderId = "order-by-res-staff",
            amount = BigDecimal(100.0),
            status = PaymentStatus.IN_PROGRESS,
            userId = 101L,
            reservationId = reservationId,
            carModel = "Staff Car",
            currency = "EUR",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        `when`(paymentService.getPaymentByReservationId(reservationId)).thenReturn(expectedPayment)

        mockMvc.get("/api/v1/orders/by-reservation/$reservationId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.reservationId") { value(reservationId.toInt()) }
            jsonPath("$.status") { value("IN_PROGRESS") }
        }
        verify(paymentService, never()).isReservationOwnedBy(Mockito.anyLong(), Mockito.anyString()) // Non dovrebbe essere chiamato per STAFF
        verify(paymentService, times(1)).getPaymentByReservationId(reservationId)
    }

    @Test
    fun `get payment by reservationId for FLEET_MANAGER when found should return payment order`() {
        val fleetManagerUserId = "fleetmanager789"
        setupJwtAuthentication(fleetManagerUserId, listOf("FLEET_MANAGER"))
        val reservationId = 789L
        val expectedPayment = PaymentDTO(
            paypalOrderId = "order-by-res-fleet",
            amount = BigDecimal(100.0),
            status = PaymentStatus.IN_PROGRESS,
            userId = 101L,
            reservationId = reservationId,
            carModel = "Fleet Car",
            currency = "EUR",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        `when`(paymentService.getPaymentByReservationId(reservationId)).thenReturn(expectedPayment)

        mockMvc.get("/api/v1/orders/by-reservation/$reservationId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.reservationId") { value(reservationId.toInt()) }
            jsonPath("$.status") { value("IN_PROGRESS") }
        }
        verify(paymentService, never()).isReservationOwnedBy(Mockito.anyLong(), Mockito.anyString()) // Non dovrebbe essere chiamato per FLEET_MANAGER
        verify(paymentService, times(1)).getPaymentByReservationId(reservationId)
    }

    @Test
    fun `get payment by reservationId for CUSTOMER when found should return payment order`() {
        val customerUserId = "101"
        val ownReservationId = 789L

        setupJwtAuthentication(customerUserId, listOf("CUSTOMER"))

        val expectedPayment = PaymentDTO(
            paypalOrderId = "order-for-own-res",
            amount = BigDecimal(100.0),
            status = PaymentStatus.PAID,
            userId = customerUserId.toLong(),
            reservationId = ownReservationId,
            carModel = "Own Car",
            currency = "EUR",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        `when`(paymentService.isReservationOwnedBy(ownReservationId, customerUserId)).thenReturn(true)
        `when`(paymentService.getPaymentByReservationId(ownReservationId)).thenReturn(expectedPayment)

        mockMvc.get("/api/v1/orders/by-reservation/$ownReservationId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.reservationId") { value(ownReservationId.toInt()) }
            jsonPath("$.userId") { value(customerUserId.toLong()) }
            jsonPath("$.status") { value("PAID") }
        }

        verify(paymentService, times(1)).isReservationOwnedBy(ownReservationId, customerUserId)
        verify(paymentService, times(1)).getPaymentByReservationId(ownReservationId)
    }

    @Test
    fun `get payment by reservationId for CUSTOMER when NOT owner should return 403`() {
        val customerUserId = "101"
        val otherUserReservationId = 999L

        setupJwtAuthentication(customerUserId, listOf("CUSTOMER"))

        `when`(paymentService.isReservationOwnedBy(otherUserReservationId, customerUserId)).thenReturn(false)
        `when`(paymentService.getPaymentByReservationId(Mockito.anyLong())).thenThrow(
            IllegalStateException("getPaymentByReservationId non dovrebbe essere chiamato quando il cliente non è il proprietario!")
        )

        mockMvc.get("/api/v1/orders/by-reservation/$otherUserReservationId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() }
        }

        verify(paymentService, times(1)).isReservationOwnedBy(otherUserReservationId, customerUserId)
        verify(paymentService, never()).getPaymentByReservationId(Mockito.anyLong())
    }

    @Test
    fun `get payment by reservationId when not found should return 404`() {
        val managerUserId = "manager123"
        setupJwtAuthentication(managerUserId, listOf("MANAGER")) // Un ruolo che non ha restrizioni di proprietà
        val reservationId = 0L

        `when`(paymentService.getPaymentByReservationId(reservationId)).thenReturn(null)

        mockMvc.get("/api/v1/orders/by-reservation/$reservationId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
        verify(paymentService, times(1)).getPaymentByReservationId(reservationId)
    }

    // --- Test per GET /api/v1/orders/capture ---

    @Test
    fun `capture order should redirect to success URL`() {
        val token = "capture-test-token"
        val payerId = "payer123"
        val reservationIdForPayment = 123L // Sample reservation ID for the payment

        // Mock del comportamento di paymentService.getPaymentByPayPalOrderId
        val mockPayment = PaymentDTO(
            id = 1L,
            paypalOrderId = token,
            amount = BigDecimal.valueOf(100.0),
            status = PaymentStatus.IN_PROGRESS,
            userId = 101L,
            reservationId = reservationIdForPayment,
            carModel = "Test Car",
            currency = "EUR",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        `when`(paymentService.getPaymentByPayPalOrderId(token)).thenReturn(mockPayment)

        val payPalOrder = Order().apply {
            id = token
            status = OrderStatus.COMPLETED
        }
        `when`(payPalService.captureOrder(token, payerId)).thenReturn(payPalOrder)

        // Mock di setPaidStatus e createOutboxEvent
        // Non è necessario mockare createOutboxEvent direttamente, basta che non lanci eccezioni
        // Mockito.doNothing().`when`(outboxService).createOutboxEvent(anyString(), anyString(), anyString(), anyString())
        // Per `setPaidStatus`
        Mockito.doNothing().`when`(paymentService).setPaidStatus(token)


        mockMvc.get("/api/v1/orders/capture") {
            param("token", token)
            param("PayerID", payerId)
        }.andExpect {
            status { is3xxRedirection() }
            redirectedUrl("http://localhost:8080/ui/payment/success/$token")
        }

        verify(paymentService, times(1)).getPaymentByPayPalOrderId(token)
        verify(payPalService, times(1)).captureOrder(token, payerId)
        verify(paymentService, times(1)).setPaidStatus(token)
        // Verify that the outbox event was created.
        // If outboxService is mocked, you can verify its interaction:
        // verify(outboxService, times(1)).createOutboxEvent(anyString(), anyString(), anyString(), anyString())
    }

    @Test
    fun `capture order with non-existent token should return not found`() {
        val token = "non-existent-capture-token"
        val payerId = "payer456"

        `when`(paymentService.getPaymentByPayPalOrderId(token)).thenReturn(null)

        mockMvc.get("/api/v1/orders/capture") {
            param("token", token)
            param("PayerID", payerId)
        }.andExpect {
            status { isNotFound() }
        }
        verify(paymentService, times(1)).getPaymentByPayPalOrderId(token)
        verify(payPalService, never()).captureOrder(Mockito.anyString(), Mockito.anyString())
    }

    @Test
    fun `capture order with missing PayerID should return bad request`() {
        val token = "capture-test-token-no-payer"
        // No PayerID param supplied
        mockMvc.get("/api/v1/orders/capture") {
            param("token", token)
        }.andExpect {
            status { isBadRequest() } // Missing required parameter
        }
        verify(paymentService, never()).getPaymentByPayPalOrderId(Mockito.anyString())
        verify(payPalService, never()).captureOrder(Mockito.anyString(), Mockito.anyString())
    }

    // --- Test per GET /api/v1/orders/cancel ---

    @Test
    fun `cancel order should redirect to failure URL`() {
        val token = "cancel-test-token"
        val reservationIdForPayment = 456L

        // Mock del comportamento di paymentService.getPaymentByPayPalOrderId
        val mockPayment = PaymentDTO(
            id = 2L,
            paypalOrderId = token,
            amount = BigDecimal.valueOf(50.0),
            status = PaymentStatus.IN_PROGRESS,
            userId = 102L,
            reservationId = reservationIdForPayment,
            carModel = "Cancelled Car",
            currency = "EUR",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        `when`(paymentService.getPaymentByPayPalOrderId(token)).thenReturn(mockPayment)

        // Mock di failPayment
        Mockito.doNothing().`when`(paymentService).failPayment(token)

        mockMvc.get("/api/v1/orders/cancel") {
            param("token", token)
        }.andExpect {
            status { is3xxRedirection() }
            redirectedUrl("http://localhost:8080/ui/payment/fail/$token")
        }

        verify(paymentService, times(1)).getPaymentByPayPalOrderId(token)
        verify(paymentService, times(1)).failPayment(token)
        // Verify that the outbox event was created.
        // verify(outboxService, times(1)).createOutboxEvent(anyString(), anyString(), anyString(), anyString())
    }

    @Test
    fun `cancel order with non-existent token should return not found`() {
        val token = "non-existent-cancel-token"
        `when`(paymentService.getPaymentByPayPalOrderId(token)).thenReturn(null)

        mockMvc.get("/api/v1/orders/cancel") {
            param("token", token)
        }.andExpect {
            status { isNotFound() }
        }
        verify(paymentService, times(1)).getPaymentByPayPalOrderId(token)
        verify(paymentService, never()).failPayment(Mockito.anyString())
    }
}