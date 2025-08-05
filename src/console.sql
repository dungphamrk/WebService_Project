use javaweb_service_project;
INSERT INTO roles (name) VALUES
                             ('ROLE_ADMIN'),
                             ('ROLE_SALES'),
                             ('ROLE_CUSTOMER');


INSERT INTO users (
    username, email, fullname, status, is_login, password, avatar, phone, address,
    is_verify, created_at, updated_at, is_deleted, deleted_at
) VALUES
-- User admin
('admin01', 'admin01@example.com', 'Admin One', 'ACTIVE', 'LOGGED_OUT', '123456', NULL, '0901234567', 'Hà Nội',
 'VERIFIED', CURDATE(), CURDATE(), 'ACTIVE', NULL),

-- User sales
('sales01', 'sales01@example.com', 'Sales One', 'ACTIVE', 'LOGGED_OUT', '123456', NULL, '0909876543', 'Đà Nẵng',
 'VERIFIED', CURDATE(), CURDATE(), 'ACTIVE', NULL),

-- User customer
('cust01', 'cust01@example.com', 'Customer One', 'INACTIVE', 'LOGGED_OUT', '123456', NULL, '0912345678', 'Hồ Chí Minh',
 'VERIFIED', CURDATE(), CURDATE(), 'ACTIVE', NULL);


-- Gán ROLE_ADMIN cho user admin01
INSERT INTO user_role (user_id, role_id) VALUES (1, 1);

-- Gán ROLE_SALES cho user sales01
INSERT INTO user_role (user_id, role_id) VALUES (2, 2);

-- Gán ROLE_CUSTOMER cho user cust01
INSERT INTO user_role (user_id, role_id) VALUES (3, 3);
