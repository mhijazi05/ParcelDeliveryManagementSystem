
CREATE DATABASE IF NOT EXISTS parcel_delivery_db;

USE parcel_delivery_db;

CREATE TABLE IF NOT EXISTS drivers (
    driver_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    phone_number VARCHAR(10) NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS shipments (
    shipment_id INT PRIMARY KEY AUTO_INCREMENT,
    tracking_number VARCHAR(40) NOT NULL UNIQUE,
    sender_name VARCHAR(50) NOT NULL,
    receiver_name VARCHAR(50) NOT NULL,
    sender_address VARCHAR(100) NOT NULL,
    receiver_address VARCHAR(100) NOT NULL,
    weight DOUBLE NOT NULL,
    length DOUBLE NOT NULL,
    width DOUBLE NOT NULL,
    height DOUBLE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'CREATED',
    delivery_fee DECIMAL(10,2) NOT NULL,
    driver_id INT,
    pickup_date DATE,
    delivery_attempts INT NOT NULL DEFAULT 0,
    paid BOOLEAN NOT NULL DEFAULT FALSE,

    FOREIGN KEY (driver_id)
        REFERENCES drivers(driver_id)
);

SHOW TABLES;
