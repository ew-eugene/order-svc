package com.rodwan.order.domain.events

import com.rodwan.order.sharedkernel.domain.events.DomainEvent

interface EventPublisher {
    suspend fun publish(event: DomainEvent)

    suspend fun publish(events: List<DomainEvent>)
}
