package com.rodwan.order.infrastructure.persistence.repositories

import com.rodwan.order.domain.model.aggregates.Customer
import com.rodwan.order.domain.repositories.CustomerRepository
import com.rodwan.order.infrastructure.persistence.mappers.CustomerPersistenceMapper
import com.rodwan.sharedkernel.domain.valueobjects.CustomerId
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
@Transactional
class CustomerRepositoryImpl(
    private val jpaRepository: JpaCustomerEntityRepository,
    private val mapper: CustomerPersistenceMapper,
) : CustomerRepository {
    override fun save(customer: Customer): Customer {
        val entity = mapper.toEntity(customer)
        val savedEntity = jpaRepository.save(entity)
        return mapper.toDomain(savedEntity)
    }

    override fun findById(customerId: CustomerId): Customer? =
        jpaRepository
            .findById(customerId.value)
            .map { mapper.toDomain(it) }
            .orElse(null)

    override fun findByEmail(email: String): Customer? =
        jpaRepository
            .findByEmail(email)
            ?.let { mapper.toDomain(it) }

    override fun findAll(): List<Customer> = jpaRepository.findAll().map { mapper.toDomain(it) }

    override fun delete(customerId: CustomerId) {
        jpaRepository.deleteById(customerId.value)
    }
}
