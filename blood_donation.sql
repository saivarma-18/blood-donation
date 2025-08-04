CREATE DATABSE blood_donation;
USE donors;
CREATE TABLE donors(
    id  INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    blood_group VARCHAR (3) NOT NULL,
    contact_number VARCHAR(15) NOT NULL,
    last_donation_date DATE
);