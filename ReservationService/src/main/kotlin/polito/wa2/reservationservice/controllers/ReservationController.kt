package polito.wa2.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import polito.wa2.reservationservice.dto.ReservationDTO
import polito.wa2.reservationservice.services.ReservationService
import java.time.LocalDateTime
import java.net.URI
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize // Import for @PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.jwt.Jwt
import java.time.LocalDate


@RestController
@RequestMapping("/api/v1/reservations")
@Validated
@Tag(name = "Reservations", description = "Reservation management API")
class ReservationController(private val reservationService: ReservationService) {

    @GetMapping("")
    @Operation(summary = "Get reservations all reservations with optional filters",
        description = "Get all reservations with optional filters such as userId, vehicleId, startDate, and endDate. " +
                "Pagination and sorting are also supported.")
    @ApiResponse(
        responseCode = "200", description = "Reservations retrieved successfully"
    )
    @ApiResponse(
        responseCode = "400", description = "Invalid request parameters"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF','CUSTOMER')")
    fun getAllReservations(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "id") sortBy: String,
        @RequestParam(defaultValue = "ASC") sortDirection: String,
        @RequestParam(required = false) userId: Long?,
        @RequestParam(required = false) vehicleId: Long?,
        @RequestParam(required = false) startDate: LocalDateTime?,
        @RequestParam(required = false) endDate: LocalDateTime?,
        authentication: Authentication
    ): ResponseEntity<List<ReservationDTO>> {

        val jwt= authentication.principal as Jwt
        val roles = (jwt.getClaimAsMap("realm_access")["roles"] as? Collection<*>)?.map { it.toString() } ?: emptyList()


        if ("CUSTOMER" in roles) {
            val authUserId = jwt.claims["sub"] as? String
                ?: return ResponseEntity.status(403).build()

            if (authUserId!= userId.toString()) {
                return ResponseEntity.status(403).build()
            }
        }


        return ResponseEntity.ok(reservationService.getAllReservations(
            page = page,
            size = size,
            sortDirection = sortDirection,
            sortBy = sortBy,
            userId = userId,
            vehicleId = vehicleId,
            startDate = startDate,
            endDate = endDate
        ))
    }

    @Operation(summary = "Get reservation by reservationID",
        description = "retrieve a reservation by its ID")
    @ApiResponse(
        responseCode = "200", description = "Reservation retrieved successfully"
    )
    @ApiResponse(
        responseCode = "404", description = "Reservation not found"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @GetMapping("/{reservationId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'FLEET_MANAGER','CUSTOMER')")
    fun getReservationById(@PathVariable reservationId: Long, authentication: Authentication): ResponseEntity<ReservationDTO?> {
        val jwt= authentication.principal as Jwt
        val roles = (jwt.getClaimAsMap("realm_access")["roles"] as? Collection<*>)?.map { it.toString() } ?: emptyList()


        if ("CUSTOMER" in roles) {
            val authUserId = jwt.claims["sub"] as? String
                ?: return ResponseEntity.status(403).build()

            if (!reservationService.isReservationOwnedBy(reservationId, authUserId)) {
                return ResponseEntity.status(403).build()
            }
        }

        return ResponseEntity.ok(reservationService.getReservationById(reservationId))
    }

    @Operation(summary = "Create a new reservation",
        description = "Create a new reservation for a user and vehicle with start and end dates")
    @ApiResponse(
        responseCode = "201", description = "Reservation created successfully"
    )
    @ApiResponse(
        responseCode = "400", description = "Invalid request parameters"
    )
    @ApiResponse(
        responseCode = "409", description = "Vehicle not available"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @ApiResponse(
        responseCode = "404", description = "User not found"
    )
    @PostMapping("")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF','CUSTOMER')")
    fun createReservation(@RequestBody @Valid reservationDTO: ReservationDTO, authentication: Authentication): ResponseEntity<ReservationDTO> {
        val jwt= authentication.principal as Jwt
        val roles = (jwt.getClaimAsMap("realm_access")["roles"] as? Collection<*>)?.map { it.toString() } ?: emptyList()


        if ("CUSTOMER" in roles) {
            val authUserId = jwt.claims["sub"] as? String
                ?: return ResponseEntity.status(403).build()

            if (authUserId!= reservationDTO.userId.toString()) {
                return ResponseEntity.status(403).build()
            }
        }

        val reservation = reservationService.createReservation(
            userId = reservationDTO.userId,
            vehicleId = reservationDTO.vehicleId,
            startDate = reservationDTO.startDate,
            endDate = reservationDTO.endDate
        )
        val location= URI.create("http://localhost:8080/api/v1/reservations/${reservation.reservationId}")
        return ResponseEntity.created(location).body(reservation)
    }

    @Operation(summary = "Update an existing reservation",
        description = "Update an existing reservation by its ID")
    @ApiResponse(
        responseCode = "200", description = "Reservation updated successfully"
    )
    @ApiResponse(
        responseCode = "400", description = "Invalid request parameters"
    )
    @ApiResponse(
        responseCode = "404", description = "Reservation not found"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @PutMapping("/{reservationId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF', 'CUSTOMER')")
    fun updateReservation(
        @PathVariable reservationId: Long,
        @RequestBody @Valid reservationDTO: ReservationDTO,
        authentication: Authentication
    ): ResponseEntity<ReservationDTO> {
        val jwt= authentication.principal as Jwt
        val roles = (jwt.getClaimAsMap("realm_access")["roles"] as? Collection<*>)?.map { it.toString() } ?: emptyList()


        if ("CUSTOMER" in roles) {
            val authUserId = jwt.claims["sub"] as? String
                ?: return ResponseEntity.status(403).build()

            if (!reservationService.isReservationOwnedBy(reservationId, authUserId)) {
                return ResponseEntity.status(403).build()
            }
        }

        return ResponseEntity.ok(reservationService.updateReservation(
            reservationId = reservationId,
            userId = reservationDTO.userId,
            vehicleId = reservationDTO.vehicleId,
            startDate = reservationDTO.startDate,
            endDate = reservationDTO.endDate
        ))
    }

    @Operation(summary = "Delete a reservation",
        description = "Delete a reservation by its ID")
    @ApiResponse(
        responseCode = "204", description = "Reservation deleted successfully"
    )
    @ApiResponse(
        responseCode = "404", description = "Reservation not found"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{reservationId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF','CUSTOMER')")
    fun deleteReservation(@PathVariable reservationId: Long, authentication: Authentication) : ResponseEntity<Void>{
        val jwt= authentication.principal as Jwt
        val roles = (jwt.getClaimAsMap("realm_access")["roles"] as? Collection<*>)?.map { it.toString() } ?: emptyList()


        if ("CUSTOMER" in roles) {
            val authUserId = jwt.claims["sub"] as? String
                ?: return ResponseEntity.status(403).build()

            if (!reservationService.isReservationOwnedBy(reservationId, authUserId)) {
                return ResponseEntity.status(403).build()
            }
        }

        reservationService.deleteReservation(reservationId)
        return ResponseEntity.noContent().build()

    }

    @Operation(summary = "Pickup a reservation",
        description = "Pickup a reservation by its ID")
    @ApiResponse(
        responseCode = "200", description = "Reservation picked up successfully"
    )
    @ApiResponse(
        responseCode = "404", description = "Reservation not found"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @PutMapping("/{reservationId}/pickup")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')") // Only Managers and Staff can pick up reservations
    fun pickupReservation(@PathVariable reservationId: Long) {
        reservationService.pickupReservation(reservationId)
    }

    @Operation(summary = "Return a reservation",
        description = "Return a reservation by its ID")
    @ApiResponse(
        responseCode = "200", description = "Reservation returned successfully"
    )
    @ApiResponse(
        responseCode = "404", description = "Reservation not found"
    )
    @ApiResponse(
        responseCode = "403", description = "Reservation status not valid"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @PutMapping("/{reservationId}/return")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')") // Only Managers and Staff can return reservations
    fun returnReservation(
        @PathVariable reservationId: Long,
        @RequestBody damage : List<Int>,
        @RequestBody returnDate : LocalDate
    ) {
        reservationService.returnReservation(reservationId, damage.toTypedArray(), returnDate)
    }

}