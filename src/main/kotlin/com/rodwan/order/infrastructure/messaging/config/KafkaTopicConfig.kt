package com.rodwan.order.infrastructure.messaging.config

import org.apache.kafka.clients.admin.NewTopic
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.config.TopicBuilder

@Configuration
class KafkaTopicConfig {
    @Bean
    fun orderPlacedTopic(): NewTopic =
        TopicBuilder
            .name("order.placed")
            .partitions(1)
            .replicas(1)
            .compact() // Log compaction (optional)
            .config("retention.ms", "604800000") // 7 days retention
            .config("min.insync.replicas", "1") // Wait for 2 replicas
            .build()

    @Bean
    fun orderCancelledTopic(): NewTopic =
        TopicBuilder
            .name("order.cancelled")
            .partitions(1)
            .replicas(1)
            .config("retention.ms", "604800000")
            .build()

    @Bean
    fun orderShippedTopic(): NewTopic =
        TopicBuilder
            .name("order.shipped")
            .partitions(1)
            .replicas(1)
            .config("retention.ms", "604800000")
            .build()

    @Bean
    fun orderConfirmedTopic(): NewTopic =
        TopicBuilder
            .name("order.confirmed")
            .partitions(1)
            .replicas(1)
            .config("retention.ms", "604800000")
            .build()

    // Dead Letter Queue topic for failed messages
    @Bean
    fun orderEventsDltTopic(): NewTopic =
        TopicBuilder
            .name("order.events.dlt")
            .partitions(1)
            .replicas(1)
            .config("retention.ms", "2592000000") // 30 days
            .build()
}
