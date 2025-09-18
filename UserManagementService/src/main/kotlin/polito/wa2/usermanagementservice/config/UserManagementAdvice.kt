package polito.wa2.usermanagementservice.config


import org.springframework.dao.DataAccessException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI

@RestControllerAdvice
class UserManagementAdvice: ResponseEntityExceptionHandler() {


    @ExceptionHandler(DuplicateEmail::class)
    fun handleDuplicateEmail(ex: DuplicateEmail): ProblemDetail {

        return ProblemDetail.forStatus(HttpStatus.CONFLICT).apply {
            title = "Duplicate email"
            detail = ex.message
            type = URI("https://example.org/duplicate-email-error")
        }
    }


    @ExceptionHandler(NoSuchElementException::class)
    fun noSuchElementHandler(ex: NoSuchElementException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "User not found"
            detail= ex.message
            type= URI("https://example.org/not-found-error")
        }
    }


    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(ex: MethodArgumentTypeMismatchException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Type mismatch error"
            detail = "Parameter '${ex.name}' should be of type '${ex.requiredType?.simpleName}'"
            type = URI("https://example.org/type-mismatch-error")
        }
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ProblemDetail {
        //loggerSLF4J.error("Illegal argument: ${ex.message}")

        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Invalid argument"
            detail = ex.message
            type = URI("https://example.org/invalid-argument-error")
        }
    }

    @ExceptionHandler(DataAccessException::class)
    fun handleDataAccessException(ex: DataAccessException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.SERVICE_UNAVAILABLE).apply {
            title = ex.message
            detail = "There was an error connecting to the database. Please try again later."
            type = URI("https://example.org/database-connection-error")
        }
    }


}

class DuplicateEmail(message: String) : RuntimeException(message)