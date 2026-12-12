-- Örnek veriler. Tüm demo kullanıcıların şifresi: 123456
SET NAMES utf8mb4;
USE otel_db;

INSERT INTO users (role, customer_no, first_name, last_name, email, phone, password_hash) VALUES
('STAFF',    NULL,     'Ayşe',  'Resepsiyon', 'personel@otel.com', '05550000001', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'),
('CUSTOMER', 'M0001',  'Mehmet','Yılmaz',     'musteri@otel.com',  '05550000002', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92');

INSERT INTO rooms (room_number, room_type, capacity, nightly_price, features) VALUES
('101', 'STANDARD', 2, 1500.00, 'Klima, TV'),
('102', 'STANDARD', 2, 1500.00, 'Klima, TV'),
('201', 'DELUXE',   3, 2500.00, 'Klima, TV, Minibar, Balkon'),
('202', 'DELUXE',   3, 2500.00, 'Klima, TV, Minibar, Deniz manzarası'),
('301', 'SUITE',    4, 4500.00, 'Salon, Jakuzi, Minibar, Deniz manzarası');
