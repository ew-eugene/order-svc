package com.rodwan.order.domain.repositories

import com.rodwan.order.domain.model.aggregates.Customer
import com.rodwan.sharedkernel.domain.valueobjects.CustomerId

interface CustomerRepository {
    fun save(customer: Customer): Customer

    fun findById(customerId: CustomerId): Customer?

    fun findByEmail(email: String): Customer?

    fun findAll(): List<Customer>

    fun delete(customerId: CustomerId)
}
