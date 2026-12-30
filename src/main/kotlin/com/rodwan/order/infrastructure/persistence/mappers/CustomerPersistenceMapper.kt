package com.rodwan.order.infrastructure.persistence.mappers

import com.rodwan.order.domain.model.aggregates.Customer
import com.rodwan.order.infrastructure.persistence.entities.AddressEmbeddable
import com.rodwan.order.infrastructure.persistence.entities.CustomerEntity
import com.rodwan.sharedkernel.domain.valueobjects.Address
import com.rodwan.sharedkernel.domain.valueobjects.CustomerId
import org.springframework.stereotype.Component

@Component
class CustomerPersistenceMapper {
    fun toEntity(customer: Customer): CustomerEntity =
        CustomerEntity(
            customerId = customer.customerId.value,
            email = customer.email,
            firstName = customer.firstName,
            lastName = customer.lastName,
            phoneNumber = customer.phoneNumber,
            defaultShippingAddress = customer.defaultShippingAddress?.let { toAddressEmbeddable(it) },
            defaultBillingAddress = customer.defaultBillingAddress?.let { toAddressEmbeddable(it) },
            registrationDate = customer.registrationDate,
            version = customer.version,
        )

    fun toDomain(entity: CustomerEntity): Customer =
        Customer(
            customerId = CustomerId(entity.customerId),
            email = entity.email,
            firstName = entity.firstName,
            lastName = entity.lastName,
            phoneNumber = entity.phoneNumber,
            defaultShippingAddress = entity.defaultShippingAddress?.let { toAddress(it) },
            defaultBillingAddress = entity.defaultBillingAddress?.let { toAddress(it) },
            registrationDate = entity.registrationDate,
            version = entity.version,
        )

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
}
