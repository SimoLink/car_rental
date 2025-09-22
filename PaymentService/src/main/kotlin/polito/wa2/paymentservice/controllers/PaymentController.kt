package polito.wa2.paymentservice.controllers

import com.paypal.sdk.models.OrderStatus
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.servlet.http.HttpServletResponse
import jakarta.servlet.http.HttpSession
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import polito.wa2.paymentservice.dto.PayDTO
import polito.wa2.paymentservice.dto.PaymentDTO
import polito.wa2.paymentservice.outbox.OutboxService
import polito.wa2.paymentservice.paypal.PayPalService
import polito.wa2.paymentservice.services.PaymentService
import org.springframework.security.access.prepost.PreAuthorize // Import for @PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.jwt.Jwt


@Serializable
data class payload(
    val reservationId: Long
)


@RestController
@RequestMapping("/api/v1/orders")
class PaymentController(
    private val paymentService: PaymentService,
    private val outboxService: OutboxService,
    private val payPalService: PayPalService,
) {

    @Operation(
        summary = "Initiate a payment transaction",
        description = "Start a PayPal payment transaction for a reservation"
    )
    @ApiResponse(responseCode = "200", description = "PayPal approval URL returned")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "404", description = "Reservation not found or payment already completed/cancelled")
    @ApiResponse(responseCode = "503", description = "Error during PayPal communication")
    @PutMapping("/create/{reservationId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF','CUSTOMER')")
    fun initiatePayOrder(
        @PathVariable("reservationId") reservationId: Long,
        @RequestBody(required = true) payInfo:  PayDTO,
        authentication: Authentication
    ): ResponseEntity<String> {
        val jwt= authentication.principal as Jwt

        val roles = (jwt.getClaimAsMap("realm_access")["roles"] as? Collection<*>)?.map { it.toString() } ?: emptyList()

        if ("CUSTOMER" in roles) {
            val userId = jwt.claims["sub"] as? String
                ?: return ResponseEntity.status(403).build()

            if (!paymentService.isReservationOwnedBy(reservationId, userId)) {
                return ResponseEntity.status(403).build()
            }
        }

        return ResponseEntity.ok(paymentService.initiatePaymentTransaction(reservationId, payInfo))
    }

    @Operation(
        summary = "Mark payment as completed",
        description = "Mark payment for reservation as completed after successful PayPal payment"
    )
    @ApiResponse(responseCode = "302", description = "Redirect to payment success or cancellation page")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "404", description = "Payment not found")
    @ApiResponse(responseCode = "503", description = "Error during PayPal communication")
    @GetMapping("/capture")
    // This endpoint is a PayPal callback, no explicit @PreAuthorize needed,
    // as it's typically set to permitAll() in SecurityConfig
    fun captureOrder(
        @RequestParam("token") token: String,
        @RequestParam("PayerID") payerID: String,
        httpSession: HttpSession,
        response: HttpServletResponse
    ) {
        val payment = paymentService.getPaymentByPayPalOrderId(token)

        if (payment == null) {
            throw PaymentNotFound("Payment with token $token not found.")
        }

        val order = payPalService.captureOrder(token,payerID)
        if(order.status == OrderStatus.COMPLETED) {
            paymentService.setPaidStatus(token)


            val payload = payload(payment.reservationId)
            outboxService.createOutboxEvent(
                aggregateType = "payment",
                aggregateId = payment.id.toString(),
                payload = Json.encodeToString(payload),
                type = "PaymentCompleted"
            )

            response.sendRedirect("http://localhost:5173/ui/payment/success/$token")
            //response.sendRedirect("http://localhost:8080/ui/payment/success/$token") // METTERE QUESTO PRIMA DELLA CONSEGNA FINALE
        }else
            response.sendRedirect("http://localhost:8082/api/v1/orders/cancel")
        //return "redirect:http://localhost:5173/ui/payment/success/$token"
    }

    @Operation(
        summary = "Mark payment as cancelled",
        description = "Mark payment for reservation as cancelled after failed PayPal payment"
    )
    @ApiResponse(responseCode = "302", description = "Redirect to payment details page")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "404", description = "Payment not found")
    @GetMapping("/cancel")
    // This endpoint is a PayPal callback, no explicit @PreAuthorize needed,
    // as it's typically set to permitAll() in SecurityConfig
    fun cancelOrder(
        @RequestParam("token") token: String,
        httpSession: HttpSession,
        response: HttpServletResponse
    ) {
        val payment = paymentService.getPaymentByPayPalOrderId(token)

        if (payment == null) {
            throw PaymentNotFound("Payment with token $token not found.")
        }

        paymentService.failPayment(token)

        val payload = payload(payment.reservationId)
        outboxService.createOutboxEvent(
            aggregateType = "payment",
            aggregateId = payment.id.toString(),
            payload = Json.encodeToString(payload),
            type = "PaymentCancelled"
        )

        response.sendRedirect("http://localhost:8080/ui/payment/fail/$token")
        //return "redirect:/api/v1/orders/$token"
    }

    @Operation(
        summary = "Get payment by PayPal token",
        description = "Retrieve payment details using the PayPal order token"
    )
    @ApiResponse(responseCode = "200", description = "Payment details retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Payment not found")
    @GetMapping("/{token}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER','CUSTOMER')")
    fun getOrder(
        @PathVariable("token") token: String,
        httpSession: HttpSession,
        authentication: Authentication
    ): ResponseEntity<PaymentDTO> {

        val jwt= authentication.principal as Jwt

        val roles = (jwt.getClaimAsMap("realm_access")["roles"] as? Collection<*>)?.map { it.toString() } ?: emptyList()

        val payment = paymentService.getPaymentByPayPalOrderId(token)

        if (payment == null) {
            throw PaymentNotFound("Payment with token $token not found.")
        }

        if ("CUSTOMER" in roles) {
            val userId = jwt.claims["sub"] as? String
                ?: return ResponseEntity.status(403).build()

            if (userId!= payment.userId.toString()) {
                return ResponseEntity.status(403).build()
            }
        }


        return ResponseEntity.ok(payment);
    }

    @Operation(
        summary = "Get payment by reservation ID",
        description = "Retrieve payment details using the reservation ID"
    )
    @ApiResponse(responseCode = "200", description = "Payment details retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Payment not found for the reservation")
    @GetMapping("/by-reservation/{reservationId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER','CUSTOMER')")
    fun getPaymentByReservationId(@PathVariable reservationId: Long, authentication: Authentication): ResponseEntity<PaymentDTO> {
        val jwt= authentication.principal as Jwt

        val roles = (jwt.getClaimAsMap("realm_access")["roles"] as? Collection<*>)?.map { it.toString() } ?: emptyList()

        if ("CUSTOMER" in roles) {
            val userId = jwt.claims["sub"] as? String
                ?: return ResponseEntity.status(403).build()

            if (!paymentService.isReservationOwnedBy(reservationId, userId)) {
                return ResponseEntity.status(403).build()
            }
        }

        val payment = paymentService.getPaymentByReservationId(reservationId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(payment)
    }

}