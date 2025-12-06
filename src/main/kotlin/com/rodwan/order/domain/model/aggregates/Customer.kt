package com.rodwan.order.domain.model.aggregates

import com.rodwan.sharedkernel.domain.valueobjects.Address
import com.rodwan.sharedkernel.domain.valueobjects.CustomerId
import java.time.LocalDateTime

class Customer(
    val customerId: CustomerId,
    var email: String,
    var firstName: String,
    var lastName: String,
    var phoneNumber: String,
    var defaultShippingAddress: Address? = null,
    var defaultBillingAddress: Address? = null,
    val registrationDate: LocalDateTime = LocalDateTime.now(),
    var version: Int = 0,
) {
    fun updateContactInfo(
        email: String,
        phoneNumber: String,
    ) {
        require(email.matches(Regex("^[A-Za-z0-9+_.-]+@(.+)$"))) {
            "Invalid email format"
        }
        this.email = email
        this.phoneNumber = phoneNumber
    }

    fun updatePersonalInfo(
        firstName: String,
        lastName: String,
    ) {
        require(firstName.isNotBlank()) { "First name cannot be blank" }
        require(lastName.isNotBlank()) { "Last name cannot be blank" }
        this.firstName = firstName
        this.lastName = lastName
    }

//    fun setDefaultShippingAddress(address: Address) {
//        this.defaultShippingAddress = address
//    }
//
//    fun setDefaultBillingAddress(address: Address) {
//        this.defaultBillingAddress = address
//    }
//
//    fun getFullName(): String = "$firstName $lastName"

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Customer) return false
        return customerId == other.customerId
    }

    override fun hashCode(): Int = customerId.hashCode()
}
