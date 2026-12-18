Feature: Hesaplar Arası Para Transferi
  Müşteri bir hesabından başka bir hesaba para aktarmak istiyor

  Scenario Outline: Yeterli bakiye ile transfer
    Given gönderen hesapta 1000 TL ve alıcı hesapta 200 TL var
    When gönderen hesaptan alıcı hesaba <tutar> TL transfer edilmek istenir
    Then gönderen hesapta <kalan> TL kalmalı
    And alıcı hesapta <hedefSon> TL olmalı

    Examples:
      | tutar | kalan | hedefSon |
      | 100   | 900   | 300      |
      | 500   | 500   | 700      |

  Scenario: Yetersiz bakiye ile transfer
    Given gönderen hesapta 1000 TL ve alıcı hesapta 200 TL var
    When gönderen hesaptan alıcı hesaba 1500 TL transfer edilmek istenir
    Then transfer reddedilmiş olmalı
    And iki hesabın bakiyesi de ilk değerinde kalmalı

  @hata
  Scenario: Dondurulmuş hesaba transfer
    Given gönderen hesapta 1000 TL var ve alıcı hesap dondurulmuş
    When gönderen hesaptan alıcı hesaba 100 TL transfer edilmek istenir
    Then transfer reddedilmiş olmalı
    And iki hesabın bakiyesi de ilk değerinde kalmalı

  @hata
  Scenario: Aynı hesaba transfer
    Given gönderen hesapta 1000 TL var
    When gönderen hesaptan kendi hesabına 100 TL transfer edilmek istenir
    Then transfer reddedilmiş olmalı
    And gönderen hesapta 1000 TL kalmalı