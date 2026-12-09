CREATE DATABASE IF NOT EXISTS expense_tracker_db;
USE expense_tracker_db;

-- Users table (Register/Login)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(50) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(15)
);

-- Income sources
CREATE TABLE income_source (
    source_id INT AUTO_INCREMENT PRIMARY KEY,
    source_name VARCHAR(50) UNIQUE NOT NULL
);

-- Expense sources
CREATE TABLE expense_source (
    source_id INT AUTO_INCREMENT PRIMARY KEY,
    source_name VARCHAR(50) UNIQUE NOT NULL
);

-- Income records
CREATE TABLE income (
    income_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    source_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    income_date DATE NOT NULL,
    description VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (source_id) REFERENCES income_source(source_id)
);

-- Expense records
CREATE TABLE expense (
    expense_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    source_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    expense_date DATE NOT NULL,
    description VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (source_id) REFERENCES expense_source(source_id)
);

-- Budget table
CREATE TABLE budget (
    budget_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category VARCHAR(50) NOT NULL,
    budget_amount DECIMAL(10,2) NOT NULL,
    month_year VARCHAR(7) NOT NULL,   -- format: YYYY-MM
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Default Income Sources
INSERT INTO income_source (source_name) VALUES
('Salary'), ('Business'), ('Freelance'), ('Investment'), ('Gift'), ('Other');

-- Default Expense Sources
INSERT INTO expense_source (source_name) VALUES
('Food'), ('Transport'), ('Rent'), ('Utilities'), ('Entertainment'), ('Healthcare'), ('Shopping'), ('Education'), ('Other');