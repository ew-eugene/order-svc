package com.rodwan.order.application.dto

data class UpdateQuantityRequest(
    val productId: String,
    val quantity: Int,
)
