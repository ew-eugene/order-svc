package com.rodwan.order.domain.model.valueobjects

data class OrderNumber(
    val value: String,
) {
    init {
        require(value.matches(Regex("ORD-\\d{8}"))) {
            "Order number must be in format ORD-XXXXXXXX"
        }
    }

    companion object {
        fun generate(): OrderNumber {
            val timestamp = System.currentTimeMillis().toString().takeLast(8)
            return OrderNumber("ORD-$timestamp")
        }
    }
}
