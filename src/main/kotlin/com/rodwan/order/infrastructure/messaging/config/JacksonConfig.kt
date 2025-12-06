package com.rodwan.order.infrastructure.messaging.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.KotlinModule
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary

@Configuration
class JacksonConfig {
    @Bean
    @Primary
    fun objectMapper(): ObjectMapper =
        ObjectMapper().apply {
            // Register Kotlin module for data classes
            registerModule(KotlinModule.Builder().build())

            // Register Java Time module for LocalDateTime, Instant, etc.
            registerModule(JavaTimeModule())

            // Don't write dates as timestamps
            disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

            // Pretty print for debugging (disable in production)
            enable(SerializationFeature.INDENT_OUTPUT)
        }
}
