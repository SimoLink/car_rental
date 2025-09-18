package polito.wa2.reservationservice.externals

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.*
import org.springframework.stereotype.Component
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestTemplate

@Component
class UserManagementServiceClient(
    private val restTemplate: RestTemplate,
    @Value("\${keycloak.client-id}") private val clientId: String,
    @Value("\${keycloak.client-secret}") private val clientSecret: String,
    @Value("\${keycloak.token-uri}") private val tokenUri: String,
    @Value("\${user.service.url}") private val userManagementServiceUrl: String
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

    fun getUserDetails(userId: String): Map<*, *> {
        val token = getAccessToken()
        val headers = HttpHeaders().apply { setBearerAuth(token) }
        val entity = HttpEntity<Any>(null, headers)
        val url = "$userManagementServiceUrl/users/$userId"
        val response = restTemplate.exchange(url, HttpMethod.GET, entity, Map::class.java)
        return response.body ?: throw RuntimeException("User details not found for $userId")
    }

    fun updateUserReliability(userId: String, delta: Int) {
        val token = getAccessToken()
        val headers = HttpHeaders().apply {
            setBearerAuth(token)
            contentType = MediaType.APPLICATION_JSON
        }
        val entity = HttpEntity(delta, headers)

        val url = "$userManagementServiceUrl/users/$userId/reliability"
        try {
            restTemplate.exchange(url, HttpMethod.PUT, entity, Void::class.java)
        } catch (e: Exception) {
            throw RuntimeException("Failed to update reliability for user $userId: ${e.message}", e)
        }
    }
}