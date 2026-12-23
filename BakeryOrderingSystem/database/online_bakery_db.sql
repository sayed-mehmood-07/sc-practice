-- Online Bakery Ordering System
-- Import this file using phpMyAdmin in XAMPP or the MySQL command line.
-- WARNING: This script drops and recreates online_bakery_db.
DROP DATABASE IF EXISTS online_bakery_db;
CREATE DATABASE online_bakery_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE online_bakery_db;

CREATE TABLE staff (
  staff_id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'salesman',
  phone VARCHAR(25), email VARCHAR(120),
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE category (
  category_id INT AUTO_INCREMENT PRIMARY KEY,
  category_name VARCHAR(80) NOT NULL UNIQUE,
  description TEXT,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE product (
  product_id INT AUTO_INCREMENT PRIMARY KEY,
  category_id INT NOT NULL,
  product_name VARCHAR(120) NOT NULL,
  description TEXT,
  price DECIMAL(10,2) NOT NULL,
  image_url VARCHAR(500),
  stock_quantity INT NOT NULL DEFAULT 0,
  is_available BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category(category_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE customer (
  customer_id INT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  phone VARCHAR(25) NOT NULL,
  email VARCHAR(120),
  address TEXT,
  loyalty_points INT NOT NULL DEFAULT 0,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_customer_phone(phone)
) ENGINE=InnoDB;

CREATE TABLE `orders` (
  order_id INT AUTO_INCREMENT PRIMARY KEY,
  customer_id INT NOT NULL,
  staff_id INT NULL,
  assigned_salesman_id INT NULL,
  order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  order_status VARCHAR(30) NOT NULL DEFAULT 'pending',
  total_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  notes TEXT,
  FOREIGN KEY (customer_id) REFERENCES customer(customer_id) ON DELETE RESTRICT,
  FOREIGN KEY (staff_id) REFERENCES staff(staff_id) ON DELETE SET NULL,
  FOREIGN KEY (assigned_salesman_id) REFERENCES staff(staff_id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE order_item (
  order_item_id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  product_id INT NOT NULL,
  quantity INT NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  subtotal DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (order_id) REFERENCES `orders`(order_id) ON DELETE CASCADE,
  FOREIGN KEY (product_id) REFERENCES product(product_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE payment (
  payment_id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  amount DECIMAL(10,2) NOT NULL,
  payment_method VARCHAR(30) NOT NULL,
  payment_status VARCHAR(30) NOT NULL DEFAULT 'pending',
  transaction_id VARCHAR(100),
  notes TEXT,
  FOREIGN KEY (order_id) REFERENCES `orders`(order_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE sales (
  sale_id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  customer_id INT NOT NULL,
  staff_id INT NULL,
  sale_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  total_amount DECIMAL(10,2) NOT NULL,
  payment_status VARCHAR(30) NOT NULL DEFAULT 'pending',
  FOREIGN KEY (order_id) REFERENCES `orders`(order_id) ON DELETE RESTRICT,
  FOREIGN KEY (customer_id) REFERENCES customer(customer_id) ON DELETE RESTRICT,
  FOREIGN KEY (staff_id) REFERENCES staff(staff_id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE delivery (
  delivery_id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  customer_id INT NOT NULL,
  delivery_address TEXT NOT NULL,
  phone_number VARCHAR(25) NOT NULL,
  delivery_details TEXT,
  delivery_status VARCHAR(30) NOT NULL DEFAULT 'pending',
  delivery_date TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  assigned_staff_id INT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (order_id) REFERENCES `orders`(order_id) ON DELETE RESTRICT,
  FOREIGN KEY (customer_id) REFERENCES customer(customer_id) ON DELETE RESTRICT,
  FOREIGN KEY (assigned_staff_id) REFERENCES staff(staff_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Demo accounts. Passwords are plain text in this beginner project.
INSERT INTO staff(username,password_hash,full_name,role,phone,email) VALUES
('admin','admin123','Administrator','admin','03000000001','admin@bakery.local'),
('sales1','sales123','Sales Staff','salesman','03000000002','sales@bakery.local'),
('baker1','baker123','Bakery Staff','baker','03000000003','baker@bakery.local'),
('delivery1','delivery123','Delivery Staff','delivery','03000000004','delivery@bakery.local');

INSERT INTO category(category_name,description) VALUES
('Cakes','Fresh cakes for celebrations'),('Breads','Freshly baked breads'),('Pastries','Sweet and savory pastries'),('Cookies','Cookies and biscuits'),('Drinks','Hot and cold drinks');

INSERT INTO product(category_id,product_name,description,price,image_url,stock_quantity,is_available) VALUES
(1,'Chocolate Cake','Rich chocolate cake',25.00,NULL,20,TRUE),
(1,'Vanilla Cake','Classic vanilla cake',20.00,NULL,15,TRUE),
(2,'Whole Wheat Bread','Fresh whole wheat loaf',5.00,NULL,50,TRUE),
(2,'Sourdough Bread','Artisan sourdough loaf',7.00,NULL,30,TRUE),
(3,'Croissant','Buttery croissant',3.50,NULL,40,TRUE),
(4,'Chocolate Chip Cookies','Cookies with chocolate chips',2.50,NULL,60,TRUE),
(5,'Cappuccino','Espresso with steamed milk',4.50,NULL,100,TRUE);

INSERT INTO customer(full_name,phone,email,address,loyalty_points) VALUES
('Alice Johnson','03001234567','alice@example.com','House 10, Islamabad',10),
('Bob Wilson','03007654321','bob@example.com','Street 5, Rawalpindi',5),
('Carol Brown','03001112223','carol@example.com','Sector G, Islamabad',0);

-- Add a demo order with matching line items, payment, sale and delivery.
INSERT INTO `orders`(customer_id,staff_id,assigned_salesman_id,order_status,total_amount,notes) VALUES
(1,1,2,'completed',32.00,'Demo order');
INSERT INTO order_item(order_id,product_id,quantity,unit_price,subtotal) VALUES
(1,1,1,25.00,25.00),(1,5,2,3.50,7.00);
INSERT INTO payment(order_id,amount,payment_method,payment_status,transaction_id,notes) VALUES
(1,32.00,'cash','completed','DEMO-001','Demo payment');
INSERT INTO sales(order_id,customer_id,staff_id,total_amount,payment_status) VALUES
(1,1,2,32.00,'completed');
INSERT INTO delivery(order_id,customer_id,delivery_address,phone_number,delivery_details,delivery_status,assigned_staff_id) VALUES
(1,1,'House 10, Islamabad','03001234567','Demo delivery','delivered',4);
