# API Dokümantasyonu

## Base URL
```
http://localhost:8080/api
```

## Kimlik Doğrulama Endpoints

### 1. Kullanıcı Kaydı
**POST** `/auth/register`

**Request Body:**
```json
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

**Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "userId": 1,
    "username": "ogrenci1",
    "email": "ogrenci1@university.edu",
    "firstName": "Ahmet",
    "lastName": "Yılmaz",
    "role": "STUDENT"
  }
}
```

### 2. Kullanıcı Girişi
**POST** `/auth/login`

**Request Body:**
```json
{
  "username": "ogrenci1",
  "password": "123456"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": 1,
    "username": "ogrenci1",
    "email": "ogrenci1@university.edu",
    "role": "STUDENT"
  }
}
```

## Ders Endpoints

### 1. Tüm Dersleri Listele
**GET** `/courses`

**Response:**
```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "courseId": 1,
      "courseCode": "CS101",
      "courseName": "Programlamaya Giriş",
      "description": "Temel programlama kavramları",
      "credits": 4,
      "department": "Bilgisayar Mühendisliği"
    }
  ]
}
```

### 2. Ders Oluştur
**POST** `/courses`

**Request Body:**
```json
{
  "courseCode": "CS101",
  "courseName": "Programlamaya Giriş",
  "description": "Temel programlama kavramları ve Java programlama dili",
  "credits": 4,
  "department": "Bilgisayar Mühendisliği"
}
```

### 3. Ders Güncelle
**PUT** `/courses/{id}`

### 4. Ders Sil
**DELETE** `/courses/{id}`

## Şube Endpoints

### 1. Şube Oluştur
**POST** `/sections`

**Request Body:**
```json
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

### 2. Şubeye Ders Programı Ekle
**POST** `/sections/{sectionId}/timetable`

**Request Body:**
```json
{
  "dayOfWeek": "MONDAY",
  "startTime": "09:00",
  "endTime": "11:00",
  "room": {
    "roomId": 1
  }
}
```

## Kayıt Endpoints

### 1. Ders Kaydı Yap
**POST** `/enrollments/enroll`

**Request Body:**
```json
{
  "studentId": 1,
  "sectionId": 1
}
```

**Başarılı Response:**
```json
{
  "success": true,
  "message": "Enrollment successful",
  "data": {
    "enrollmentId": 1,
    "student": {...},
    "section": {...},
    "status": "ENROLLED"
  }
}
```

**Hata Response (Zaman Çakışması):**
```json
{
  "success": false,
  "message": "Time conflict with existing enrollments",
  "data": null
}
```

**Hata Response (Ön Koşul):**
```json
{
  "success": false,
  "message": "Prerequisites not met",
  "data": null
}
```

**Hata Response (Kontenjan Dolu):**
```json
{
  "success": true,
  "message": "Enrollment successful",
  "data": {
    "status": "WAITLISTED"
  }
}
```

### 2. Ders Kaydını İptal Et
**DELETE** `/enrollments/{enrollmentId}`

## Hata Kodları

- **200 OK:** İşlem başarılı
- **400 Bad Request:** Geçersiz istek veya iş kuralı hatası
- **404 Not Found:** Kaynak bulunamadı
- **500 Internal Server Error:** Sunucu hatası

## Örnek Kullanım Senaryoları

### Senaryo 1: Yeni Öğrenci Kaydı ve Ders Seçimi

1. Öğrenci kaydı yap
2. Dersleri listele
3. Şubeleri görüntüle
4. Ders kaydı yap

### Senaryo 2: Zaman Çakışması Kontrolü

1. Öğrenci bir derse kayıt olur (Pazartesi 09:00-11:00)
2. Aynı saatte başka bir derse kayıt olmaya çalışır
3. Sistem hata mesajı döner

### Senaryo 3: Bekleme Listesi

1. Şubenin kontenjanı dolar
2. Yeni öğrenci kayıt olmaya çalışır
3. Otomatik olarak bekleme listesine eklenir
4. Bir öğrenci kaydını iptal eder
5. Bekleme listesindeki ilk öğrenci otomatik kayıt edilir

