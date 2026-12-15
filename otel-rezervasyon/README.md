# 28 Hotel – Otel Rezervasyon ve Müşteri Takip Sistemi (PRJ-4)

Kırklareli Üniversitesi – Yazılım Mimarisi ve Tasarımı dersi dönem projesi.

## Amaç ve Kapsam
**28 Hotel** için geliştirilen bu uygulamada müşteriler otel odalarını tarih, kişi sayısı ve oda tipine göre sorgulayıp rezervasyon oluşturabildiği ve takip edebildiği;
otel personelinin müşteri, oda, rezervasyon, check-in/check-out ve ödeme işlemlerini yönetebildiği bir masaüstü uygulaması.

## Ekip
| Üye | Öğrenci No | Sorumluluk alanı | GitHub |
|---|---|---|---|
| Amine AKSU | 1240505053 | Altyapı, giriş/kayıt, profil, müşteri yönetimi, arayüz teması · Singleton, UserFactory, `User` | [amineaksuu](https://github.com/amineaksuu) |
| Ceylin DOĞAN | 1240505029 | Oda yönetimi, müsait oda arama, fiyatlandırma, işlem günlüğü · RoomFactory, Strategy, `Room` | [KULLANICI_ADI](https://github.com/KULLANICI_ADI) |
| Enis Furkan AKTAŞ | 1220505019 | Rezervasyon, check-in/out, ödeme · State, Observer, Facade | [enis2000h](https://github.com/enis2000h) |

## Kullanılan Teknolojiler
- **Dil:** Java 17+
- **Arayüz:** JavaFX 21 (FXML + ortak CSS teması `app.css`, bordo-lacivert 28 Hotel kurumsal renkleri)
- **Veritabanı:** MySQL 8 / MariaDB (JDBC, mysql-connector-j)
- **Derleme:** Maven
- **Sürüm kontrolü:** Git + GitHub (her özellik ayrı dalda geliştirilip pull request ile `master`'a birleştirildi)

## Kullanıcı Rolleri ve Yetkiler
| İşlem | Müşteri | Personel |
|---|:-:|:-:|
| Kayıt olma, giriş, profil/iletişim güncelleme, şifre değiştirme | ✔ | ✔ (giriş) |
| Müsait oda arama, rezervasyon oluşturma | ✔ (kendisi için) | ✔ (müşteri adına) |
| Rezervasyon listeleme / iptal | Yalnızca kendi kayıtları | Tümü |
| Geçmiş konaklamalar | Yalnızca kendisi | Tüm müşteriler |
| Müşteri kaydı / arama / detay | ✖ | ✔ |
| Oda CRUD ve oda durumları | ✖ | ✔ |
| Check-in / check-out, ödeme kaydı | ✖ | ✔ |

Yetki kontrolleri arayüzde değil **servis katmanında** yapılır (`SessionManager.requireRole`, `ensureOwnerOrStaff`).

## Uygulama Mimarisi
Katmanlı mimari:

```
ui (JavaFX Controller + FXML)
   ↓
facade (ReservationFacade)  ←  controller'ların tek giriş noktası
   ↓
service (AuthService, RoomService, ReservationService)  ←  iş kuralları, yetki
   ↓
dao (BaseDAO<T> ve alt sınıfları)  ←  SQL
   ↓
MySQL
```

| Paket | İçerik |
|---|---|
| `config` | Veritabanı bağlantısı ve oturum yönetimi (Singleton) |
| `model` | Varlık sınıfları: `User`, `Room`, `Reservation`, `Payment`, `ReservationView` |
| `factory` | `UserFactory`, `RoomFactory` |
| `state` | Rezervasyon durum sınıfları |
| `observer` | Rezervasyon olay yayıncısı ve gözlemciler |
| `pricing` | Fiyatlandırma stratejileri |
| `dao` | Veritabanı erişim sınıfları (`BaseDAO<T>` ve alt sınıfları) |
| `service` | İş kuralları ve yetki kontrolleri |
| `facade` | `ReservationFacade` |
| `ui` | JavaFX controller'ları ve yardımcı sınıflar |
| `util` | Şifre özetleme, doğrulama |

Ekranlar `src/main/resources/com/otel/ui/` altındaki FXML dosyalarıyla tanımlanır; ortak görünüm `app.css` ile her ekrana otomatik uygulanır.

## Tasarım Desenleri
| Desen | Sınıflar | Amaç / çözdüğü sorun |
|---|---|---|
| **Singleton** | `config.DatabaseConnection`, `config.SessionManager` | Bağlantı ayarları ve giriş yapan kullanıcı uygulama boyunca tek nesneden yönetilir. |
| **Factory** | `factory.UserFactory`, `factory.RoomFactory` | Veritabanındaki `role` / `room_type` değerine göre doğru alt sınıf üretilir; çağıran kod somut sınıfları bilmez. |
| **State** | `state.ReservationState` (abstract) → `ConfirmedState`, `CheckedInState`, `CheckedOutState`, `CancelledState`; Context: `model.Reservation` | Rezervasyonun izin verilen geçişleri (ör. konaklayan rezervasyon iptal edilemez) durum sınıflarında tanımlanır; if-else zinciri yoktur. |
| **Observer** | `observer.ReservationEventPublisher` (Subject), `ReservationListener`, `RoomStatusUpdater`, `ActivityLogger` | Rezervasyon oluşturma/iptal/check-in/check-out olaylarında oda durumu ve işlem günlüğü otomatik güncellenir. |
| **Strategy** (ek 1) | `pricing.PricingStrategy` → `StandardPricing`, `WeekendPricing`, `SeasonalPricing` | Toplam tutar hesaplama algoritması değiştirilebilir. |
| **Facade** (ek 2) | `facade.ReservationFacade` | Arama, rezervasyon, fiyat, olay yayını ve ödeme alt sistemleri tek arayüzden kullanılır. |

### Rezervasyon durum diyagramı
```
CONFIRMED (Onaylandı) --checkIn--> CHECKED_IN (Konaklıyor) --checkOut--> CHECKED_OUT (Tamamlandı)
     |
     +--cancel--> CANCELLED (İptal Edildi)
```

## Abstract Class'lar
- `model.User` → `Customer`, `Staff`: ortak kullanıcı alanları; rol bazlı ana ekran ve yetki (`getDashboardFxml`, `canManageHotel`).
- `model.Room` → `StandardRoom`, `DeluxeRoom`, `SuiteRoom`: ortak oda alanları ve kapasite kontrolü (`canAccommodate`).
- `state.ReservationState` → 4 durum sınıfı.
- `dao.BaseDAO<T>` → `UserDAO`, `RoomDAO`, `ReservationDAO`, `ReservationViewDAO`, `PaymentDAO`, `ActivityLogDAO`: ortak JDBC işlemleri.

## İş Kuralları
- Çıkış tarihi giriş tarihinden sonra olmalı, geçmiş tarihe rezervasyon yapılamaz.
- Aynı oda için tarihleri çakışan aktif (Onaylandı/Konaklıyor) rezervasyon oluşturulamaz.
- Kişi sayısı oda kapasitesini aşamaz; bakımdaki oda rezerve edilemez.
- Toplam tutar, konaklama süresi ve oda fiyatına göre seçili fiyat stratejisiyle hesaplanır.
- Check-in yalnızca "Onaylandı" durumundaki rezervasyona yapılabilir; check-out sonrası oda "Temizlikte" olur.
- İptal edilen rezervasyon odayı müsait hale getirir.
- Aynı e-posta ile birden fazla kullanıcı kaydı oluşturulamaz; şifre en az 6 karakter, telefon `05XXXXXXXXX` biçiminde olmalıdır.
- Rezervasyon kaydı olan müşteri silinemez (kayıt bütünlüğü).
- Şifreler veritabanında düz metin değil, SHA-256 özeti olarak saklanır.
- Müşteri yalnızca kendi bilgilerini ve rezervasyonlarını görebilir; personel işlemleri rol kontrolüyle korunur.

## Kurulum ve Çalıştırma
1. **Gereksinimler:** JDK 17+ (21 önerilir), IntelliJ IDEA veya Maven 3.8+, MySQL 8 / MariaDB (WAMP veya XAMPP de olur).
2. **Veritabanı:** `database/schema.sql` ve ardından `database/seed.sql` dosyasını çalıştırın.
   - **phpMyAdmin (WAMP/XAMPP):** Soldan hiçbir veritabanı seçmeden *İçe Aktar* sekmesinden önce `schema.sql`, sonra `seed.sql` dosyasını yükleyin.
   - **MySQL Workbench:** İki dosyayı sırayla açıp çalıştırın.
   - **Komut satırı:**
     ```bash
     mysql -u root -p < database/schema.sql
     mysql -u root -p < database/seed.sql
     ```
3. **Bağlantı ayarı:** `src/main/resources/db.properties` içindeki `db.user` ve `db.password` değerlerini kendi bilgilerinizle değiştirin (WAMP/XAMPP'ta şifre genellikle boştur).
   WAMP'ta MySQL ile MariaDB farklı portlarda çalışabilir; portu phpMyAdmin'de `SHOW VARIABLES LIKE 'port';` ile öğrenip `db.url` içindeki `3306` değerini değiştirin.
4. **Çalıştırma:**
   - **IntelliJ:** Projeyi açın, Maven bağımlılıkları indikten sonra `com.otel.Launcher` sınıfını çalıştırın.
   - **Komut satırı:**
     ```bash
     mvn clean javafx:run
     ```

### Demo kullanıcılar (şifre: `123456`)
| Rol | Giriş |
|---|---|
| Personel | `personel@otel.com` |
| Müşteri | `musteri@otel.com` veya `M0001` |

## Ekran Görüntüleri

| Giriş | Kayıt |
|---|---|
| ![Giriş ekranı](docs/ekran-goruntuleri/giris.png) | ![Kayıt ekranı](docs/ekran-goruntuleri/kayit.png) |

| Personel – Müşteriler | Personel – Müşteri Detayı |
|---|---|
| ![Müşteriler](docs/ekran-goruntuleri/personel-musteriler.png) | ![Müşteri detayı](docs/ekran-goruntuleri/musteri-detay.png) |

| Müşteri – Profilim |
|---|
| ![Profil](docs/ekran-goruntuleri/musteri-profil.png) |

## UML Diyagramları
Diyagramlar `docs/` klasöründedir:

- **Use-Case Diagram:** Müşteri ve personel rollerinin sistemle etkileşimleri
- **ER Diagram:** `users`, `rooms`, `reservations`, `payments`, `activity_logs` tabloları ve ilişkileri
- **Class Diagram:** Abstract sınıflar (`User`, `Room`, `ReservationState`, `BaseDAO`) ve tasarım desenleri
- **Sequence Diagram:** Rezervasyon oluşturma akışı (Controller → Facade → ReservationService → PricingStrategy → ReservationDAO → EventPublisher → RoomStatusUpdater)
