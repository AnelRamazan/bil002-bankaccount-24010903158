<div align="center">

Sakarya Uygulamalı Bilimler Üniversitesi
BIL 002 – Yazılım Doğrulama ve Sınama

<br><br><br>

# BIL 002 Dönem Projesi Test Raporu

<br><br>

**Ad Soyad:** Anel Ramazan
**Öğrenci No:** 24010903158
**Tarih:** 18 Aralık 2026

<br>

**Kısım 1 – BankAccount API (GitHub):**
https://github.com/AnelRamazan/bil002-bankaccount-24010903158

**Kısım 2 – Selenium + Cucumber (GitHub):**
https://github.com/AnelRamazan/bil002-selenium-24010903158

</div>

<div style="page-break-after: always;"></div>

---

# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** Anel Ramazan
**Öğrenci No:** 24010903158
**Tarih:** 18.12.2026
**Repo URL:** https://github.com/AnelRamazan/bil002-bankaccount-24010903158
https://github.com/AnelRamazan/bil002-selenium-24010903158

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

- **Özellik:** Hesap özeti. Bir hesabın işlem geçmişinden toplam yatırılan tutar ve işlem sayısı gibi özet bilgileri döndüren `AccountSummary` nesnesi, `getSummary` servis metodu ve `GET /api/accounts/{no}/summary` uç noktası. Mevcut `src/main` kodundaki hatalara dokunulmadı; yalnızca bu yeni özellik eklendi.
- **Kırmızı (Red):** Kod yazılmadan önce `AccountSummaryTddTest` yazıldı. Özellik henüz olmadığı için test başarısız oldu (ekran görüntüsü aşağıda).
- **Yeşil (Green):** Testi geçirecek en küçük kod yazıldı (`AccountSummary` sınıfı ve `getSummary` metodu); test geçti.
- **Yeniden düzenleme (Refactor):** Tekrar eden toplama mantığı `getTotalByType` yardımcı metoduna taşındı; davranış değişmedi, testler yeşil kaldı. Bu aşama iki commit'e bölündü.
- **İlgili commit'ler:**

| Aşama | Commit |
|---|---|
| Red | `27641ed` |
| Green | `6988705` |
| Refactor | `a90b0f7`, `dd3bc7a` |

**Neden bu sırayla?** Test önce yazıldığı için gereksinim netleşti ve yazılan kodun doğru olduğu hemen kanıtlandı. Refactor aşamasında testler, davranışın bozulmadığını güvence altına aldı.

![TDD kırmızı aşama](img/07-tdd-red.png)

![TDD yeşil aşama](img/08-tdd-green.png)

![Git geçmişi](img/09-git-log.png)

![GitHub üzerinde TDD commit'leri](img/09b-github-tdd-commits.png)

---

## 5. BDD Senaryoları

Gereksinimler Cucumber ile iş diliyle okunabilen Gherkin senaryolarına çevrildi. Her özellik için ayrı bir `.feature` dosyası ve ayrı bir adım sınıfı yazıldı (`src/test/resources/features`, `src/test/java/.../bdd`). Hata yakalayan senaryolar `@hata` etiketiyle işaretlendi; CI'da `-DexcludedGroups=hata` ile dışarıda bırakılır.

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|-----------------|----------------|----------|-------|
| `para_cekme.feature` | 8 | Başarılı çekim, yetersiz bakiye, dondurulmuş hesap, tam bakiye çekimi; Scenario Outline ile STANDARD günlük limit (100 / 4999 / 5000 / 5001 TL) | 6 ✔, 2 ✘ (`@hata`: tam bakiye çekimi, dondurulmuş hesap) |
| `para_transferi.feature` | 5 | Başarılı transfer, yetersiz bakiye, dondurulmuş hedef, aynı hesaba transfer | 3 ✔, 2 ✘ (`@hata`: dondurulmuş hedef, aynı hesap) |
| `hesap_durumu.feature` | 5 | Dondurma, aktifleştirme, kapatma, bakiyeli hesabı kapatma, zaten dondurulmuş hesabı dondurma | 3 ✔, 2 ✘ (`@hata`: bakiyeli kapatma, tekrar dondurma) |
| `faiz_hesaplama.feature` | 4 | Scenario Outline, iki Examples bloğu: STANDARD %3 ve PREMIUM %5 aylık faiz | 2 ✔, 2 ✘ (`@hata`: 1002,50 ve 1004,17 beklenen) |
| `hesap_olusturma.feature` | 6 | Geçerli hesap, geçersiz isim ve tür, negatif başlangıç bakiyesi | 5 ✔, 1 ✘ (`@hata`: negatif bakiye) |
| `ornek_senaryo.feature` | 2 | Hazır örnek senaryo (para yatırma), değiştirilmedi | 2 ✔ |
| **Toplam** | **30** | | **21 ✔, 9 ✘ (hata yakalar)** |

**Neden BDD?** Senaryolar iş kuralını doğrudan cümleyle anlatır; Scenario Outline sayesinde sınır değerleri tek şablonla test edilir. BDD yeni bir hata bulmadı, mevcut hataları (H-02 … H-09) iş diliyle yeniden doğruladı.

![BDD sonucu](img/10-bdd.png)

---

## 6. Entegrasyon ve API Testleri

### 6.1 MockMvc entegrasyon testleri

HTTP katmanı, gerçek sunucu açmadan `MockMvc` ile test edildi; durum kodları ve JSON gövdeleri kontrol edildi. Her test kendi hesabını oluşturur (paylaşılan bellek içi veritabanı nedeniyle).

| Sınıf | Test Sayısı | Başarısız (hata yakalayan) | Hata |
|---|---|---|---|
| `AccountControllerIntegrationTest` | 21 | `getAccount_bulunamayan_404Donmeli` (404 yerine 200), `close_bakiyeliHesap_409Donmeli` | H-13, H-03 |
| `TransactionControllerIntegrationTest` | 6 | `transfer_hedefDondurulmus_409Donmeli` | H-05 |

Toplam 27 testin 24'ü geçti, 3'ü hata yakaladı.

![MockMvc sonuçları](img/10b-mockmvc.png)

### 6.2 Postman koleksiyonu

`docs/postman/bankaccount.postman_collection.json` 16 istek içerir; her istekte `pm.test` doğrulaması vardır. Hesap numarası ortam değişkeniyle (`accountNumber`, `accountNumber2`) istekler arasında taşınır. Adres `{{baseUrl}}` değişkenindedir; aynı koleksiyon hem yerelde (`bankaccount-local`) hem canlı serviste (`BIL002-Canli`) çalışır. 15 ve 16 numaralı istekler `[HATA]` ile işaretlidir ve bilinçli olarak başarısız olur. Yerel çalıştırma: 16 istek, 2 başarısız (beklenen).

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---------|-------|----------|--------------|-----------------|-------|
|  API-01 | POST | `/api/accounts` | 201, bakiye 1000 | 201, bakiye 1000 | ✔ |
| API-02 | GET | `/api/accounts/{no}` | 200, hesap no eşleşir | 200 | ✔ |
| API-03 | POST | `/api/accounts/{no}/deposit` (500 TL) | 200, bakiye 1500 | 200, bakiye 1500 | ✔ |
| API-04 | POST | `/api/accounts/{no}/withdraw` (200 TL) | 200, bakiye 1300 | 200, bakiye 1300 | ✔ |
| API-05 | POST | `/api/accounts/{no}/withdraw` (bakiyeden fazla) | 422 | 422 | ✔ |
| API-06 | POST | `/api/accounts` (ikinci hesap B) | 201 | 201 | ✔ |
| API-07 | POST | `/api/transactions/transfer` (A→B, 100 TL) | 200 | 200 | ✔ |
| API-08 | GET | `/api/accounts/{no}/transactions` | 200, işlem listesi | 200 | ✔ |
|API-09 | GET | `/api/accounts/{no}/summary` | 200 | 200 (yerel); 404 (canlı, bu uç nokta sunucuda yok) | ✔ yerel |
| API-10 | POST | `/api/accounts/{no}/freeze` | 200, durum FROZEN | 200, FROZEN | ✔ |
| API-11 | POST | `/api/accounts/{no}/deposit` (dondurulmuş hesap) | 409 | 409 | ✔ |
| API-12 | POST | `/api/accounts/{no}/unfreeze` | 200, durum ACTIVE | 200, ACTIVE | ✔ |
| API-13 | POST | `/api/accounts/{no}/interest` | 200, bakiye ≥ 1200 | 200 | ✔ |
| API-14 | POST | `/api/accounts/000000000000/deposit` | 404 | 404 | ✔ |
| API-15 | GET | `/api/accounts/000000000000` | 404 | 200 (H-13) | ✘ |
| API-16 | POST | `/api/accounts/{no}/deposit` (tutar 0) | 400 | 200 (H-01) | ✘ |

Aynı koleksiyon canlı serviste (`BIL002-Canli`) de çalıştırıldı: 28 kontrolün 23'ü geçti, 5'i başarısız oldu. Başarısızlıklar: API-09 (3 kontrol; `/summary` uç noktası yalnızca bizim TDD kodumuzda vardır, sunucu özgün kodu çalıştırır, bu bir hata değildir), API-15 (H-13) ve API-16 (H-01).

![Postman canlı çalıştırma özeti](img/14-postman-canli.png)

![Postman yerel çalıştırma](img/11-postman.png)

---

## 7. Performans Testi Sonuçları

Plan: `performans/bankaccount-yuk-testi.jmx`. Adres, port ve yol öneki parametreyle verilir (`-Jhost`, `-Jport`, `-Jprefix`), bu yüzden aynı plan hem yerelde hem canlı serviste çalışır. İki senaryo ardışık koşar; her senaryodan sonra bir tutarlılık kontrolü bakiyeleri okuyup beklenen değerlerle karşılaştırır.

- **Senaryo 1:** 50 eşzamanlı kullanıcı, 60 sn, ortak hesaba 100 TL yatırma ve bakiye sorgulama. Sonda bakiye = başlangıç + başarılı yatırma sayısı × 100 olmalı.
- **Senaryo 2:** 20 eşzamanlı kullanıcı, 30 sn, iki hesap arasında A→B ve B→A 1 TL transfer. Sonda A + B toplamı değişmemeli (10.000 TL).

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---------|------------------|------------------------|----------|-----------------------|--------|
| 1: Para yatırma 100 TL, ortak hesap (canlı) | 50 | 177,79 | 160 | 43,59 | 0 |
| 1: Bakiye sorgulama, ortak hesap (canlı) | 50 | 158,69 | 153 | 43,39 | 0 |
| 2: Transfer A→B 1 TL (canlı) | 20 | 159,87 | 142 | 20,01 | 1,66 |
| 2: Transfer B→A 1 TL (canlı) | 20 | 132,78 | 142,30 | 38,44 | 1,32 |
| **Toplam, canlı servis** | 50 + 20 | **163,36** | **153** | **66,15** | **0,36** |
| Toplam, yerel (ön deneme) | 50 + 20 | 6 | – | 193,6 | 1,82 |

Canlı serviste ek ölçümler: medyan 129 ms, 95. yüzdelik 179 ms, 99. yüzdelik 521 ms, en uzun yanıt 60.675 ms. Toplam 9.761 istek; 35 hata (34 × HTTP 500, hepsi transfer; 1 × tutarlılık doğrulaması).

![JMeter özet tablosu](img/12-jmeter-summary.png)

![Yanıt süreleri grafiği](img/13-jmeter-graph.png)

![Hata dağılımı](img/13b-jmeter-errors.png)

### 7.1 Yorum

- **Hız:** Canlı serviste yanıtların %90'ı 153 ms altında. Yerelde ortalama 6 ms olmasına karşın canlıda 163 ms görülmesi ağ gecikmesinden kaynaklanıyor (en kısa yanıt bile yaklaşık 110 ms). Uygulama 50 eşzamanlı kullanıcıda yavaşlamadı.
- **Darboğaz:** Bazı tekil isteklerde 30–60 saniyelik beklemeler görüldü. Bunlar ortak hesaba ve transferlere ait kilit/çakışma bekleyişlerine işaret ediyor.
- **Tutarlılık (asıl bulgu):**
  - Yatırma: 3.750 yatırma isteği başarılı (HTTP 200) döndü, hata vermedi; ancak ortak hesabın bakiyesi 317.600 TL çıktı, beklenen 376.000 TL. **584 yatırma (58.400 TL) sessizce kayboldu** (kayıp güncelleme, *lost update*). Bkz. H-15.
  - Transfer: A = 4.987, B = 5.012, toplam 9.999 TL (beklenen 10.000). Transferlerin bir kısmı HTTP 500 döndü ve 1 TL kayboldu. Bkz. H-14. Aynı hata yerelde de görüldü (321 HTTP 500, toplam korunmadı).
- Bu iki hata, tek kullanıcılı birim ve entegrasyon testlerinde ortaya çıkmadı; yalnızca eşzamanlı yük altında görüldü.

### 7.2 Canlı Servis Kabul / Keşif Testi

Canlı serviste (`lab.mykucukkara.com`) gereksinimlere karşı 24 istekten oluşan sistematik bir keşif koleksiyonu (`docs/postman/bankaccount-canli-kesif.postman_collection.json`) çalıştırıldı. İstekler birbirine bağlı bir senaryo olarak sıralıdır (hesap oluştur, yatır, çek, transfer, dondur, faiz, kapat). Toplam 36 kontrolün 29'u geçti, 7'si başarısız oldu. Başarısız kontrollerin tamamı daha önce kayıt altına alınmış hatalardır, yeni hata bulunmadı.

| İstek | Gereksinim | Beklenen | Gözlenen | Hata kaydı |
|-------|-----------|----------|----------|-----------|
| K-07 Sıfır tutarlı yatırma | R-2.2 | 400 | İşlem kabul edildi | H-01 |
| K-13 Aynı hesaba transfer | R-4.4 | 400 | İşlem kabul edildi | H-06 |
| K-16 Reddedilen işlemin kaydı | R-2.7 | FAILED kaydı var | FAILED kaydı yok | H-12 |
| K-20 Faiz (STANDARD, 1000) | R-8.3 | 1002,50 | Beklenen değerden farklı | H-09 |
| K-21 Tüm bakiyenin çekilmesi | R-3.4 | 200 | Reddedildi | H-08 |
| K-22 Bakiyeli hesabı kapatma | R-7.2 | 409 | Hesap kapatıldı | H-03 |
| K-23 Olmayan hesabı sorgulama | R-10.2 | 404 | 200 | H-13 |

Geçen 29 kontrol şunları doğruladı: hesap numarası üretimi ve ACTIVE durumu (R-1.5, R-1.6), geçersiz tür ve boş isim reddi (R-1.1, R-1.2), yatırma limiti (R-2.4), yatırma ve çekme sonrası bakiye (R-2.5), transfer borç/alacak ve iki SUCCESS kaydı (R-4.6, R-4.7), işlem geçmişinin sıralaması (R-9.3), dondurulmuş hesapta işlem reddi (R-2.3), olmayan hesaba yatırma için 404 (R-2.1).

**Yalnızca canlı/eşzamanlı yük altında ortaya çıkan bulgular:** H-14 (eşzamanlı transferlerde 500 ve toplamın korunmaması) ve H-15 (eşzamanlı yatırmalarda kayıp güncelleme) yalnızca JMeter yük testinde görüldü. Ardışık çalışan bu keşif koleksiyonunda görünmediler. Yukarıdaki yedi bulgu ise tek kullanıcılı ardışık istekle de yakalandı.

![Canlı keşif testi özeti](img/16-postman-kesif.png)

*Şekil: Canlı servis keşif koleksiyonu çalıştırma özeti (36 kontrol, 29 geçti, 7 başarısız).*

---

## 8. CI/CD Pipeline

Pipeline GitHub Actions ile her `push` işleminde çalışır: derleme, Checkstyle ve `mvn test -DexcludedGroups=hata`. Hatayı yakalayan testler (`@Tag("hata")`) bu adımın dışında bırakılmıştır, böylece pipeline yeşil kalır; bu testler ayrı bir adımda (`-Dgroups=hata`) çalışır ve kırmızı olması beklenir.

Bölüm 2 deposunda (Selenium + Cucumber) ayrı bir Actions iş akışı vardır; `mvn -B test` headless Chrome ile çalışır (ilk çalıştırma CI #1, commit `dcb2d2b`, yeşil).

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
| H-13 | Olmayan hesap sorgulanınca 404 yerine 200 ve boş gövde dönüyor | API / entegrasyon testi (MockMvc, Postman) | Orta |
| H-14 | Eşzamanlı transferlerde HTTP 500; iki hesabın toplam bakiyesi korunmuyor | Yük / eşzamanlılık testi (JMeter, canlı servis) | Kritik |
| H-15 | Eşzamanlı yatırmalarda kayıp güncelleme: başarılı görünen yatırmalar bakiyeye yansımıyor | Yük / eşzamanlılık testi (JMeter, canlı servis) | Kritik |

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
- İhlal edilen gereksinim: R-2.7, R-3.8, Bölüm 6, R-9.2
- Test: `AccountServiceWhiteBoxTest.deposit_reddedilenDeneme_failedKaydiOlusturulmali`
- Yeniden üretme: hesabı dondur, 100 TL yatırmayı dene, işlem geçmişini sorgula.
- Beklenen: DEPOSIT tipinde FAILED kayıt. Gerçekleşen: hiçbir kayıt oluşmadı (`record` yalnızca SUCCESS kaydeder).

**H-13 — Olmayan hesap sorgulanınca 404 yerine 200 dönüyor**
- İhlal edilen gereksinim: R-10.2 (hesap mevcut değilse 404 Not Found döner), Bölüm 7
- Testler: `AccountControllerIntegrationTest.getAccount_bulunamayan_404Donmeli`; Postman istek 15
- Yeniden üretme: `GET /api/accounts/000000000000` gönder.
- Beklenen: HTTP 404. Gerçekleşen: HTTP 200 ve boş gövde (null). Hata yalnızca HTTP katmanı test edilince görüldü; servis katmanı testleri bunu yakalamadı.
- Canlı serviste de yeniden üretildi.

**H-14 — Eşzamanlı transferlerde HTTP 500 ve bakiye tutarsızlığı**
- İhlal edilen gereksinim: G-5 (birden fazla hesabı etkileyen işlem atomiktir: ya tamamı ya hiçbiri), R-4.6 (kaynaktan düşülen tutar hedefe eklenir)
- Test: JMeter senaryo 2 (`performans/bankaccount-yuk-testi.jmx`) ve tutarlılık kontrolü (`performans/sonuclar/canli-tutarlilik.txt`)
- Yeniden üretme: A ve B hesaplarını 5000 TL ile aç; 20 eşzamanlı kullanıcıyla 30 sn boyunca A→B ve B→A 1 TL transfer yap; sonda bakiyeleri oku.
- Beklenen: A + B = 10.000 TL ve hata yok. Gerçekleşen (canlı): A = 4.987, B = 5.012, toplam 9.999; 34 transfer isteği HTTP 500 döndü. Yerelde de görüldü (321 HTTP 500, toplam korunmadı).
- Yalnızca eşzamanlı yük altında ortaya çıkar; tek kullanıcılı transfer testleri geçer.

**H-15 — Eşzamanlı yatırmalarda kayıp güncelleme (lost update)**
- İhlal edilen gereksinim: R-2.5 (yeni bakiye = eski bakiye + amount)
- Test: JMeter senaryo 1 ve tutarlılık kontrolü (`performans/sonuclar/canli-tutarlilik.txt`)
- Yeniden üretme: ortak hesabı 1000 TL ile aç; 50 eşzamanlı kullanıcıyla 60 sn boyunca 100 TL yatır.
- Beklenen: bakiye = 1000 + 100 × başarılı yatırma sayısı = 376.000 TL (3.750 başarılı yatırma). Gerçekleşen: 317.600 TL; fark 58.400 TL (584 yatırma). Tüm yatırmalar HTTP 200 döndü, yani sunucu hata bildirmeden parayı kaybetti.
- Yalnızca eşzamanlı yük altında ve canlı serviste görüldü.

![Hata yakalayan testler: tam çalıştırma sonucu](img/03-mvn-test-all.png)

---

## 10. Sonuç ve Değerlendirme

Bu çalışmada BankAccount API'si kara kutu (EP, BVA, karar tablosu, durum geçişi), beyaz kutu, TDD, BDD, API (MockMvc ve Postman) ve yük/eşzamanlılık (JMeter, canlı servis) teknikleriyle test edildi; toplam 15 hata bulundu (H-01…H-15). Beyaz kutu testleriyle `service` paketinde dal kapsama %83'ten %100'e çıkarıldı. Kaynak kodda hata düzeltilmedi; hatalar `@Tag("hata")` / `@hata` ile işaretlenen testlerle kanıtlandı. Bölüm 2'de Selenium ve Cucumber ile web arayüzü testleri yazıldı (Bölüm 11).

**Hangi teknik hangi tür hatayı buldu?**
- EP: geçersiz girdi ve durumların kabul edilmesi (H-01, H-02, H-07, H-09).
- BVA: sınır değer hataları (H-01 sıfır tutar, H-08 tam bakiye çekimi, H-10 PREMIUM limit sınırı).
- Karar tablosu: transfer koşul kombinasyonları (H-05 dondurulmuş hedef, H-06 aynı hesap).
- Durum geçişi: yasak geçişlere izin verilmesi (H-03, H-04).
- Beyaz kutu: kaynak kodu okumadan görülemeyen hatalar (H-11, H-12) ve operatör hatası (H-10, `>=`).
- API testi (MockMvc, Postman): HTTP durum kodu eşlemesi (H-13).
- Yük/eşzamanlılık testi (JMeter, canlı servis): eşzamanlılık hataları (H-14 transfer atomikliği, H-15 kayıp güncelleme).
- TDD ve BDD: yeni hata bulmadı; TDD yeni özelliğin kontrollü geliştirilmesini sağladı, BDD mevcut hataları iş diliyle yeniden doğruladı.

**Yalnızca belirli bir teknikle bulunabilen hatalar:**
- **H-14 ve H-15** yalnızca eşzamanlı yük altında görüldü. Tek kullanıcılı birim, entegrasyon, BDD ve Postman testlerinin hepsi bu işlemleri doğru buldu; hata ancak 50 eşzamanlı kullanıcı aynı hesaba yazınca ortaya çıktı. En kritik bulgu H-15'tir: sunucu HTTP 200 döndürdüğü halde 584 yatırma (58.400 TL) bakiyeye yansımadı; bunu yalnızca sonda bakiyeyi beklenen değerle karşılaştıran tutarlılık kontrolü yakaladı.
- **H-11** (günlük limitin sıfırlanmaması) kara kutu testleriyle bulunamadı; bir gün beklemek mümkün olmadığından testin başlangıç verisini (dünkü işlem kaydı) doğrudan eklemek gerekti ve bu ancak `TransactionService` kaynak kodu incelenince fark edildi. H-12 de yalnızca `record` metodunun her zaman SUCCESS yazdığı görülünce yakalandı (canlı keşif testinde K-16 ile de doğrulandı).
- **H-13** servis katmanı testlerinde görülmedi; yalnızca HTTP katmanı test edilince (MockMvc, Postman) ortaya çıktı.

**Projeye yeniden başlasam:**
- Beyaz kutu incelemesine daha erken, özellikle `TransactionService` ile başlardım.
- Eşzamanlılık ve canlı servis testlerini projenin sonuna bırakmayıp ilk günlerde çalıştırırdım; en ağır hatalar (H-14, H-15) en geç bulunan hatalar oldu.
- Her gereksinim kuralı için (R-x.y) test eşleşmesi içeren bir izlenebilirlik tablosu tutardım.
- Hata testlerini baştan `@Tag("hata")` ile ayırarak yazardım.

---

## 11. Bölüm 2: Selenium + Cucumber Arayüz Testleri

**Depo:** https://github.com/AnelRamazan/bil002-selenium-24010903158 (herkese açık).
**Test edilen site:** https://www.saucedemo.com/ (eğitim amaçlı demo e-ticaret sitesi). Siteye yalnızca birkaç senaryo kadar hafif istek gönderilir.

| Gereksinim | Karşılığı |
|---|---|
| ≥ 2 feature, ≥ 6 senaryo (pozitif + negatif) | 3 feature (`giris`, `sepet`, `odeme`), 11 senaryo tanımı; pozitif ve negatif senaryolar var |
| Scenario Outline + Examples | 3 adet: giriş doğrulama (3 örnek), sepete ürün ekleme (3 örnek), eksik ödeme bilgisi (3 örnek) |
| Page Object Model (≥ 2 sayfa sınıfı) | 4 sayfa sınıfı: `LoginPage`, `ProductsPage`, `CartPage`, `CheckoutPage` (+ `BasePage`); `By` lokatörleri yalnızca sayfa sınıflarında, adım sınıflarında ham lokatör yok |
| Açık bekleme, `Thread.sleep` yok | Tüm beklemeler `WebDriverWait` ile (`BasePage`); örtük bekleme kapalı |
| Her senaryoda anlamlı doğrulama | `Then` adımlarında `assertEquals` / `assertTrue` (sayfa başlığı, hata metni, sepet sayacı, onay mesajı) |
| `mvn test` ve README | `mvn test` çalışıyor; README kurulum, komutlar ve yapıyı anlatıyor |
| CI'da headless | Chrome varsayılan olarak headless; GitHub Actions iş akışı `mvn -B test` çalıştırır |

**Sonuç:** 17 senaryo çalıştırması (Scenario Outline örnekleri dahil), 0 başarısız, 0 hata, yaklaşık 78 sn. GitHub Actions'ta da yeşil (CI #1, commit `dcb2d2b`).

**Kararlılık notu:** İlk çalıştırmada sepet sayfasında ürün adı okunurken `StaleElementReferenceException` oluştu (sayfa yeniden çizilirken eleman bayatladı). Okuma, açık bekleme içinde elemanı yeniden bularak tekrar denenecek şekilde düzeltildi.

![Selenium test sonucu](img/15-selenium.png)