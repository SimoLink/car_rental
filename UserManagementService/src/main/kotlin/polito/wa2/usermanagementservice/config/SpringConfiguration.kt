package polito.wa2.usermanagementservice.config

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class SpringConfiguration : WebMvcConfigurer {
    //override fun addCorsMappings(registry: CorsRegistry) {
        //registry.addMapping("/**")
        //    .allowedOrigins("http://localhost:5173")
        //    .allowedOrigins("http://localhost:8080")
   //         .allowedMethods("GET", "POST", "PUT", "DELETE")
   // }
}
