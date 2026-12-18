Feature: Hesap Durumu Yönetimi
  Banka çalışanı hesapları dondurabilir, açabilir ve kapatabilir

  Scenario: Aktif hesabı dondurma
    Given durum işlemi için bakiyesi 500 TL olan aktif bir hesap var
    When hesap dondurulmak istenir
    Then hesap durumu "FROZEN" olmalı

  Scenario: Dondurulmuş hesabı tekrar aktifleştirme
    Given durum işlemi için bakiyesi 500 TL olan dondurulmuş bir hesap var
    When hesap tekrar aktifleştirilmek istenir
    Then hesap durumu "ACTIVE" olmalı

  Scenario: Bakiyesi sıfır olan hesabı kapatma
    Given durum işlemi için bakiyesi 0 TL olan aktif bir hesap var
    When hesap kapatılmak istenir
    Then hesap durumu "CLOSED" olmalı

  @hata
  Scenario: Bakiyesi olan hesabı kapatma
    Given durum işlemi için bakiyesi 500 TL olan aktif bir hesap var
    When hesap kapatılmak istenir
    Then durum değişikliği reddedilmiş olmalı
    And hesap durumu "ACTIVE" olmalı

  @hata
  Scenario: Zaten dondurulmuş hesabı tekrar dondurma
    Given durum işlemi için bakiyesi 500 TL olan dondurulmuş bir hesap var
    When hesap dondurulmak istenir
    Then durum değişikliği reddedilmiş olmalı