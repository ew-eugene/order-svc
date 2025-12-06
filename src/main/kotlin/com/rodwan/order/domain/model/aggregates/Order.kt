package com.rodwan.order.domain.model.aggregates

import com.rodwan.order.domain.model.entities.OrderLine
import com.rodwan.order.domain.model.entities.PaymentInfo
import com.rodwan.order.domain.model.valueobjects.OrderId
import com.rodwan.order.domain.model.valueobjects.OrderNumber
import com.rodwan.order.domain.model.valueobjects.OrderStatus
import com.rodwan.order.domain.model.valueobjects.ProductId
import com.rodwan.order.domain.model.valueobjects.Quantity
import com.rodwan.sharedkernel.domain.exceptions.EntityNotFoundException
import com.rodwan.sharedkernel.domain.valueobjects.Address
import com.rodwan.sharedkernel.domain.valueobjects.CustomerId
import com.rodwan.sharedkernel.domain.valueobjects.Money
import java.time.LocalDateTime

class Order(
    val orderId: OrderId,
    val orderNumber: OrderNumber,
    val customerId: CustomerId,
    val shippingAddress: Address,
    val billingAddress: Address,
    private val orderLines: MutableList<OrderLine> = mutableListOf(),
    var orderStatus: OrderStatus = OrderStatus.DRAFT,
    val orderDate: LocalDateTime = LocalDateTime.now(),
    var totalAmount: Money = Money.zero(),
    var paymentInfo: PaymentInfo? = null,
    var version: Int = 0,
) {
    fun getOrderLines(): List<OrderLine> = orderLines.toList()

    fun addOrderLine(orderLine: OrderLine) {
        requireNotCancelled()
        requireNotShipped()

        // Check if product already exists
        val existingLine = orderLines.find { it.productId == orderLine.productId }
        if (existingLine != null) {
            existingLine.updateQuantity(
                Quantity(existingLine.quantity.value + orderLine.quantity.value),
            )
        } else {
            orderLines.add(orderLine)
        }
        calculateTotal()
    }

    fun removeOrderLine(productId: ProductId) {
        requireNotCancelled()
        requireNotShipped()

        orderLines.removeIf { it.productId == productId }
        calculateTotal()
    }

    fun updateQuantity(
        productId: ProductId,
        quantity: Quantity,
    ) {
        requireNotCancelled()
        requireNotShipped()

        val orderLine =
            orderLines.find { it.productId == productId }
                ?: throw EntityNotFoundException("OrderLine", productId)

        orderLine.updateQuantity(quantity)
        calculateTotal()
    }

    fun placeOrder() {
        require(orderStatus == OrderStatus.DRAFT) {
            "Only draft orders can be placed"
        }
        validateForPlacement()
        orderStatus = OrderStatus.PLACED
    }

    fun confirm() {
        changeStatus(OrderStatus.CONFIRMED)
    }

    fun startProcessing() {
        changeStatus(OrderStatus.PROCESSING)
    }

    fun markAsShipped() {
        changeStatus(OrderStatus.SHIPPED)
    }

    fun markAsDelivered() {
        changeStatus(OrderStatus.DELIVERED)
    }

    fun cancel() {
        require(orderStatus != OrderStatus.DELIVERED) {
            "Cannot cancel delivered orders"
        }
        orderStatus = OrderStatus.CANCELLED
    }

//    fun setPaymentInfo(payment: PaymentInfo) {
//        this.paymentInfo = payment
//    }

    private fun calculateTotal() {
        totalAmount =
            orderLines
                .map { it.lineTotal }
                .fold(Money.zero(totalAmount.currency)) { acc, money -> acc + money }
    }

    private fun validateForPlacement() {
        require(orderLines.isNotEmpty()) { "Order must have at least one line item" }
        require(paymentInfo != null) { "Payment information is required" }
    }

    private fun changeStatus(newStatus: OrderStatus) {
        require(orderStatus.canTransitionTo(newStatus)) {
            "Cannot transition from $orderStatus to $newStatus"
        }
        orderStatus = newStatus
    }

    private fun requireNotCancelled() {
        require(orderStatus != OrderStatus.CANCELLED) {
            "Cannot modify cancelled order"
        }
    }

    private fun requireNotShipped() {
        require(orderStatus !in listOf(OrderStatus.SHIPPED, OrderStatus.DELIVERED)) {
            "Cannot modify shipped or delivered order"
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Order) return false
        return orderId == other.orderId
    }

    override fun hashCode(): Int = orderId.hashCode()
}
