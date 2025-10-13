package it.polito.wa2.analyticsreportingservice.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity // Enables Spring Security's web security features
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity // Added for consistency if method-level security is desired
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.oauth2.jwt.Jwt // Correct import for Jwt
import org.springframework.core.convert.converter.Converter // Missing import for Converter
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import java.util.stream.Collectors

@Configuration
@EnableWebSecurity // Enables Spring Security's web security features
@EnableMethodSecurity // Added for consistency if method-level security is desired
@Profile("!test")  // carica solo fuori dal profilo test
class SecurityConfig {

    @Bean
    fun filterChain(httpSecurity: HttpSecurity): SecurityFilterChain {
        httpSecurity
            .authorizeHttpRequests { auth ->
                // Allow unauthenticated access to Swagger UI and API documentation paths
                auth.requestMatchers(
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/actuator/**" // Common actuator endpoints, if present
                ).permitAll()
                // All other requests must be authenticated
                auth.anyRequest().authenticated()
            }
            .oauth2ResourceServer { oauth2 ->
                // Configure this service as an OAuth2 Resource Server for JWT tokens
                oauth2.jwt { jwt ->
                    // Use the custom KeycloakRealmRoleConverter
                    jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())
                }
            }
            // Configure session management to be stateless, typical for REST APIs
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            // Disable CSRF for API-only services (consider enabling for browser-based clients)
            .csrf { it.disable() }
        return httpSecurity.build()
    }

    // Bean to convert JWT claims into Spring Security GrantedAuthorities using the custom converter
    @Bean
    fun jwtAuthenticationConverter(): JwtAuthenticationConverter {
        val jwtAuthenticationConverter = JwtAuthenticationConverter()
        // Set the custom converter for extracting authorities
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(KeycloakRealmRoleConverter())
        return jwtAuthenticationConverter
    }

    // Custom Converter to extract roles from Keycloak JWT claims
    class KeycloakRealmRoleConverter : Converter<Jwt, Collection<GrantedAuthority>> {
        override fun convert(jwt: Jwt): Collection<GrantedAuthority> {
            // Get the "realm_access" claim, which contains roles in Keycloak JWTs
            val realmAccess = jwt.getClaimAsMap("realm_access")

            // If "realm_access" claim is null or empty, return an empty list of authorities
            if (realmAccess == null || realmAccess.isEmpty()) {
                return emptyList()
            }

            // Extract the "roles" list from the "realm_access" map
            // It's safe to cast to List<String> as Keycloak typically sends roles as a list of strings
            val roles = realmAccess["roles"] as List<String>

            // Map each role string to a SimpleGrantedAuthority with the "ROLE_" prefix
            return roles.stream()
                .map { role: String -> SimpleGrantedAuthority("ROLE_" + role) }
                .collect(Collectors.toList())
        }
    }
}