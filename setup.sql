CREATE DATABASE IF NOT EXISTS bankdb;
USE bankdb;

CREATE TABLE IF NOT EXISTS accounts (
    acc_no  INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    type    VARCHAR(10)  NOT NULL,          -- 'Savings' or 'Current'
    balance DECIMAL(12,2) NOT NULL DEFAULT 0
) AUTO_INCREMENT = 1001;                    -- same starting number as before
