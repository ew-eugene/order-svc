CREATE TABLE customers (
    customer_id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),

    -- Default Shipping Address (Embedded)
    default_shipping_address_street VARCHAR(255),
    default_shipping_address_city VARCHAR(100),
    default_shipping_address_state VARCHAR(100),
    default_shipping_address_country VARCHAR(100),
    default_shipping_address_postal_code VARCHAR(20),

    -- Default Billing Address (Embedded)
    default_billing_address_street VARCHAR(255),
    default_billing_address_city VARCHAR(100),
    default_billing_address_state VARCHAR(100),
    default_billing_address_country VARCHAR(100),
    default_billing_address_postal_code VARCHAR(20),

    registration_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version INT NOT NULL DEFAULT 0,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for Customers
CREATE INDEX idx_customers_email ON customers(email);
CREATE INDEX idx_customers_registration_date ON customers(registration_date);

-- Comments
COMMENT ON TABLE customers IS 'Customer aggregate root - manages customer information and addresses';
COMMENT ON COLUMN customers.version IS 'Optimistic locking version';
