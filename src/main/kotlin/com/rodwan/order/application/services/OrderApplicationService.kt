package com.rodwan.order.application.services

import com.rodwan.order.application.dto.CreateOrderRequest
import com.rodwan.order.application.dto.OrderResponse
import com.rodwan.order.application.dto.UpdateQuantityRequest
import com.rodwan.order.application.mappers.OrderMapper
import com.rodwan.order.domain.events.EventPublisher
import com.rodwan.order.domain.model.aggregates.Order
import com.rodwan.order.domain.model.entities.OrderLine
import com.rodwan.order.domain.model.entities.PaymentInfo
import com.rodwan.order.domain.model.valueobjects.OrderId
import com.rodwan.order.domain.model.valueobjects.OrderNumber
import com.rodwan.order.domain.model.valueobjects.ProductId
import com.rodwan.order.domain.model.valueobjects.Quantity
import com.rodwan.order.domain.repositories.CustomerRepository
import com.rodwan.order.domain.repositories.OrderRepository
import com.rodwan.order.domain.services.OrderValidationService
import com.rodwan.order.domain.services.PricingService
import com.rodwan.order.sharedkernel.domain.events.OrderCancelledEvent
import com.rodwan.order.sharedkernel.domain.events.OrderItemData
import com.rodwan.order.sharedkernel.domain.events.OrderPlacedEvent
import com.rodwan.sharedkernel.domain.exceptions.BusinessRuleViolationException
import com.rodwan.sharedkernel.domain.exceptions.EntityNotFoundException
import com.rodwan.sharedkernel.domain.exceptions.ValidationException
import com.rodwan.sharedkernel.domain.valueobjects.CustomerId
import com.rodwan.sharedkernel.domain.valueobjects.Money
import kotlinx.coroutines.runBlocking
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.Currency

@Service
@Transactional
class OrderApplicationService(
    private val orderRepository: OrderRepository,
    private val customerRepository: CustomerRepository,
    private val pricingService: PricingService,
    private val validationService: OrderValidationService,
    private val orderMapper: OrderMapper,
    private val eventPublisher: EventPublisher,
) {
    fun createOrder(request: CreateOrderRequest): OrderResponse {
        // Verify customer exists
        val customerId = CustomerId.fromString(request.customerId)
        customerRepository.findById(customerId)
            ?: throw EntityNotFoundException("Customer", customerId)

        // Create order
        val order =
            Order(
                orderId = OrderId(),
                orderNumber = OrderNumber.generate(),
                customerId = customerId,
                shippingAddress = orderMapper.toAddress(request.shippingAddress),
                billingAddress = orderMapper.toAddress(request.billingAddress),
            )

        // Add order lines
        request.orderLines.forEachIndexed { index, lineDto ->
            val orderLine =
                OrderLine(
//                    orderLineId = index.toLong() + 1,
                    productId = ProductId.fromString(lineDto.productId),
                    productName = lineDto.productName,
                    quantity = Quantity(lineDto.quantity),
                    unitPrice = Money(lineDto.unitPrice, Currency.getInstance(lineDto.currency)),
                )
            order.addOrderLine(orderLine)
        }

        // Set payment info
        val paymentInfo =
            PaymentInfo(
                paymentId = 1L,
                paymentMethod = request.paymentInfo.paymentMethod,
                cardLastFourDigits = request.paymentInfo.cardLastFourDigits,
                transactionId = request.paymentInfo.transactionId,
            )
        order.paymentInfo = paymentInfo

        // Save order
        val savedOrder = orderRepository.save(order)

        return orderMapper.toResponse(savedOrder)
    }

    fun placeOrder(orderId: String): OrderResponse {
        val order = findOrderById(orderId)

        // Validate order
        val validationResult = validationService.validateOrder(order)
        if (!validationResult.isValid) {
            throw ValidationException(validationResult.errors.joinToString(", "))
        }

        // Check inventory
        if (!validationService.checkInventoryAvailability(order)) {
            throw BusinessRuleViolationException("Some items are out of stock")
        }

        // Place order
        order.placeOrder()
        val savedOrder = orderRepository.save(order)

        // Publish domain event
        val event =
            OrderPlacedEvent(
                orderNumber = order.orderNumber.value,
                customerId = order.customerId.toString(),
                shippingAddress = order.shippingAddress,
                items =
                    order.getOrderLines().map {
                        OrderItemData(
                            productId = it.productId.toString(),
                            productName = it.productName,
                            quantity = it.quantity.value,
                        )
                    },
            )
        runBlocking {
            eventPublisher.publish(event)
        }

        return orderMapper.toResponse(savedOrder)
    }

    fun getOrder(orderId: String): OrderResponse {
        val order = findOrderById(orderId)
        return orderMapper.toResponse(order)
    }

    fun getOrdersByCustomer(customerId: String): List<OrderResponse> {
        val orders = orderRepository.findByCustomerId(CustomerId.fromString(customerId))
        return orders.map { orderMapper.toResponse(it) }
    }

    fun updateQuantity(
        orderId: String,
        request: UpdateQuantityRequest,
    ): OrderResponse {
        val order = findOrderById(orderId)

        order.updateQuantity(
            ProductId.fromString(request.productId),
            Quantity(request.quantity),
        )

        val savedOrder = orderRepository.save(order)
        return orderMapper.toResponse(savedOrder)
    }

    fun cancelOrder(
        orderId: String,
        reason: String,
    ): OrderResponse {
        val order = findOrderById(orderId)
        order.cancel()

        val savedOrder = orderRepository.save(order)

        // Publish event
        val event =
            OrderCancelledEvent(
                orderNumber = order.orderNumber.value,
                customerId = order.customerId.toString(),
                reason = reason,
            )

        runBlocking {
            eventPublisher.publish(event)
        }

        return orderMapper.toResponse(savedOrder)
    }

    private fun findOrderById(orderId: String): Order =
        orderRepository.findById(OrderId.fromString(orderId))
            ?: throw EntityNotFoundException("Order", orderId)
}
