CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

CREATE TABLE IF NOT EXISTS students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    grade_year INT NOT NULL,
    student_id VARCHAR(10) UNIQUE NOT NULL,
    tuition_balance INT NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS enrollments (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(10) NOT NULL,
    course_name VARCHAR(50) NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    UNIQUE (student_id, course_name)
) ENGINE=InnoDB;
