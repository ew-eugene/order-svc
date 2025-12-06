package com.rodwan.order.domain.model.valueobjects

enum class OrderStatus {
    DRAFT,
    PLACED,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    ;

    fun canTransitionTo(newStatus: OrderStatus): Boolean =
        when (this) {
            DRAFT -> newStatus in listOf(PLACED, CANCELLED)
            PLACED -> newStatus in listOf(CONFIRMED, CANCELLED)
            CONFIRMED -> newStatus in listOf(PROCESSING, CANCELLED)
            PROCESSING -> newStatus in listOf(SHIPPED, CANCELLED)
            SHIPPED -> newStatus in listOf(DELIVERED)
            DELIVERED, CANCELLED -> false
        }
}
