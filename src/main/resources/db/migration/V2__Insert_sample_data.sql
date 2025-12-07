-- V2__Insert_sample_data.sql
-- Insert sample/seed data for testing and demonstration

-- Sample cart items for User 1
INSERT INTO cart (user_id, product_id, product_name, price, quantity, created_at, updated_at)
VALUES
    (1, 101, 'Wireless Mouse', 29.99, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (1, 102, 'Mechanical Keyboard', 79.99, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (1, 103, 'USB-C Cable', 12.99, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Sample cart items for User 2
INSERT INTO cart (user_id, product_id, product_name, price, quantity, created_at, updated_at)
VALUES
    (2, 104, 'Laptop Stand', 45.00, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (2, 105, 'Webcam HD', 89.99, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Sample cart items for User 3
INSERT INTO cart (user_id, product_id, product_name, price, quantity, created_at, updated_at)
VALUES
    (3, 106, 'Monitor 27 inch', 299.99, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (3, 107, 'Desk Lamp', 34.99, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (3, 108, 'Mouse Pad', 15.99, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);