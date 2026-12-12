# Ekip Çalışma Planı (teslimden sonra silinebilir)

## Hazır olanlar (iskelet)
- Veritabanı şeması + örnek veri (`database/`)
- 6 tasarım deseninin çalışan çekirdek kodu (Singleton, Factory, State, Observer, Strategy, Facade)
- 4 abstract class (User, Room, ReservationState, BaseDAO)
- Tüm DAO'lar ve servisler: iş kuralları (çakışma, kapasite, tarih, yetki) yazıldı ve test edildi
- Giriş ekranı, rol bazlı yönlendirme, müşteri ve personel ana ekranları (sekmeler boş, TODO yazılı)

## Kalan işler

### Kişi A – Kullanıcılar
- [ ] `register.fxml` + `RegisterController` (müşteri kendi kaydı)
- [ ] Müşteri "Profilim" sekmesi: bilgileri göster, e-posta/telefon güncelle, şifre değiştir
- [ ] Personel "Müşteriler" sekmesi: TableView + arama kutusu, "Yeni Müşteri" formu
- [ ] Müşteri detay penceresi: rezervasyonları, geçmiş konaklamaları, ödeme durumu
- [ ] README son hali, ekip/GitHub bilgileri

### Kişi B – Odalar ve Fiyat
- [ ] Personel "Odalar" sekmesi: TableView, ekle/düzenle formu (tip seçilince `RoomFactory.createWithDefaults` ile kapasite/özellik dolsun), numara/tip/kapasite ile arama, durum değiştirme (ör. bakıma alma, temizlik bitti → müsait)
- [ ] Müşteri "Oda Ara" sekmesi: DatePicker x2, kişi sayısı, oda tipi ComboBox, sonuç tablosu (tip, özellik, gecelik fiyat, kapasite, tahmini toplam)
- [ ] Fiyat stratejisi seçimi (personel ayar alanı → `reservations().setPricingStrategy(...)`)
- [ ] "İşlem Günlüğü" sekmesi (`ActivityLogDAO.latest`)
- [ ] ER Diagram + Class Diagram

### Kişi C – Rezervasyon
- [ ] Oda Ara sonucundaki "Rezerve Et" butonu → `bookForMe`
- [ ] Müşteri "Rezervasyonlarım" ve "Geçmiş Konaklamalar" sekmeleri (iptal butonu yalnızca `isCancellable()` ise aktif)
- [ ] Personel "Rezervasyonlar" sekmesi: tarih/müşteri/oda no/oda tipi filtreleri, müşteri adına rezervasyon, Check-in / Check-out butonları
- [ ] "Ödemeler" sekmesi: ödeme kaydı, ödenen/kalan tutar
- [ ] Use-Case Diagram + Sequence Diagram (rezervasyon oluşturma: Controller → Facade → ReservationService → PricingStrategy → ReservationDAO → Publisher → RoomStatusUpdater)

## Git kuralları
1. `main` dalına doğrudan push yok. Her iş için dal: `feature/oda-crud`, `feature/kayit-ekrani` ...
2. İş bitince Pull Request aç, **başka bir üye** inceleyip onaylasın, sonra merge.
3. Herkes kendi GitHub hesabıyla commit atsın (`git config user.name / user.email`).
4. Küçük ve sık commit: "Oda ekleme formu eklendi" gibi açıklayıcı mesajlar.
5. Her gün işe başlamadan `git pull origin main`.

## Sunum hazırlığı
Her üye **tüm** desenler için şu 4 soruyu cevaplayabilmeli:
1. Desen ne işe yarar?
2. Bu projede neden seçildi?
3. Hangi sınıflarda uygulandı? (kodu açıp gösterebilmeli)
4. Kullanılmasaydı ne sorun çıkardı?
