package com.rodwan.order.domain.events

import com.rodwan.order.sharedkernel.domain.events.DomainEvent
import java.time.LocalDateTime
import java.util.UUID

data class OrderConfirmedEvent(
    override val eventId: UUID = UUID.randomUUID(),
    override val occurredOn: LocalDateTime = LocalDateTime.now(),
    val orderNumber: String,
    val customerId: String,
) : DomainEvent
