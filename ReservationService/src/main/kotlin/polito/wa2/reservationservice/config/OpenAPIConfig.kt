package polito.wa2.reservationservice.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.OpenAPI

@Configuration
class OpenAPIConfig{
    @Bean
    fun getOpenApiDocumentation(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("Reservation Service API")
                .description("API documentation for the Reservation Service")
                .version("1.0.0")
        )
}