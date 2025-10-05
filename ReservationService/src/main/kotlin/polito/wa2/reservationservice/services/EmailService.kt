package polito.wa2.reservationservice.services

import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service
import org.slf4j.LoggerFactory

@Service
class EmailService(
    private val mailSender: JavaMailSender
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun sendReservationCancellationEmail(
        customerEmail: String,
        customerName: String,
        reservationId: String,
        reason: String? = null
    ) {
        try {
            val message = SimpleMailMessage().apply {
                setTo(customerEmail)
                setSubject("Prenotazione #$reservationId cancellata")
                setText("""
                    Gentile $customerName,
                    
                    La informiamo che la sua prenotazione #$reservationId è stata cancellata.
                    ${reason?.let { "\nMotivo: $it" } ?: ""}
                    
                    Per ulteriori informazioni non esiti a contattarci.
                    
                    Cordiali saluti,
                    Il Team Car Sharing
                """.trimIndent())
                setFrom("noreply@carsharing.com")
            }

            mailSender.send(message)
            logger.info("✉️ Email di cancellazione inviata a: $customerEmail")
        } catch (e: Exception) {
            logger.error("❌ Errore nell'invio email: ${e.message}", e)
            // Non bloccare l'operazione se l'email fallisce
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
                setSubject("Modifica auto - Prenotazione #$reservationId")
                setText("""
                    Gentile $customerName,
                    
                    La informiamo che l'auto della sua prenotazione #$reservationId è stata modificata:
                    
                    Auto precedente: $oldCarModel
                    Nuova auto: $newCarModel
                    
                    Ci scusiamo per l'inconveniente.
                    
                    Cordiali saluti,
                    Il Team Car Sharing
                """.trimIndent())
                setFrom("noreply@carsharing.com")
            }

            mailSender.send(message)
            logger.info("✉️ Email di cambio auto inviata a: $customerEmail")
        } catch (e: Exception) {
            logger.error("❌ Errore nell'invio email: ${e.message}", e)
        }
    }
}