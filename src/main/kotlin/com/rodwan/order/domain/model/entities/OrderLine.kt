package com.rodwan.order.domain.model.entities

import com.rodwan.order.domain.model.valueobjects.ProductId
import com.rodwan.order.domain.model.valueobjects.Quantity
import com.rodwan.sharedkernel.domain.valueobjects.Money

class OrderLine(
    val orderLineId: Long? = null,
    val productId: ProductId,
    val productName: String,
    var quantity: Quantity,
    val unitPrice: Money,
    var lineTotal: Money = unitPrice * quantity.value,
) {
    fun updateQuantity(newQuantity: Quantity) {
        require(newQuantity.value > 0) { "Quantity must be positive" }
        quantity = newQuantity
        calculateLineTotal()
    }

    fun calculateLineTotal() {
        lineTotal = unitPrice * quantity.value
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is OrderLine) return false
        return orderLineId == other.orderLineId
    }

    override fun hashCode(): Int = orderLineId.hashCode()
}
