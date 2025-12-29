-- Akıllı Üniversite Ders Kayıt ve Ders Programı Sistemi
-- Database Schema

-- Kullanıcılar tablosu (Öğrenci ve Öğretim Elemanı için ortak)
CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    role ENUM('STUDENT', 'INSTRUCTOR', 'ADMIN') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Öğrenciler tablosu
CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    student_number VARCHAR(20) UNIQUE NOT NULL,
    department VARCHAR(100),
    year INT,
    gpa DECIMAL(3,2),
    total_credits INT DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_student_number (student_number)
);

-- Öğretim Elemanları tablosu
CREATE TABLE IF NOT EXISTS instructors (
    instructor_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    employee_number VARCHAR(20) UNIQUE NOT NULL,
    department VARCHAR(100),
    title VARCHAR(50),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_employee_number (employee_number)
);

-- Dersler tablosu
CREATE TABLE IF NOT EXISTS courses (
    course_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) UNIQUE NOT NULL,
    course_name VARCHAR(200) NOT NULL,
    description TEXT,
    credits INT NOT NULL,
    department VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_course_code (course_code)
);

-- Ders ön koşulları tablosu
CREATE TABLE IF NOT EXISTS course_prerequisites (
    prerequisite_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    prerequisite_course_id BIGINT NOT NULL,
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE,
    FOREIGN KEY (prerequisite_course_id) REFERENCES courses(course_id) ON DELETE CASCADE,
    UNIQUE KEY unique_prerequisite (course_id, prerequisite_course_id)
);

-- Derslikler tablosu
CREATE TABLE IF NOT EXISTS rooms (
    room_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) UNIQUE NOT NULL,
    building VARCHAR(50),
    capacity INT NOT NULL,
    room_type VARCHAR(50),
    facilities TEXT,
    INDEX idx_room_number (room_number)
);

-- Ders şubeleri (Sections) tablosu
CREATE TABLE IF NOT EXISTS sections (
    section_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    instructor_id BIGINT,
    section_code VARCHAR(20) NOT NULL,
    semester VARCHAR(20) NOT NULL,
    academic_year VARCHAR(10) NOT NULL,
    quota INT NOT NULL DEFAULT 30,
    enrolled_count INT DEFAULT 0,
    status ENUM('OPEN', 'CLOSED', 'CANCELLED') DEFAULT 'OPEN',
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE,
    FOREIGN KEY (instructor_id) REFERENCES instructors(instructor_id) ON DELETE SET NULL,
    UNIQUE KEY unique_section (course_id, section_code, semester, academic_year),
    INDEX idx_semester_year (semester, academic_year)
);

-- Ders programı (Timetables) tablosu
CREATE TABLE IF NOT EXISTS timetables (
    timetable_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    section_id BIGINT NOT NULL,
    room_id BIGINT,
    day_of_week ENUM('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY') NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    FOREIGN KEY (section_id) REFERENCES sections(section_id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE SET NULL,
    INDEX idx_day_time (day_of_week, start_time, end_time)
);

-- Öğrenci ders kayıtları tablosu
CREATE TABLE IF NOT EXISTS enrollments (
    enrollment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    section_id BIGINT NOT NULL,
    enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('ENROLLED', 'WAITLISTED', 'DROPPED') DEFAULT 'ENROLLED',
    grade VARCHAR(2),
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (section_id) REFERENCES sections(section_id) ON DELETE CASCADE,
    UNIQUE KEY unique_enrollment (student_id, section_id),
    INDEX idx_student_enrollment (student_id),
    INDEX idx_section_enrollment (section_id)
);

-- Bekleme listesi tablosu
CREATE TABLE IF NOT EXISTS waitlist (
    waitlist_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    section_id BIGINT NOT NULL,
    position INT NOT NULL,
    added_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (section_id) REFERENCES sections(section_id) ON DELETE CASCADE,
    UNIQUE KEY unique_waitlist (student_id, section_id),
    INDEX idx_waitlist_position (section_id, position)
);

-- Trigger: Ders kaydı yapıldığında enrolled_count'u artır
DELIMITER //
CREATE TRIGGER IF NOT EXISTS increment_enrolled_count
AFTER INSERT ON enrollments
FOR EACH ROW
BEGIN
    UPDATE sections 
    SET enrolled_count = enrolled_count + 1 
    WHERE section_id = NEW.section_id;
END//
DELIMITER ;

-- Trigger: Ders kaydı silindiğinde enrolled_count'u azalt
DELIMITER //
CREATE TRIGGER IF NOT EXISTS decrement_enrolled_count
AFTER DELETE ON enrollments
FOR EACH ROW
BEGIN
    UPDATE sections 
    SET enrolled_count = enrolled_count - 1 
    WHERE section_id = OLD.section_id;
END//
DELIMITER ;

-- Procedure: Öğrencinin ders çakışmasını kontrol et
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS CheckTimeConflict(
    IN p_student_id BIGINT,
    IN p_section_id BIGINT,
    OUT p_has_conflict BOOLEAN
)
BEGIN
    DECLARE conflict_count INT DEFAULT 0;
    
    SELECT COUNT(*) INTO conflict_count
    FROM enrollments e
    INNER JOIN timetables t1 ON e.section_id = t1.section_id
    INNER JOIN timetables t2 ON t2.section_id = p_section_id
    WHERE e.student_id = p_student_id
      AND e.status = 'ENROLLED'
      AND t1.day_of_week = t2.day_of_week
      AND (
          (t1.start_time <= t2.start_time AND t1.end_time > t2.start_time) OR
          (t1.start_time < t2.end_time AND t1.end_time >= t2.end_time) OR
          (t1.start_time >= t2.start_time AND t1.end_time <= t2.end_time)
      );
    
    SET p_has_conflict = (conflict_count > 0);
END//
DELIMITER ;

-- Procedure: Öğrencinin ön koşul kontrolü
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS CheckPrerequisites(
    IN p_student_id BIGINT,
    IN p_course_id BIGINT,
    OUT p_meets_prerequisites BOOLEAN
)
BEGIN
    DECLARE missing_count INT DEFAULT 0;
    
    SELECT COUNT(*) INTO missing_count
    FROM course_prerequisites cp
    WHERE cp.course_id = p_course_id
      AND NOT EXISTS (
          SELECT 1 
          FROM enrollments e
          INNER JOIN sections s ON e.section_id = s.section_id
          WHERE e.student_id = p_student_id
            AND s.course_id = cp.prerequisite_course_id
            AND e.grade IS NOT NULL
            AND e.grade NOT IN ('F', 'FF', 'FD')
      );
    
    SET p_meets_prerequisites = (missing_count = 0);
END//
DELIMITER ;

