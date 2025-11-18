package polito.wa2.trackingservice.externals

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestTemplate

@Component
class ReservationServiceClient(
    private val restTemplate: RestTemplate,
    @Value("\${keycloak.client-id}") private val clientId: String,
    @Value("\${keycloak.client-secret}") private val clientSecret: String,
    @Value("\${keycloak.token-uri}") private val tokenUri: String,
    @Value("\${reservation.service.url}") private val reservationServiceUrl: String
) {
    private fun getAccessToken(): String {
        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_FORM_URLENCODED
        }

        val body = LinkedMultiValueMap<String, String>().apply {
            add("grant_type", "client_credentials")
            add("client_id", clientId)
            add("client_secret", clientSecret)
        }

        val request = HttpEntity(body, headers)

        val response = restTemplate.postForEntity(tokenUri, request, Map::class.java)
        return response.body?.get("access_token") as String
    }

    fun getVehicleById(vehicleId: Long): Boolean {
        val token = getAccessToken()
        val headers = HttpHeaders().apply { setBearerAuth(token) }
        val entity = HttpEntity<Any>(null, headers)
        val url = "$reservationServiceUrl/vehicles/$vehicleId"
        try {
            val response = restTemplate.exchange(url, org.springframework.http.HttpMethod.GET, entity, Map::class.java)
            return response.body != null
        } catch (e: Exception) {
            return false
        }
    }

    fun getReservationById(reservationId: Long): Boolean {
        val token = getAccessToken()
        val headers = HttpHeaders().apply { setBearerAuth(token) }
        val entity = HttpEntity<Any>(null, headers)
        val url = "$reservationServiceUrl/reservations/$reservationId"
        try{
            val response = restTemplate.exchange(url, org.springframework.http.HttpMethod.GET, entity, Map::class.java)
            return response.body != null
        } catch (e: Exception){
            return false
        }
//        val response = restTemplate.exchange(url, org.springframework.http.HttpMethod.GET, entity, Map::class.java)
    }
}