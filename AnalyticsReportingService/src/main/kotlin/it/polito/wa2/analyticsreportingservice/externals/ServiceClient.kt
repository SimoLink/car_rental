package it.polito.wa2.analyticsreportingservice.externals

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestTemplate

@Component
class ServiceClient (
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

    // SUI CONTROLLERS BISOGNA METTERE COME RUOLO ANALYTICS_ROLE

    fun getAllVehicles(): List<Vehicle> {
        val token = getAccessToken()
        val headers = HttpHeaders().apply { setBearerAuth(token) }
        val entity = HttpEntity<Any>(null, headers)

        val url = "$reservationServiceUrl/vehicles/analytics"

        val response = restTemplate.exchange(url, HttpMethod.GET, entity, Array<Vehicle>::class.java)
        return response.body?.toList() ?: emptyList()
    }

//    fun getVehicleById(vehicleId: Long): Map<*, *> {
//        val token = getAccessToken()
//        val headers = HttpHeaders().apply { setBearerAuth(token) }
//        val entity = HttpEntity<Any>(null, headers)
//        val url = "$reservationServiceUrl/api/vehicles/$vehicleId"
//        val response = restTemplate.exchange(url, HttpMethod.GET, entity, Map::class.java)
//        return response.body ?: throw RuntimeException("Vehicle with ID $vehicleId not found")
//    }



}