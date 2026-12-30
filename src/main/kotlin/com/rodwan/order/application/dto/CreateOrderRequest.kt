package com.rodwan.order.application.dto

import com.rodwan.order.domain.model.valueobjects.PaymentMethod
import java.math.BigDecimal

data class CreateOrderRequest(
    val customerId: String,
    val shippingAddress: AddressDto,
    val billingAddress: AddressDto,
    val orderLines: List<OrderLineDto>,
    val paymentInfo: PaymentInfoDto,
)

data class AddressDto(
    val street: String,
    val city: String,
    val state: String,
    val country: String,
    val postalCode: String,
    val apartmentNumber: String? = null,
)

data class OrderLineDto(
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: BigDecimal,
    val currency: String = "USD",
)

data class PaymentInfoDto(
    val paymentMethod: PaymentMethod,
    val cardLastFourDigits: String? = null,
    val transactionId: String? = null,
)
