package com.rodwan.order.domain.services

import com.rodwan.order.domain.model.aggregates.Order
import com.rodwan.sharedkernel.domain.valueobjects.Money
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class PricingService {
    fun calculateOrderTotal(order: Order): Money {
        val subtotal =
            order
                .getOrderLines()
                .map { it.lineTotal }
                .fold(Money.zero()) { acc, money -> acc + money }

        return subtotal
    }

    fun applyDiscount(
        order: Order,
        discountCode: String,
    ): Money {
        val total = calculateOrderTotal(order)
        val discountPercentage = getDiscountPercentage(discountCode)

        val discountAmount = total.amount * discountPercentage / BigDecimal(100)
        return Money(total.amount - discountAmount, total.currency)
    }

    fun calculateTax(
        order: Order,
        region: String,
    ): Money {
        val total = calculateOrderTotal(order)
        val taxRate = getTaxRate(region)

        val taxAmount = total.amount * taxRate / BigDecimal(100)
        return Money(taxAmount, total.currency)
    }

    private fun getDiscountPercentage(discountCode: String): BigDecimal {
        // Simple implementation - could be database-driven
        return when (discountCode.uppercase()) {
            "SAVE10" -> BigDecimal("10")
            "SAVE20" -> BigDecimal("20")
            "SAVE30" -> BigDecimal("30")
            else -> BigDecimal.ZERO
        }
    }

    private fun getTaxRate(region: String): BigDecimal {
        // Simple implementation - could be database-driven
        return when (region.uppercase()) {
            "NY" -> BigDecimal("8.875")
            "CA" -> BigDecimal("7.25")
            "TX" -> BigDecimal("6.25")
            else -> BigDecimal("5.0")
        }
    }
}
