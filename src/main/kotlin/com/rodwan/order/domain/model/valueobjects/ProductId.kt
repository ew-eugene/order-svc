package com.rodwan.order.domain.model.valueobjects

import java.util.UUID

data class ProductId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun fromString(id: String): ProductId = ProductId(UUID.fromString(id))
    }
}
