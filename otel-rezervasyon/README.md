# Otel Rezervasyon ve Müşteri Takip Sistemi (PRJ-4)

Kırklareli Üniversitesi – Yazılım Mimarisi ve Tasarımı dersi dönem projesi.

## Amaç ve Kapsam
Müşterilerin otel odalarını tarih, kişi sayısı ve oda tipine göre sorgulayıp rezervasyon oluşturabildiği ve takip edebildiği;
otel personelinin müşteri, oda, rezervasyon, check-in/check-out ve ödeme işlemlerini yönetebildiği bir masaüstü uygulaması.

## Ekip
| Üye | Sorumluluk alanı | GitHub |
|---|---|---|
| Ad Soyad (Kişi A) | Altyapı, giriş/kayıt, profil, müşteri yönetimi · Singleton, UserFactory, `User` | https://github.com/KULLANICI_A |
| Ad Soyad (Kişi B) | Oda yönetimi, müsait oda arama, fiyatlandırma, işlem günlüğü · RoomFactory, Strategy, `Room` | https://github.com/KULLANICI_B |
| Ad Soyad (Kişi C) | Rezervasyon, check-in/out, ödeme · State, Observer, Facade | https://github.com/KULLANICI_C |

## Kullanılan Teknolojiler
- Java 17+ · JavaFX 21 (FXML) · MySQL 8 (JDBC, mysql-connector-j) · Maven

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

Paketler: `config` · `model` · `factory` · `state` · `observer` · `pricing` · `dao` · `service` · `facade` · `ui` · `util`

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
- `dao.BaseDAO<T>` → `UserDAO`, `RoomDAO`, `ReservationDAO`, `PaymentDAO`, `ActivityLogDAO`: ortak JDBC işlemleri.

## İş Kuralları
- Çıkış tarihi giriş tarihinden sonra olmalı, geçmiş tarihe rezervasyon yapılamaz.
- Aynı oda için tarihleri çakışan aktif (Onaylandı/Konaklıyor) rezervasyon oluşturulamaz.
- Kişi sayısı oda kapasitesini aşamaz; bakımdaki oda rezerve edilemez.
- Toplam tutar, konaklama süresi ve oda fiyatına göre seçili fiyat stratejisiyle hesaplanır.
- Check-in yalnızca "Onaylandı" durumundaki rezervasyona yapılabilir; check-out sonrası oda "Temizlikte" olur.
- İptal edilen rezervasyon odayı müsait hale getirir.

## Kurulum ve Çalıştırma
1. **Gereksinimler:** JDK 17+, Maven 3.8+, MySQL 8.
2. **Veritabanı:**
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/seed.sql
   ```
   (MySQL Workbench kullanıyorsanız iki dosyayı sırayla açıp çalıştırın.)
3. **Bağlantı ayarı:** `src/main/resources/db.properties` içindeki `db.user` ve `db.password` değerlerini kendi MySQL bilgilerinizle değiştirin.
4. **Çalıştırma:**
   ```bash
   mvn clean javafx:run
   ```
   IntelliJ/Eclipse'te projeyi Maven projesi olarak açıp `com.otel.Launcher` sınıfını çalıştırabilirsiniz.

### Demo kullanıcılar (şifre: `123456`)
| Rol | Giriş |
|---|---|
| Personel | `personel@otel.com` |
| Müşteri | `musteri@otel.com` veya `M0001` |

## UML Diyagramları
`docs/` klasöründe: Use-Case, ER, Class (abstract sınıflar), Sequence (rezervasyon oluşturma akışı).
<!-- TODO: diyagramları ekleyin ve buraya resim olarak bağlayın: ![ER](docs/er-diagram.png) -->
