package com.rodwan.order.domain.model.entities

import com.rodwan.order.domain.model.valueobjects.PaymentMethod

class PaymentInfo(
    val paymentId: Long,
    val paymentMethod: PaymentMethod,
    val cardLastFourDigits: String? = null,
    val transactionId: String? = null,
) {
    init {
        if (paymentMethod in listOf(PaymentMethod.CREDIT_CARD, PaymentMethod.DEBIT_CARD)) {
            require(!cardLastFourDigits.isNullOrBlank()) {
                "Card last four digits required for card payments"
            }
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PaymentInfo) return false
        return paymentId == other.paymentId
    }

    override fun hashCode(): Int = paymentId.hashCode()
}
