-- Online Examination and Assessment System
-- SQL Schema for all 6 microservices (MySQL 8)

-- 1. AuthService Database
CREATE DATABASE IF NOT EXISTS exam_auth_db;
USE exam_auth_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL, -- ADMIN, FACULTY, STUDENT
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. QuestionService Database
CREATE DATABASE IF NOT EXISTS exam_question_db;
USE exam_question_db;

CREATE TABLE IF NOT EXISTS questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_text VARCHAR(1000) NOT NULL,
    subject VARCHAR(100) NOT NULL,
    question_type VARCHAR(20) NOT NULL, -- MCQ or PROGRAMMING
    option_a VARCHAR(255),
    option_b VARCHAR(255),
    option_c VARCHAR(255),
    option_d VARCHAR(255),
    correct_option VARCHAR(10), -- A, B, C, D (NULL for PROGRAMMING)
    marks INT NOT NULL DEFAULT 1,
    created_by VARCHAR(120),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. ExamService Database
CREATE DATABASE IF NOT EXISTS exam_exam_db;
USE exam_exam_db;

CREATE TABLE IF NOT EXISTS exams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(500),
    subject VARCHAR(100),
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    duration_minutes INT NOT NULL,
    total_marks INT NOT NULL DEFAULT 0,
    created_by VARCHAR(120),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS exam_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    UNIQUE KEY uk_exam_question (exam_id, question_id),
    CONSTRAINT fk_exam_questions_exam FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE
);

-- 4. AssessmentService Database
CREATE DATABASE IF NOT EXISTS exam_assessment_db;
USE exam_assessment_db;

CREATE TABLE IF NOT EXISTS exam_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    exam_title VARCHAR(200) NOT NULL,
    student_id BIGINT NOT NULL,
    student_email VARCHAR(120) NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    started_at DATETIME NOT NULL,
    submitted_at DATETIME,
    status VARCHAR(30) NOT NULL, -- IN_PROGRESS, SUBMITTED, GRADED
    mcq_score INT NOT NULL DEFAULT 0,
    programming_score INT NOT NULL DEFAULT 0,
    total_score INT NOT NULL DEFAULT 0,
    max_marks INT NOT NULL DEFAULT 0,
    has_programming_questions BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE KEY uk_one_attempt_per_student (exam_id, student_id)
);

CREATE TABLE IF NOT EXISTS student_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    question_type VARCHAR(20) NOT NULL, -- MCQ or PROGRAMMING
    selected_option VARCHAR(10),
    code_answer TEXT,
    marks_awarded INT NOT NULL DEFAULT 0,
    max_marks INT NOT NULL DEFAULT 1,
    evaluated BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE KEY uk_attempt_question (attempt_id, question_id),
    CONSTRAINT fk_answers_attempt FOREIGN KEY (attempt_id) REFERENCES exam_attempts(id) ON DELETE CASCADE
);

-- 5. ResultService Database
CREATE DATABASE IF NOT EXISTS exam_result_db;
USE exam_result_db;

CREATE TABLE IF NOT EXISTS results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id BIGINT NOT NULL UNIQUE,
    exam_id BIGINT NOT NULL,
    exam_title VARCHAR(200) NOT NULL,
    student_id BIGINT NOT NULL,
    student_email VARCHAR(120) NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    mcq_score INT NOT NULL DEFAULT 0,
    programming_score INT NOT NULL DEFAULT 0,
    total_score INT NOT NULL DEFAULT 0,
    max_marks INT NOT NULL DEFAULT 0,
    percentage DOUBLE NOT NULL DEFAULT 0.0,
    grade VARCHAR(5) NOT NULL,
    status VARCHAR(30) NOT NULL, -- PENDING_MANUAL_GRADING, PUBLISHED
    evaluated_at DATETIME NOT NULL
);

-- 6. NotificationService Database
CREATE DATABASE IF NOT EXISTS exam_notification_db;
USE exam_notification_db;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_email VARCHAR(120) NOT NULL,
    recipient_role VARCHAR(20) NOT NULL,
    title VARCHAR(200) NOT NULL,
    message VARCHAR(500) NOT NULL,
    created_at DATETIME NOT NULL
);
