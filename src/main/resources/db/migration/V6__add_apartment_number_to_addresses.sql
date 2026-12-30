ALTER TABLE orders
    ADD COLUMN shipping_address_apartment_number VARCHAR(50),
    ADD COLUMN billing_address_apartment_number VARCHAR(50);

ALTER TABLE customers
    ADD COLUMN default_shipping_address_apartment_number VARCHAR(50),
    ADD COLUMN default_billing_address_apartment_number VARCHAR(50);
