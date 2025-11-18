package polito.wa2.reservationservice.services

import kotlinx.serialization.json.Json
import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value // Rimuovi se userServiceUrl non è più usato
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate // Rimuovi se non usato per altre chiamate
import polito.wa2.reservationservice.controllers.ReservationNotFound
import polito.wa2.reservationservice.controllers.ReservationStatusNotValid
import polito.wa2.reservationservice.controllers.UserNotEligible
import polito.wa2.reservationservice.controllers.VehicleNotAvailable
import polito.wa2.reservationservice.dto.ReservationDTO
import polito.wa2.reservationservice.dto.toDTO
import polito.wa2.reservationservice.dto.toEntity
import polito.wa2.reservationservice.entities.enums.ReservationStatus
import polito.wa2.reservationservice.repositories.ReservationSpecification
import polito.wa2.reservationservice.externals.UserManagementServiceClient // <--- IMPORT HERE
import java.time.LocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import polito.wa2.reservationservice.outbox.OutBoxCancellationDTO
import polito.wa2.reservationservice.outbox.OutBoxCreationDTO
import polito.wa2.reservationservice.outbox.OutBoxReturnDTO
import polito.wa2.reservationservice.outbox.OutBoxUpdateDTO
import polito.wa2.reservationservice.repositories.MaintenanceRecordRepository
import java.time.LocalDate

fun calculateCarLevel(
    costPerDay: Double,
    days: Long
): Int {
    val base = costPerDay * days
    return when {
        base < 300 -> 20
        base < 1000 -> 50
        base < 3000 -> 70
        else -> 90
    }
}


@Service
class ReservationService(
    private val reservationRepository: polito.wa2.reservationservice.repositories.ReservationRepository,
    private val vehicleRepository: polito.wa2.reservationservice.repositories.VehicleRepository,
    private val maintenanceRecordRepository: polito.wa2.reservationservice.repositories.MaintenanceRecordRepository,
    // private val restTemplate: RestTemplate,
    // @Value("\${user.service.url}")
    // private val userServiceUrl: String,
    private val outboxService: polito.wa2.reservationservice.outbox.OutboxService,
    private val userManagementServiceClient: UserManagementServiceClient,
    private val emailService: EmailService

) {

    private val logger = LoggerFactory.getLogger(javaClass)

// ReservationService.kt -> getAllReservations

    fun getAllReservations(
        page: Int,
        size: Int,
        sortDirection: String,
        sortBy: String,
        userId: String?,
        vehicleId: Long?,
        startDate: LocalDateTime?,
        endDate: LocalDateTime? ): List<ReservationDTO> {
        logger.info("Fetching reservations with filters")
        if (sortDirection != "ASC" && sortDirection != "DESC") {
            throw IllegalArgumentException("Invalid sort direction: $sortDirection. Allowed values are 'ASC' or 'DESC'.")
        }

        // --- INIZIO BLOCCO MODIFICATO ---
        val sortFieldMapping = mapOf(
            "id" to "id",
            "startDate" to "startDate",
            "endDate" to "endDate",
            "status" to "status",
            "userId" to "userId",
            "vehicleId" to "vehicle.vehicleId" // Mappiamo "vehicleId" al path corretto
        )

        if (!sortFieldMapping.containsKey(sortBy)) {
            throw IllegalArgumentException("Invalid sort field: $sortBy.")
        }

        val actualSortBy = sortFieldMapping[sortBy]!! // Otteniamo il path corretto per l'ordinamento
        // --- FINE BLOCCO MODIFICATO ---


        if (page < 0 || size <= 0) {
            throw IllegalArgumentException("Page must be greater than or equal to 0 and size must be greater than 0")
        }
        if (startDate != null) {
            if(endDate!=null && startDate > endDate) {
                throw IllegalArgumentException("Start date must be before end date")
            }
        }
        val pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Order(Sort.Direction.valueOf(sortDirection.uppercase()), actualSortBy)) // <-- USA IL CAMPO MAPPATO
        )

        val spec = ReservationSpecification.buildReservationSpecification(userId, vehicleId, startDate, endDate)

        val reservationsPage = reservationRepository.findAll(spec, pageable)

        return reservationsPage.content.map { it.toDTO() }
    }

    fun getReservationById(reservationId: Long): ReservationDTO? {
        return (reservationRepository.findByIdOrNull(reservationId)?:
        throw ReservationNotFound("Reservation with $reservationId ID not found")).toDTO()
    }

    @Transactional
    fun createReservation(
        userId: String,
        vehicleId: Long,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): ReservationDTO {


        if(!reservationRepository.isCarAvailable(vehicleId, startDate, endDate, 0)) {
            throw VehicleNotAvailable("Vehicle not available")
        }
        if(!maintenanceRecordRepository.isCarAvailable(vehicleId,startDate,endDate)) {
            throw VehicleNotAvailable("Vehicle not available due to maintenance")
        }
        val vehicle = vehicleRepository.lockVehicleById(vehicleId)
            ?: throw NoSuchElementException("Vehicle not found")

        val user = try{
            // USE UserManagementServiceClient
            userManagementServiceClient.getUserDetails(userId)
        } catch (e: Exception) {
            logger.error("Error fetching user details for ID: $userId", e)
            throw NoSuchElementException("User with id $userId not found or unreachable service: ${e.message}")
        }

        val score = calculateCarLevel(vehicle.carModel.costPerDay,
            (endDate.toLocalDate().toEpochDay() - startDate.toLocalDate().toEpochDay())
        )

        if((user["reliabilityScore"] as? Int ?: 0)  < score) {
            throw UserNotEligible("User with id $userId is not elegible to book this vehicle")
        }

        val reservation = ReservationDTO(
            reservationId = 0,
            startDate = startDate,
            endDate = endDate,
            vehicleId = vehicleId,
            status = ReservationStatus.valueOf("PENDING_PAYMENT"),
            userId = userId
        )



        val res = reservationRepository.save(reservation.toEntity(vehicle)).toDTO()
        val payload= OutBoxCreationDTO(
            reservationId = res.reservationId,
            userId = res.userId,
            brand = vehicle.carModel.brand,
            carModel = vehicle.carModel.model,
            modelYear = vehicle.carModel.modelYear,
            segment = vehicle.carModel.segment,
            airConditioning = vehicle.carModel.airConditioning,
            usb = vehicle.carModel.infotainmentOptions.contains("usb"),
            radio = vehicle.carModel.infotainmentOptions.contains("radio"),
            bluetooth = vehicle.carModel.infotainmentOptions.contains("bluetooth"),
            category = vehicle.carModel.category,
            engineType = vehicle.carModel.engineType,
            transmissionType = vehicle.carModel.transmissionType,
            costPerDay = vehicle.carModel.costPerDay,
            vin = vehicle.vin,
            startDate = res.startDate.toString(),
            endDate = res.endDate.toString(),
            price = vehicle.carModel.costPerDay * (reservation.endDate.toLocalDate().toEpochDay() - reservation.startDate.toLocalDate().toEpochDay())
        )

        outboxService.createOutboxEvent(
            aggregateType = "reservation",
            aggregateId = res.reservationId.toString(),
            payload = Json.encodeToString(payload),
            type = "ReservationCreation"
        )

        try {
            emailService.sendReservationConfirmationEmail(
                customerEmail = user["email"] as String,
                customerName = user["name"] as String,
                reservationId = res.reservationId.toString(),
                carModel = vehicle.carModel.model,
                startDate = startDate,
                endDate = endDate
            )
        } catch (e: Exception) {
            logger.error("Failed to send reservation confirmation email: ${e.message}")
        }

        logger.info("Created new reservation with id ${res.reservationId} for vehicle with id $vehicleId for user with id $userId")
        return res
    }

    @Transactional
    fun updateReservation(
        reservationId: Long,
        userId: String,
        vehicleId: Long
    ): ReservationDTO {
        val vehicle = vehicleRepository.lockVehicleById(vehicleId)
            ?: throw NoSuchElementException("Vehicle with id $vehicleId not found")
        val reservation = reservationRepository.lockReservationByReservationId(reservationId)
            ?: throw ReservationNotFound("Reservation with id $reservationId not found")

        val user = try{
            // USE UserManagementServiceClient
            userManagementServiceClient.getUserDetails(userId)
        } catch (e: Exception) {
            logger.error("Error fetching user details for ID: $userId", e)
            throw NoSuchElementException("User with id $userId not found or unreachable service: ${e.message}")
        }
        val score = calculateCarLevel(vehicle.carModel.costPerDay,
            (reservation.endDate.toLocalDate().toEpochDay() - reservation.startDate.toLocalDate().toEpochDay())
        )

        if((user["reliabilityScore"] as? Int ?: 0)  < score) { // user is now Map<*, *>
            throw UserNotEligible("User with id $userId is not elegible to book this vehicle")
        }
        if (reservation.userId != userId) {
            throw IllegalArgumentException("User ID does not match the reservation's user ID")
        }
        if(!reservationRepository.isCarAvailable(vehicleId, reservation.startDate, reservation.endDate, reservationId)) {
            throw VehicleNotAvailable("Vehicle with id $vehicleId is not available for the selected dates.")
        }

        reservation.vehicle = vehicle
        val payload= OutBoxUpdateDTO(
            reservationId = reservation.id,
            userId = reservation.userId,
            brand = vehicle.carModel.brand,
            carModel = vehicle.carModel.model,
            modelYear = vehicle.carModel.modelYear,
            segment = vehicle.carModel.segment,
            airConditioning = vehicle.carModel.airConditioning,
            usb = vehicle.carModel.infotainmentOptions.contains("usb"),
            radio = vehicle.carModel.infotainmentOptions.contains("radio"),
            bluetooth = vehicle.carModel.infotainmentOptions.contains("bluetooth"),
            category = vehicle.carModel.category,
            engineType = vehicle.carModel.engineType,
            transmissionType = vehicle.carModel.transmissionType,
            costPerDay = vehicle.carModel.costPerDay,
            vin = vehicle.vin
        )

        outboxService.createOutboxEvent(
            aggregateType = "reservation",
            aggregateId = reservation.id.toString(),
            payload = Json.encodeToString(payload),
            type = "ReservationUpdate"
        )

        val res = reservationRepository.save(reservation).toDTO()

        try {
            emailService.sendReservationUpdateEmail(
                customerEmail = user["email"] as String,
                customerName = user["name"] as String,
                reservationId = res.reservationId.toString(),
                carModel = vehicle.carModel.model,
                newStartDate = reservation.startDate,
                newEndDate = reservation.endDate
            )
        } catch (e: Exception) {
            logger.error("Failed to send reservation update email: ${e.message}")
        }

        logger.info("Updated reservation with id ${res.reservationId} for vehicle with id $vehicleId for user with id $userId")
        return res
    }

    @Transactional
    fun deleteReservation(reservationId: Long, reason: String? = null) {
        val reservation = reservationRepository.lockReservationByReservationId(reservationId)
            ?: throw ReservationNotFound("Reservation with $reservationId ID not found")

        // 📧 Recupera i dati utente
        val customer = try {
            userManagementServiceClient.getUserDetails(reservation.userId)
        } catch (e: Exception) {
            logger.error("Error fetching user details for email notification: ${e.message}")
            null
        }

        val payload= OutBoxCancellationDTO(
            reservationId = reservation.id
        )

        outboxService.createOutboxEvent(
            aggregateType = "reservation",
            aggregateId = reservation.id.toString(),
            payload = Json.encodeToString(payload),
            type = "ReservationDeletion"
        )

        reservationRepository.delete(reservation)
        logger.info("Deleted reservation with id $reservationId")

        // 📧 Invia email di notifica
        if (customer != null) {
            try {
                emailService.sendReservationCancellationEmail(
                    customerEmail = customer["email"] as String,
                    customerName = customer["name"] as String,
                    reservationId = reservationId.toString(),
                    reason = reason
                )
            } catch (e: Exception) {
                logger.error("Failed to send cancellation email: ${e.message}")
                // Non bloccare l'operazione se l'email fallisce
            }
        }
    }

    @Transactional
    fun pickupReservation(reservationId: Long) {
        val reservation = reservationRepository.lockReservationByReservationId(reservationId)
            ?: throw ReservationNotFound("Reservation with $reservationId ID not found")
        if(reservation.status != ReservationStatus.valueOf("CONFIRMED").name) {
            throw ReservationStatusNotValid("Reservation with id $reservationId is not in a state that allows pickup")
        }
        reservation.status = ReservationStatus.IN_USE.name
        reservationRepository.save(reservation)

        try {
            val user = userManagementServiceClient.getUserDetails(reservation.userId)
            emailService.sendPickupConfirmationEmail(
                customerEmail = user["email"] as String,
                customerName = user["name"] as String,
                reservationId = reservationId.toString()
            )
        } catch (e: Exception) {
            logger.error("Failed to send pickup confirmation email: ${e.message}")
        }

        logger.info("Picked up reservation with id $reservationId")
    }


    @Transactional
    fun returnReservation(reservationId: Long, damage: Array<Int>, returnDate: LocalDateTime, kmDriven: Int) {
        val reservation = reservationRepository.lockReservationByReservationId(reservationId)
            ?: throw ReservationNotFound("Reservation with $reservationId ID not found")

        if(reservation.status != ReservationStatus.valueOf("IN_USE").name) {
            throw ReservationStatusNotValid("Reservation with id $reservationId is not in a state that allows returns")
        }

        if (kmDriven< 0) {
            throw IllegalArgumentException("Kilometers driven cannot be negative")
        }

        val vehicle = vehicleRepository.lockVehicleById(reservation.vehicle.vehicleId)
            ?: throw NoSuchElementException("Vehicle with id ${reservation.vehicle.vehicleId} not found")
        vehicle.kilometresTravelled += kmDriven
        vehicleRepository.save(vehicle)
        reservation.status = ReservationStatus.COMPLETED.name
        reservation.returnDate = returnDate

        var delta = 0
        if(damage.isNotEmpty()) damage.forEach { delta -= it } else delta += 5

        userManagementServiceClient.getUserDetails(reservation.userId)
        userManagementServiceClient.updateUserReliability(reservation.userId, delta)
        reservationRepository.save(reservation)

        try {
            val user = userManagementServiceClient.getUserDetails(reservation.userId)
            emailService.sendReturnConfirmationEmail(
                customerEmail = user["email"] as String,
                customerName = user["name"] as String,
                reservationId = reservationId.toString(),
                returnDate = returnDate
            )
        } catch (e: Exception) {
            logger.error("Failed to send return confirmation email: ${e.message}")
        }

        val payload= OutBoxReturnDTO(
            reservationId = reservationId,
            returnDate = returnDate.toString(),
            kmDriven = kmDriven
        )

        outboxService.createOutboxEvent(
            aggregateType = "reservation",
            aggregateId = reservation.id.toString(),
            payload = Json.encodeToString(payload),
            type = "ReservationReturn"
        )

        logger.info("Returned reservation with id $reservationId")
    }


    fun updateReservationStatus(reservationId: Long, status: String) {
        val reservation = reservationRepository.findByIdOrNull(reservationId)
            ?: throw ReservationNotFound("Reservation with $reservationId ID not found")
        reservation.status = status
        logger.info("Updated reservation with id $reservationId to status $status")
    }

    fun isReservationOwnedBy(reservationId: Long, userId: String): Boolean {
        val reservation = reservationRepository.findByIdOrNull(reservationId)
            ?: throw ReservationNotFound("Reservation with $reservationId ID not found")
        return reservation.userId == userId
    }
}