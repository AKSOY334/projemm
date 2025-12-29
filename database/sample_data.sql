-- Örnek veri ekleme scripti
-- Test ve demo amaçlı kullanılabilir

-- Kullanıcılar
INSERT INTO users (username, password, email, first_name, last_name, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8p4wO', 'admin@university.edu', 'Admin', 'User', 'ADMIN'),
('ogrenci1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8p4wO', 'ogrenci1@university.edu', 'Ahmet', 'Yılmaz', 'STUDENT'),
('ogrenci2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8p4wO', 'ogrenci2@university.edu', 'Ayşe', 'Demir', 'STUDENT'),
('hoca1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8p4wO', 'hoca1@university.edu', 'Mehmet', 'Kaya', 'INSTRUCTOR'),
('hoca2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwy8p4wO', 'hoca2@university.edu', 'Fatma', 'Şahin', 'INSTRUCTOR');

-- Öğrenciler
INSERT INTO students (user_id, student_number, department, year, gpa, total_credits) VALUES
(2, '2024001', 'Bilgisayar Mühendisliği', 2, 3.50, 60),
(3, '2024002', 'Bilgisayar Mühendisliği', 2, 3.75, 60);

-- Öğretim Elemanları
INSERT INTO instructors (user_id, employee_number, department, title) VALUES
(4, 'EMP001', 'Bilgisayar Mühendisliği', 'Doçent'),
(5, 'EMP002', 'Bilgisayar Mühendisliği', 'Profesör');

-- Dersler
INSERT INTO courses (course_code, course_name, description, credits, department) VALUES
('CS101', 'Programlamaya Giriş', 'Temel programlama kavramları ve Java programlama dili', 4, 'Bilgisayar Mühendisliği'),
('CS102', 'Veri Yapıları', 'Temel veri yapıları ve algoritmalar', 4, 'Bilgisayar Mühendisliği'),
('CS201', 'Nesne Yönelimli Programlama', 'OOP kavramları ve tasarım desenleri', 4, 'Bilgisayar Mühendisliği'),
('MATH101', 'Matematik I', 'Temel matematik ve analiz', 3, 'Matematik'),
('ENG101', 'İngilizce I', 'Akademik İngilizce', 2, 'Yabancı Diller');

-- Ön Koşullar
INSERT INTO course_prerequisites (course_id, prerequisite_course_id) VALUES
(2, 1), -- Veri Yapıları için Programlamaya Giriş gerekli
(3, 2); -- Nesne Yönelimli Programlama için Veri Yapıları gerekli

-- Derslikler
INSERT INTO rooms (room_number, building, capacity, room_type, facilities) VALUES
('A101', 'A Blok', 50, 'Derslik', 'Projeksiyon, Tahta'),
('A102', 'A Blok', 40, 'Derslik', 'Projeksiyon, Tahta'),
('B201', 'B Blok', 60, 'Amfi', 'Projeksiyon, Ses Sistemi'),
('LAB1', 'Laboratuvar Binası', 30, 'Laboratuvar', 'Bilgisayar, Projeksiyon');

-- Şubeler
INSERT INTO sections (course_id, instructor_id, section_code, semester, academic_year, quota, enrolled_count, status) VALUES
(1, 1, 'A', 'SPRING', '2024', 30, 0, 'OPEN'),
(1, 1, 'B', 'SPRING', '2024', 30, 0, 'OPEN'),
(2, 2, 'A', 'SPRING', '2024', 25, 0, 'OPEN'),
(3, 1, 'A', 'SPRING', '2024', 20, 0, 'OPEN');

-- Ders Programı
INSERT INTO timetables (section_id, room_id, day_of_week, start_time, end_time) VALUES
(1, 1, 'MONDAY', '09:00:00', '11:00:00'),
(1, 1, 'WEDNESDAY', '09:00:00', '11:00:00'),
(2, 2, 'TUESDAY', '09:00:00', '11:00:00'),
(2, 2, 'THURSDAY', '09:00:00', '11:00:00'),
(3, 3, 'MONDAY', '14:00:00', '16:00:00'),
(3, 3, 'WEDNESDAY', '14:00:00', '16:00:00'),
(4, 4, 'TUESDAY', '14:00:00', '16:00:00'),
(4, 4, 'THURSDAY', '14:00:00', '16:00:00');

-- Not: Şifreler 'password' olarak hashlenmiştir (BCrypt)
-- Test için kullanıcı adı ve şifre: ogrenci1 / password

