INSERT INTO customers (
    customer_id,
    email,
    first_name,
    last_name,
    phone_number,
    default_shipping_address_street,
    default_shipping_address_city,
    default_shipping_address_state,
    default_shipping_address_country,
    default_shipping_address_postal_code
) VALUES
(
    'b1ffcd99-9c0b-4ef8-bb6d-6bb9bd380a22',
    'jane.smith@example.com',
    'Jane',
    'Smith',
    '555-0102',
    '456 Oak Ave',
    'Los Angeles',
    'CA',
    'USA',
    '90001'
)
ON CONFLICT (customer_id) DO NOTHING;
