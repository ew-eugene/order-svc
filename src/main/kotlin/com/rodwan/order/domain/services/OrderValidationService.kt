package com.rodwan.order.domain.services

import com.rodwan.order.domain.model.aggregates.Order
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class OrderValidationService {
    data class ValidationResult(
        val isValid: Boolean,
        val errors: List<String> = emptyList(),
    )

    fun validateOrder(order: Order): ValidationResult {
        val errors = mutableListOf<String>()

        if (order.getOrderLines().isEmpty()) {
            errors.add("Order must have at least one line item")
        }

        if (order.paymentInfo == null) {
            errors.add("Payment information is required")
        }

        if (order.totalAmount.amount <= BigDecimal.ZERO) {
            errors.add("Order total must be greater than zero")
        }

        order.getOrderLines().forEach { line ->
            if (line.quantity.value <= 0) {
                errors.add("Line item ${line.productName} has invalid quantity")
            }
        }

        return ValidationResult(
            isValid = errors.isEmpty(),
            errors = errors,
        )
    }

    fun checkInventoryAvailability(order: Order): Boolean {
        // Placeholder - would call inventory service
        // For now, assume all items are available
        return true
    }
}
