-- Database Name: Online_Bill_Payment_Database
CREATE DATABASE IF NOT EXISTS Online_Bill_Payment_Database;
USE Online_Bill_Payment_Database;

-- Users Table
CREATE TABLE IF NOT EXISTS Users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    section ENUM('ADMIN', 'CUSTOMER') NOT NULL
) ENGINE=InnoDB;

-- Consumers Table
CREATE TABLE IF NOT EXISTS Consumers (
    consumer_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT UNIQUE,
    meter_number VARCHAR(50) UNIQUE NOT NULL,
    address TEXT NOT NULL,
    tariff_type ENUM('DOMESTIC', 'COMMERCIAL') NOT NULL,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Bills Table
CREATE TABLE IF NOT EXISTS Bills (
    bill_id INT AUTO_INCREMENT PRIMARY KEY,
    consumer_id INT NOT NULL,
    month VARCHAR(20) NOT NULL,
    units_consumed DOUBLE NOT NULL,
    bill_amount DOUBLE NOT NULL,
    due_date DATE NOT NULL,
    status ENUM('PENDING', 'PAID') DEFAULT 'PENDING',
    FOREIGN KEY (consumer_id) REFERENCES Consumers(consumer_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Payments Table
CREATE TABLE IF NOT EXISTS Payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT NOT NULL,
    razorpay_order_id VARCHAR(100),
    razorpay_payment_id VARCHAR(100),
    amount DOUBLE NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    payment_status ENUM('SUCCESS', 'FAILED', 'PENDING') DEFAULT 'PENDING',
    FOREIGN KEY (bill_id) REFERENCES Bills(bill_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Insert Standard Credentials
INSERT INTO Users (name, username, password, section) 
VALUES ('System Admin', 'OEBP', 'OEBPOEBP', 'ADMIN') 
ON DUPLICATE KEY UPDATE username=username;

-- Insert Other Admin Credentials
INSERT INTO Users (name, username, password, section) 
VALUES ('Surya Admin', 'surya_ind_admin', 'surya@1234', 'ADMIN') 
ON DUPLICATE KEY UPDATE username=username;
