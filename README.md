# Order Service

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

## 🏗️ Layered Architecture

![Layered Architecture](docs/diagrams/generated/layered-architecture.png)

## 📦 Domain Modeling:

The Order Bounded Context is modeled using the core tactical patterns of DDD to ensure business rules (invariants) are
strictly enforced and the domain remains clean.

### Aggregates

The **Order Aggregate** is the fundamental consistency boundary. It groups related entities and value objects to
enforce business rules (invariants) with every change. The `Order` entity is the **Aggregate Root**, providing the
only way to modify anything within its boundary (like adding an `OrderLine`).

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


### Domain Services

**Domain Services** are used for operations that involve significant domain logic but do not naturally belong to a
specific Entity or Value Object, often requiring coordination between multiple Aggregates or external resources. They
represent actions that are central to the domain but are fundamentally stateless.

* **Example:** A `PricingService` is a Domain Service responsible for calculating complex pricing rules, discounts, or
tax, which require access to configuration data that is external to the `Order` aggregate itself.

### Domain Events

**Domain Events** signal that something significant has happened within the aggregate. They are published *after* a
state change to notify other Bounded Contexts or parts of the application.

* **Examples:** The `OrderPlacedEvent` is published when the `Order` is placed, signaling the Shipment context to
start its respective process (creating a shipment).

## 🧑‍💻 Local Development

For active development, you can run the service directly in IntelliJ on **port 8081**:

```bash
# Clone the repository
git clone https://github.com/Rodwan-Bakkar/order-svc.git
cd order-svc
# Start only infrastructure (no order-svc container)
docker-compose up -d order-db kafka zookeeper kafka-ui
```

Then in **IntelliJ IDEA**:

1. Open `order-svc` project
2. Run the application
3. Access at: http://localhost:8081
