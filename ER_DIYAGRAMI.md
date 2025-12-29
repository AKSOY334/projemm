# ER Diyagramı Açıklaması

## Varlıklar (Entities)

### 1. Users (Kullanıcılar)
- **user_id** (PK)
- username
- password
- email
- first_name
- last_name
- role (STUDENT, INSTRUCTOR, ADMIN)
- created_at
- updated_at

### 2. Students (Öğrenciler)
- **student_id** (PK)
- user_id (FK → Users)
- student_number (UNIQUE)
- department
- year
- gpa
- total_credits

### 3. Instructors (Öğretim Elemanları)
- **instructor_id** (PK)
- user_id (FK → Users)
- employee_number (UNIQUE)
- department
- title

### 4. Courses (Dersler)
- **course_id** (PK)
- course_code (UNIQUE)
- course_name
- description
- credits
- department
- created_at

### 5. Course_Prerequisites (Ders Ön Koşulları)
- **prerequisite_id** (PK)
- course_id (FK → Courses)
- prerequisite_course_id (FK → Courses)

### 6. Sections (Şubeler)
- **section_id** (PK)
- course_id (FK → Courses)
- instructor_id (FK → Instructors)
- section_code
- semester
- academic_year
- quota
- enrolled_count
- status (OPEN, CLOSED, CANCELLED)

### 7. Timetables (Ders Programı)
- **timetable_id** (PK)
- section_id (FK → Sections)
- room_id (FK → Rooms)
- day_of_week
- start_time
- end_time

### 8. Rooms (Derslikler)
- **room_id** (PK)
- room_number (UNIQUE)
- building
- capacity
- room_type
- facilities

### 9. Enrollments (Kayıtlar)
- **enrollment_id** (PK)
- student_id (FK → Students)
- section_id (FK → Sections)
- enrollment_date
- status (ENROLLED, WAITLISTED, DROPPED)
- grade

### 10. Waitlist (Bekleme Listesi)
- **waitlist_id** (PK)
- student_id (FK → Students)
- section_id (FK → Sections)
- position
- added_date

## İlişkiler (Relationships)

### 1. Users ↔ Students
- **Tip:** One-to-One (1:1)
- **Açıklama:** Her kullanıcı bir öğrenci olabilir veya olmayabilir
- **Foreign Key:** Students.user_id → Users.user_id

### 2. Users ↔ Instructors
- **Tip:** One-to-One (1:1)
- **Açıklama:** Her kullanıcı bir öğretim elemanı olabilir veya olmayabilir
- **Foreign Key:** Instructors.user_id → Users.user_id

### 3. Courses ↔ Course_Prerequisites
- **Tip:** One-to-Many (1:N)
- **Açıklama:** Bir dersin birden fazla ön koşulu olabilir
- **Foreign Key:** Course_Prerequisites.course_id → Courses.course_id
- **Foreign Key:** Course_Prerequisites.prerequisite_course_id → Courses.course_id

### 4. Courses ↔ Sections
- **Tip:** One-to-Many (1:N)
- **Açıklama:** Bir dersin birden fazla şubesi olabilir
- **Foreign Key:** Sections.course_id → Courses.course_id

### 5. Instructors ↔ Sections
- **Tip:** One-to-Many (1:N)
- **Açıklama:** Bir öğretim elemanı birden fazla şubede ders verebilir
- **Foreign Key:** Sections.instructor_id → Instructors.instructor_id

### 6. Sections ↔ Timetables
- **Tip:** One-to-Many (1:N)
- **Açıklama:** Bir şubenin birden fazla ders programı girişi olabilir (haftanın farklı günleri)
- **Foreign Key:** Timetables.section_id → Sections.section_id

### 7. Rooms ↔ Timetables
- **Tip:** One-to-Many (1:N)
- **Açıklama:** Bir derslikte birden fazla ders programı girişi olabilir
- **Foreign Key:** Timetables.room_id → Rooms.room_id

### 8. Students ↔ Enrollments
- **Tip:** One-to-Many (1:N)
- **Açıklama:** Bir öğrenci birden fazla derse kayıt olabilir
- **Foreign Key:** Enrollments.student_id → Students.student_id

### 9. Sections ↔ Enrollments
- **Tip:** One-to-Many (1:N)
- **Açıklama:** Bir şubede birden fazla öğrenci kayıtlı olabilir
- **Foreign Key:** Enrollments.section_id → Sections.section_id

### 10. Students ↔ Waitlist
- **Tip:** One-to-Many (1:N)
- **Açıklama:** Bir öğrenci birden fazla dersin bekleme listesinde olabilir
- **Foreign Key:** Waitlist.student_id → Students.student_id

### 11. Sections ↔ Waitlist
- **Tip:** One-to-Many (1:N)
- **Açıklama:** Bir şubenin bekleme listesinde birden fazla öğrenci olabilir
- **Foreign Key:** Waitlist.section_id → Sections.section_id

## Kısıtlamalar (Constraints)

### Unique Constraints
- Users.username (UNIQUE)
- Users.email (UNIQUE)
- Students.student_number (UNIQUE)
- Instructors.employee_number (UNIQUE)
- Courses.course_code (UNIQUE)
- Rooms.room_number (UNIQUE)
- Sections (course_id, section_code, semester, academic_year) (UNIQUE)
- Enrollments (student_id, section_id) (UNIQUE)
- Waitlist (student_id, section_id) (UNIQUE)

### Check Constraints
- Sections.quota > 0
- Sections.enrolled_count >= 0
- Sections.enrolled_count <= Sections.quota
- Timetables.start_time < Timetables.end_time
- Rooms.capacity > 0

## Trigger'lar

### 1. increment_enrolled_count
- **Tetiklendiği:** Enrollments tablosuna INSERT
- **İşlevi:** Sections.enrolled_count değerini artırır

### 2. decrement_enrolled_count
- **Tetiklendiği:** Enrollments tablosundan DELETE
- **İşlevi:** Sections.enrolled_count değerini azaltır

## Stored Procedure'lar

### 1. CheckTimeConflict
- **Parametreler:**
  - IN p_student_id BIGINT
  - IN p_section_id BIGINT
  - OUT p_has_conflict BOOLEAN
- **İşlevi:** Öğrencinin mevcut kayıtları ile yeni dersin zaman çakışmasını kontrol eder

### 2. CheckPrerequisites
- **Parametreler:**
  - IN p_student_id BIGINT
  - IN p_course_id BIGINT
  - OUT p_meets_prerequisites BOOLEAN
- **İşlevi:** Öğrencinin dersin ön koşullarını karşılayıp karşılamadığını kontrol eder

## Normalizasyon

### 1NF (First Normal Form)
- Tüm tablolar atomik değerler içerir
- Her satır benzersizdir

### 2NF (Second Normal Form)
- Tüm tablolar 1NF'de
- Kısmi bağımlılık yok (tüm non-key attribute'lar primary key'e tam bağımlı)

### 3NF (Third Normal Form)
- Tüm tablolar 2NF'de
- Geçişli bağımlılık yok (non-key attribute'lar birbirine bağımlı değil)

## İndeksler

- Users.username (INDEX)
- Users.email (INDEX)
- Students.student_number (INDEX)
- Instructors.employee_number (INDEX)
- Courses.course_code (INDEX)
- Rooms.room_number (INDEX)
- Sections (semester, academic_year) (INDEX)
- Timetables (day_of_week, start_time, end_time) (INDEX)
- Enrollments.student_id (INDEX)
- Enrollments.section_id (INDEX)
- Waitlist (section_id, position) (INDEX)

## Notlar

- Tüm foreign key'ler CASCADE veya SET NULL davranışına sahiptir
- Timestamp alanları otomatik olarak güncellenir
- Enum tipleri veritabanı seviyesinde kontrol edilir

