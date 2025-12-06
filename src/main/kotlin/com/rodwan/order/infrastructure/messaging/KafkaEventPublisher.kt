package com.rodwan.order.infrastructure.messaging

import com.fasterxml.jackson.databind.ObjectMapper
import com.rodwan.order.domain.events.EventPublisher
import com.rodwan.order.domain.events.OrderConfirmedEvent
import com.rodwan.order.domain.events.OrderShippedEvent
import com.rodwan.order.sharedkernel.domain.events.DomainEvent
import com.rodwan.order.sharedkernel.domain.events.OrderCancelledEvent
import com.rodwan.order.sharedkernel.domain.events.OrderPlacedEvent
import kotlinx.coroutines.future.await
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.SendResult
import org.springframework.stereotype.Component

@Component
class KafkaEventPublisher(
    private val kafkaTemplate: KafkaTemplate<String, String>,
    private val objectMapper: ObjectMapper,
) : EventPublisher {
    private val logger = LoggerFactory.getLogger(javaClass)

    override suspend fun publish(event: DomainEvent) {
        try {
            val topic = determineTopicForEvent(event)
            val key = extractKeyFromEvent(event)
            val payload = serializeEvent(event)

            logger.debug("Publishing event ${event::class.simpleName} to topic '$topic' with key '$key'")

            val result: SendResult<String, String> =
                kafkaTemplate
                    .send(topic, key, payload)
                    .await()

            val metadata = result.recordMetadata
            logger.info(
                "Successfully published ${event::class.simpleName} to topic '${metadata.topic()}' " +
                    "partition ${metadata.partition()} at offset ${metadata.offset()}",
            )
        } catch (e: Exception) {
            logger.error("Failed to publish event ${event::class.simpleName}", e)
            // In production: implement retry logic, circuit breaker, or DLQ
            throw EventPublishingException("Failed to publish event: ${event::class.simpleName}", e)
        }
    }

    override suspend fun publish(events: List<DomainEvent>) {
        events.forEach { event ->
            publish(event)
        }
    }

    /**
     * Determine which Kafka topic to publish to based on event type
     */
    private fun determineTopicForEvent(event: DomainEvent): String =
        when (event) {
            is OrderPlacedEvent -> {
                "order.placed"
            }

            is OrderCancelledEvent -> {
                "order.cancelled"
            }

            is OrderShippedEvent -> {
                "order.shipped"
            }

            is OrderConfirmedEvent -> {
                "order.confirmed"
            }

            else -> {
                logger.warn("Unknown event type: ${event::class.simpleName}, using default topic")
                "order.events"
            }
        }

    /**
     * Extract key for partitioning (ensures ordering per entity)
     */
    private fun extractKeyFromEvent(event: DomainEvent): String =
        when (event) {
            is OrderPlacedEvent -> event.orderNumber
            is OrderCancelledEvent -> event.orderNumber
            is OrderShippedEvent -> event.orderNumber
            else -> event.eventId.toString()
        }

    /**
     * Serialize event to JSON
     */
    private fun serializeEvent(event: DomainEvent): String =
        try {
            objectMapper.writeValueAsString(event)
        } catch (e: Exception) {
            logger.error("Failed to serialize event ${event::class.simpleName}", e)
            throw EventSerializationException("Failed to serialize event", e)
        }
}
