Feature: Hesap Oluşturma
  Müşteri için yeni banka hesabı açılır

  Scenario Outline: Geçerli bilgilerle hesap açma
    When "<ad>" adına <tip> tipinde ve <bakiye> TL bakiyeli hesap açılmak istenir
    Then hesap açılmış olmalı
    And hesabın bakiyesi <bakiye> TL olmalı

    Examples:
      | ad          | tip      | bakiye |
      | Ayşe Yılmaz | STANDARD | 0      |
      | Ayşe Yılmaz | STANDARD | 1000   |
      | Mehmet Kaya | PREMIUM  | 0      |
      | Mehmet Kaya | PREMIUM  | 5000   |

  Scenario: Aynı müşteri için iki hesap açma
    When aynı müşteri için iki hesap açılır
    Then iki hesabın numarası farklı olmalı

  @hata
  Scenario: Negatif başlangıç bakiyesi ile hesap açma
    When "Ali Veli" adına STANDARD tipinde ve -100 TL bakiyeli hesap açılmak istenir
    Then hesap açılması reddedilmiş olmalı