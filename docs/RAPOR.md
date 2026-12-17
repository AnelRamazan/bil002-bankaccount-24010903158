# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:**
**Öğrenci No:**
**Tarih:**
**Repo URL:**

---

## 1. Statik Test Sonuçları
(SonarQube / Checkstyle bulguları)

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|------|-------------|---------------|------|-------|
| 1 | Checkstyle | - | 0 ihlal | - | `mvn checkstyle:check` BUILD SUCCESS |

![Checkstyle sonucu](img/02-checkstyle.png)
---

## 2. Kara Kutu Test Vakaları

### 2.1 Denklik Sınıfı Tablosu

| Test ID | Test Metodu | Giriş | Beklenen | Gerçekleşen | Sonuç |
|---------|-------------|-------|----------|-------------|-------|
| EP-01 | deposit_gecerliMiktar_basarili | deposit, geçerli tutar 500 | Bakiye 1500 | Bakiye 1500 | ✔ |
| EP-02 | deposit_sifirMiktar_reddedilmeli | deposit, tutar 0 | IllegalArgumentException (R-2.2) | İşlem kabul edildi (H-01) | ✘ |
| EP-03 | deposit_negatifMiktar_reddedilmeli | deposit, tutar -100 | IllegalArgumentException | Reddedildi | ✔ |
| EP-04 | deposit_dondurulmusHesap_reddedilmeli | FROZEN hesaba yatırma | InvalidAccountStateException (R-2.3) | Reddedildi | ✔ |
| EP-05 | deposit_kapaliHesap_reddedilmeli | CLOSED hesaba yatırma | InvalidAccountStateException (R-2.3) | Reddedildi | ✔ |
| EP-06 | createAccount_negatifBakiye_reddedilmeli | Başlangıç bakiyesi -1000 | IllegalArgumentException (R-1.4) | Hesap açıldı (H-02) | ✘ |
| EP-07 | createAccount_gecersizHesapTuru_reddedilmeli | Hesap türü "abc" | IllegalArgumentException (R-1.2) | Reddedildi | ✔ |
| EP-08 | createAccount_bosIsim_reddedilmeli | Boş ad "" | IllegalArgumentException (R-1.1) | Reddedildi | ✔ |
| EP-09 | withdraw_dondurulmusHesap_reddedilmeli | FROZEN hesaptan çekim | InvalidAccountStateException (R-3.3) | Çekim yapıldı (H-07) | ✘ |
| EP-10 | calculateInterest_premiumHesap_dogruHesaplanmali | PREMIUM, bakiye 12000 | Bakiye 12050,00 (R-8.2) | 12050,00 | ✔ |
| EP-11 | calculateInterest_standartHesap_dogruHesaplanmali | STANDARD, bakiye 1000 | Bakiye 1002,50 (R-8.3) | 1002,00 (H-09) | ✘ |
| EP-12 | calculateInterest_dondurulmusHesap_reddedilmeli | FROZEN hesaba faiz | InvalidAccountStateException (R-8.1) | Reddedildi | ✔ |

### 2.2 Sınır Değer Analizi Tablosu

| Test ID | Test Metodu | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
|---------|-------------|----------|-------|-------------|----------|-------------|-------|
| BVA-01 | deposit_sifirTL_sinirDegeri | deposit tutarı | 0 (dahil değil) | 0,00 | Reddedilmeli | Kabul edildi (H-01) | ✘ |
| BVA-02 | deposit_birKurus_minimumGecerli | deposit tutarı | en küçük geçerli | 0,01 | Kabul, bakiye 1000,01 | Kabul | ✔ |
| BVA-03 | deposit_standartMaksimum_10000TL | STANDARD yatırma limiti | 10.000 (dahil) | 10000,00 | Kabul, bakiye 11000 | Kabul | ✔ |
| BVA-04 | deposit_standartMaksimumuAsan_10001TL | STANDARD yatırma limiti | 10.000 üstü | 10000,01 | LimitExceededException | Reddedildi | ✔ |
| BVA-05 | deposit_premiumMaksimumuAsan_50000_01TL | PREMIUM yatırma limiti | 50.000 üstü | 50000,01 | LimitExceededException | Reddedildi | ✔ |
| BVA-06 | withdraw_tamBakiye_cekilebilmeli | çekim tutarı / bakiye | tutar = bakiye | 1000 / bakiye 1000 | Kabul, bakiye 0 (R-3.4) | InsufficientBalanceException (H-08) | ✘ |
| BVA-07 | withdraw_bakiyedenFazla_reddedilmeli | çekim tutarı / bakiye | bakiye üstü | 1000,01 | InsufficientBalanceException | Reddedildi | ✔ |
| BVA-08 | withdraw_standartLimitTam_5000TL_basarili | STANDARD günlük limit | 5.000 (dahil) | 5000,00 | Kabul, bakiye 1000 | Kabul | ✔ |
| BVA-09 | withdraw_standartGunlukLimitAsan_reddedilmeli | STANDARD günlük limit | 5.000 üstü | 5000,01 | LimitExceededException | Reddedildi | ✔ |
| BVA-10 | withdraw_premiumGunlukLimitAsan_reddedilmeli | PREMIUM günlük limit | 20.000 üstü | 20000,01 | LimitExceededException | Reddedildi | ✔ |
| BVA-11 | withdraw_gunlukLimitBirikimli_reddedilmeli | günlük birikimli çekim | 5.000 toplam | 3000 + 2000,01 | LimitExceededException (ikinci çekim) | Reddedildi | ✔ |
| BVA-12 | transfer_tamBakiye_basarili | transfer tutarı / kaynak bakiye | tutar = bakiye | 1000 / bakiye 1000 | Kabul, kaynak 0, hedef 3000 (R-4.5) | Kabul | ✔ |
| BVA-13 | transfer_yetersizBakiye_reddedilmeli | transfer tutarı / kaynak bakiye | bakiye üstü | 1000,01 | InsufficientBalanceException | Reddedildi | ✔ |
### 2.3 Karar Tablosu

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 |
|---------------|----|----|----|----|----|
| **Koşul:** Kaynak hesap ACTIVE | E | H | E | E | E |
| **Koşul:** Hedef hesap ACTIVE | E | E | H | E | E |
| **Koşul:** Farklı hesap | E | E | E | H | E |
| **Koşul:** Bakiye yeterli | E | E | E | E | H |
| **Eylem:** | Transfer başarılı | Reddedilir (InvalidAccountState) | Reddedilir (InvalidAccountState) | Reddedilir (IllegalArgument) | Reddedilir (InsufficientBalance) |
| Test ID | transfer_ikisiDeAktif_basarili | transfer_kaynakDondurulmus_reddedilmeli | transfer_hedefDondurulmus_reddedilmeli | transfer_ayniHesap_reddedilmeli | transfer_yetersizBakiye_reddedilmeli |
| Sonuç | ✔ | ✔ | ✘ (H-05) | ✘ (H-06) | ✔ |


**Karar tablosu — limit kuralları (hesap türü × işlem × tutar)**

| Koşul / Eylem | L1 | L2 | L3 | L4 | L5 | L6 | L7 | L8 |
|---|---|---|---|---|---|---|---|---|
| Hesap türü STANDARD | E | E | E | E | H | H | H | H |
| İşlem yatırma (deposit) | E | E | H | H | E | E | H | H |
| Tutar ≤ limit | E | H | E | H | E | H | E | H |
| Eylem | Kabul | LimitExceeded | Kabul | LimitExceeded | Kabul | LimitExceeded | Kabul | LimitExceeded |
| Test | deposit_standartMaksimum_10000TL | deposit_standartMaksimumuAsan_10001TL | withdraw_standartLimitTam_5000TL_basarili | withdraw_standartGunlukLimitAsan_reddedilmeli | (test yok) | deposit_premiumMaksimumuAsan_50000_01TL | withdraw_premiumGunlukLimitTam_20000TL_basarili | withdraw_premiumGunlukLimitAsan_reddedilmeli |
| Sonuç | ✔ | ✔ | ✔ | ✔ | — | ✔ | ✘ (H-10) | ✔ |


### 2.4 Durum Geçiş Tablosu

| Test ID | Test Metodu | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç |
|---------|-------------|------------------|------|----------------|-------------------|-------|
| ST-01 | hesap_aktiftenDonduruldu | ACTIVE | freezeAccount | FROZEN | FROZEN | ✔ |
| ST-02 | hesap_aktifUnfreeze_reddedilmeli | ACTIVE | unfreezeAccount | ACTIVE (reddedilir) | ACTIVE | ✔ |
| ST-03 | hesap_aktiftenKapali_bakiyeSifirsa | ACTIVE | closeAccount (bakiye = 0) | CLOSED | CLOSED | ✔ |
| ST-04 | hesap_aktiftenKapali | ACTIVE | closeAccount (bakiye ≠ 0) | ACTIVE (reddedilir) | İşlem reddedilmedi (H-03) | ✘ |
| ST-05 | hesap_dondurulmusFreeze_reddedilmeli | FROZEN | freezeAccount | FROZEN (reddedilir) | İşlem reddedilmedi (H-04) | ✘ |
| ST-06 | hesap_donduruldutanAktife | FROZEN | unfreezeAccount | ACTIVE | ACTIVE | ✔ |
| ST-07 | hesap_dondurulmusHesapKapatma_bakiyeSifirsa | FROZEN | closeAccount (bakiye = 0) | CLOSED | CLOSED | ✔ |
| ST-08 | hesap_dondurulmusHesapKapatma_bakiyeSifirdegilse | FROZEN | closeAccount (bakiye ≠ 0) | FROZEN (reddedilir) | İşlem reddedilmedi (H-03) | ✘ |
| ST-09 | hesap_kapaliFreeze_reddedilmeli | CLOSED | freezeAccount | CLOSED | CLOSED | ✔ |
| ST-10 | hesap_kapaliHesapYenidenAcilamaz | CLOSED | unfreezeAccount | CLOSED | CLOSED | ✔ |
| ST-11 | hesap_kapaliTekrarKapatilamaz | CLOSED | closeAccount | CLOSED | CLOSED | ✔ |
---

## 3. Beyaz Kutu Test Sonuçları
(JaCoCo ekran görüntüsü ve açıklama)

- Branch Coverage: %
- Statement Coverage: %

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
|-------|-------------|-------------|--------------|
| | | | |

---

## 4. TDD Uygulaması
(Hangi özellik için, nasıl uygulandı)

- **Özellik:**
- **Kırmızı (Red):** Yazılan başarısız test ve hata çıktısı
- **Yeşil (Green):** Testi geçiren en küçük kod değişikliği
- **Yeniden düzenleme (Refactor):** Yapılan iyileştirme
- **İlgili commit'ler:**

---

## 5. BDD Senaryoları
(Feature dosyalarının listesi ve açıklamaları)

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|-----------------|----------------|----------|-------|
| | | | |

---

## 6. Entegrasyon ve API Testleri
(Postman koleksiyonu özeti)

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---------|-------|----------|--------------|-----------------|-------|
| API-01 | | | | | ✔ / ✘ |

---

## 7. Performans Testi Sonuçları
(JMeter raporu özeti, grafik)

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---------|------------------|------------------------|----------|-----------------------|--------|
| | | | | | |

---

## 8. CI/CD Pipeline
(GitHub Actions ekran görüntüsü)

---

## 9. Bulunan Hatalar

| Hata No | Açıklama | Hangi Teknikle Bulundu | Etki Seviyesi |
|---------|----------|------------------------|---------------|
| H-01 | 0 TL para yatırma kabul ediliyor | EP, BVA | Orta |
| H-02 | Negatif başlangıç bakiyesiyle hesap açılabiliyor | EP | Orta |
| H-03 | Bakiyesi 0 olmayan hesap (ACTIVE ve FROZEN) kapatılabiliyor | Durum geçişi | Yüksek |
| H-04 | Zaten dondurulmuş hesap tekrar dondurulabiliyor | Durum geçişi | Düşük |
| H-05 | Dondurulmuş hedef hesaba transfer yapılabiliyor | Karar tablosu | Yüksek |
| H-06 | Aynı hesaba transfer kabul ediliyor | Karar tablosu | Orta |
| H-07 | Dondurulmuş hesaptan para çekilebiliyor | EP (hesap durumu) | Yüksek |
| H-08 | Bakiyenin tamamı çekilmek istendiğinde işlem reddediliyor | BVA | Orta |
| H-09 | Aylık faiz yanlış hesaplanıyor | EP (hesap türü) | Orta |

### Hata ayrıntıları

**H-01 — 0 TL yatırma kabul ediliyor**
- İhlal edilen gereksinim: R-2.2 (amount <= 0 reddedilmeli)
- Hatayı yakalayan testler: `deposit_sifirMiktar_reddedilmeli` (EP-02), `deposit_sifirTL_sinirDegeri` (BVA-01)
- Yeniden üretme: STANDARD hesap aç (bakiye 1000), 0 TL yatır.
- Beklenen: IllegalArgumentException, bakiye 1000. Gerçekleşen: istisna fırlatılmadı, işlem kabul edildi.

**H-02 — Negatif başlangıç bakiyesiyle hesap açılabiliyor**
- İhlal edilen gereksinim: R-1.4
- Test: `createAccount_negatifBakiye_reddedilmeli` (EP-06)
- Yeniden üretme: başlangıç bakiyesi -1000 ile hesap aç.
- Beklenen: IllegalArgumentException. Gerçekleşen: hesap oluşturuldu.

**H-03 — Bakiyesi 0 olmayan hesap kapatılabiliyor**
- İhlal edilen gereksinim: R-7.2, Durum Geçiş Tablosu (§4.2)
- Testler: `hesap_aktiftenKapali` (ST-04), `hesap_dondurulmusHesapKapatma_bakiyeSifirdegilse` (ST-08)
- Yeniden üretme: bakiye 1000 olan ACTIVE (veya dondurulmuş) hesabı kapat.
- Beklenen: InvalidAccountStateException, hesap durumu değişmez. Gerçekleşen: istisna fırlatılmadı, işlem kabul edildi (müşterinin parası kaybolabilir).

**H-04 — Dondurulmuş hesap tekrar dondurulabiliyor**
- İhlal edilen gereksinim: R-5.1, §4.2 (FROZEN + freezeAccount reddedilir)
- Test: `hesap_dondurulmusFreeze_reddedilmeli` (ST-05)
- Yeniden üretme: hesabı dondur, tekrar dondur.
- Beklenen: InvalidAccountStateException. Gerçekleşen: istisna fırlatılmadı.

**H-05 — Dondurulmuş hedef hesaba transfer yapılabiliyor**
- İhlal edilen gereksinim: R-4.3
- Test: `transfer_hedefDondurulmus_reddedilmeli` (Karar tablosu K3)
- Yeniden üretme: iki hesap aç, hedefi dondur, 500 TL transfer et.
- Beklenen: InvalidAccountStateException, iki bakiye de değişmez. Gerçekleşen: istisna fırlatılmadı.

**H-06 — Aynı hesaba transfer kabul ediliyor**
- İhlal edilen gereksinim: R-4.4
- Test: `transfer_ayniHesap_reddedilmeli` (Karar tablosu K4)
- Yeniden üretme: bir hesaptan aynı hesaba 500 TL transfer et.
- Beklenen: IllegalArgumentException. Gerçekleşen: istisna fırlatılmadı.

**H-07 — Dondurulmuş hesaptan para çekilebiliyor**
- İhlal edilen gereksinim: R-3.3
- Test: `withdraw_dondurulmusHesap_reddedilmeli` (EP-09)
- Yeniden üretme: hesabı dondur, 100 TL çek.
- Beklenen: InvalidAccountStateException. Gerçekleşen: istisna fırlatılmadı, çekim yapıldı.

**H-08 — Bakiyenin tamamı çekilemiyor**
- İhlal edilen gereksinim: R-3.4 (amount <= bakiye, tüm bakiye çekilebilir)
- Test: `withdraw_tamBakiye_cekilebilmeli` (BVA-06)
- Yeniden üretme: STANDARD hesap, bakiye 1000 TL; 1000 TL çek.
- Beklenen: işlem başarılı, bakiye 0. Gerçekleşen: InsufficientBalanceException ("Yetersiz bakiye").

**H-09 — Aylık faiz yanlış hesaplanıyor**
- İhlal edilen gereksinim: R-8.2, R-8.3 (örnek: STANDARD 1000,00 → 1002,50)
- Test: `calculateInterest_standartHesap_dogruHesaplanmali` (EP-11)
- Yeniden üretme: STANDARD hesap, bakiye 1000 TL; faiz uygula.
- Beklenen: bakiye 1002,50. Gerçekleşen: bakiye 1002,00 (faiz 2,50 yerine 2,00 eklendi; yuvarlama hatası olası).

![Hata yakalayan testler](img/03-mvn-test-all.png)
---

## 10. Sonuç ve Değerlendirme
