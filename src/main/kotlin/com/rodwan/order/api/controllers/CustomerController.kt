package com.rodwan.order.api.controllers

import com.rodwan.order.application.dto.CreateCustomerRequest
import com.rodwan.order.application.dto.CustomerResponse
import com.rodwan.order.application.services.CustomerApplicationService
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
@RequestMapping("/api/customers")
class CustomerController(
    private val customerApplicationService: CustomerApplicationService,
) {
    @PostMapping
    fun createCustomer(
        @RequestBody request: CreateCustomerRequest,
    ): ResponseEntity<CustomerResponse> {
        val response = customerApplicationService.createCustomer(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping("/{customerId}")
    fun getCustomer(
        @PathVariable customerId: String,
    ): ResponseEntity<CustomerResponse> {
        val response = customerApplicationService.getCustomer(customerId)
        return ResponseEntity.ok(response)
    }

    @PutMapping("/{customerId}/contact")
    fun updateContactInfo(
        @PathVariable customerId: String,
        @RequestParam email: String,
        @RequestParam phoneNumber: String,
    ): ResponseEntity<CustomerResponse> {
        val response = customerApplicationService.updateContactInfo(customerId, email, phoneNumber)
        return ResponseEntity.ok(response)
    }

    @GetMapping
    fun getAllCustomers(): ResponseEntity<List<CustomerResponse>> {
        val response = customerApplicationService.getAllCustomers()
        return ResponseEntity.ok(response)
    }
}
