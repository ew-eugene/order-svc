package com.rodwan.order.domain.model.valueobjects

import java.util.UUID

data class OrderId(
    val value: UUID = UUID.randomUUID(),
) {
    override fun toString(): String = value.toString()

    companion object {
        fun fromString(id: String): OrderId = OrderId(UUID.fromString(id))
    }
}
