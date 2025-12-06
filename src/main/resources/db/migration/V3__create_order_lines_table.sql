CREATE TABLE order_lines (
    order_line_id BIGSERIAL PRIMARY KEY,
    order_id UUID NOT NULL,

    product_id UUID NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,

    -- Money Value Object for unit price
    unit_price DECIMAL(10, 2) NOT NULL,
    unit_price_currency VARCHAR(3) NOT NULL DEFAULT 'USD',

    -- Money Value Object for line total
    line_total DECIMAL(10, 2) NOT NULL,
    line_total_currency VARCHAR(3) NOT NULL DEFAULT 'USD',

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Key with CASCADE delete (part of aggregate)
    CONSTRAINT fk_order_lines_order FOREIGN KEY (order_id)
        REFERENCES orders(order_id) ON DELETE CASCADE,

    -- Check Constraints
    CONSTRAINT chk_order_line_quantity CHECK (quantity > 0),
    CONSTRAINT chk_order_line_unit_price CHECK (unit_price >= 0),
    CONSTRAINT chk_order_line_total CHECK (line_total >= 0)
);

-- Indexes for Order Lines
CREATE INDEX idx_order_lines_order_id ON order_lines(order_id);
CREATE INDEX idx_order_lines_product_id ON order_lines(product_id);
CREATE UNIQUE INDEX idx_order_lines_order_product ON order_lines(order_id, product_id);

-- Comments
COMMENT ON TABLE order_lines IS 'Order line items - entities within the Order aggregate';
COMMENT ON COLUMN order_lines.line_total IS 'Calculated as unit_price * quantity';
