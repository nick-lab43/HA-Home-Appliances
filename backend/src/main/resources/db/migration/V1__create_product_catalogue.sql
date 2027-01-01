CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    sku VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    brand VARCHAR(100) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description TEXT NOT NULL,
    price NUMERIC(12, 2) NOT NULL CHECK (price >= 0),
    stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    image_url TEXT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_products_category_active ON products(category, active);
CREATE INDEX idx_products_name ON products(name);

INSERT INTO products (sku, name, brand, category, description, price, stock, image_url) VALUES
('HA-REF-001', 'Double-door refrigerator', 'HA Select', 'Refrigerators', 'A spacious, energy-conscious refrigerator designed for everyday family use.', 7999.00, 8, 'https://images.unsplash.com/photo-1584568694244-14fbdf83bd30?auto=format&fit=crop&w=900&q=85'),
('HA-WASH-001', 'Front-load washing machine', 'HA Select', 'Washing machines', 'A practical front-load washer with generous capacity and simple controls.', 5499.00, 12, 'https://images.unsplash.com/photo-1626806787461-102c1bfaaea1?auto=format&fit=crop&w=900&q=85'),
('HA-KIT-001', 'Compact microwave oven', 'HA Select', 'Kitchen appliances', 'A compact microwave for quick everyday heating and cooking.', 1299.00, 20, 'https://images.unsplash.com/photo-1585659722983-3a675dabf23d?auto=format&fit=crop&w=900&q=85'),
('HA-TV-001', '55-inch Smart TV', 'HA Select', 'Televisions', 'A large-screen smart television for streaming, sport and entertainment.', 6999.00, 5, 'https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?auto=format&fit=crop&w=900&q=85'),
('HA-KIT-002', 'Electric kettle', 'HA Select', 'Kitchen appliances', 'A dependable everyday kettle with a clean, understated finish.', 399.00, 25, 'https://images.unsplash.com/photo-1594213114663-d94db9b171e5?auto=format&fit=crop&w=900&q=85'),
('HA-CARE-001', 'Bagless vacuum cleaner', 'HA Select', 'Home care', 'A versatile vacuum cleaner for routine household cleaning.', 1899.00, 10, 'https://images.unsplash.com/photo-1558317374-067fb5f30001?auto=format&fit=crop&w=900&q=85'),
('HA-KIT-003', 'Digital air fryer', 'HA Select', 'Kitchen appliances', 'A countertop air fryer for convenient everyday meals.', 1499.00, 15, 'https://images.unsplash.com/photo-1626082927389-6cd097cdc6ec?auto=format&fit=crop&w=900&q=85'),
('HA-KIT-004', 'Two-slice toaster', 'HA Select', 'Kitchen appliances', 'A compact toaster for simple breakfasts and quick snacks.', 349.00, 18, 'https://images.unsplash.com/photo-1585238342024-78d387f4a707?auto=format&fit=crop&w=900&q=85');