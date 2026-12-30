package com.rodwan.order.application.mappers

import com.rodwan.order.application.dto.AddressDto
import com.rodwan.order.application.dto.CustomerResponse
import com.rodwan.order.domain.model.aggregates.Customer
import com.rodwan.sharedkernel.domain.valueobjects.Address
import org.springframework.stereotype.Component
import java.time.format.DateTimeFormatter

@Component
class CustomerMapper {
    fun toResponse(customer: Customer): CustomerResponse =
        CustomerResponse(
            customerId = customer.customerId.toString(),
            email = customer.email,
            firstName = customer.firstName,
            lastName = customer.lastName,
            phoneNumber = customer.phoneNumber,
            registrationDate = customer.registrationDate.format(DateTimeFormatter.ISO_DATE_TIME),
            defaultShippingAddress = customer.defaultShippingAddress?.let { toAddressDto(it) },
            defaultBillingAddress = customer.defaultBillingAddress?.let { toAddressDto(it) },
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
}
