package com.rodwan.order.application.dto

data class CustomerResponse(
    val customerId: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val registrationDate: String,
    val defaultShippingAddress: AddressDto?,
    val defaultBillingAddress: AddressDto?,
)
