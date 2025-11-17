package polito.wa2.reservationservice.dto

import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.Future
import jakarta.validation.constraints.NotNull
import polito.wa2.reservationservice.entities.Reservation
import polito.wa2.reservationservice.entities.Vehicle
import polito.wa2.reservationservice.entities.enums.ReservationStatus
import java.time.LocalDate
import java.time.LocalDateTime

class ReservationDTO(
    @field:NotNull(message = "Id cannot be blank")
    val reservationId: Long,

    @field:NotNull(message = "Start date cannot be blank")
    @field:Future(message = "Start date must be in the future")
    val startDate: LocalDateTime,

    @field:NotNull(message = "End date cannot be blank")
    @field:Future(message = "End date must be in the future")
    val endDate: LocalDateTime,

    @field:NotNull(message = "Vehicle ID cannot be blank")
    val vehicleId: Long,

    @field:NotNull(message = "User ID cannot be blank")
    val userId: String,

    val status: ReservationStatus,

    val returnDate: LocalDateTime? = null
    ){
    @AssertTrue(message = "Start date must be before or equal to end date")
    fun isStartDateBeforeEndDate(): Boolean {
        return startDate.isBefore(endDate) || startDate.isEqual(endDate)
    }
}

fun Reservation.toDTO() : ReservationDTO{
    return ReservationDTO(
        reservationId = this.id,
        startDate = this.startDate,
        endDate = this.endDate,
        vehicleId = this.vehicle.vehicleId,
        status = ReservationStatus.valueOf(this.status),
        userId = this.userId,
        returnDate = this.returnDate
    )
}

fun ReservationDTO.toEntity(vehicle: Vehicle) : Reservation{
    return Reservation(
        id = this.reservationId,
        startDate = this.startDate,
        endDate = this.endDate,
        vehicle = vehicle,
        status = this.status.name,
        userId = this.userId,
        returnDate = this.returnDate
    )
}