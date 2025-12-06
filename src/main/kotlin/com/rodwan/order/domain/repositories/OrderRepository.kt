package com.rodwan.order.domain.repositories

import com.rodwan.order.domain.model.aggregates.Order
import com.rodwan.order.domain.model.valueobjects.OrderId
import com.rodwan.order.domain.model.valueobjects.OrderNumber
import com.rodwan.order.domain.model.valueobjects.OrderStatus
import com.rodwan.sharedkernel.domain.valueobjects.CustomerId

interface OrderRepository {
    fun save(order: Order): Order

    fun findById(orderId: OrderId): Order?

    fun findByOrderNumber(orderNumber: OrderNumber): Order?

    fun findByCustomerId(customerId: CustomerId): List<Order>

    fun findByStatus(status: OrderStatus): List<Order>

    fun delete(orderId: OrderId)
}
