-- ============================================================
-- File: database_schema.sql
-- PURPOSE: Run this entire file in MySQL Workbench to set up
--          the Smart Study Planner database from scratch.
-- HOW TO USE:
--   1. Open MySQL Workbench
--   2. Click File > Open SQL Script
--   3. Select this file
--   4. Press Ctrl+Shift+Enter to run all
-- ============================================================

-- Step 1: Create & select the database
CREATE DATABASE IF NOT EXISTS smart_study_planner;
USE smart_study_planner;

-- ============================================================
-- TABLE 1: users
-- Stores every registered student's account info
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE 2: subjects
-- Each user can add their own subjects (Math, Physics, etc.)
-- ============================================================
CREATE TABLE IF NOT EXISTS subjects (
    subject_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    subject_name VARCHAR(100) NOT NULL,
    description  TEXT,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ============================================================
-- TABLE 3: tasks
-- Study tasks with deadlines, priority, and completion status
-- ============================================================
CREATE TABLE IF NOT EXISTS tasks (
    task_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    subject_id   INT,
    title        VARCHAR(200) NOT NULL,
    description  TEXT,
    deadline     DATETIME,
    priority     ENUM('LOW', 'MEDIUM', 'HIGH') DEFAULT 'MEDIUM',
    status       ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED') DEFAULT 'PENDING',
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)    REFERENCES users(user_id)       ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE SET NULL
);

-- ============================================================
-- TABLE 4: progress
-- Tracks syllabus completion per subject per user
-- ============================================================
CREATE TABLE IF NOT EXISTS progress (
    progress_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT NOT NULL,
    subject_id       INT NOT NULL,
    total_topics     INT DEFAULT 0,
    completed_topics INT DEFAULT 0,
    last_updated     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                               ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)    REFERENCES users(user_id)       ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE CASCADE
);

-- ============================================================
-- TABLE 5: reminders
-- Reminder alerts tied to specific tasks
-- ============================================================
CREATE TABLE IF NOT EXISTS reminders (
    reminder_id INT AUTO_INCREMENT PRIMARY KEY,
    task_id     INT NOT NULL,
    user_id     INT NOT NULL,
    remind_at   DATETIME NOT NULL,
    is_sent     BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (task_id) REFERENCES tasks(task_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ============================================================
-- Sample Data (for testing — delete before real deployment)
-- ============================================================

-- Test user (password = "test123" — plain for now)
INSERT INTO users (full_name, username, email, password)
VALUES ('Rahul Sharma', 'rahul', 'rahul@test.com', 'test123');

-- Sample subjects for user_id = 1
INSERT INTO subjects (user_id, subject_name, description) VALUES
(1, 'Mathematics',   'Calculus, Algebra, Trigonometry'),
(1, 'Physics',       'Mechanics, Waves, Optics'),
(1, 'Computer Science', 'Java, Data Structures, OS');

-- Sample tasks for user_id = 1
INSERT INTO tasks (user_id, subject_id, title, description, deadline, priority, status) VALUES
(1, 1, 'Solve 20 integration problems', 'Chapter 7 exercises', '2025-08-20 18:00:00', 'HIGH', 'PENDING'),
(1, 2, 'Read Wave Motion notes',        'Chapter 4',           '2025-08-18 12:00:00', 'MEDIUM', 'IN_PROGRESS'),
(1, 3, 'Complete Java OOP assignment',  'Inheritance & Polymorphism', '2025-08-15 23:59:00', 'HIGH', 'COMPLETED');

-- Sample progress
INSERT INTO progress (user_id, subject_id, total_topics, completed_topics) VALUES
(1, 1, 10, 4),
(1, 2, 8,  3),
(1, 3, 12, 9);

-- ============================================================
-- Verify everything was created
-- ============================================================
SHOW TABLES;
SELECT * FROM users;
SELECT * FROM tasks;
