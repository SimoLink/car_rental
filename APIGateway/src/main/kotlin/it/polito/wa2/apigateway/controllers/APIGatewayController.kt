package it.polito.wa2.apigateway.controllers

import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.ResponseEntity

@RestController
class APIGatewayController {

    @GetMapping("/")
    fun home(): Map<String, Any> {
        return mapOf(
            "message" to "Welcome to the API Gateway",
            "documentation" to "try")
    }

    @GetMapping("/serverLogin")
    fun login(): Map<String, Any> {
        return mapOf(
            "message" to "this is the API Gateway",
            "other" to "new")
    }

    @GetMapping("/api/v1/init-csrf") // Mi serve per inizializzare il token CSRF, NON TOCCARE!
    fun initCsrfToken(request: HttpServletRequest): ResponseEntity<Map<String, String?>> {
        // CsrfTokenRequestAttributeHandler dovrebbe aver reso il token disponibile come attributo della richiesta.
        // I nomi comuni per l'attributo sono CsrfToken.class.getName() o "_csrf".
        // Proviamo ad accedervi. L'atto di accedere e poi usare il token dovrebbe forzare il salvataggio.
        val token = request.getAttribute(CsrfToken::class.java.name) as? CsrfToken
            ?: request.getAttribute("_csrf") as? CsrfToken // "_csrf" è un fallback comune

        return if (token != null) {
            // Accedendo a token.getToken(), ci assicuriamo che il token (potenzialmente deferred) sia risolto.
            // Questo dovrebbe segnalare al CookieCsrfTokenRepository di salvare il cookie nella risposta.
            ResponseEntity.ok(mapOf("headerName" to token.headerName, "tokenValue" to token.token))
        } else {
            // Questo sarebbe inaspettato se CsrfTokenRequestAttributeHandler è configurato e attivo.
            ResponseEntity.status(500).body(mapOf("error" to "CSRF token not found in request attributes by UtilityController"))
        }
    }


    // Da scommentare e adattare!
    @GetMapping("/user/me")
    fun getMe(): Any? {
        return SecurityContextHolder.getContext().authentication
    }


    /*@GetMapping("/")
    fun home(httpServletRequest: HttpServletResponse) {
        httpServletRequest.sendRedirect("/ui")
    }

    @GetMapping("/serverLogin")
    fun login(httpServletResponse: HttpServletResponse) {
        httpServletResponse.sendRedirect("/ui")
    }*/
}