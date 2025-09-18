package polito.wa2.paymentservice.controllers


import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI

@RestControllerAdvice
class PaymentAdvice: ResponseEntityExceptionHandler() {

    //private val loggerSLF4J = LoggerFactory.getLogger(CarModelAdvice::class.java)
    @ExceptionHandler
    fun handlePaymentNotFound(ex: PaymentNotFound): ProblemDetail {
        //loggerSLF4J.error("Car model not found: ${ex.message}")

        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Payment not found"
            detail = ex.message
            type = URI("https://example.org/payment-not-found-error")
        }
    }

    @ExceptionHandler(ReservationPaymentNotFound::class)
    fun handleReservationNotFound(ex: ReservationPaymentNotFound): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Payment with reservation id not found"
            detail = ex.message
            type = URI("https://example.org/reservation-not-found-error")
        }
    }

    @ExceptionHandler(PayPalException::class)
    fun handlePayPalException(ex: PayPalException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.SERVICE_UNAVAILABLE).apply {
            title = "Error during PayPal communication"
            detail = ex.message
            type = URI("https://example.org/paypal-error")
        }
    }
}

class PaymentNotFound(message: String): RuntimeException(message)
class ReservationPaymentNotFound(message: String) : RuntimeException(message)

class PayPalException(message: String) : RuntimeException(message)