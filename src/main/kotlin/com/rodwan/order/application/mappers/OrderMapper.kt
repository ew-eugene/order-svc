package com.rodwan.order.application.mappers

import com.rodwan.order.application.dto.AddressDto
import com.rodwan.order.application.dto.OrderLineDto
import com.rodwan.order.application.dto.OrderResponse
import com.rodwan.order.domain.model.aggregates.Order
import com.rodwan.order.domain.model.entities.OrderLine
import com.rodwan.sharedkernel.domain.valueobjects.Address
import org.springframework.stereotype.Component
import java.time.format.DateTimeFormatter

@Component
class OrderMapper {
    fun toResponse(order: Order): OrderResponse =
        OrderResponse(
            orderId = order.orderId.toString(),
            orderNumber = order.orderNumber.value,
            customerId = order.customerId.toString(),
            status = order.orderStatus.name,
            orderDate = order.orderDate.format(DateTimeFormatter.ISO_DATE_TIME),
            totalAmount = order.totalAmount.amount,
            currency = order.totalAmount.currency.currencyCode,
            shippingAddress = toAddressDto(order.shippingAddress),
            orderLines = order.getOrderLines().map { toOrderLineDto(it) },
        )

    fun toAddress(dto: AddressDto): Address =
        Address(
            street = dto.street,
            city = dto.city,
            state = dto.state,
            country = dto.country,
            postalCode = dto.postalCode,
            apartmentNumber = dto.apartmentNumber?.takeIf { it.isNotBlank() },
        )

    private fun toAddressDto(address: Address): AddressDto =
        AddressDto(
            street = address.street,
            city = address.city,
            state = address.state,
            country = address.country,
            postalCode = address.postalCode,
            apartmentNumber = address.apartmentNumber,
        )

    private fun toOrderLineDto(orderLine: OrderLine): OrderLineDto =
        OrderLineDto(
            productId = orderLine.productId.toString(),
            productName = orderLine.productName,
            quantity = orderLine.quantity.value,
            unitPrice = orderLine.unitPrice.amount,
            currency = orderLine.unitPrice.currency.currencyCode,
        )
}
