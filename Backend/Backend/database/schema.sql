-- ============================================================
-- DANPSS - Digital Alumni Networking & Placement Support System
-- MySQL Database Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS danpss_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE danpss_db;

-- ============================================================
-- TABLE: users (shared auth table for all roles)
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          ENUM('STUDENT','ALUMNI','OFFICER','ADMIN') NOT NULL,
    is_active     TINYINT(1) DEFAULT 1,
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_login    DATETIME,
    INDEX idx_email (email),
    INDEX idx_role  (role)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: students
-- ============================================================
CREATE TABLE IF NOT EXISTS students (
    student_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL UNIQUE,
    full_name       VARCHAR(100) NOT NULL,
    roll_number     VARCHAR(30)  UNIQUE,
    department      VARCHAR(100),
    degree          VARCHAR(100),
    graduation_year YEAR,
    cgpa            DECIMAL(4,2),
    phone           VARCHAR(15),
    city            VARCHAR(80),
    linkedin_url    VARCHAR(255),
    resume_path     VARCHAR(255),
    skills          TEXT  COMMENT 'comma-separated skill list',
    bio             TEXT,
    profile_photo   VARCHAR(255),
    is_placed       TINYINT(1) DEFAULT 0,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_dept    (department),
    INDEX idx_grad_yr (graduation_year),
    INDEX idx_placed  (is_placed)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: alumni
-- ============================================================
CREATE TABLE IF NOT EXISTS alumni (
    alumni_id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id            INT NOT NULL UNIQUE,
    full_name          VARCHAR(100) NOT NULL,
    roll_number        VARCHAR(30),
    department         VARCHAR(100),
    graduation_year    YEAR,
    current_company    VARCHAR(150),
    current_designation VARCHAR(150),
    industry           VARCHAR(100),
    experience_years   INT DEFAULT 0,
    city               VARCHAR(80),
    phone              VARCHAR(15),
    linkedin_url       VARCHAR(255),
    skills             TEXT,
    bio                TEXT,
    profile_photo      VARCHAR(255),
    is_mentor          TINYINT(1) DEFAULT 0,
    mentor_capacity    INT DEFAULT 0 COMMENT 'max students they can mentor',
    is_verified        TINYINT(1) DEFAULT 0,
    created_at         DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_company  (current_company),
    INDEX idx_mentor   (is_mentor),
    INDEX idx_verified (is_verified)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: placement_officers
-- ============================================================
CREATE TABLE IF NOT EXISTS placement_officers (
    officer_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL UNIQUE,
    full_name    VARCHAR(100) NOT NULL,
    employee_id  VARCHAR(30) UNIQUE,
    department   VARCHAR(100),
    phone        VARCHAR(15),
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: jobs
-- ============================================================
CREATE TABLE IF NOT EXISTS jobs (
    job_id          INT AUTO_INCREMENT PRIMARY KEY,
    posted_by       INT NOT NULL COMMENT 'alumni user_id or officer user_id',
    posted_by_role  ENUM('ALUMNI','OFFICER') NOT NULL,
    title           VARCHAR(150) NOT NULL,
    company         VARCHAR(150) NOT NULL,
    industry        VARCHAR(100),
    location        VARCHAR(150),
    work_mode       ENUM('ON_SITE','REMOTE','HYBRID') DEFAULT 'ON_SITE',
    job_type        ENUM('FULL_TIME','PART_TIME','CONTRACT') DEFAULT 'FULL_TIME',
    salary_min      DECIMAL(10,2),
    salary_max      DECIMAL(10,2),
    description     TEXT,
    requirements    TEXT,
    required_skills TEXT COMMENT 'comma-separated',
    min_cgpa        DECIMAL(3,2) DEFAULT 0.00,
    min_grad_year   YEAR,
    max_grad_year   YEAR,
    eligible_depts  TEXT COMMENT 'comma-separated department names',
    openings        INT DEFAULT 1,
    deadline        DATE,
    status          ENUM('ACTIVE','CLOSED','DRAFT') DEFAULT 'ACTIVE',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (posted_by) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_status   (status),
    INDEX idx_deadline (deadline),
    INDEX idx_company  (company)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: internships
-- ============================================================
CREATE TABLE IF NOT EXISTS internships (
    internship_id   INT AUTO_INCREMENT PRIMARY KEY,
    posted_by       INT NOT NULL,
    posted_by_role  ENUM('ALUMNI','OFFICER') NOT NULL,
    title           VARCHAR(150) NOT NULL,
    company         VARCHAR(150) NOT NULL,
    industry        VARCHAR(100),
    location        VARCHAR(150),
    work_mode       ENUM('ON_SITE','REMOTE','HYBRID') DEFAULT 'ON_SITE',
    stipend         DECIMAL(10,2),
    duration_months INT DEFAULT 2,
    description     TEXT,
    requirements    TEXT,
    required_skills TEXT,
    min_cgpa        DECIMAL(3,2) DEFAULT 0.00,
    eligible_years  TEXT COMMENT 'comma-separated graduation years',
    eligible_depts  TEXT,
    openings        INT DEFAULT 1,
    deadline        DATE,
    ppo_available   TINYINT(1) DEFAULT 0 COMMENT 'Pre-Placement Offer',
    status          ENUM('ACTIVE','CLOSED','DRAFT') DEFAULT 'ACTIVE',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (posted_by) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_status  (status),
    INDEX idx_company (company)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: applications
-- ============================================================
CREATE TABLE IF NOT EXISTS applications (
    application_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_id       INT NOT NULL,
    opportunity_id   INT NOT NULL,
    opportunity_type ENUM('JOB','INTERNSHIP') NOT NULL,
    cover_letter     TEXT,
    resume_path      VARCHAR(255),
    status           ENUM('APPLIED','SHORTLISTED','INTERVIEW','OFFERED','REJECTED','WITHDRAWN') DEFAULT 'APPLIED',
    applied_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    officer_notes    TEXT,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    UNIQUE KEY uq_application (student_id, opportunity_id, opportunity_type),
    INDEX idx_student     (student_id),
    INDEX idx_opportunity (opportunity_id, opportunity_type),
    INDEX idx_status      (status)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: mentorships
-- ============================================================
CREATE TABLE IF NOT EXISTS mentorships (
    mentorship_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT NOT NULL,
    alumni_id       INT NOT NULL,
    status          ENUM('PENDING','ACTIVE','COMPLETED','REJECTED') DEFAULT 'PENDING',
    message         TEXT COMMENT 'student request message',
    focus_areas     VARCHAR(255) COMMENT 'e.g. DSA, System Design, Career',
    sessions_done   INT DEFAULT 0,
    started_at      DATETIME,
    ended_at        DATETIME,
    student_rating  TINYINT CHECK (student_rating BETWEEN 1 AND 5),
    student_review  TEXT,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (alumni_id)  REFERENCES alumni(alumni_id)   ON DELETE CASCADE,
    UNIQUE KEY uq_mentorship (student_id, alumni_id),
    INDEX idx_status (status)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: placement_records (for officer reports)
-- ============================================================
CREATE TABLE IF NOT EXISTS placement_records (
    record_id        INT AUTO_INCREMENT PRIMARY KEY,
    student_id       INT NOT NULL UNIQUE,
    job_id           INT,
    company          VARCHAR(150) NOT NULL,
    designation      VARCHAR(150),
    package_lpa      DECIMAL(6,2),
    offer_date       DATE,
    joining_date     DATE,
    placement_type   ENUM('CAMPUS','OFF_CAMPUS','ALUMNI_REFERRAL') DEFAULT 'CAMPUS',
    recorded_by      INT COMMENT 'officer user_id',
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (job_id)     REFERENCES jobs(job_id) ON DELETE SET NULL,
    INDEX idx_company (company),
    INDEX idx_year    (offer_date)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: notifications
-- ============================================================
CREATE TABLE IF NOT EXISTS notifications (
    notif_id    INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    title       VARCHAR(200),
    message     TEXT,
    link        VARCHAR(255),
    is_read     TINYINT(1) DEFAULT 0,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_read (user_id, is_read)
) ENGINE=InnoDB;

-- ============================================================
-- SEED DATA: Default Admin + Placement Officer
-- password: Admin@123  (SHA-256 hex for demo — use BCrypt in prod)
-- ============================================================
INSERT INTO users (email, password_hash, role) VALUES
('admin@danpss.com',    SHA2('Admin@123',256),   'ADMIN'),
('officer@danpss.com',  SHA2('Officer@123',256),  'OFFICER');

INSERT INTO placement_officers (user_id, full_name, employee_id, department, phone)
VALUES (2, 'Dr. Placement Officer', 'PO001', 'Training & Placement Cell', '9000000001');

-- ============================================================
-- VIEWS for dashboard reports
-- ============================================================

-- Total placed students per department
CREATE OR REPLACE VIEW vw_placed_by_dept AS
SELECT s.department,
       COUNT(*) AS total_students,
       SUM(s.is_placed) AS placed_students,
       ROUND(SUM(s.is_placed)*100.0/COUNT(*),2) AS placement_pct
FROM students s
GROUP BY s.department;

-- Average package by department
CREATE OR REPLACE VIEW vw_avg_package_by_dept AS
SELECT s.department,
       ROUND(AVG(pr.package_lpa),2) AS avg_package,
       MAX(pr.package_lpa)          AS max_package,
       MIN(pr.package_lpa)          AS min_package
FROM placement_records pr
JOIN students s ON pr.student_id = s.student_id
GROUP BY s.department;

-- Top recruiting companies
CREATE OR REPLACE VIEW vw_top_companies AS
SELECT company,
       COUNT(*) AS hires,
       ROUND(AVG(package_lpa),2) AS avg_package
FROM placement_records
GROUP BY company
ORDER BY hires DESC;

-- Application funnel stats
CREATE OR REPLACE VIEW vw_application_funnel AS
SELECT opportunity_type,
       COUNT(*)                                          AS total_applications,
       SUM(status='SHORTLISTED')                        AS shortlisted,
       SUM(status='INTERVIEW')                          AS interviews,
       SUM(status='OFFERED')                            AS offers,
       SUM(status='REJECTED')                           AS rejected
FROM applications
GROUP BY opportunity_type;
