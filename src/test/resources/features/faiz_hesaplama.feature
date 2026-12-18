Feature: Aylık Faiz Hesaplama
  STANDARD hesaplara yüzde 3, PREMIUM hesaplara yüzde 5 yıllık faiz uygulanır

  Scenario Outline: Aylık faiz sonrası bakiye
    Given <tip> tipinde ve bakiyesi <bakiye> TL olan bir hesap var
    When hesaba aylık faiz uygulanır
    Then hesap bakiyesi <beklenen> TL olmalı

    Examples: Kuruşsuz sonuç veren tutarlar
      | tip      | bakiye | beklenen |
      | STANDARD | 12000  | 12030    |
      | PREMIUM  | 12000  | 12050    |

    @hata
    Examples: Kuruşlu sonuç veren tutarlar
      | tip      | bakiye | beklenen |
      | STANDARD | 1000   | 1002.50  |
      | PREMIUM  | 1000   | 1004.17  |