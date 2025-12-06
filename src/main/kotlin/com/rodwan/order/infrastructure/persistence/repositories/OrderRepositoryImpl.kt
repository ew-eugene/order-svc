package com.rodwan.order.infrastructure.persistence.repositories

import com.rodwan.order.domain.model.aggregates.Order
import com.rodwan.order.domain.model.valueobjects.OrderId
import com.rodwan.order.domain.model.valueobjects.OrderNumber
import com.rodwan.order.domain.model.valueobjects.OrderStatus
import com.rodwan.order.domain.repositories.OrderRepository
import com.rodwan.order.infrastructure.persistence.mappers.OrderPersistenceMapper
import com.rodwan.sharedkernel.domain.valueobjects.CustomerId
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
@Transactional
class OrderRepositoryImpl(
    private val jpaRepository: JpaOrderEntityRepository,
    private val mapper: OrderPersistenceMapper,
) : OrderRepository {
    override fun save(order: Order): Order {
        val entity = mapper.toEntity(order)
        val savedEntity = jpaRepository.save(entity)
        return mapper.toDomain(savedEntity)
    }

    override fun findById(orderId: OrderId): Order? =
        jpaRepository
            .findById(orderId.value)
            .map { mapper.toDomain(it) }
            .orElse(null)

    override fun findByOrderNumber(orderNumber: OrderNumber): Order? =
        jpaRepository
            .findByOrderNumber(orderNumber.value)
            ?.let { mapper.toDomain(it) }

    override fun findByCustomerId(customerId: CustomerId): List<Order> =
        jpaRepository
            .findByCustomerId(customerId.value)
            .map { mapper.toDomain(it) }

    override fun findByStatus(status: OrderStatus): List<Order> =
        jpaRepository
            .findByOrderStatus(status.name)
            .map { mapper.toDomain(it) }

    override fun delete(orderId: OrderId) {
        jpaRepository.deleteById(orderId.value)
    }
}
