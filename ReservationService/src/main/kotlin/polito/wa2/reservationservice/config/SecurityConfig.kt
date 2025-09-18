package polito.wa2.reservationservice.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity // Enable method-level security for @PreAuthorize
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.oauth2.jwt.Jwt // Correct import for Jwt
import org.springframework.core.convert.converter.Converter // Missing import for Converter
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import java.util.stream.Collectors

@Configuration
@EnableMethodSecurity // Enables Spring Security's method-level security
@Profile("!test")  // carica solo fuori dal profilo test
class SecurityConfig {

    @Bean
    fun filterChain(httpSecurity: HttpSecurity): SecurityFilterChain {
        httpSecurity
            .authorizeHttpRequests { auth ->
                // Allow unauthenticated access to Swagger UI and API documentation paths
                auth.requestMatchers(
                    "/", "/ui/**", "/index.html", "/favicon.ico",
                    "/static/**", "/css/**", "/js/**", "/images/**",
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/actuator/**" // Common actuator endpoints, if present
                ).permitAll()

                // CarModelController paths
                // GET /api/v1/models, GET /api/v1/models/{carModelId}
                // These are typically public for Browse car models
                auth.requestMatchers("/api/v1/models", "/api/v1/models/*").permitAll()

                // POST, PUT, DELETE /api/v1/models - Restricted to Staff/Managers
                auth.requestMatchers("/api/v1/models/**").hasAnyRole("MANAGER", "STAFF", "FLEET_MANAGER")

                // VehicleController paths
                // GET /api/v1/vehicles/available - Public for searching available vehicles
                auth.requestMatchers("/api/v1/vehicles/available").permitAll()
                // GET /api/v1/vehicles, GET /api/v1/vehicles/{vehicleId} - Public for Browse vehicles
                auth.requestMatchers("/api/v1/vehicles", "/api/v1/vehicles/*").permitAll()

                // POST, PUT, DELETE, PATCH /api/v1/vehicles - Restricted to Staff/Managers/Fleet Managers
                auth.requestMatchers("/api/v1/vehicles/**").hasAnyRole("MANAGER", "STAFF", "FLEET_MANAGER")
                // More granular control for nested resources like notes and maintenances
                auth.requestMatchers("/api/v1/vehicles/*/notes", "/api/v1/vehicles/*/maintenances").hasAnyRole("MANAGER", "STAFF", "FLEET_MANAGER")
                auth.requestMatchers("/api/v1/vehicles/*/notes/*", "/api/v1/vehicles/*/maintenances/*").hasAnyRole("MANAGER", "STAFF", "FLEET_MANAGER")


                // ReservationController paths
                // All reservation operations generally require authentication.
                // More granular role-based access for specific operations will be handled by @PreAuthorize on methods.
                auth.requestMatchers("/api/v1/reservations/**").authenticated()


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