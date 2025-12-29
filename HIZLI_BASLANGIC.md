# Hızlı Başlangıç Kılavuzu

## 1. Gereksinimlerin Kurulumu

### Java 17 Kurulumu
```bash
# Java versiyonunu kontrol et
java -version

# Java 17 yoksa Oracle veya OpenJDK'dan indirin
```

### Maven Kurulumu
```bash
# Maven versiyonunu kontrol et
mvn -version

# Maven yoksa: https://maven.apache.org/download.cgi
```

### MySQL Kurulumu
```bash
# MySQL'i başlat
# Windows: Services'den MySQL'i başlat
# Linux: sudo systemctl start mysql
# Mac: brew services start mysql
```

## 2. Veritabanı Kurulumu

### Adım 1: Veritabanını Oluştur
```sql
CREATE DATABASE university_course_system;
```

### Adım 2: Şemayı Yükle
```bash
mysql -u root -p university_course_system < database/schema.sql
```

### Adım 3: Örnek Verileri Yükle (Opsiyonel)
```bash
mysql -u root -p university_course_system < database/sample_data.sql
```

## 3. Uygulama Yapılandırması

### application.properties Dosyasını Düzenle
`src/main/resources/application.properties` dosyasını açın ve veritabanı bilgilerinizi güncelleyin:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/university_course_system?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

## 4. Projeyi Çalıştırma

### Yöntem 1: Maven ile
```bash
mvn clean install
mvn spring-boot:run
```

### Yöntem 2: IDE ile
1. IntelliJ IDEA veya Eclipse'de projeyi açın
2. `CourseRegistrationApplication.java` dosyasını bulun
3. Sağ tıklayıp "Run" seçeneğini seçin

## 5. Uygulamayı Test Etme

### Postman veya curl ile Test

#### 1. Kullanıcı Kaydı
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456",
    "email": "test@university.edu",
    "firstName": "Test",
    "lastName": "User",
    "role": "STUDENT",
    "studentNumber": "2024999",
    "department": "Bilgisayar Mühendisliği"
  }'
```

#### 2. Ders Listeleme
```bash
curl http://localhost:8080/api/courses
```

#### 3. Ders Kaydı
```bash
curl -X POST http://localhost:8080/api/enrollments/enroll \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": 1,
    "sectionId": 1
  }'
```

## 6. Tarayıcı ile Test

Tarayıcınızda şu URL'leri açabilirsiniz:
- `http://localhost:8080/api/courses` - Tüm dersleri listele
- `http://localhost:8080/api/sections` - Tüm şubeleri listele

## 7. Sorun Giderme

### Port 8080 Kullanımda
`application.properties` dosyasında portu değiştirin:
```properties
server.port=8081
```

### Veritabanı Bağlantı Hatası
- MySQL servisinin çalıştığından emin olun
- Kullanıcı adı ve şifrenin doğru olduğunu kontrol edin
- Veritabanının oluşturulduğunu kontrol edin

### Maven Bağımlılık Hatası
```bash
mvn clean install -U
```

## 8. Sonraki Adımlar

1. API dokümantasyonunu inceleyin: `API_DOKÜMANTASYONU.md`
2. Proje raporunu okuyun: `PROJE_RAPORU.md`
3. ER diyagramını inceleyin: `ER_DIYAGRAMI.md`
4. Örnek verilerle test yapın

## 9. Demo Senaryosu

1. **Öğrenci Kaydı:** Yeni bir öğrenci hesabı oluşturun
2. **Ders Oluşturma:** Bir ders oluşturun
3. **Şube Oluşturma:** Ders için bir şube oluşturun
4. **Ders Programı Ekleme:** Şubeye ders programı ekleyin
5. **Ders Kaydı:** Öğrenciyi derse kaydedin
6. **Çakışma Testi:** Aynı saatte başka bir derse kayıt olmaya çalışın
7. **Bekleme Listesi:** Kontenjanı doldurun ve bekleme listesini test edin

## 10. Yardım

Sorun yaşarsanız:
- README.md dosyasını kontrol edin
- Hata mesajlarını dikkatlice okuyun
- Log dosyalarını inceleyin (`logs/` klasörü)

