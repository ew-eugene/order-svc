package com.rodwan.order.infrastructure.persistence.entities

import com.rodwan.order.domain.model.valueobjects.OrderStatus
import jakarta.persistence.AttributeOverride
import jakarta.persistence.AttributeOverrides
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import jakarta.persistence.Embedded
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "orders")
class OrderEntity(
    @Id
    val orderId: UUID,
    @Column(unique = true, nullable = false)
    val orderNumber: String,
    @Column(nullable = false)
    val customerId: UUID,
    @Embedded
    @AttributeOverrides(
        AttributeOverride(name = "street", column = Column(name = "shipping_address_street")),
        AttributeOverride(name = "city", column = Column(name = "shipping_address_city")),
        AttributeOverride(name = "state", column = Column(name = "shipping_address_state")),
        AttributeOverride(name = "country", column = Column(name = "shipping_address_country")),
        AttributeOverride(name = "postalCode", column = Column(name = "shipping_address_postal_code")),
        AttributeOverride(name = "apartmentNumber", column = Column(name = "shipping_address_apartment_number")),
    )
    val shippingAddress: AddressEmbeddable,
    @Embedded
    @AttributeOverrides(
        AttributeOverride(name = "street", column = Column(name = "billing_address_street")),
        AttributeOverride(name = "city", column = Column(name = "billing_address_city")),
        AttributeOverride(name = "state", column = Column(name = "billing_address_state")),
        AttributeOverride(name = "country", column = Column(name = "billing_address_country")),
        AttributeOverride(name = "postalCode", column = Column(name = "billing_address_postal_code")),
        AttributeOverride(name = "apartmentNumber", column = Column(name = "billing_address_apartment_number")),
    )
    val billingAddress: AddressEmbeddable,
    @OneToMany(mappedBy = "order", cascade = [CascadeType.ALL], orphanRemoval = true)
    val orderLines: MutableList<OrderLineEntity> = mutableListOf(),
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var orderStatus: OrderStatus,
    @Column(nullable = false)
    val orderDate: LocalDateTime,
    @Column(nullable = false)
    var totalAmount: BigDecimal,
    @Column(nullable = false)
    var totalCurrency: String,
    @Embedded
    var paymentInfo: PaymentInfoEmbeddable? = null,
    @Version
    var version: Int = 0,
)

@Embeddable
data class AddressEmbeddable(
    val street: String,
    val city: String,
    val state: String,
    val country: String,
    val postalCode: String,
    val apartmentNumber: String? = null,
)

@Embeddable
data class PaymentInfoEmbeddable(
    val paymentMethod: String,
    val cardLastFourDigits: String? = null,
    val transactionId: String? = null,
)
