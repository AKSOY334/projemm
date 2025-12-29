# Proje Raporu: Akıllı Üniversite Ders Kayıt ve Ders Programı Sistemi

## 1. Proje Tanımı

Bu proje, üniversiteler için geliştirilmiş kapsamlı bir ders kayıt ve ders programı yönetim sistemidir. Sistem, öğrencilerin ders kayıt işlemlerini, ön koşul kontrolünü, zaman çakışması kontrolünü ve bekleme listesi yönetimini otomatik olarak gerçekleştirir.

## 2. Teknik Gereksinimler ve Kullanılan Teknolojiler

### 2.1 Programlama Dili ve Framework
- **Java 17:** Modern Java özellikleri kullanıldı
- **Spring Boot 3.2.0:** Enterprise uygulama geliştirme framework'ü
- **Spring Data JPA:** Veritabanı işlemleri için
- **Spring Security:** Güvenlik ve kimlik doğrulama için

### 2.2 Veritabanı
- **MySQL 8.0:** İlişkisel veritabanı yönetim sistemi
- **Hibernate JPA:** ORM (Object-Relational Mapping) aracı

### 2.3 Mimari
- **DAO (Data Access Object) Katmanı:** Veritabanı erişim işlemleri
- **Service Katmanı:** İş mantığı ve kurallar
- **Controller Katmanı:** REST API endpoint'leri

## 3. Veritabanı Tasarımı

### 3.1 ER Diyagramı
Sistemde aşağıdaki ana varlıklar bulunmaktadır:
- Users (Kullanıcılar)
- Students (Öğrenciler)
- Instructors (Öğretim Elemanları)
- Courses (Dersler)
- Sections (Şubeler)
- Timetables (Ders Programı)
- Rooms (Derslikler)
- Enrollments (Kayıtlar)
- Waitlist (Bekleme Listesi)

### 3.2 Normalizasyon
- **1NF:** Tüm tablolar atomik değerler içerir
- **2NF:** Tüm tablolar 1NF'de ve kısmi bağımlılık yok
- **3NF:** Tüm tablolar 2NF'de ve geçişli bağımlılık yok

### 3.3 İlişkiler
- Users ↔ Students (1:1)
- Users ↔ Instructors (1:1)
- Courses ↔ Sections (1:N)
- Sections ↔ Timetables (1:N)
- Students ↔ Enrollments (1:N)
- Sections ↔ Enrollments (1:N)

### 3.4 Trigger'lar ve Procedure'lar
- **increment_enrolled_count:** Kayıt yapıldığında kontenjan sayacını artırır
- **decrement_enrolled_count:** Kayıt silindiğinde kontenjan sayacını azaltır
- **CheckTimeConflict:** Zaman çakışması kontrolü yapar
- **CheckPrerequisites:** Ön koşul kontrolü yapar

## 4. Java Mimarisi ve OOP Kullanımı

### 4.1 Katmanlı Mimari
Proje, üç katmanlı bir mimari yapıya sahiptir:

#### 4.1.1 Entity Katmanı
- Veritabanı tablolarını temsil eden JPA entity sınıfları
- Lombok kullanılarak boilerplate kod azaltıldı
- İlişkiler JPA annotation'ları ile tanımlandı

#### 4.1.2 DAO Katmanı
- Spring Data JPA Repository interface'leri
- Özel sorgular @Query annotation'ı ile tanımlandı
- Veritabanı işlemleri için soyutlama sağlandı

#### 4.1.3 Service Katmanı
- İş mantığı ve kurallar bu katmanda uygulandı
- Transaction yönetimi @Transactional ile sağlandı
- Hata yönetimi ve exception handling

#### 4.1.4 Controller Katmanı
- REST API endpoint'leri
- HTTP isteklerini işler ve yanıtlar döner
- DTO (Data Transfer Object) kullanımı

### 4.2 OOP Prensipleri

#### 4.2.1 Encapsulation (Kapsülleme)
- Tüm entity sınıflarında private field'lar
- Getter/Setter metodları (Lombok ile otomatik)

#### 4.2.2 Inheritance (Kalıtım)
- JPA entity'ler için ortak özellikler
- Base entity sınıfları kullanılabilir

#### 4.2.3 Polymorphism (Çok Biçimlilik)
- Interface'ler ve abstract sınıflar
- Service interface'leri ve implementasyonları

#### 4.2.4 Abstraction (Soyutlama)
- Repository interface'leri
- Service interface'leri

## 5. İşlevsellik ve Gereksinimlerin Karşılanması

### 5.1 Öğrenci ve Öğretim Elemanı Hesapları
✅ Kullanıcı kayıt sistemi
✅ Rol tabanlı erişim (STUDENT, INSTRUCTOR, ADMIN)
✅ Güvenli şifre hashleme (BCrypt)

### 5.2 Ders Kataloğu Yönetimi
✅ Ders oluşturma, güncelleme, silme
✅ Ders arama (kod, bölüm)
✅ Ders ön koşul tanımlama

### 5.3 Otomatik Ders Programı Oluşturma
✅ Şubelere ders programı ekleme
✅ Derslik ataması
✅ Zaman çakışması kontrolü

### 5.4 Zaman ve Ön Koşul Çakışma Kontrolü
✅ Zaman çakışması kontrolü (EnrollmentService)
✅ Ön koşul kontrolü (EnrollmentService)
✅ Otomatik hata mesajları

### 5.5 Kontenjan ve Bekleme Listesi
✅ Kontenjan kontrolü
✅ Otomatik bekleme listesi yönetimi
✅ Bekleme listesinden otomatik kayıt

## 6. Kod Kalitesi ve Dokümantasyon

### 6.1 Kod Standartları
- Java naming conventions
- Consistent code formatting
- Meaningful variable and method names
- Comments for complex logic

### 6.2 Hata Yönetimi
- Try-catch blokları
- Meaningful error messages
- Exception handling in service layer

### 6.3 Dokümantasyon
- README.md dosyası
- API endpoint dokümantasyonu
- Kod içi yorumlar
- Proje raporu

## 7. Test Senaryoları

### 7.1 Zaman Çakışması Testi
1. Öğrenci bir derse kayıt olur
2. Aynı saatte başka bir derse kayıt olmaya çalışır
3. Sistem hata mesajı döner

### 7.2 Ön Koşul Testi
1. Öğrenci ön koşul dersini almadan ileri seviye derse kayıt olmaya çalışır
2. Sistem ön koşul kontrolü yapar
3. Ön koşul eksikse hata mesajı döner

### 7.3 Kontenjan Testi
1. Şubenin kontenjanı dolar
2. Yeni kayıt yapılmaya çalışılır
3. Öğrenci otomatik olarak bekleme listesine eklenir

### 7.4 Bekleme Listesi Testi
1. Bekleme listesinde öğrenci vardır
2. Bir öğrenci kaydını iptal eder
3. Bekleme listesindeki ilk öğrenci otomatik kayıt edilir

## 8. Sonuç ve Öneriler

### 8.1 Başarılar
- Tüm fonksiyonel gereksinimler karşılandı
- Temiz ve bakımı kolay kod yapısı
- Güvenli kimlik doğrulama sistemi
- Otomatik çakışma ve ön koşul kontrolü

### 8.2 Geliştirilebilir Alanlar
- JWT token tabanlı kimlik doğrulama
- Global exception handler
- Unit testler
- Integration testler
- API dokümantasyonu (Swagger/OpenAPI)
- Frontend arayüz (React/Vue)
- Email bildirimleri
- Raporlama modülü

### 8.3 Performans İyileştirmeleri
- Caching mekanizması
- Database indexing optimizasyonu
- Pagination for large datasets
- Async processing for waitlist

## 9. Kullanılan Kaynaklar

- Spring Boot Documentation
- Java Persistence API (JPA) Documentation
- MySQL Documentation
- REST API Best Practices

## 10. Ekran Görüntüleri ve Demo

Demo için aşağıdaki adımlar izlenebilir:

1. Uygulamayı başlatın
2. Postman veya curl ile API'yi test edin
3. Örnek verileri yükleyin (sample_data.sql)
4. Ders kayıt işlemlerini test edin

---

**Proje Tarihi:** 2024
**Geliştirici:** [İsminiz]
**Versiyon:** 1.0.0

