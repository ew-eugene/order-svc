package com.rodwan.order.api.controllers

import com.rodwan.order.application.dto.CreateOrderRequest
import com.rodwan.order.application.dto.OrderResponse
import com.rodwan.order.application.dto.UpdateQuantityRequest
import com.rodwan.order.application.services.OrderApplicationService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/orders")
class OrderController(
    private val orderApplicationService: OrderApplicationService,
) {
    @PostMapping
    fun createOrder(
        @RequestBody request: CreateOrderRequest,
    ): ResponseEntity<OrderResponse> {
        val response = orderApplicationService.createOrder(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @PostMapping("/{orderId}/place")
    fun placeOrder(
        @PathVariable orderId: String,
    ): ResponseEntity<OrderResponse> {
        val response = orderApplicationService.placeOrder(orderId)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{orderId}")
    fun getOrder(
        @PathVariable orderId: String,
    ): ResponseEntity<OrderResponse> {
        val response = orderApplicationService.getOrder(orderId)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/customer/{customerId}")
    fun getOrdersByCustomer(
        @PathVariable customerId: String,
    ): ResponseEntity<List<OrderResponse>> {
        val response = orderApplicationService.getOrdersByCustomer(customerId)
        return ResponseEntity.ok(response)
    }

    @PutMapping("/{orderId}/quantity")
    fun updateQuantity(
        @PathVariable orderId: String,
        @RequestBody request: UpdateQuantityRequest,
    ): ResponseEntity<OrderResponse> {
        val response = orderApplicationService.updateQuantity(orderId, request)
        return ResponseEntity.ok(response)
    }

    @PostMapping("/{orderId}/cancel")
    fun cancelOrder(
        @PathVariable orderId: String,
        @RequestParam reason: String,
    ): ResponseEntity<OrderResponse> {
        val response = orderApplicationService.cancelOrder(orderId, reason)
        return ResponseEntity.ok(response)
    }
}
