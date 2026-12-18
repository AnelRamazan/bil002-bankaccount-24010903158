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

Kapsama aracı: JaCoCo 0.8.12 (`mvn test` sonrası `target/site/jacoco`). Kapsama dosyası: `docs/kapsama/jacoco.csv`.

| | Branch Coverage | Statement (Instruction) Coverage |
|---|---|---|
| Kara kutu testlerinden sonra | %83 (48 daldan 40'ı) | %95 |
| Beyaz kutu testlerinden sonra | %100 (48 daldan 48'i) | %100 (622 talimatın 622'si) |

![JaCoCo: beyaz kutu öncesi](img/04-jacoco-oncesi.png)

![JaCoCo: beyaz kutu sonrası](img/05-jacoco-sonrasi.png)

Kara kutu testlerinden sonra kapsanmayan 8 dalın tamamı `AccountService` sınıfındaydı (`TransactionService` içinde dal yoktur). Bu dallar için `whitebox/AccountServiceWhiteBoxTest` sınıfında testler yazıldı:

| Metot (satır) | Dal (koşul) | Test Metodu | Kapsandı mı? |
|---|---|---|---|
| createAccount (46) | `ownerName == null` | createAccount_sahipNull_reddedilmeli | ✔ |
| createAccount (52) | `initialBalance == null` | createAccount_baslangicBakiyesiNull_sifirOlmali | ✔ |
| deposit (79) | `amount == null` | deposit_nullTutar_reddedilmeli | ✔ |
| withdraw (95) | `amount == null` | withdraw_nullTutar_reddedilmeli | ✔ |
| withdraw (95) | `amount <= 0` | withdraw_sifirTutar_reddedilmeli | ✔ |
| transfer (110) | `amount == null` | transfer_nullTutar_reddedilmeli | ✔ |
| transfer (110) | `amount <= 0` | transfer_sifirTutar_reddedilmeli | ✔ |
| checkDailyWithdrawalLimit (216) | PREMIUM, toplam < limit | withdraw_premiumLimitAltinda_basarili | ✔ |

Ayrıca `findAccount`, `getAllAccounts` ve `getAccount` (hesap bulunamadı) için testler eklendi. Diğer dallar kara kutu testleriyle kapsanmıştır (ör. ensureSufficientBalance → withdraw_bakiyedenFazla_reddedilmeli, validateTransferParties → transfer_kaynakDondurulmus_reddedilmeli).

Beyaz kutu testlerinden sonra `service` paketinde kapsanmayan dal, satır veya metot kalmamıştır.

Kaynak kod incelemesi sırasında üç yeni hata bulundu: H-10 (`AccountService`, satır 216, `>=`), H-11 ve H-12 (`TransactionService`: tarih filtresi yok, FAILED kaydı oluşturulmuyor). Ayrıntıları Bölüm 9'dadır.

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

Pipeline GitHub Actions ile her `push` işleminde çalışır: derleme, Checkstyle ve `mvn test -DexcludedGroups=hata`. Hatayı yakalayan testler (`@Tag("hata")`) bu adımın dışında bırakılmıştır, böylece pipeline yeşil kalır; bu testler ayrı bir adımda (`-Dgroups=hata`) çalışır ve kırmızı olması beklenir.

![Yerel CI komutu: 50 test, 0 hata](img/01-mvn-test.png)

![GitHub Actions: son commit için yeşil pipeline](img/06-actions-yesil.png)

![GitHub Actions Summary: @hata özeti](img/06b-actions-summary-hata.png)

---

## 9. Bulunan Hatalar

| Hata No | Açıklama | Hangi Teknikle Bulundu | Etki Seviyesi |
|---------|----------|------------------------|---------------|
| H-01 | 0 TL para yatırma kabul ediliyor | EP, BVA | Orta |
| H-02 | Negatif başlangıç bakiyesiyle hesap açılabiliyor | EP | Yüksek |
| H-03 | Bakiyesi 0 olmayan hesap (ACTIVE ve FROZEN) kapatılabiliyor | Durum geçişi | Kritik |
| H-04 | Zaten dondurulmuş hesap tekrar dondurulabiliyor | Durum geçişi | Düşük |
| H-05 | Dondurulmuş hedef hesaba transfer yapılabiliyor | Karar tablosu | Yüksek |
| H-06 | Aynı hesaba transfer kabul ediliyor | Karar tablosu | Orta |
| H-07 | Dondurulmuş hesaptan para çekilebiliyor | EP (hesap durumu) | Yüksek |
| H-08 | Bakiyenin tamamı çekilmek istendiğinde işlem reddediliyor | BVA | Orta |
| H-09 | Aylık faiz yanlış hesaplanıyor (kuruş kaybı) | EP (hesap türü), beyaz kutu | Kritik |
| H-10 | PREMIUM hesapta günlük limitin tam değeri (20.000 TL) reddediliyor | Beyaz kutu (dal analizi), BVA | Orta |
| H-11 | Günlük çekim limiti önceki günlerin çekimlerini de topluyor (limit sıfırlanmıyor) | Beyaz kutu (kaynak kod incelemesi) | Yüksek |
| H-12 | Reddedilen işlemler için FAILED işlem kaydı oluşturulmuyor | Beyaz kutu (kaynak kod incelemesi) | Düşük |

> Not: Kara kutu testleri `AccountServiceBlackBoxTest`, beyaz kutu testleri `AccountServiceWhiteBoxTest` sınıfındadır.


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
- Beklenen: bakiye 1002,50. Gerçekleşen: bakiye 1002,00. Neden: `calculateInterest` içinde `getBalance().longValue()` kuruş kısmını atıyor ve tamsayı bölme kullanılıyor.
- Ek vaka (beyaz kutu): PREMIUM, bakiye 1000 TL → beklenen 1004,17; gerçekleşen 1004,00. Test: `AccountServiceWhiteBoxTest.calculateInterest_premiumHesap_1000TL_kurusYuvarlama`.

**H-10 — PREMIUM günlük çekim limiti sınır değerinde hatalı**
- İhlal edilen gereksinim: R-3.5 (günlük toplam <= limit)
- Test: `AccountServiceWhiteBoxTest.withdraw_premiumGunlukLimitTam_20000TL_basarili`
- Kaynak kod: `AccountService.checkDailyWithdrawalLimit`, satır 216 — PREMIUM için `>=`, STANDARD için `>` kullanılmış.
- Yeniden üretme: PREMIUM hesap (bakiye 30000), 20000 TL çek.
- Beklenen: işlem başarılı, bakiye 10000. Gerçekleşen: LimitExceededException.

**H-11 — Günlük çekim limiti hiç sıfırlanmıyor**
- İhlal edilen gereksinim: R-3.5, G-6 (yalnızca o günün başarılı çekimleri toplanır)
- Test: `AccountServiceWhiteBoxTest.withdraw_dunkuCekimlerGunlukLimiteSayilmamali`
- Kaynak kod: `TransactionService.getDailyWithdrawalTotal` — tarih filtresi yok, tüm geçmiş çekimler toplanıyor.
- Yeniden üretme: STANDARD hesap (bakiye 20000); dünkü tarihli 5000 TL başarılı çekim kaydı ekle, bugün 1000 TL çek.
- Beklenen: işlem başarılı, bakiye 19000. Gerçekleşen: LimitExceededException (5000 + 1000 > 5000).

**H-12 — Reddedilen denemeler için FAILED kaydı oluşturulmuyor**
- İhlal edilen gereksinim: R-2.7, Bölüm 6, R-9.2
- Test: `AccountServiceWhiteBoxTest.deposit_reddedilenDeneme_failedKaydiOlusturulmali`
- Yeniden üretme: hesabı dondur, 100 TL yatırmayı dene, işlem geçmişini sorgula.
- Beklenen: DEPOSIT tipinde FAILED kayıt. Gerçekleşen: hiçbir kayıt oluşmadı (`record` yalnızca SUCCESS kaydeder).

![Hata yakalayan testler: 65 test, 12 başarısız (Failure), 3 hata (Error)](img/03-mvn-test-all.png)

---

## 10. Sonuç ve Değerlendirme
а
Bu çalışmada BankAccount API'si kara kutu (EP, BVA, karar tablosu, durum geçişi) ve beyaz kutu teknikleriyle test edildi; toplam 12 hata bulundu (H-01…H-12). Beyaz kutu testleriyle `service` paketinde dal kapsama %83'ten %100'e çıkarıldı. Kaynak kodda hata düzeltilmedi; hatalar `@Tag("hata")` ile işaretlenen testlerle kanıtlandı.

**Hangi teknik hangi tür hatayı buldu?**
- EP: geçersiz girdi ve durumların kabul edilmesi (H-01, H-02, H-07, H-09).
- BVA: sınır değer hataları (H-01 sıfır tutar, H-08 tam bakiye çekimi, H-10 PREMIUM limit sınırı).
- Karar tablosu: transfer koşul kombinasyonları (H-05 dondurulmuş hedef, H-06 aynı hesap).
- Durum geçişi: yasak geçişlere izin verilmesi (H-03, H-04).
- Beyaz kutu: kaynak kodu okumadan görülemeyen hatalar (H-11, H-12) ve operatör hatası (H-10, `>=`).

**Yalnızca belirli bir teknikle bulunabilen hatalar:** H-11 (günlük limitin sıfırlanmaması) kara kutu testleriyle bulunamadı; bir gün beklemek mümkün olmadığından testin başlangıç verisini (dünkü işlem kaydı) doğrudan veritabanına eklemek gerekti ve bu ancak `TransactionService` kaynak kodu incelenince fark edildi. H-12 de yalnızca `record` metodunun her zaman SUCCESS yazdığı görülünce yakalandı.

**Projeye yeniden başlasam:** Beyaz kutu incelemesine daha erken, özellikle `TransactionService` ile başlardım; her gereksinim kuralı için (R-x.y) test eşleşmesi içeren bir izlenebilirlik tablosu tutardım; hata testlerini baştan `@Tag("hata")` ile ayırarak yazardım.

(TDD, BDD, API ve performans testlerine ilişkin değerlendirme bu bölümlerin tamamlanmasından sonra eklenecektir.)
