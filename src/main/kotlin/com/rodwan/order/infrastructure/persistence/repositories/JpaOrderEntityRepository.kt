package com.rodwan.order.infrastructure.persistence.repositories

import com.rodwan.order.infrastructure.persistence.entities.OrderEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface JpaOrderEntityRepository : JpaRepository<OrderEntity, UUID> {
    fun findByOrderNumber(orderNumber: String): OrderEntity?

    fun findByCustomerId(customerId: UUID): List<OrderEntity>

    fun findByOrderStatus(status: String): List<OrderEntity>
}
