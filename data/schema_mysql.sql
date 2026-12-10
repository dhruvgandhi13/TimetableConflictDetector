-- ============================================================================
-- Relational Database Schema for Automated Timetable Conflict Detector (MySQL 8.0)
-- Course: 25CSE0202 (Programming in Java)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS timetable_db;
USE timetable_db;

CREATE TABLE IF NOT EXISTS teachers (
    teacher_id   VARCHAR(20) PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    email        VARCHAR(120) NOT NULL,
    department   VARCHAR(50) NOT NULL,
    short_code   VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS classrooms (
    room_number  VARCHAR(20) PRIMARY KEY,
    block        VARCHAR(60) NOT NULL,
    capacity     INT NOT NULL,
    is_lab       BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS subjects (
    subject_code VARCHAR(20) PRIMARY KEY,
    title        VARCHAR(80) NOT NULL UNIQUE,
    credits      INT NOT NULL,
    is_lab_subject BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS student_batches (
    batch_id      VARCHAR(20) PRIMARY KEY,
    semester      INT NOT NULL,
    student_count INT NOT NULL
);

CREATE TABLE IF NOT EXISTS time_slots (
    slot_number INT PRIMARY KEY,
    time_range  VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS timetable_entries (
    entry_id     VARCHAR(20) PRIMARY KEY,
    day_of_week  VARCHAR(15) NOT NULL,
    slot_number  INT NOT NULL,
    subject_code VARCHAR(20) NOT NULL,
    teacher_id   VARCHAR(20) NOT NULL,
    room_number  VARCHAR(20) NOT NULL,
    batch_id     VARCHAR(20) NOT NULL,
    CONSTRAINT fk_slot    FOREIGN KEY (slot_number)  REFERENCES time_slots(slot_number),
    CONSTRAINT fk_subject FOREIGN KEY (subject_code) REFERENCES subjects(subject_code),
    CONSTRAINT fk_teacher FOREIGN KEY (teacher_id)   REFERENCES teachers(teacher_id),
    CONSTRAINT fk_room    FOREIGN KEY (room_number)  REFERENCES classrooms(room_number),
    CONSTRAINT fk_batch   FOREIGN KEY (batch_id)     REFERENCES student_batches(batch_id),
    CONSTRAINT uq_teacher_slot UNIQUE (day_of_week, slot_number, teacher_id),
    CONSTRAINT uq_room_slot    UNIQUE (day_of_week, slot_number, room_number),
    CONSTRAINT uq_batch_slot   UNIQUE (day_of_week, slot_number, batch_id)
);
