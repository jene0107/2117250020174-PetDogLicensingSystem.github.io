CREATE DATABASE IF NOT EXISTS pet_dog_db;
USE pet_dog_db;

CREATE TABLE owner (
    owner_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(200) NOT NULL
);

CREATE TABLE dog (
    dog_id INT AUTO_INCREMENT PRIMARY KEY,
    owner_id INT NOT NULL,
    dog_name VARCHAR(100) NOT NULL,
    breed VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    FOREIGN KEY (owner_id) REFERENCES owner(owner_id) ON DELETE CASCADE
);

CREATE TABLE vaccination (
    vacc_id INT AUTO_INCREMENT PRIMARY KEY,
    dog_id INT NOT NULL,
    vaccine_name VARCHAR(100) NOT NULL,
    vacc_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    FOREIGN KEY (dog_id) REFERENCES dog(dog_id) ON DELETE CASCADE
);

CREATE TABLE license (
    license_no VARCHAR(30) PRIMARY KEY,
    dog_id INT NOT NULL,
    issue_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    FOREIGN KEY (dog_id) REFERENCES dog(dog_id) ON DELETE CASCADE
);

INSERT INTO owner (name, phone, address) VALUES
('Ananya', '9876543210', 'Chennai'),
('Karthik', '9123456780', 'Chennai');

INSERT INTO dog (owner_id, dog_name, breed, age) VALUES
(1, 'Bruno', 'Labrador', 3),
(2, 'Rocky', 'Beagle', 5);

INSERT INTO vaccination (dog_id, vaccine_name, vacc_date, status) VALUES
(1, 'Rabies', '2026-01-10', 'Completed'),
(2, 'Rabies', '2024-01-10', 'Expired');

INSERT INTO license (license_no, dog_id, issue_date, expiry_date, status) VALUES
('LIC101', 1, '2026-01-15', '2027-01-15', 'Active'),
('LIC102', 2, '2024-01-15', '2025-01-15', 'Expired');