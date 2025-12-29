# Akıllı Üniversite Ders Kayıt ve Ders Programı Sistemi

## Proje Özeti

Bu proje, üniversiteler için geliştirilmiş kapsamlı bir ders kayıt ve ders programı yönetim sistemidir. Sistem, öğrencilerin ders kayıt işlemlerini, ön koşul kontrolünü, zaman çakışması kontrolünü ve bekleme listesi yönetimini otomatik olarak gerçekleştirir.

## Teknik Özellikler

- **Programlama Dili:** Java 17
- **Framework:** Spring Boot 3.2.0
- **Veritabanı:** MySQL / PostgreSQL
- **Mimari:** DAO – Service – Controller (3 Katmanlı Mimari)
- **Arayüz:** REST API
- **Güvenlik:** Spring Security, BCrypt Password Encoding

## Proje Yapısı

```
projemm/
├── src/main/java/com/university/
│   ├── entity/          # Veritabanı entity sınıfları
│   ├── dao/             # Data Access Object (Repository) katmanı
│   ├── service/         # İş mantığı katmanı
│   ├── controller/      # REST API Controller katmanı
│   ├── dto/             # Data Transfer Objects
│   ├── config/          # Yapılandırma sınıfları
│   └── CourseRegistrationApplication.java
├── src/main/resources/
│   └── application.properties
├── database/
│   └── schema.sql       # Veritabanı şeması ve trigger/procedure'lar
├── pom.xml
└── README.md
```

## Kurulum ve Çalıştırma

### Gereksinimler

- Java 17 veya üzeri
- Maven 3.6+
- MySQL 8.0+ veya PostgreSQL 12+
- IDE (IntelliJ IDEA, Eclipse, VS Code)

### Adımlar

1. **Veritabanını Oluştur:**
   ```sql
   CREATE DATABASE university_course_system;
   ```

2. **Veritabanı Şemasını Yükle:**
   ```bash
   mysql -u root -p university_course_system < database/schema.sql
   ```

3. **application.properties Dosyasını Düzenle:**
   - Veritabanı bağlantı bilgilerini güncelleyin
   - `spring.datasource.url`
   - `spring.datasource.username`
   - `spring.datasource.password`

4. **Projeyi Derle:**
   ```bash
   mvn clean install
   ```

5. **Uygulamayı Çalıştır:**
   ```bash
   mvn spring-boot:run
   ```

   Veya IDE'den `CourseRegistrationApplication.java` dosyasını çalıştırın.

6. **API'yi Test Et:**
   - Uygulama `http://localhost:8080` adresinde çalışacaktır
   - API dokümantasyonu için aşağıdaki endpoint'leri kullanabilirsiniz

## API Endpoints

### Kimlik Doğrulama

- **POST** `/api/auth/register` - Kullanıcı kaydı
- **POST** `/api/auth/login` - Kullanıcı girişi

### Dersler (Courses)

- **GET** `/api/courses` - Tüm dersleri listele
- **GET** `/api/courses/{id}` - Ders detayı
- **GET** `/api/courses/code/{code}` - Ders kodu ile ara
- **GET** `/api/courses/department/{department}` - Bölüme göre dersler
- **POST** `/api/courses` - Yeni ders oluştur
- **PUT** `/api/courses/{id}` - Ders güncelle
- **DELETE** `/api/courses/{id}` - Ders sil

### Şubeler (Sections)

- **GET** `/api/sections` - Tüm şubeleri listele
- **GET** `/api/sections/{id}` - Şube detayı
- **GET** `/api/sections/course/{courseId}` - Derse ait şubeler
- **GET** `/api/sections/instructor/{instructorId}` - Öğretim elemanına ait şubeler
- **GET** `/api/sections/semester?semester=SPRING&academicYear=2024` - Dönem ve yıla göre şubeler
- **POST** `/api/sections` - Yeni şube oluştur
- **PUT** `/api/sections/{id}` - Şube güncelle
- **DELETE** `/api/sections/{id}` - Şube sil
- **POST** `/api/sections/{sectionId}/timetable` - Şubeye ders programı ekle
- **GET** `/api/sections/{sectionId}/timetables` - Şubenin ders programı

### Kayıtlar (Enrollments)

- **GET** `/api/enrollments/student/{studentId}` - Öğrencinin kayıtları
- **GET** `/api/enrollments/section/{sectionId}` - Şubedeki kayıtlar
- **POST** `/api/enrollments/enroll` - Ders kaydı yap
- **DELETE** `/api/enrollments/{enrollmentId}` - Ders kaydını iptal et

## Özellikler

### 1. Otomatik Ders Programı Oluşturma
- Şubelere ders programı eklenebilir
- Zaman çakışması kontrolü yapılır
- Derslik (room) ataması yapılabilir

### 2. Zaman ve Ön Koşul Çakışma Kontrolü
- **Zaman Çakışması:** Öğrencinin kayıtlı olduğu derslerle yeni dersin zamanı çakışıyorsa kayıt engellenir
- **Ön Koşul Kontrolü:** Dersin ön koşulları kontrol edilir, eksikse kayıt engellenir

### 3. Kontenjan ve Bekleme Listesi
- Şubelerin kontenjan limiti vardır
- Kontenjan dolduğunda öğrenciler otomatik olarak bekleme listesine eklenir
- Bir öğrenci ders kaydını iptal ettiğinde, bekleme listesindeki ilk öğrenci otomatik olarak kayıt edilir

### 4. Güvenli Kimlik Doğrulama
- BCrypt ile şifre hashleme
- Kullanıcı rolleri (STUDENT, INSTRUCTOR, ADMIN)
- REST API tabanlı kimlik doğrulama

## Veritabanı Yapısı

### Ana Tablolar

- **users** - Kullanıcı bilgileri
- **students** - Öğrenci bilgileri
- **instructors** - Öğretim elemanı bilgileri
- **courses** - Ders bilgileri
- **course_prerequisites** - Ders ön koşulları
- **sections** - Ders şubeleri
- **timetables** - Ders programı
- **rooms** - Derslikler
- **enrollments** - Ders kayıtları
- **waitlist** - Bekleme listesi

### Trigger'lar

- `increment_enrolled_count` - Kayıt yapıldığında kontenjan sayacını artırır
- `decrement_enrolled_count` - Kayıt silindiğinde kontenjan sayacını azaltır

### Procedure'lar

- `CheckTimeConflict` - Zaman çakışması kontrolü
- `CheckPrerequisites` - Ön koşul kontrolü

## Örnek Kullanım

### 1. Kullanıcı Kaydı

```json
POST /api/auth/register
{
  "username": "ogrenci1",
  "password": "123456",
  "email": "ogrenci1@university.edu",
  "firstName": "Ahmet",
  "lastName": "Yılmaz",
  "role": "STUDENT",
  "studentNumber": "2024001",
  "department": "Bilgisayar Mühendisliği"
}
```

### 2. Ders Oluşturma

```json
POST /api/courses
{
  "courseCode": "CS101",
  "courseName": "Programlamaya Giriş",
  "description": "Temel programlama kavramları",
  "credits": 4,
  "department": "Bilgisayar Mühendisliği"
}
```

### 3. Şube Oluşturma

```json
POST /api/sections
{
  "course": {
    "courseId": 1
  },
  "instructor": {
    "instructorId": 1
  },
  "sectionCode": "A",
  "semester": "SPRING",
  "academicYear": "2024",
  "quota": 30
}
```

### 4. Ders Programı Ekleme

```json
POST /api/sections/1/timetable
{
  "dayOfWeek": "MONDAY",
  "startTime": "09:00",
  "endTime": "11:00",
  "room": {
    "roomId": 1
  }
}
```

### 5. Ders Kaydı

```json
POST /api/enrollments/enroll
{
  "studentId": 1,
  "sectionId": 1
}
```

## Test Senaryoları

1. **Zaman Çakışması Testi:**
   - Aynı saatte iki derse kayıt yapılmaya çalışıldığında hata verir

2. **Ön Koşul Testi:**
   - Ön koşul dersi alınmamışsa kayıt engellenir

3. **Kontenjan Testi:**
   - Kontenjan dolduğunda bekleme listesine eklenir

4. **Bekleme Listesi Testi:**
   - Bir öğrenci kaydını iptal ettiğinde bekleme listesindeki ilk öğrenci otomatik kayıt edilir

## Geliştirici Notları

- Proje Spring Boot'un otomatik yapılandırma özelliklerini kullanır
- Hibernate JPA ile veritabanı işlemleri yapılır
- Exception handling için global exception handler eklenebilir
- JWT token tabanlı kimlik doğrulama geliştirilebilir

## Lisans

Bu proje eğitim amaçlı geliştirilmiştir.

## İletişim

Sorularınız için issue açabilirsiniz.

