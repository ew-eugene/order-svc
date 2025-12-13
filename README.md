# Order Service (order-svc)

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.x-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.x-purple.svg)](https://kotlinlang.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## 📋 Overview

The Order Service is a core microservice in the e-commerce platform responsible for managing the complete order
lifecycle. Built with Domain-Driven Design principles, it handles order creation, validation, confirmation, and status
management while publishing domain events for other services to consume.

## 🎯 Responsibilities

- **Order Creation**: Accept and validate new customer orders
- **Order Management**: Track order status through its lifecycle
- **Order Lines**: Manage individual items within an order
- **Payment Information**: Store and track payment details
- **Address Management**: Handle shipping and billing addresses
- **Event Publishing**: Emit domain events for order state changes
- **Order Queries**: Provide order information to clients

## 🏗️ Architecture

### Layered Architecture

```
┌─────────────────────────────────────┐
│      Presentation Layer             │
│   (REST Controllers, DTOs)          │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│      Application Layer              │
│  (Use Cases, Command/Query Handlers)│
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│        Domain Layer                 │
│    (Aggregates, Entities,           |
|     Value Objectss, Events)         │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│     Infrastructure Layer            │
│  (Repositories, Event Publishers)   │
└─────────────────────────────────────┘
```

## 📦 Domain Modeling:

The Order Bounded Context is modeled using the core tactical patterns of DDD to ensure business rules (invariants) are
strictly enforced and the domain remains clean.

### Aggregates

The **Order Aggregate** is the fundamental consistency boundary. It groups related entities and value objects to
enforce business rules with every change. The `Order` entity is the **Aggregate Root**, providing the only way to
modify anything within its boundary (like adding an `OrderLine`).

* **Example:** The `Order` aggregate must enforce the invariant that the `totalAmount` equals the sum of all item
prices. Business methods like `confirm()` or `cancel()` ensure the order lifecycle transitions are valid.

### Entities

**Entities** possess identity and a lifecycle. Within the `Order` aggregate, the **OrderLine** is an Entity. Although
it is managed entirely by the `Order` root, it maintains its own unique identifier (`orderLineId`), differentiating it
from other items in the order.

### Value Objects

**Value Objects** describe or measure things and are defined by their attributes, not identity. They are immutable
and are used across the domain to represent common concepts reliably.

* **Examples:** `Money` (combining amount and currency), `Address` (used for both shipping and billing),
and `OrderNumber` (the unique, human-readable identifier).

### Domain Events

**Domain Events** signal that something significant has happened within the aggregate. They are published *after* a
state change to notify other Bounded Contexts or parts of the application.

* **Examples:** The `OrderPlacedEvent` is published when the `Order` is placed, signaling the Shipment context to
start its respective process (creating a shipment).
