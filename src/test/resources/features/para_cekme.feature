Feature: Para Çekme İşlemi
  Müşteri hesabından para çekmek istiyor

  Scenario: Yeterli bakiye varken para çekme
    Given çekim için bakiyesi 1000 TL olan aktif bir hesap var
    When hesaptan 400 TL çekilmek istenir
    Then çekim başarılı olmalı
    And hesapta 600 TL kalmalı
    And çekim işlem geçmişinde WITHDRAWAL olarak görünmeli

  Scenario: Yetersiz bakiye ile para çekme
    Given çekim için bakiyesi 1000 TL olan aktif bir hesap var
    When hesaptan 1500 TL çekilmek istenir
    Then çekim reddedilmiş olmalı
    And hesapta 1000 TL kalmalı

  @hata
  Scenario: Hesaptaki tüm bakiyeyi çekme
    Given çekim için bakiyesi 1000 TL olan aktif bir hesap var
    When hesaptan 1000 TL çekilmek istenir
    Then çekim başarılı olmalı
    And hesapta 0 TL kalmalı

  @hata
  Scenario: Dondurulmuş hesaptan para çekme
    Given çekim için dondurulmuş ve bakiyesi 500 TL olan bir hesap var
    When hesaptan 100 TL çekilmek istenir
    Then çekim reddedilmiş olmalı
    And hesapta 500 TL kalmalı

  Scenario Outline: Standart hesap günlük çekim limiti sınır değerleri
    Given çekim için bakiyesi 10000 TL olan aktif bir hesap var
    When hesaptan <tutar> TL çekilmek istenir
    Then çekim sonucu "<sonuc>" olmalı

    Examples:
      | tutar | sonuc     |
      | 100   | başarılı  |
      | 4999  | başarılı  |
      | 5000  | başarılı  |
      | 5001  | reddedilmiş |