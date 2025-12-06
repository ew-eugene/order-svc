package com.rodwan.order.infrastructure.persistence.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.util.UUID

@Entity
@Table(name = "order_lines")
class OrderLineEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val orderLineId: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    var order: OrderEntity,
    @Column(nullable = false)
    val productId: UUID,
    @Column(nullable = false)
    val productName: String,
    @Column(nullable = false)
    var quantity: Int,
    @Column(nullable = false)
    val unitPrice: BigDecimal,
    @Column(nullable = false)
    val unitPriceCurrency: String,
    @Column(nullable = false)
    var lineTotal: BigDecimal,
    @Column(nullable = false)
    var lineTotalCurrency: String,
)
