package it.polito.wa2.analyticsreportingservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI

@RestControllerAdvice
class AnalyticsReportingControllerAdvice: ResponseEntityExceptionHandler() {

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ProblemDetail {

        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Invalid argument"
            detail = ex.message
            type = URI("https://example.org/invalid-argument-error")
        }
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun noSuchElementHandler(ex: NoSuchElementException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Reservation not found"
            detail= ex.message
            type= URI("https://example.org/not-found-error")
        }
    }

    @ExceptionHandler(UserIdMismatchException::class)
    fun userIdMismatchHandler(ex: UserIdMismatchException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.FORBIDDEN).apply {
            title = "User ID mismatch"
            detail = ex.message
            type = URI("https://example.org/user-id-mismatch-error")
        }
    }
}

class UserIdMismatchException(message: String) : RuntimeException(message)