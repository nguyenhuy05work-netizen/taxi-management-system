-- =============================================================================
-- QLTaxi — schema MySQL (khớp entity JPA / Hibernate, cột snake_case)
--
-- Cách dùng trong phpMyAdmin:
--   1) Tab SQL — dán toàn bộ file (hoặc từng khối).
--   2) Nếu app Spring đã chạy với ddl-auto=update và bạn CHỈ muốn thêm dữ liệu:
--      đừng chạy phần DROP / CREATE (chỉ chạy khối INSERT phù hợp).
--   3) Charset utf8mb4 — phù hợp tiếng Việt.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS qltaxi
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE qltaxi;

SET NAMES utf8mb4;

-- Xóa theo thứ tự phụ thuộc (nếu cần tạo lại từ đầu)
DROP TABLE IF EXISTS trips;
DROP TABLE IF EXISTS vehicles;
DROP TABLE IF EXISTS drivers;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS users;

-- ---------------------------------------------------------------------------
-- Bảng users (Role: ADMIN | CUSTOMER | DRIVER)
-- ---------------------------------------------------------------------------
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- Bảng customers
-- ---------------------------------------------------------------------------
CREATE TABLE customers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NULL,
    phone VARCHAR(255) NULL,
    email VARCHAR(255) NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- Bảng drivers (DriverStatus: AVAILABLE | BUSY | OFFLINE)
-- user_id: liên kết tài khoản User (có thể NULL)
-- ---------------------------------------------------------------------------
CREATE TABLE drivers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NULL,
    phone VARCHAR(255) NULL,
    license_number VARCHAR(255) NULL,
    avatar_url LONGTEXT NULL,
    status VARCHAR(50) NULL,
    user_id BIGINT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_drivers_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- Bảng vehicles (VehicleStatus: AVAILABLE | BUSY)
-- ---------------------------------------------------------------------------
CREATE TABLE vehicles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    plate VARCHAR(255) NOT NULL,
    model VARCHAR(255) NULL,
    status VARCHAR(50) NULL,
    assigned_driver_id BIGINT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_vehicles_plate (plate),
    CONSTRAINT fk_vehicles_driver FOREIGN KEY (assigned_driver_id) REFERENCES drivers (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- Bảng trips (TripStatus: PENDING | ACCEPTED | CANCELLED | COMPLETED)
-- ---------------------------------------------------------------------------
CREATE TABLE trips (
    id BIGINT NOT NULL AUTO_INCREMENT,
    pickup VARCHAR(255) NULL,
    destination VARCHAR(255) NULL,
    trip_time VARCHAR(255) NULL,
    status VARCHAR(50) NULL,
    driver_id BIGINT NULL,
    customer_id BIGINT NULL,
    price DECIMAL(19, 2) NULL,
    created_at DATETIME(6) NULL,
    completed_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_trips_driver FOREIGN KEY (driver_id) REFERENCES drivers (id),
    CONSTRAINT fk_trips_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- DỮ LIỆU MẪU (tuỳ chọn)
-- =============================================================================

-- User admin: mật khẩu PHẢI là chuỗi BCrypt (Spring dùng BCryptPasswordEncoder).
-- Cách an toàn:
--   1) Chạy backend một lần — DataInitializer sẽ tạo admin/admin123 nếu chưa có.
--   2) Hoặc trong Java / jshell (có spring-security-crypto trên classpath):
--        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("admin123")
--      rồi chèn giá trị đó vào cột password bên dưới.

-- Ví dụ (CHỈ chạy sau khi bạn thay YOUR_BCRYPT_HASH bằng chuỗi thật):
-- INSERT INTO users (username, password, role) VALUES
-- ('admin', 'YOUR_BCRYPT_HASH', 'ADMIN');

INSERT INTO customers (name, phone, email) VALUES
('Khách mẫu A', '0333444555', NULL),
('Khách mẫu B', '0777888999', 'b@example.com');

INSERT INTO drivers (name, phone, license_number, avatar_url, status, user_id) VALUES
('Tài xế mẫu 1', '0912345678', 'GPLX-001', NULL, 'AVAILABLE', NULL),
('Tài xế mẫu 2', '0987654321', 'GPLX-002', NULL, 'OFFLINE', NULL);

INSERT INTO vehicles (plate, model, status, assigned_driver_id) VALUES
('30A-11111', 'Toyota Vios', 'AVAILABLE', 1),
('29B-22222', 'Hyundai Accent', 'BUSY', 1);

INSERT INTO trips (pickup, destination, trip_time, status, driver_id, customer_id, price, created_at, completed_at) VALUES
('Hà Đông', 'Cầu Giấy', '10:00', 'PENDING', NULL, 1, 120000.00, NOW(), NULL),
('Ba Đình', 'Hoàn Kiếm', '11:00', 'ACCEPTED', 1, 1, 85000.00, NOW(), NULL);
