package com.rodwan.order.infrastructure.persistence.mappers

import com.rodwan.order.domain.model.aggregates.Order
import com.rodwan.order.domain.model.entities.OrderLine
import com.rodwan.order.domain.model.entities.PaymentInfo
import com.rodwan.order.domain.model.valueobjects.OrderId
import com.rodwan.order.domain.model.valueobjects.OrderNumber
import com.rodwan.order.domain.model.valueobjects.OrderStatus
import com.rodwan.order.domain.model.valueobjects.PaymentMethod
import com.rodwan.order.domain.model.valueobjects.ProductId
import com.rodwan.order.domain.model.valueobjects.Quantity
import com.rodwan.order.infrastructure.persistence.entities.AddressEmbeddable
import com.rodwan.order.infrastructure.persistence.entities.OrderEntity
import com.rodwan.order.infrastructure.persistence.entities.OrderLineEntity
import com.rodwan.order.infrastructure.persistence.entities.PaymentInfoEmbeddable
import com.rodwan.sharedkernel.domain.valueobjects.Address
import com.rodwan.sharedkernel.domain.valueobjects.CustomerId
import com.rodwan.sharedkernel.domain.valueobjects.Money
import org.springframework.stereotype.Component
import java.util.Currency

@Component
class OrderPersistenceMapper {
    fun toEntity(order: Order): OrderEntity {
        val entity =
            OrderEntity(
                orderId = order.orderId.value,
                orderNumber = order.orderNumber.value,
                customerId = order.customerId.value,
                shippingAddress = toAddressEmbeddable(order.shippingAddress),
                billingAddress = toAddressEmbeddable(order.billingAddress),
                orderStatus = order.orderStatus,
                orderDate = order.orderDate,
                totalAmount = order.totalAmount.amount,
                totalCurrency = order.totalAmount.currency.currencyCode,
                paymentInfo = order.paymentInfo?.let { toPaymentInfoEmbeddable(it) },
                version = order.version,
            )

        order.getOrderLines().forEach { line ->
            val lineEntity =
                OrderLineEntity(
                    orderLineId = line.orderLineId,
                    order = entity,
                    productId = line.productId.value,
                    productName = line.productName,
                    quantity = line.quantity.value,
                    unitPrice = line.unitPrice.amount,
                    unitPriceCurrency = line.unitPrice.currency.currencyCode,
                    lineTotal = line.lineTotal.amount,
                    lineTotalCurrency = line.lineTotal.currency.currencyCode,
                )
            entity.orderLines.add(lineEntity)
        }

        return entity
    }

    fun toDomain(entity: OrderEntity): Order {
        val order =
            Order(
                orderId = OrderId(entity.orderId),
                orderNumber = OrderNumber(entity.orderNumber),
                customerId = CustomerId(entity.customerId),
                shippingAddress = toAddress(entity.shippingAddress),
                billingAddress = toAddress(entity.billingAddress),
                orderStatus = entity.orderStatus,
                orderDate = entity.orderDate,
                totalAmount = Money(entity.totalAmount, Currency.getInstance(entity.totalCurrency)),
                version = entity.version,
            )

        entity.orderLines.forEach { lineEntity ->
            val orderLine =
                OrderLine(
                    orderLineId = lineEntity.orderLineId ?: 0L,
                    productId = ProductId(lineEntity.productId),
                    productName = lineEntity.productName,
                    quantity = Quantity(lineEntity.quantity),
                    unitPrice = Money(lineEntity.unitPrice, Currency.getInstance(lineEntity.unitPriceCurrency)),
                )
            order.addOrderLine(orderLine)
        }

        entity.paymentInfo?.let {
            order.paymentInfo = toPaymentInfo(it)
        }

        return order
    }

    private fun toAddressEmbeddable(address: Address): AddressEmbeddable =
        AddressEmbeddable(
            street = address.street,
            city = address.city,
            state = address.state,
            country = address.country,
            postalCode = address.postalCode,
            apartmentNumber = address.apartmentNumber,
        )

    private fun toAddress(embeddable: AddressEmbeddable): Address =
        Address(
            street = embeddable.street,
            city = embeddable.city,
            state = embeddable.state,
            country = embeddable.country,
            postalCode = embeddable.postalCode,
            apartmentNumber = embeddable.apartmentNumber,
        )

    private fun toPaymentInfoEmbeddable(paymentInfo: PaymentInfo): PaymentInfoEmbeddable =
        PaymentInfoEmbeddable(
            paymentMethod = paymentInfo.paymentMethod.name,
            cardLastFourDigits = paymentInfo.cardLastFourDigits,
            transactionId = paymentInfo.transactionId,
        )

    private fun toPaymentInfo(embeddable: PaymentInfoEmbeddable): PaymentInfo =
        PaymentInfo(
            paymentId = 1L, // This would be generated differently in production
            paymentMethod = PaymentMethod.valueOf(embeddable.paymentMethod),
            cardLastFourDigits = embeddable.cardLastFourDigits,
            transactionId = embeddable.transactionId,
        )
}
