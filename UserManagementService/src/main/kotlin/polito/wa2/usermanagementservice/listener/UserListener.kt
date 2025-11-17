package polito.wa2.usermanagementservice.listener

import org.springframework.transaction.annotation.Transactional
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import polito.wa2.usermanagementservice.entities.UserEntity
import polito.wa2.usermanagementservice.services.UserService
import java.time.Duration

@Component
class UserListener (private val userService: UserService) {

    private val logger= LoggerFactory.getLogger(javaClass)

    @KafkaListener(
        topics = ["user.public.users_outbox_events"],
        groupId = "user-service"
    )
    @Transactional
    fun registerUser(message: String, @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment) {
        try{
            if(message.isEmpty()){
                ack.acknowledge()
                return
            }

            // Process the user event here
            logger.info("Received user event: $message")
            val mapper = com.fasterxml.jackson.module.kotlin.jacksonObjectMapper()
            val node = mapper.readTree(message)
            val userId = node["user_id"].asText()
            val userName = node["user_name"].asText()

            // Acknowledge the message after processing

            logger.info("Received user event: $userId, $userName")
            userService.createKeycloakUser(userId, userName)

            ack.acknowledge()
        } catch (e: Exception){
            logger.error("Error processing user event: ${e.message}")
            ack.nack(Duration.ofSeconds(5))
        }
    }
}