package com.rodwan.order.domain.model.valueobjects

data class Quantity(
    val value: Int,
) {
    init {
        require(value > 0) { "Quantity must be positive" }
    }

    operator fun plus(other: Quantity): Quantity = Quantity(value + other.value)

    operator fun minus(other: Quantity): Quantity = Quantity(value - other.value)
}
