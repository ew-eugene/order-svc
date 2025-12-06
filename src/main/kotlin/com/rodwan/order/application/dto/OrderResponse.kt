package com.rodwan.order.application.dto

import java.math.BigDecimal

data class OrderResponse(
    val orderId: String,
    val orderNumber: String,
    val customerId: String,
    val status: String,
    val orderDate: String,
    val totalAmount: BigDecimal,
    val currency: String,
    val shippingAddress: AddressDto,
    val orderLines: List<OrderLineDto>,
)
