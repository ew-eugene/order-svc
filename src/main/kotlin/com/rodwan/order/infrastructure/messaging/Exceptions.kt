package com.rodwan.order.infrastructure.messaging

class EventPublishingException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)

class EventSerializationException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
