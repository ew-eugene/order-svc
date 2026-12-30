package com.rodwan.order.infrastructure.persistence.entities

import jakarta.persistence.AttributeOverride
import jakarta.persistence.AttributeOverrides
import jakarta.persistence.Column
import jakarta.persistence.Embedded
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "customers")
class CustomerEntity(
    @Id
    val customerId: UUID,
    @Column(unique = true, nullable = false)
    var email: String,
    @Column(nullable = false)
    var firstName: String,
    @Column(nullable = false)
    var lastName: String,
    var phoneNumber: String,
    @Embedded
    @AttributeOverrides(
        AttributeOverride(name = "street", column = Column(name = "default_shipping_address_street")),
        AttributeOverride(name = "city", column = Column(name = "default_shipping_address_city")),
        AttributeOverride(name = "state", column = Column(name = "default_shipping_address_state")),
        AttributeOverride(name = "country", column = Column(name = "default_shipping_address_country")),
        AttributeOverride(name = "postalCode", column = Column(name = "default_shipping_address_postal_code")),
        AttributeOverride(
            name = "apartmentNumber",
            column = Column(name = "default_shipping_address_apartment_number"),
        ),
    )
    var defaultShippingAddress: AddressEmbeddable? = null,
    @Embedded
    @AttributeOverrides(
        AttributeOverride(name = "street", column = Column(name = "default_billing_address_street")),
        AttributeOverride(name = "city", column = Column(name = "default_billing_address_city")),
        AttributeOverride(name = "state", column = Column(name = "default_billing_address_state")),
        AttributeOverride(name = "country", column = Column(name = "default_billing_address_country")),
        AttributeOverride(name = "postalCode", column = Column(name = "default_billing_address_postal_code")),
        AttributeOverride(name = "apartmentNumber", column = Column(name = "default_billing_address_apartment_number")),
    )
    var defaultBillingAddress: AddressEmbeddable? = null,
    @Column(nullable = false)
    val registrationDate: LocalDateTime,
    @Version
    var version: Int = 0,
)
