-- V1__Create_cart_table.sql
-- Initial schema creation for cart table

-- Create cart table
CREATE TABLE IF NOT EXISTS cart (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Constraints
    CONSTRAINT chk_price CHECK (price > 0),
    CONSTRAINT chk_quantity CHECK (quantity > 0),
    CONSTRAINT uk_user_product UNIQUE (user_id, product_id)
);

-- Create indexes for performance
CREATE INDEX idx_cart_user_id ON cart(user_id);
CREATE INDEX idx_cart_product_id ON cart(product_id);
CREATE INDEX idx_cart_user_product ON cart(user_id, product_id);

-- Add comments for documentation
COMMENT ON TABLE cart IS 'Shopping cart table storing user cart items';
COMMENT ON COLUMN cart.id IS 'Primary key - Auto increment';
COMMENT ON COLUMN cart.user_id IS 'Reference to user ID';
COMMENT ON COLUMN cart.product_id IS 'Reference to product ID';
COMMENT ON COLUMN cart.product_name IS 'Name of the product';
COMMENT ON COLUMN cart.price IS 'Price per unit of the product';
COMMENT ON COLUMN cart.quantity IS 'Quantity of the product in cart';
COMMENT ON COLUMN cart.created_at IS 'Timestamp when cart item was created';
COMMENT ON COLUMN cart.updated_at IS 'Timestamp when cart item was last updated';