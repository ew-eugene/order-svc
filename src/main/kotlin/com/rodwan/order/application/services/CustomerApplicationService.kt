package com.rodwan.order.application.services

import com.rodwan.order.application.dto.CreateCustomerRequest
import com.rodwan.order.application.dto.CustomerResponse
import com.rodwan.order.application.mappers.CustomerMapper
import com.rodwan.order.domain.model.aggregates.Customer
import com.rodwan.order.domain.repositories.CustomerRepository
import com.rodwan.sharedkernel.domain.exceptions.EntityNotFoundException
import com.rodwan.sharedkernel.domain.exceptions.ValidationException
import com.rodwan.sharedkernel.domain.valueobjects.CustomerId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class CustomerApplicationService(
    private val customerRepository: CustomerRepository,
    private val customerMapper: CustomerMapper,
) {
    fun createCustomer(request: CreateCustomerRequest): CustomerResponse {
        // Check if email already exists
        customerRepository.findByEmail(request.email)?.let {
            throw ValidationException("Customer with email ${request.email} already exists")
        }

        val customer =
            Customer(
                customerId = CustomerId(),
                email = request.email,
                firstName = request.firstName,
                lastName = request.lastName,
                phoneNumber = request.phoneNumber,
                defaultShippingAddress =
                    request.defaultShippingAddress?.let {
                        customerMapper.toAddress(it)
                    },
                defaultBillingAddress =
                    request.defaultBillingAddress?.let {
                        customerMapper.toAddress(it)
                    },
            )

        val savedCustomer = customerRepository.save(customer)
        return customerMapper.toResponse(savedCustomer)
    }

    fun getCustomer(customerId: String): CustomerResponse {
        val customer =
            customerRepository.findById(CustomerId.fromString(customerId))
                ?: throw EntityNotFoundException("Customer", customerId)

        return customerMapper.toResponse(customer)
    }

    fun updateContactInfo(
        customerId: String,
        email: String,
        phoneNumber: String,
    ): CustomerResponse {
        val customer =
            customerRepository.findById(CustomerId.fromString(customerId))
                ?: throw EntityNotFoundException("Customer", customerId)

        customer.updateContactInfo(email, phoneNumber)
        val savedCustomer = customerRepository.save(customer)

        return customerMapper.toResponse(savedCustomer)
    }

    fun getAllCustomers(): List<CustomerResponse> = customerRepository.findAll().map { customerMapper.toResponse(it) }
}
