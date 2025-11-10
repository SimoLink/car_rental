package polito.wa2.reservationservice.services

import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service
import org.slf4j.LoggerFactory
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class EmailService(
    private val mailSender: JavaMailSender
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    fun sendReservationCancellationEmail(
        customerEmail: String,
        customerName: String,
        reservationId: String,
        reason: String? = null
    ) {
        try {
            val message = SimpleMailMessage().apply {
                setTo(customerEmail)
                setSubject("Reservation #$reservationId cancelled")
                setText(
                    """
                    Dear $customerName,

                    We inform you that your reservation #$reservationId has been cancelled.
                    ${reason?.let { "\nReason: $it" } ?: ""}
                    
                    For further information, please contact our support team.

                    Best regards,
                    The Car Sharing Team
                    """.trimIndent()
                )
                setFrom("noreply@carsharing.com")
            }

            mailSender.send(message)
            logger.info("✉️ Cancellation email sent to: $customerEmail")
        } catch (e: Exception) {
            logger.error("❌ Error sending cancellation email: ${e.message}", e)
        }
    }

    fun sendCarChangeEmail(
        customerEmail: String,
        customerName: String,
        reservationId: String,
        oldCarModel: String,
        newCarModel: String
    ) {
        try {
            val message = SimpleMailMessage().apply {
                setTo(customerEmail)
                setSubject("Vehicle change - Reservation #$reservationId")
                setText(
                    """
                    Dear $customerName,

                    We inform you that the vehicle assigned to your reservation #$reservationId has been changed.

                    Previous car: $oldCarModel
                    New car: $newCarModel

                    We apologize for the inconvenience.

                    Best regards,
                    The Car Sharing Team
                    """.trimIndent()
                )
                setFrom("noreply@carsharing.com")
            }

            mailSender.send(message)
            logger.info("✉️ Car change email sent to: $customerEmail")
        } catch (e: Exception) {
            logger.error("❌ Error sending car change email: ${e.message}", e)
        }
    }

    fun sendReservationConfirmationEmail(
        customerEmail: String,
        customerName: String,
        reservationId: String,
        carModel: String,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ) {
        try {
            val message = SimpleMailMessage().apply {
                setTo(customerEmail)
                setSubject("Reservation #$reservationId confirmed")
                setText(
                    """
                    Dear $customerName,

                    Your reservation #$reservationId has been successfully created.

                    Vehicle: $carModel
                    Pickup: ${startDate.format(formatter)}
                    Return: ${endDate.format(formatter)}

                    Thank you for choosing our service.

                    Best regards,
                    The Car Sharing Team
                    """.trimIndent()
                )
                setFrom("noreply@carsharing.com")
            }

            mailSender.send(message)
            logger.info("✉️ Reservation confirmation email sent to: $customerEmail")
        } catch (e: Exception) {
            logger.error("❌ Error sending reservation confirmation email: ${e.message}", e)
        }
    }

    fun sendReservationUpdateEmail(
        customerEmail: String,
        customerName: String,
        reservationId: String,
        carModel: String,
        newStartDate: LocalDateTime,
        newEndDate: LocalDateTime
    ) {
        try {
            val message = SimpleMailMessage().apply {
                setTo(customerEmail)
                setSubject("Reservation #$reservationId updated")
                setText(
                    """
                    Dear $customerName,

                    Your reservation #$reservationId has been updated successfully.

                    Vehicle: $carModel
                    New pickup date: ${newStartDate.format(formatter)}
                    New return date: ${newEndDate.format(formatter)}

                    Thank you for using our service.

                    Best regards,
                    The Car Sharing Team
                    """.trimIndent()
                )
                setFrom("noreply@carsharing.com")
            }

            mailSender.send(message)
            logger.info("✉️ Reservation update email sent to: $customerEmail")
        } catch (e: Exception) {
            logger.error("❌ Error sending reservation update email: ${e.message}", e)
        }
    }

    fun sendPickupConfirmationEmail(
        customerEmail: String,
        customerName: String,
        reservationId: String
    ) {
        try {
            val message = SimpleMailMessage().apply {
                setTo(customerEmail)
                setSubject("Pickup confirmed - Reservation #$reservationId")
                setText(
                    """
                    Dear $customerName,

                    The pickup for your reservation #$reservationId has been confirmed.
                    Enjoy your trip!

                    Best regards,
                    The Car Sharing Team
                    """.trimIndent()
                )
                setFrom("noreply@carsharing.com")
            }

            mailSender.send(message)
            logger.info("✉️ Pickup confirmation email sent to: $customerEmail")
        } catch (e: Exception) {
            logger.error("❌ Error sending pickup confirmation email: ${e.message}", e)
        }
    }

    fun sendReturnConfirmationEmail(
        customerEmail: String,
        customerName: String,
        reservationId: String,
        returnDate: LocalDateTime
    ) {
        try {
            val message = SimpleMailMessage().apply {
                setTo(customerEmail)
                setSubject("Vehicle returned - Reservation #$reservationId")
                setText(
                    """
                    Dear $customerName,

                    We confirm that your vehicle for reservation #$reservationId was successfully returned on ${returnDate}.

                    Thank you for renting with us. We hope to see you again soon!

                    Best regards,
                    The Car Sharing Team
                    """.trimIndent()
                )
                setFrom("noreply@carsharing.com")
            }

            mailSender.send(message)
            logger.info("✉️ Return confirmation email sent to: $customerEmail")
        } catch (e: Exception) {
            logger.error("❌ Error sending return confirmation email: ${e.message}", e)
        }
    }
}
