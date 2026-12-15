# 28 Hotel – Otel Rezervasyon ve Müşteri Takip Sistemi (PRJ-4)

Kırklareli Üniversitesi · Mühendislik Fakültesi · Yazılım Mühendisliği
**Yazılım Mimarisi ve Tasarımı** dersi dönem projesi

<p align="center">
  <img src="src/main/resources/com/otel/ui/images/logo-full.png" alt="28 Hotel logosu" width="220"/>
</p>

## İçindekiler
1. [Amaç ve Kapsam](#amaç-ve-kapsam)
2. [Ekip](#ekip)
3. [Kullanılan Teknolojiler](#kullanılan-teknolojiler)
4. [Özellikler](#özellikler)
5. [Kullanıcı Rolleri ve Yetkiler](#kullanıcı-rolleri-ve-yetkiler)
6. [Uygulama Mimarisi](#uygulama-mimarisi)
7. [Tasarım Desenleri](#tasarım-desenleri)
8. [Abstract Class'lar](#abstract-classlar)
9. [İş Kuralları](#iş-kuralları)
10. [UML Diyagramları](#uml-diyagramları)
11. [Ekran Görüntüleri](#ekran-görüntüleri)
12. [Kurulum ve Çalıştırma](#kurulum-ve-çalıştırma)

---

## Amaç ve Kapsam
**28 Hotel** için geliştirilen bu masaüstü uygulamasında müşteriler otel odalarını tarih, kişi sayısı ve oda tipine göre sorgulayıp rezervasyon oluşturabilir, rezervasyonlarını ve geçmiş konaklamalarını takip edebilir. Otel personeli ise müşteri, oda, rezervasyon, check-in/check-out ve ödeme işlemlerini tek bir yönetim panelinden yürütür.

## Ekip
| Üye | Öğrenci No | Sorumluluk alanı | GitHub |
|---|---|---|---|
| Amine AKSU | 1240505053 | Altyapı, giriş/kayıt, profil, müşteri yönetimi, arayüz teması · Singleton, UserFactory, `User` | [amineaksuu](https://github.com/amineaksuu) |
| Ceylin DOĞAN | 1240505029 | Oda yönetimi, müsait oda arama, fiyatlandırma, işlem günlüğü · RoomFactory, Strategy, `Room` | [ceylindogan-ux](https://github.com/ceylindogan-ux) |
| Enis Furkan AKTAŞ | 1220505019 | Rezervasyon, check-in/out, ödeme · State, Observer, Facade | [enis2000h](https://github.com/enis2000h) |

Her özellik ayrı bir dalda (`feature/...`) geliştirildi ve pull request ile `master` dalına birleştirildi.

## Kullanılan Teknolojiler
| Alan | Teknoloji |
|---|---|
| Dil | Java 17+ |
| Arayüz | JavaFX 21 (FXML) + ortak CSS teması (`app.css`, bordo-lacivert kurumsal renkler) |
| Veritabanı | MySQL 8 / MariaDB, JDBC (`mysql-connector-j`) |
| Derleme | Maven |
| Sürüm kontrolü | Git + GitHub |
| Diyagramlar | Mermaid, PlantUML |

## Özellikler

### Müşteri
- Kayıt olma (müşteri numarası otomatik verilir: `M0001`, `M0002`…) ve e-posta veya müşteri numarasıyla giriş
- **Profilim:** iletişim bilgilerini güncelleme, şifre değiştirme
- **Oda Ara:** giriş/çıkış tarihi, kişi sayısı ve oda tipine göre müsait odaları listeleme
- Rezervasyon oluşturma; toplam tutar sistem tarafından hesaplanır
- **Rezervasyonlarım:** listeleme, detay görüntüleme ve kurala uygun iptal
- **Geçmiş Konaklamalar:** tarih, oda ve ücret bilgileriyle

### Personel
- **Müşteriler:** listeleme; ad, soyad, telefon veya müşteri numarasıyla arama; ekleme, düzenleme, silme
- **Müşteri detayı:** rezervasyonlar, geçmiş konaklamalar, ödenen ve kalan tutar
- **Odalar:** oda ekleme, düzenleme, silme, arama ve oda durumu yönetimi
- **Rezervasyonlar:** filtreleme, müşteri adına rezervasyon, check-in ve check-out
- **Ödemeler:** ödeme kaydı (nakit / kredi kartı / havale, kısmi veya tam) ve ödeme durumu
- **İşlem Günlüğü:** rezervasyon olaylarının otomatik kaydı

## Kullanıcı Rolleri ve Yetkiler
| İşlem | Müşteri | Personel |
|---|:-:|:-:|
| Kayıt olma | ✔ | ✖ (personel hesabı yönetici tarafından açılır) |
| Giriş, profil ve şifre güncelleme | ✔ | ✔ (giriş) |
| Müsait oda arama, rezervasyon oluşturma | ✔ (kendisi için) | ✔ (müşteri adına) |
| Rezervasyon listeleme / iptal | Yalnızca kendi kayıtları | Tümü |
| Geçmiş konaklamalar | Yalnızca kendisi | Tüm müşteriler |
| Müşteri kaydı / arama / düzenleme / silme / detay | ✖ | ✔ |
| Oda yönetimi ve oda durumları | ✖ | ✔ |
| Check-in / check-out, ödeme kaydı | ✖ | ✔ |

- Giriş sonrası her rol kendi paneline yönlendirilir: müşteri lacivert, personel bordo panel.
- Yetki kontrolleri yalnızca arayüzde değil **servis katmanında** da yapılır (`SessionManager.requireRole`, `ensureOwnerOrStaff`). Buton gizlenmiş olsa bile yetkisiz işlem çalıştırılamaz.
- Personel kayıt ekranından açılamaz. Örnek personel hesabı `seed.sql` ile gelir.

## Uygulama Mimarisi
Katmanlı mimari kullanılmıştır. Her katman yalnızca bir alttaki katmanı tanır:

```
ui (JavaFX Controller + FXML + app.css)
   ↓
facade (ReservationFacade)  ←  rezervasyon sürecinin tek giriş noktası
   ↓
service (AuthService, RoomService, ReservationService)  ←  iş kuralları, yetki
   ↓
dao (BaseDAO<T> ve alt sınıfları)  ←  SQL
   ↓
MySQL (otel_db)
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
| `util` | Şifre özetleme (SHA-256), doğrulama |

Ekranlar `src/main/resources/com/otel/ui/` altındaki FXML dosyalarıyla tanımlanır. Ortak görünüm `app.css` ile her ekrana otomatik uygulanır.

## Tasarım Desenleri
Projede **6 tasarım deseni** kullanılmıştır. Zorunlu dört desene ek olarak Strategy ve Facade, proje başında ekip tarafından seçilmiştir.

| Desen | Sınıflar | Amaç / çözdüğü sorun |
|---|---|---|
| **Singleton** | `config.DatabaseConnection`, `config.SessionManager` | Veritabanı bağlantısı ve giriş yapan kullanıcı uygulama boyunca tek bir nesneden yönetilir. Her DAO'nun kendi bağlantısını açması ve oturum bilgisinin dağılması önlenir. |
| **Factory** | `factory.UserFactory`, `factory.RoomFactory` | Veritabanındaki `role` / `room_type` değerine göre doğru alt sınıf (`Customer`/`Staff`, `StandardRoom`/`DeluxeRoom`/`SuiteRoom`) üretilir. Çağıran kod somut sınıfları bilmez; yeni tip eklemek tek satırdır. |
| **State** | `state.ReservationState` (abstract) → `ConfirmedState`, `CheckedInState`, `CheckedOutState`, `CancelledState`; Context: `model.Reservation` | Rezervasyonun hangi işlemlere izin verdiği (ör. konaklayan rezervasyon iptal edilemez) durum sınıflarında tanımlanır. `if-else` / `switch` zinciri yoktur; geçersiz geçiş hata üretir. |
| **Observer** | `observer.ReservationEventPublisher` (Subject), `ReservationListener`, `RoomStatusUpdater`, `ActivityLogger` | Rezervasyon oluşturma, iptal, check-in ve check-out olaylarında oda durumu ve işlem günlüğü otomatik güncellenir. Servis bu bileşenleri tek tek çağırmak zorunda kalmaz. |
| **Strategy** *(ek 1)* | `pricing.PricingStrategy` → `StandardPricing`, `WeekendPricing`, `SeasonalPricing` | Toplam tutar hesaplama algoritması çalışma zamanında değiştirilebilir. Hafta sonu ve sezon fiyatları `if-else` ile değil, ayrı stratejilerle hesaplanır. |
| **Facade** *(ek 2)* | `facade.ReservationFacade` | Oda arama, rezervasyon kuralları, fiyat stratejisi, olay yayını ve ödeme alt sistemleri tek bir arayüzün arkasında toplanır. Ekranlar yalnızca bu sınıfı kullanır. |

### Rezervasyon durum geçişleri (State)
```
CONFIRMED (Onaylandı) --checkIn--> CHECKED_IN (Konaklıyor) --checkOut--> CHECKED_OUT (Tamamlandı)
     |
     +--cancel--> CANCELLED (İptal Edildi)
```

### Oda durumunun otomatik değişimi (Observer)
| Rezervasyon olayı | Oda durumu |
|---|---|
| Oluşturuldu | Rezerve |
| Check-in | Dolu |
| Check-out | Temizlikte |
| İptal | Müsait |

## Abstract Class'lar
| Abstract class | Alt sınıflar | Ortak davranış |
|---|---|---|
| `model.User` | `Customer`, `Staff` | Ortak kullanıcı alanları; rol bazlı ana ekran ve yetki (`getRole`, `getDashboardFxml`, `canManageHotel`) |
| `model.Room` | `StandardRoom`, `DeluxeRoom`, `SuiteRoom` | Ortak oda alanları, kapasite kontrolü (`canAccommodate`), tipe göre varsayılan değerler |
| `state.ReservationState` | 4 durum sınıfı | Varsayılan olarak tüm geçişleri reddeder; her durum yalnızca kendi geçerli geçişlerini tanımlar |
| `dao.BaseDAO<T>` | `UserDAO`, `RoomDAO`, `ReservationDAO`, `ReservationViewDAO`, `PaymentDAO`, `ActivityLogDAO` | Ortak JDBC işlemleri; alt sınıflar yalnızca `mapRow` ve kendi SQL'lerini yazar |

## İş Kuralları
**Rezervasyon**
- Çıkış tarihi giriş tarihinden sonra olmalıdır; geçmiş tarihe rezervasyon yapılamaz.
- Aynı oda için tarihleri çakışan aktif (Onaylandı / Konaklıyor) rezervasyon oluşturulamaz.
- Kişi sayısı oda kapasitesini aşamaz; bakımdaki oda rezerve edilemez.
- Toplam tutar, konaklama süresi ve gecelik fiyata göre seçili fiyat stratejisiyle sistem tarafından hesaplanır.
- Check-in yalnızca "Onaylandı" durumundaki rezervasyona yapılabilir. Konaklayan veya tamamlanmış rezervasyon iptal edilemez.
- Check-out sırasında kalan tutar ödeme olarak kaydedilir ve oda "Temizlikte" durumuna geçer.

**Kullanıcı ve kayıt bütünlüğü**
- Aynı e-posta ile birden fazla kullanıcı oluşturulamaz.
- Şifre en az 6 karakter, telefon `05XXXXXXXXX` biçiminde olmalıdır.
- Rezervasyon kaydı olan müşteri ve oda silinemez.
- Şifreler veritabanında düz metin değil, SHA-256 özeti olarak saklanır.
- Müşteri yalnızca kendi bilgilerini ve rezervasyonlarını görebilir.

**Ödeme**
- Gerçek ödeme altyapısı yerine ödeme kaydı (simülasyon) kullanılır. Ödeme durumu, toplam tutardan ödenen tutarın düşülmesiyle hesaplanır: **Ödendi / Kısmi ödendi / Ödenmedi**.

## UML Diyagramları
Tüm diyagramlar `docs/uml/` klasöründedir.

### Use-Case Diagram
Müşteri ve personel rollerinin sistemde gerçekleştirebildiği işlemler. Rezervasyon oluşturma, oda müsaitliği doğrulamasını `«include»` eder; iptal ise yalnızca "Onaylandı" durumundaki rezervasyonlar için `«extend»` ile tanımlanmıştır.

![Use-Case Diagram](docs/uml/use-case-diagram.png)

### ER Diagram
Beş tablo (`users`, `rooms`, `reservations`, `payments`, `activity_logs`), alanları, birincil (PK), benzersiz (UK) ve yabancı anahtarlar (FK) ile tablolar arası ilişkiler.

![ER Diagram](docs/uml/er-diagram.png)

### Class Diagram
Abstract sınıflar (`User`, `Room`, `ReservationState`, `BaseDAO<T>`), alt sınıfları ve enum'lar.

![Class Diagram](docs/uml/class-diagram.png)

### Tasarım Desenleri Diyagramı
Singleton (`SessionManager`, `DatabaseConnection`), Factory (`RoomFactory`), Strategy (`PricingStrategy`), Observer (`ReservationEventPublisher` → `ReservationListener`), State (`ReservationState`) ve Facade (`ReservationFacade`) desenlerinin sınıflar arasındaki karşılığı.

![Tasarım Desenleri](docs/uml/design-patterns-diagram.png)

### Sequence Diagram – Oda Arama ve Rezervasyon Oluşturma (Müşteri)
Müşterinin müsait oda araması, onay penceresi ve rezervasyonun kaydı. Kayıttan sonra **Observer** devreye girer: `ReservationEventPublisher` olayı yayınlar, `RoomStatusUpdater` odanın durumunu "Rezerve" yapar. Oda o sırada başkası tarafından alınmışsa ve müşteri vazgeçerse izlenen alternatif akışlar da gösterilmiştir.

![Sequence: Oda arama ve rezervasyon](docs/uml/sequence-oda-arama-rezervasyon.png)

### Sequence Diagram – Check-in, Ödeme ve Check-out (Personel)
Personelin check-in, kısmi ödeme kaydı ve check-out işlemleri. Durum geçişlerini **State** deseni yönetir (`ConfirmedState → CheckedInState → CheckedOutState`). Her geçişten sonra **Observer** oda durumunu günceller ("Dolu" → "Temizlikte"). Tüm akış **Facade** üzerinden yürür.

![Sequence: Check-in, ödeme ve check-out](docs/uml/sequence-checkin-odeme-checkout.png)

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

## Kurulum ve Çalıştırma

### Gereksinimler
- JDK 17+ (21 önerilir)
- IntelliJ IDEA veya Maven 3.8+
- MySQL 8 / MariaDB (WAMP veya XAMPP de kullanılabilir)

### 1. Veritabanı
`database/schema.sql` ve ardından `database/seed.sql` dosyasını çalıştırın.
- **phpMyAdmin (WAMP/XAMPP):** Soldan hiçbir veritabanı seçmeden *İçe Aktar* sekmesinden önce `schema.sql`, sonra `seed.sql` dosyasını yükleyin.
- **MySQL Workbench:** İki dosyayı sırayla açıp çalıştırın.
- **Komut satırı:**
  ```bash
  mysql -u root -p < database/schema.sql
  mysql -u root -p < database/seed.sql
  ```

### 2. Bağlantı ayarı
`src/main/resources/db.properties` dosyasındaki `db.user` ve `db.password` değerlerini kendi bilgilerinizle değiştirin. WAMP/XAMPP'ta şifre genellikle boştur.

WAMP'ta MySQL ile MariaDB farklı portlarda çalışabilir. Portu phpMyAdmin'de `SHOW VARIABLES LIKE 'port';` sorgusuyla öğrenip `db.url` içindeki `3306` değerini değiştirin.

### 3. Çalıştırma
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
