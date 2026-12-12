package tr.edu.sakarya.bil002.blackbox;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Kara kutu testleri: yalnızca docs/GEREKSINIMLER.md belgesine bakarak yazılmalıdır.
 * Kaynak kodu okumadan, girdi/çıktı davranışını test edin.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    @Autowired
    private AccountService accountService;

    // ===================== EP TESTLERİ — Denklik Sınıfı Bölümleme =====================

    @Test
    void deposit_gecerliMiktar_basarili() {
        Account account = accountService.createAccount("Test User", "STANDARD", 1000.0);

        Account result = accountService.deposit(account.getAccountNumber(), 500.0);

        assertEquals(1500.0, result.getBalance(), 0.001);
    }

    @Test
    @Tag("hata")
    void deposit_sifirMiktar_reddedilmeli() {
        Account account = accountService.createAccount("Test User", "STANDARD", 1000.0);

        assertThrows(IllegalArgumentException.class, () ->
            accountService.deposit(account.getAccountNumber(), 0.0));

        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        Account account = accountService.createAccount("Test User", "STANDARD", 1000.0);

        assertThrows(IllegalArgumentException.class, ()->
                accountService.deposit(account.getAccountNumber(), -100.0));

        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        Account account = accountService.createAccount("Test User", "STANDARD", 1000.0);
       accountService.freezeAccount(account.getAccountNumber());

        assertThrows (InvalidAccountStateException.class, ()->
                accountService.deposit(account.getAccountNumber(), 500.0));
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        Account account = accountService.createAccount("Test User", "STANDARD", 0.0);
        accountService.closeAccount(account.getAccountNumber());

        assertThrows (InvalidAccountStateException.class, ()->
                accountService.deposit(account.getAccountNumber(), 500.0));
        assertEquals(0.0, account.getBalance(), 0.001);
    }

    // ===================== BVA TESTLERİ — Sınır Değer Analizi =====================

    @Test
    @Tag("hata")
    void deposit_sifirTL_sinirDegeri() {
        Account account = accountService.createAccount("Test User", "STANDARD", 1000.0);

        assertThrows(IllegalArgumentException.class, () ->
                accountService.deposit(account.getAccountNumber(), 0.0));

        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        Account account = accountService.createAccount("Test User", "STANDARD",1000.0);
        Account result = accountService.deposit(account.getAccountNumber(),0.01);

        assertEquals(1000.01, result.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        Account account = accountService.createAccount("Test User", "STANDARD",1000.0);
        Account result = accountService.deposit(account.getAccountNumber(),10000.0);

        assertEquals(11000.0, result.getBalance(), 0.001);
    }

    @Test
    @Tag("hata")
    void deposit_standartMaksimumuAsan_10001TL() {
        Account account = accountService.createAccount("Test User", "STANDARD", 1000.0);

        assertThrows (IllegalArgumentException.class, () ->
                accountService.deposit(account.getAccountNumber(), 10001.0));
        assertEquals (1000.0, account.getBalance(), 0.001);
    }

    @Test
    void withdraw_tamBakiye_cekilebilmeli() {
        Account account = accountService.createAccount ("Test user", "STANDARD", 1000.0);

        Account result = accountService.withdraw(account.getAccountNumber(), 1000.0);

        assertEquals(0.0, result.getBalance(), 0.001);

    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        Account account = accountService.createAccount("Test user", "STANDARD", 1000.0);

        assertThrows(InsufficientBalanceException.class, () ->
                accountService.withdraw(account.getAccountNumber(), 1000.01));
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // ===================== DURUM GEÇİŞ TESTLERİ =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        // TODO
    }

    @Test
    void hesap_donduruldutanAktife() {
        // TODO
    }

    @Test
    void hesap_aktiftenKapali() {
        // TODO
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        // TODO
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        // TODO
    }

    // ===================== KARAR TABLOSU — Transfer kuralları =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        // TODO
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        // TODO
    }

    @Test
    void transfer_hedefDondurulmus_reddedilmeli() {
        // TODO
    }

    @Test
    void transfer_ayniHesap_reddedilmeli() {
        // TODO
    }
}
