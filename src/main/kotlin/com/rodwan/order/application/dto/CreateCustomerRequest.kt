package com.rodwan.order.application.dto

data class CreateCustomerRequest(
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val defaultShippingAddress: AddressDto? = null,
    val defaultBillingAddress: AddressDto? = null,
)
