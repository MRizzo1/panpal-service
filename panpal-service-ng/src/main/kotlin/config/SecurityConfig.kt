package com.panpal.service.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
class SecurityConfig {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { authorize ->
                authorize
                    // Allow health endpoint without authentication
                    .requestMatchers("/health", "/health/**").permitAll()
                    // Allow actuator health endpoint without authentication
                    .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                    // Allow Swagger/OpenAPI documentation without authentication
                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                    // All other requests require authentication
                    .anyRequest().authenticated()
            }
            .csrf { it.disable() } // Disable CSRF for API endpoints
            .httpBasic { } // Enable HTTP Basic authentication for other endpoints

        return http.build()
    }
}
