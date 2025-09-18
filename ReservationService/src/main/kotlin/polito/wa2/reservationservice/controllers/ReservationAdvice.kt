package polito.wa2.reservationservice.controllers

import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import org.springframework.http.HttpStatus
import java.net.URI

@RestControllerAdvice
class ReservationAdvice : ResponseEntityExceptionHandler() {

    @ExceptionHandler(ReservationNotFound::class)
    fun handleReservationNotFound(ex: ReservationNotFound): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Reservation not found"
            detail = ex.message
            type = URI("https://example.org/reservation-not-found-error")
        }
    }

    @ExceptionHandler(VehicleNotAvailable::class)
    fun handleVehicleNotAvailable(ex: VehicleNotAvailable): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.CONFLICT).apply {
            title = "Vehicle not available"
            detail = ex.message
            type = URI("https://example.org/vehicle-not-available-error")
        }
    }

    @ExceptionHandler(UserNotEligible::class)
    fun handleUserNotElegible(ex: UserNotEligible): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.FORBIDDEN).apply {
            title = "User not elegible"
            detail = ex.message
            type = URI("https://example.org/user-not-elegible-error")
        }
    }

    @ExceptionHandler(ReservationStatusNotValid::class)
    fun handleReservationStatusNotValid(ex: ReservationStatusNotValid): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.FORBIDDEN).apply {
            title = "Reservation status not valid"
            detail = ex.message
            type = URI("https://example.org/reservation-status-not-valid-error")
        }
    }
}


class ReservationNotFound(message: String) : RuntimeException(message)
class VehicleNotAvailable(message: String) : RuntimeException(message)
class UserNotEligible(message: String) : RuntimeException(message)
class ReservationStatusNotValid(message: String) : RuntimeException(message)