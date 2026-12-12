-- Otel Rezervasyon ve Müşteri Takip Sistemi - Veritabanı Şeması (MySQL 8)
SET NAMES utf8mb4;
DROP DATABASE IF EXISTS otel_db;
CREATE DATABASE otel_db CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
USE otel_db;

-- Kullanıcılar: müşteri ve personel tek tabloda, role kolonu ile ayrılır.
-- UserFactory, role değerine göre Customer veya Staff nesnesi üretir.
CREATE TABLE users (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    role           ENUM('CUSTOMER','STAFF') NOT NULL,
    customer_no    VARCHAR(20)  UNIQUE,              -- yalnızca müşteriler için
    first_name     VARCHAR(50)  NOT NULL,
    last_name      VARCHAR(50)  NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    phone          VARCHAR(20),
    password_hash  CHAR(64)     NOT NULL,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Odalar: RoomFactory, room_type değerine göre StandardRoom / DeluxeRoom / SuiteRoom üretir.
CREATE TABLE rooms (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    room_number    VARCHAR(10)  NOT NULL UNIQUE,
    room_type      ENUM('STANDARD','DELUXE','SUITE') NOT NULL,
    capacity       INT          NOT NULL CHECK (capacity > 0),
    nightly_price  DECIMAL(10,2) NOT NULL CHECK (nightly_price > 0),
    features       VARCHAR(255),
    status         ENUM('AVAILABLE','RESERVED','OCCUPIED','CLEANING','MAINTENANCE')
                   NOT NULL DEFAULT 'AVAILABLE'
);

-- Rezervasyonlar: state kolonu State deseninin veritabanındaki karşılığıdır.
CREATE TABLE reservations (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    customer_id    INT  NOT NULL,
    room_id        INT  NOT NULL,
    check_in_date  DATE NOT NULL,
    check_out_date DATE NOT NULL,
    guest_count    INT  NOT NULL CHECK (guest_count > 0),
    total_price    DECIMAL(10,2) NOT NULL,
    state          ENUM('CONFIRMED','CHECKED_IN','CHECKED_OUT','CANCELLED')
                   NOT NULL DEFAULT 'CONFIRMED',
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_res_customer FOREIGN KEY (customer_id) REFERENCES users(id),
    CONSTRAINT fk_res_room     FOREIGN KEY (room_id)     REFERENCES rooms(id),
    CONSTRAINT chk_dates CHECK (check_out_date > check_in_date)
);

-- Ödemeler (simülasyon)
CREATE TABLE payments (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id INT NOT NULL,
    amount         DECIMAL(10,2) NOT NULL CHECK (amount > 0),
    method         ENUM('CASH','CREDIT_CARD','TRANSFER') NOT NULL,
    paid_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pay_res FOREIGN KEY (reservation_id) REFERENCES reservations(id)
);

-- Observer deseni ile doldurulan işlem günlüğü (ActivityLogger)
CREATE TABLE activity_logs (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id INT,
    event_type     VARCHAR(30) NOT NULL,
    message        VARCHAR(255),
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
