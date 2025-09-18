package polito.wa2.reservationservice.controllers

import jakarta.validation.ConstraintViolationException
import org.springframework.dao.DataAccessException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI

@RestControllerAdvice
class CarModelAdvice: ResponseEntityExceptionHandler() {

    //private val loggerSLF4J = LoggerFactory.getLogger(CarModelAdvice::class.java)

    @ExceptionHandler(CarModelNotFound::class)
    fun handleCarModelNotFound(ex: CarModelNotFound): ProblemDetail {
        //loggerSLF4J.error("Car model not found: ${ex.message}")

        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Car model not found"
            detail = ex.message
            type = URI("https://example.org/car-model-not-found-error")
        }
    }

    @ExceptionHandler(DuplicateCarModel::class)
    fun handleDuplicateCarModel(ex: DuplicateCarModel): ProblemDetail {
        //loggerSLF4J.error("Duplicate car model: ${ex.message}")

        return ProblemDetail.forStatus(HttpStatus.CONFLICT).apply {
            title = "Duplicate car model"
            detail = ex.message
            type = URI("https://example.org/duplicate-car-model-error")
        }
    }

    @ExceptionHandler(DuplicateVIN::class)
    fun handleDuplicateCarModel(ex: DuplicateVIN): ProblemDetail {

        return ProblemDetail.forStatus(HttpStatus.CONFLICT).apply {
            title = "Duplicate VIN"
            detail = ex.message
            type = URI("https://example.org/duplicate-vin-error")
        }
    }

    @ExceptionHandler(DuplicateLicensePlate::class)
    fun handleDuplicateCarModel(ex: DuplicateLicensePlate): ProblemDetail {

        return ProblemDetail.forStatus(HttpStatus.CONFLICT).apply {
            title = "Duplicate license plate"
            detail = ex.message
            type = URI("https://example.org/duplicate-license-plate-error")
        }
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun noSuchElementHandler(ex: NoSuchElementException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.NOT_FOUND).apply {
            title = "Car model not found"
            detail= ex.message
            type= URI("https://example.org/not-found-error")
        }
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleValidationErrors(ex: ConstraintViolationException): ProblemDetail {
        //loggerSLF4J.error("Constraint violation: ${ex.message}")

        val errors: MutableMap<String, String> = HashMap()
        ex.constraintViolations.forEach { violation ->
            errors[violation.propertyPath.toString()] = violation.message
        }

        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "Validation error"
            this.properties = errors as Map<String, Any>?
            type = URI("https://example.org/validation-error")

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
            title = "Database connection error"
            detail = "There was an error connecting to the database. Please try again later."
            type = URI("https://example.org/database-connection-error")
        }
    }


}

class CarModelNotFound(message: String) : RuntimeException(message)
class DuplicateCarModel(message: String) : RuntimeException(message)
class DuplicateLicensePlate (message : String) : RuntimeException(message)
class DuplicateVIN (message : String) : RuntimeException(message)
