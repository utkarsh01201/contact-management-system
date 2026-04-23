-- ============================================
-- Contact Management System - Database Setup
-- Run this once in MySQL before launching app
-- ============================================

CREATE DATABASE IF NOT EXISTS contact_db;
USE contact_db;

-- Contacts Table
CREATE TABLE IF NOT EXISTS contacts (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    email VARCHAR(100)
);

-- All records are entered through the GUI.
