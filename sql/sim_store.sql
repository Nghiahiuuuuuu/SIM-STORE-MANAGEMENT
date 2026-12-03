-- sim_store.sql: database, tables, app user and sample data (all dummy data)
DROP DATABASE IF EXISTS sim_store;
CREATE DATABASE sim_store CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sim_store;

CREATE TABLE staff (
  staff_id      INT AUTO_INCREMENT PRIMARY KEY,
  full_name     VARCHAR(100) NOT NULL,
  phone         VARCHAR(15),
  email         VARCHAR(100),
  username      VARCHAR(50)  NOT NULL UNIQUE,
  password_hash VARCHAR(64)  NOT NULL,
  role          ENUM('STAFF','ADMIN') NOT NULL DEFAULT 'STAFF'
);

CREATE TABLE customer (
  customer_id INT AUTO_INCREMENT PRIMARY KEY,
  full_name   VARCHAR(100) NOT NULL,
  id_number   VARCHAR(20)  NOT NULL UNIQUE,
  phone       VARCHAR(15),
  email       VARCHAR(100),
  address     VARCHAR(200)
);

CREATE TABLE plan (
  plan_id       INT AUTO_INCREMENT PRIMARY KEY,
  plan_name     VARCHAR(50) NOT NULL,
  carrier       VARCHAR(30) NOT NULL,
  price         DECIMAL(12,2) NOT NULL,
  data_gb       INT NOT NULL DEFAULT 0,
  validity_days INT NOT NULL
);

CREATE TABLE sim (
  sim_id       INT AUTO_INCREMENT PRIMARY KEY,
  phone_number VARCHAR(15) NOT NULL UNIQUE,
  carrier      VARCHAR(30) NOT NULL,
  sim_type     ENUM('PREPAID','POSTPAID') NOT NULL,
  price        DECIMAL(12,2) NOT NULL,
  status       ENUM('AVAILABLE','SOLD') NOT NULL DEFAULT 'AVAILABLE',
  balance      DECIMAL(12,2) NOT NULL DEFAULT 0,
  monthly_fee  DECIMAL(12,2) NOT NULL DEFAULT 0
);

CREATE TABLE orders (
  order_id     INT AUTO_INCREMENT PRIMARY KEY,
  customer_id  INT NOT NULL,
  staff_id     INT NOT NULL,
  sim_id       INT NOT NULL UNIQUE,
  plan_id      INT NOT NULL,
  order_date   DATE NOT NULL,
  total_amount DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
  FOREIGN KEY (staff_id)    REFERENCES staff(staff_id),
  FOREIGN KEY (sim_id)      REFERENCES sim(sim_id),
  FOREIGN KEY (plan_id)     REFERENCES plan(plan_id)
);

-- Same application account on every member's machine, so the Java code is identical
CREATE USER IF NOT EXISTS 'simstore'@'localhost' IDENTIFIED BY 'simstore123';
GRANT ALL PRIVILEGES ON sim_store.* TO 'simstore'@'localhost';

INSERT INTO staff (full_name, username, password_hash, role) VALUES
 ('Store Owner', 'admin',  SHA2('admin123', 256),  'ADMIN'),
 ('Sales Staff', 'staff1', SHA2('staff123', 256), 'STAFF');

INSERT INTO plan (plan_name, carrier, price, data_gb, validity_days) VALUES
 ('D60',  'Viettel',   60000,  2, 30),
 ('V120', 'Vinaphone', 120000, 4, 30),
 ('MY70', 'Mobifone',  70000,  3, 30);

INSERT INTO sim (phone_number, carrier, sim_type, price, monthly_fee) VALUES
 ('0901234567', 'Viettel',   'PREPAID',  50000, 0),
 ('0902345678', 'Vinaphone', 'PREPAID',  50000, 0),
 ('0913456789', 'Mobifone',  'POSTPAID', 80000, 150000),
 ('0914567890', 'Viettel',   'POSTPAID', 80000, 200000);

INSERT INTO customer (full_name, id_number, phone, email, address) VALUES
 ('Nguyen Van A', '079200000001', '0987000001', 'a@example.com', 'Ho Chi Minh City'),
 ('Tran Thi B',   '079200000002', '0987000002', 'b@example.com', 'Binh Duong');