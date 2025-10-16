package polito.wa2.trackingservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI

@RestControllerAdvice
class CoordinateAdvice: ResponseEntityExceptionHandler() {
    @ExceptionHandler(VehicleNotFound::class)
    fun handleVehicleNotFound(ex: VehicleNotFound): ProblemDetail {

        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Vehicle not found"
            detail = ex.message
            type = URI("https://example.org/vehicle-not-found-error")
        }
    }
}
class VehicleNotFound(message: String) : RuntimeException(message)
