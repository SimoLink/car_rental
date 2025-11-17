package it.polito.wa2.analyticsreportingservice.config

import com.zaxxer.hikari.HikariDataSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import javax.sql.DataSource

@Configuration
class AppDataSourceConfig {

    @Bean
    fun dataSource(
        @Value("\${spring.datasource.url}") dbUrl: String,
        @Value("\${spring.datasource.username}") dbUser: String,
        @Value("\${spring.datasource.password}") dbPassword: String
    ): DataSource {
        val dataSource = HikariDataSource()
        dataSource.jdbcUrl = dbUrl
        dataSource.username = dbUser
        dataSource.password = dbPassword
        return dataSource
    }
}