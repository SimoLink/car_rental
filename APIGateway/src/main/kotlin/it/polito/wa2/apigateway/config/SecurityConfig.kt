package it.polito.wa2.apigateway.config

import it.polito.wa2.apigateway.outbox.OutboxService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler
import org.springframework.security.web.csrf.CookieCsrfTokenRepository
import org.springframework.security.web.csrf.CsrfTokenRepository
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import java.util.Arrays

@EnableWebSecurity
@Configuration
class SecurityConfig(val crr: ClientRegistrationRepository, val outboxService: OutboxService) {
    fun oidcLogoutSuccessHandler() = OidcClientInitiatedLogoutSuccessHandler(crr).also {
        it.setPostLogoutRedirectUri("{baseUrl}/ui?logout")
    }

    @Bean
    fun securityFilterChain(httpSecurity: HttpSecurity): SecurityFilterChain {
        httpSecurity
            .cors { }
            .authorizeHttpRequests {
                it
                    .requestMatchers("/",
                        "/ui/**",
                        "/index.html",
                        "/favicon.ico",
                        "/static/**",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/oauth2/**",
                        "/login/**",
                        "/api/v1/init-csrf",
                        "/user/me").permitAll()
                    .requestMatchers(
                        "/api/v1/models",
                        "/api/v1/models/*",
                        "/api/v1/vehicles/available",
                        "/api/v1/vehicles",
                        "/api/v1/vehicles/*"
                    ).permitAll()
                    .requestMatchers("/serverLogin").authenticated()
                    .anyRequest().authenticated()
            }
            .oauth2Login { oauth2Login ->
                oauth2Login
                    .successHandler(customAuthenticationSuccessHandler())
            }
            .csrf { csrf ->
                // Abilita CSRF
                // Usa CookieCsrfTokenRepository per salvare il token CSRF in un cookie HttpOnly
                // Questo rende il token accessibile al frontend per includerlo nelle richieste
                csrf.csrfTokenRepository(csrfTokenRepository())

                // Configura un CsrfTokenRequestAttributeHandler per includere il token come attributo della richiesta
                // Questo è utile per i templating engine (es. Thymeleaf)
                // Ma non è strettamente necessario per le SPA che leggono il cookie
                csrf.csrfTokenRequestHandler(CsrfTokenRequestAttributeHandler())
            }
            .logout {
                it.logoutSuccessHandler(oidcLogoutSuccessHandler())
            }

        return httpSecurity.build()
    }

    @Bean
    fun customAuthenticationSuccessHandler(): AuthenticationSuccessHandler {
        return AuthenticationSuccessHandler { request, response, authentication ->

            val principal = authentication.principal
            if (principal is OidcUser) {
                val uuid = principal.getClaim<String>("sub")
                val username = principal.preferredUsername

                if (uuid != null && username != null) {
                    outboxService.createOutboxEvent(uuid, username)
                }
            }

            val handler = SavedRequestAwareAuthenticationSuccessHandler()
          handler.setDefaultTargetUrl("http://localhost:5173/") // <-- URL di destinazione dopo il login
//            handler.setDefaultTargetUrl("http://localhost:8080/") // METTERE QUESTO PRIMA DELLA CONSEGNA FINALE
            handler.setAlwaysUseDefaultTargetUrl(true)

            handler.onAuthenticationSuccess(request, response, authentication)
        }
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration()
        configuration.allowedOrigins = Arrays.asList("http://localhost:5173")
//        configuration.allowedOrigins = Arrays.asList("http://localhost:8080") // METTERE QUESTO PRIMA DELLA CONSEGNA FINALE
        configuration.allowedMethods = Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS")
        configuration.allowedHeaders = Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept", "Origin", "Access-Control-Request-Method", "Access-Control-Request-Headers", "X-XSRF-TOKEN")
        configuration.allowCredentials = true
        configuration.maxAge = 3600L

        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        return source
    }


    // Bean per configurare come il token CSRF viene generato e memorizzato
    @Bean
    fun csrfTokenRepository(): CsrfTokenRepository {
        // Memorizza il token CSRF in un cookie con nome XSRF-TOKEN
        // Imposta HttpOnly a false per permettere a JavaScript di leggerlo
        val repository = CookieCsrfTokenRepository.withHttpOnlyFalse()
        repository.setCookiePath("/") // Assicurati che il cookie sia disponibile per tutti i path
        return repository
    }
}