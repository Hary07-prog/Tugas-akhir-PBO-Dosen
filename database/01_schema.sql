-- =====================================================================
-- 01_schema.sql  |  SIAKAD (TC613B)  |  Dibuat oleh Anggota A
-- Jalankan di phpMyAdmin (tab SQL) atau: mysql -u root < 01_schema.sql
-- Aman dijalankan berulang: tabel lama dihapus dulu (urutan kebalikan).
-- =====================================================================
CREATE DATABASE IF NOT EXISTS siakad_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE siakad_db;

-- Urutan hapus = kebalikan urutan buat (tabel anak dulu, baru induk)
DROP TABLE IF EXISTS grades;
DROP TABLE IF EXISTS assignments;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS class_schedules;
DROP TABLE IF EXISTS academic_periods;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS lecturers;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS study_programs;
DROP TABLE IF EXISTS faculties;
DROP TABLE IF EXISTS users;

-- 1. users (berdiri sendiri; akun login)
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,          -- hash BCrypt, BUKAN teks biasa
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'ADMIN'
) ENGINE=InnoDB;

-- 2. faculties
CREATE TABLE faculties (
    faculty_id   INT AUTO_INCREMENT PRIMARY KEY,
    faculty_code VARCHAR(10)  NOT NULL UNIQUE,
    faculty_name VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- 3. study_programs (N prodi -> 1 fakultas)
CREATE TABLE study_programs (
    program_id   INT AUTO_INCREMENT PRIMARY KEY,
    program_code VARCHAR(10)  NOT NULL UNIQUE,
    program_name VARCHAR(100) NOT NULL,
    faculty_id   INT NOT NULL,
    FOREIGN KEY (faculty_id) REFERENCES faculties(faculty_id)
) ENGINE=InnoDB;

-- 4. students (N mahasiswa -> 1 prodi)
CREATE TABLE students (
    student_id     INT AUTO_INCREMENT PRIMARY KEY,
    student_number VARCHAR(20)  NOT NULL UNIQUE,
    full_name      VARCHAR(100) NOT NULL,
    entry_year     INT NOT NULL,
    program_id     INT NOT NULL,
    FOREIGN KEY (program_id) REFERENCES study_programs(program_id)
) ENGINE=InnoDB;

-- 5. lecturers
CREATE TABLE lecturers (
    lecturer_id     INT AUTO_INCREMENT PRIMARY KEY,
    lecturer_number VARCHAR(20)  NOT NULL UNIQUE,
    full_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- 6. courses
CREATE TABLE courses (
    course_id   INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(10)  NOT NULL UNIQUE,
    course_name VARCHAR(100) NOT NULL,
    credits     INT NOT NULL,
    CHECK (credits BETWEEN 1 AND 6)
) ENGINE=InnoDB;

-- 7. academic_periods (hanya satu yang aktif; dijaga lewat transaksi di PeriodDAO)
CREATE TABLE academic_periods (
    period_id   INT AUTO_INCREMENT PRIMARY KEY,
    period_name VARCHAR(50) NOT NULL UNIQUE,
    is_active   TINYINT(1)  NOT NULL DEFAULT 0
) ENGINE=InnoDB;

-- 8. class_schedules (jadwal = mata kuliah + dosen + periode + waktu + ruang)
CREATE TABLE class_schedules (
    schedule_id INT AUTO_INCREMENT PRIMARY KEY,
    course_id   INT NOT NULL,
    lecturer_id INT NOT NULL,
    period_id   INT NOT NULL,
    class_name  VARCHAR(10) NOT NULL,
    day_of_week VARCHAR(10) NOT NULL,
    start_time  TIME NOT NULL,
    end_time    TIME NOT NULL,
    room        VARCHAR(30) NOT NULL,
    capacity    INT NOT NULL,
    FOREIGN KEY (course_id)   REFERENCES courses(course_id),
    FOREIGN KEY (lecturer_id) REFERENCES lecturers(lecturer_id),
    FOREIGN KEY (period_id)   REFERENCES academic_periods(period_id),
    UNIQUE (course_id, period_id, class_name)
) ENGINE=InnoDB;

-- 9. enrollments = KST (penghubung many-to-many mahasiswa <-> jadwal)
CREATE TABLE enrollments (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id    INT NOT NULL,
    schedule_id   INT NOT NULL,
    enrolled_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id)  REFERENCES students(student_id),
    FOREIGN KEY (schedule_id) REFERENCES class_schedules(schedule_id),
    UNIQUE (student_id, schedule_id)
) ENGINE=InnoDB;

-- 10. assignments (tugas menempel ke jadwal)
CREATE TABLE assignments (
    assignment_id INT AUTO_INCREMENT PRIMARY KEY,
    schedule_id   INT NOT NULL,
    title         VARCHAR(150) NOT NULL,
    description   TEXT NOT NULL,
    due_date      DATE NOT NULL,
    FOREIGN KEY (schedule_id) REFERENCES class_schedules(schedule_id)
) ENGINE=InnoDB;

-- 11. grades (nilai 1-ke-1 dengan enrollments; huruf mutu dihitung program)
CREATE TABLE grades (
    grade_id      INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL UNIQUE,
    score         DECIMAL(5,2) NOT NULL,
    graded_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)
        ON DELETE CASCADE,
    CHECK (score BETWEEN 0 AND 100)
) ENGINE=InnoDB;
