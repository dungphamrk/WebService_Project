use javaweb_service_project;

-- Insert Roles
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

-- Insert Products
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
VALUES (1, 2, 1, '2025-08-04', '2025-08-04'),
       (2, 5, 2, '2025-08-04', '2025-08-04'),
       (3, 6, 1, '2025-08-04', '2025-08-04'),
       (4, 9, 2, '2025-08-04', '2025-08-04'),
       (5, 11, 1, '2025-08-04', '2025-08-04'),
       (1, 8, 2, '2025-08-05', '2025-08-05'),
       (2, 12, 3, '2025-08-05', '2025-08-05'),
       (3, 14, 1, '2025-08-05', '2025-08-05'),
       (4, 15, 1, '2025-08-05', '2025-08-05'),
       (5, 7, 1, '2025-08-05', '2025-08-05');

-- Insert Orders
INSERT INTO orders (user_id, status, shipping_address, internal_notes, total_price, created_at, updated_at)
VALUES (1, 'CONFIRMED', '123 Main St, City A', NULL, 39.98, '2025-08-04', '2025-08-04'),
       (2, 'PENDING', '456 Elm St, City B', 'Gift order', 49.99, '2025-08-04', '2025-08-04'),
       (3, 'SHIPPED', '789 Oak St, City C', NULL, 1299.99, '2025-08-04', '2025-08-04'),
       (4, 'CANCELLED', '101 Pine St, City D', 'Wrong address', 44.99, '2025-08-04', '2025-08-04'),
       (5, 'SHIPPED', '202 Maple St, City E', NULL, 19.99, '2025-08-04', '2025-08-04'),
       (1, 'PENDING', '123 Main St, City A', NULL, 129.99, '2025-08-05', '2025-08-05'),
       (2, 'CONFIRMED', '456 Elm St, City B', NULL, 79.98, '2025-08-05', '2025-08-05'),
       (3, 'CONFIRMED', '789 Oak St, City C', NULL, 44.99, '2025-08-05', '2025-08-05'),
       (4, 'SHIPPED', '101 Pine St, City D', NULL, 99.99, '2025-08-05', '2025-08-05'),
       (5, 'PENDING', '202 Maple St, City E', NULL, 34.99, '2025-08-05', '2025-08-05');

-- Insert Order Items (Sửa order_id để khớp với id từ 1 đến 10 trong bảng orders)
INSERT INTO order_items (order_id, product_id, quantity, price)
VALUES (1, 5, 2, 19.99),   -- total_price = 2 * 19.99 = 39.98 (khớp với order id=1)
       (2, 6, 1, 49.99),   -- total_price = 49.99 (khớp với order id=2)
       (3, 2, 1, 1299.99), -- total_price = 1299.99 (khớp với order id=3)
       (4, 13, 1, 44.99),  -- total_price = 44.99 (khớp với order id=4)
       (5, 4, 1, 19.99),   -- total_price = 19.99 (khớp với order id=5)
       (6, 11, 1, 129.99), -- total_price = 129.99 (khớp với order id=6)
       (7, 14, 2, 39.99),  -- total_price = 2 * 39.99 = 79.98 (khớp với order id=7)
       (8, 15, 1, 44.99),  -- total_price = 44.99 (khớp với order id=8)
       (9, 6, 1, 99.99),   -- total_price = 99.99 (khớp với order id=9)
       (10, 12, 1, 34.99);
-- total_price = 34.99 (khớp với order id=10)

-- Insert Invoices (Sửa order_id để khớp với id từ 1 đến 10 trong bảng orders)
INSERT INTO invoices (order_id, status, total_amount, created_at, updated_at)
VALUES (1, 'UNPAID', 39.98, '2025-08-04', '2025-08-04'),
       (2, 'PAID', 49.99, '2025-08-04', '2025-08-04'),
       (3, 'PAID', 1299.99, '2025-08-04', '2025-08-04'),
       (4, 'FAILED', 44.99, '2025-08-04', '2025-08-04'),
       (5, 'PAID', 19.99, '2025-08-04', '2025-08-04'),
       (6, 'UNPAID', 129.99, '2025-08-05', '2025-08-05'),
       (7, 'PAID', 79.98, '2025-08-05', '2025-08-05'),
       (8, 'PAID', 44.99, '2025-08-05', '2025-08-05'),
       (9, 'FAILED', 99.99, '2025-08-05', '2025-08-05'),
       (10, 'UNPAID', 34.99, '2025-08-05', '2025-08-05');

-- Insert Payments (Sửa invoice_id để khớp với id từ 1 đến 10 trong bảng invoices)
INSERT INTO payments (invoice_id, method, amount, status, transaction_id, created_at)
VALUES (1, 'CREDIT_CARD', 39.98, 'PENDING', 'TXN1006', '2025-08-04'),
       (2, 'BANK_TRANSFER', 49.99, 'SUCCESS', 'TXN1007', '2025-08-04'),
       (3, 'PAYPAL', 1299.99, 'SUCCESS', 'TXN1008', '2025-08-04'),
       (4, 'CREDIT_CARD', 44.99, 'FAILED', 'TXN1009', '2025-08-04'),
       (5, 'PAYPAL', 19.99, 'SUCCESS', 'TXN1010', '2025-08-04'),
       (6, 'CREDIT_CARD', 129.99, 'PENDING', 'TXN1011', '2025-08-05'),
       (7, 'BANK_TRANSFER', 79.98, 'SUCCESS', 'TXN1012', '2025-08-05'),
       (8, 'PAYPAL', 44.99, 'SUCCESS', 'TXN1013', '2025-08-05'),
       (9, 'PAYPAL', 99.99, 'FAILED', 'TXN1014', '2025-08-05'),
       (10, 'CREDIT_CARD', 34.99, 'PENDING', 'TXN1015', '2025-08-05');