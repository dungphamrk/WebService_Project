use javaweb_service_project;
INSERT INTO roles (name)
VALUES ('ROLE_ADMIN'),
       ('ROLE_SALES'),
       ('ROLE_CUSTOMER');

-- Insert Users
INSERT INTO users (username, email, fullname, status, is_login, password, avatar, phone, address, is_verify, created_at,
                   updated_at, is_deleted, deleted_at)
VALUES ('john_doe', 'john@example.com', 'John Doe', 'ACTIVE', 'LOGGED_OUT', 'hashed_password1', 'avatar1.jpg',
        '1234567890', '123 Main St, City A', 'VERIFIED', '2025-08-01', '2025-08-01', 'ACTIVE', NULL),
       ('jane_smith', 'jane@example.com', 'Jane Smith', 'ACTIVE', 'LOGGED_OUT', 'hashed_password2', 'avatar2.jpg',
        '0987654321', '456 Elm St, City B', 'VERIFIED', '2025-08-01', '2025-08-01', 'ACTIVE', NULL),
       ('alice_brown', 'alice@example.com', 'Alice Brown', 'ACTIVE', 'LOGGED_IN', 'hashed_password3', 'avatar3.jpg',
        '1122334455', '789 Oak St, City C', 'VERIFIED', '2025-08-01', '2025-08-01', 'ACTIVE', NULL),
       ('bob_jones', 'bob@example.com', 'Bob Jones', 'INACTIVE', 'LOGGED_OUT', 'hashed_password4', 'avatar4.jpg',
        '6677889900', '101 Pine St, City D', 'NOT_VERIFIED', '2025-08-01', '2025-08-01', 'ACTIVE', NULL),
       ('emma_wilson', 'emma@example.com', 'Emma Wilson', 'ACTIVE', 'LOGGED_OUT', 'hashed_password5', 'avatar5.jpg',
        '5566778899', '202 Maple St, City E', 'VERIFIED', '2025-08-01', '2025-08-01', 'ACTIVE', NULL);

-- Insert User Roles
INSERT INTO user_role (user_id, role_id)
VALUES (1, 1), -- John Doe as ROLE_ADMIN
       (1, 3), -- John Doe as ROLE_CUSTOMER
       (2, 2), -- Jane Smith as ROLE_SALES
       (3, 3), -- Alice Brown as ROLE_CUSTOMER
       (4, 3), -- Bob Jones as ROLE_CUSTOMER
       (5, 3);
-- Emma Wilson as ROLE_CUSTOMER

-- Insert Categories
INSERT INTO categories (name, description, created_at, updated_at)
VALUES ('Electronics', 'Devices and gadgets', '2025-08-01', '2025-08-01'),
       ('Clothing', 'Apparel and accessories', '2025-08-01', '2025-08-01'),
       ('Books', 'Books and literature', '2025-08-01', '2025-08-01'),
       ('Home Appliances', 'Household appliances', '2025-08-01', '2025-08-01'),
       ('Toys', 'Children’s toys and games', '2025-08-01', '2025-08-01');

-- Insert Products (at least 3 per category)
INSERT INTO products (name, description, price, stock, category_id, is_deleted, deleted_at, created_at, updated_at)
VALUES
-- Electronics
('Smartphone X', 'Latest smartphone model', 699.99, 50, 1, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
('Laptop Pro', 'High-performance laptop', 1299.99, 30, 1, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
('Wireless Earbuds', 'Bluetooth earbuds', 149.99, 100, 1, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
-- Clothing
('Cotton T-Shirt', 'Comfortable cotton t-shirt', 19.99, 200, 2, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
('Denim Jeans', 'Classic blue jeans', 49.99, 150, 2, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
('Leather Jacket', 'Stylish leather jacket', 99.99, 80, 2, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
-- Books
('Fiction Novel', 'Bestselling fiction book', 14.99, 300, 3, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
('Science Textbook', 'Comprehensive science text', 39.99, 100, 3, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
('History Book', 'Detailed history book', 29.99, 120, 3, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
-- Home Appliances
('Blender', 'High-speed blender', 79.99, 60, 4, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
('Microwave Oven', 'Compact microwave', 99.99, 40, 4, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
('Vacuum Cleaner', 'Powerful vacuum cleaner', 129.99, 50, 4, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
-- Toys
('Action Figure', 'Popular action figure', 24.99, 200, 5, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
('Board Game', 'Family board game', 34.99, 150, 5, 'ACTIVE', NULL, '2025-08-01', '2025-08-01'),
('Building Blocks', 'Creative building blocks', 44.99, 100, 5, 'ACTIVE', NULL, '2025-08-01', '2025-08-01');

-- Insert Cart Items
INSERT INTO cart_items (user_id, product_id, quantity, created_at, updated_at)
VALUES (1, 1, 2, '2025-08-02', '2025-08-02'),  -- John Doe: Smartphone
       (2, 4, 3, '2025-08-02', '2025-08-02'),  -- Jane Smith: T-Shirt
       (3, 7, 1, '2025-08-02', '2025-08-02'),  -- Alice Brown: Fiction Novel
       (4, 10, 1, '2025-08-02', '2025-08-02'), -- Bob Jones: Blender
       (5, 13, 2, '2025-08-02', '2025-08-02');
-- Emma Wilson: Action Figure

-- Insert Orders
INSERT INTO orders (user_id, status, shipping_address, internal_notes, total_price, created_at, updated_at)
VALUES (1, 'PENDING', '123 Main St, City A', 'Urgent delivery', 1499.97, '2025-08-03', '2025-08-03'),
       (2, 'CONFIRMED', '456 Elm St, City B', NULL, 149.97, '2025-08-03', '2025-08-03'),
       (3, 'SHIPPED', '789 Oak St, City C', 'Gift wrap', 14.99, '2025-08-03', '2025-08-03'),
       (4, 'CONFIRMED', '101 Pine St, City D', NULL, 79.99, '2025-08-03', '2025-08-03'),
       (5, 'CANCELLED', '202 Maple St, City E', 'Customer cancelled', 89.98, '2025-08-03', '2025-08-03');

-- Insert Order Items
INSERT INTO order_items (order_id, product_id, quantity, price)
VALUES (1, 1, 2, 699.99), -- Order 1: Smartphone
       (1, 3, 1, 99.99),  -- Order 1: Earbuds
       (2, 4, 3, 49.99),  -- Order 2: T-Shirt
       (3, 7, 1, 14.99),  -- Order 3: Fiction Novel
       (4, 10, 1, 79.99), -- Order 4: Blender
       (5, 13, 2, 44.99);
-- Order 5: Action Figure

-- Insert Invoices
INSERT INTO invoices (order_id, status, total_amount, created_at, updated_at)
VALUES (1, 'UNPAID', 1499.97, '2025-08-03', '2025-08-03'),
       (2, 'UNPAID', 149.97, '2025-08-03', '2025-08-03'),
       (3, 'PAID', 14.99, '2025-08-03', '2025-08-03'),
       (4, 'PAID', 79.99, '2025-08-03', '2025-08-03'),
       (5, 'FAILED', 89.98, '2025-08-03', '2025-08-03');

-- Insert Payments
INSERT INTO payments (invoice_id, method, amount, status, transaction_id, created_at)
VALUES (1, 'CREDIT_CARD', 1499.97, 'PENDING', 'TXN1001', '2025-08-03'),
       (2, 'PAYPAL', 149.97, 'SUCCESS', 'TXN1002', '2025-08-03'),
       (3, 'BANK_TRANSFER', 14.99, 'SUCCESS', 'TXN1003', '2025-08-03'),
       (4, 'CREDIT_CARD', 79.99, 'SUCCESS', 'TXN1004', '2025-08-03'),
       (5, 'PAYPAL', 89.98, 'FAILED', 'TXN1005', '2025-08-03');