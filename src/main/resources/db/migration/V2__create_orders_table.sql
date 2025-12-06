CREATE TABLE orders (
    order_id UUID PRIMARY KEY,
    order_number VARCHAR(20) UNIQUE NOT NULL,
    customer_id UUID NOT NULL,

    -- Shipping Address (Embedded)
    shipping_address_street VARCHAR(255) NOT NULL,
    shipping_address_city VARCHAR(100) NOT NULL,
    shipping_address_state VARCHAR(100) NOT NULL,
    shipping_address_country VARCHAR(100) NOT NULL,
    shipping_address_postal_code VARCHAR(20) NOT NULL,

    -- Billing Address (Embedded)
    billing_address_street VARCHAR(255) NOT NULL,
    billing_address_city VARCHAR(100) NOT NULL,
    billing_address_state VARCHAR(100) NOT NULL,
    billing_address_country VARCHAR(100) NOT NULL,
    billing_address_postal_code VARCHAR(20) NOT NULL,

    order_status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Money Value Object
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_currency VARCHAR(3) NOT NULL DEFAULT 'USD',

    -- Payment Info (Embedded)
    payment_method VARCHAR(50),
    card_last_four_digits VARCHAR(4),
    transaction_id VARCHAR(100),

    version INT NOT NULL DEFAULT 0,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Key
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id) ON DELETE RESTRICT,

    -- Check Constraints
    CONSTRAINT chk_order_status CHECK (order_status IN (
        'DRAFT', 'PLACED', 'CONFIRMED', 'PROCESSING',
        'SHIPPED', 'DELIVERED', 'CANCELLED'
    )),
    CONSTRAINT chk_order_total_amount CHECK (total_amount >= 0),
    CONSTRAINT chk_payment_method CHECK (payment_method IS NULL OR payment_method IN (
        'CREDIT_CARD', 'DEBIT_CARD', 'PAYPAL', 'BANK_TRANSFER'
    ))
);

-- Indexes for Orders
CREATE INDEX idx_orders_customer_id ON orders(customer_id);
CREATE INDEX idx_orders_order_number ON orders(order_number);
CREATE INDEX idx_orders_status ON orders(order_status);
CREATE INDEX idx_orders_date ON orders(order_date);
CREATE INDEX idx_orders_customer_status ON orders(customer_id, order_status);

-- Comments
COMMENT ON TABLE orders IS 'Order aggregate root - manages order lifecycle and items';
COMMENT ON COLUMN orders.order_status IS 'Current status of the order in its lifecycle';
COMMENT ON COLUMN orders.version IS 'Optimistic locking version for concurrency control';
