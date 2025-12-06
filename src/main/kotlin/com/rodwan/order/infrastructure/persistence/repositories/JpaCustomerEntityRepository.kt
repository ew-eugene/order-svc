package com.rodwan.order.infrastructure.persistence.repositories

import com.rodwan.order.infrastructure.persistence.entities.CustomerEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface JpaCustomerEntityRepository : JpaRepository<CustomerEntity, UUID> {
    fun findByEmail(email: String): CustomerEntity?
}
