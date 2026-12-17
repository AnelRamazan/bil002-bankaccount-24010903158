package tr.edu.sakarya.bil002.blackbox;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;
import static org.junit.jupiter.api.Assertions.*;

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

        Account guncel = accountService.getAccount(account.getAccountNumber());
        assertEquals(1000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        Account account = accountService.createAccount("Test User", "STANDARD", 1000.0);

        assertThrows(IllegalArgumentException.class, ()->
                accountService.deposit(account.getAccountNumber(), -100.0));

        Account guncel = accountService.getAccount(account.getAccountNumber());
        assertEquals(1000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        Account account = accountService.createAccount("Test User", "STANDARD", 1000.0);
       accountService.freezeAccount(account.getAccountNumber());

        assertThrows (InvalidAccountStateException.class, ()->
                accountService.deposit(account.getAccountNumber(), 500.0));
        Account guncel = accountService.getAccount(account.getAccountNumber());
        assertEquals(1000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        Account account = accountService.createAccount("Test User", "STANDARD", 0.0);
        accountService.closeAccount(account.getAccountNumber());

        assertThrows (InvalidAccountStateException.class, ()->
                accountService.deposit(account.getAccountNumber(), 500.0));
        Account guncel = accountService.getAccount(account.getAccountNumber());
        assertEquals(0.0, guncel.getBalance(), 0.001);
    }

    @Test
    @Tag("hata")
    void createAccount_negatifBakiye_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,() ->
                accountService.createAccount("Test User", "STANDARD", -1000.0));

    }

    @Test
    void createAccount_gecersizHesapTuru_reddedilmeli(){
        assertThrows(IllegalArgumentException.class, () ->
                accountService.createAccount("Test User", "abc", 1000.0));
    }

    @Test
    void createAccount_bosIsim_reddedilmeli () {
        assertThrows(IllegalArgumentException.class, () ->
                accountService.createAccount("", "STANDARD", 1000.0));
    }


    // ===================== BVA TESTLERİ — Sınır Değer Analizi =====================

    @Test
    @Tag("hata")
    void deposit_sifirTL_sinirDegeri() {
        Account account = accountService.createAccount("Test User", "STANDARD", 1000.0);

        assertThrows(IllegalArgumentException.class, () ->
                accountService.deposit(account.getAccountNumber(), 0.0));

        Account guncel = accountService.getAccount(account.getAccountNumber());
        assertEquals(1000.0, guncel.getBalance(), 0.001);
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
    void deposit_standartMaksimumuAsan_10001TL() {
        Account account = accountService.createAccount("Test User", "STANDARD", 1000.0);

        assertThrows (LimitExceededException.class, () ->
                accountService.deposit(account.getAccountNumber(), 10000.01));
        Account guncel = accountService.getAccount(account.getAccountNumber());
        assertEquals(1000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void deposit_premiumMaksimumuAsan_50000_01TL () {
        Account account = accountService.createAccount("Test User", "PREMIUM", 1000.0);

        assertThrows (LimitExceededException.class, () ->
                accountService.deposit(account.getAccountNumber(), 50000.01));
        Account guncel = accountService.getAccount(account.getAccountNumber());
        assertEquals(1000.0, guncel.getBalance(), 0.001);
    }

    @Test
    @Tag("hata")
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
        Account guncel = accountService.getAccount(account.getAccountNumber());
        assertEquals(1000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void withdraw_standartGunlukLimitAsan_reddedilmeli(){
        Account account = accountService.createAccount("Test user", "STANDARD", 6000.0);

        assertThrows(LimitExceededException.class, () ->
                accountService.withdraw(account.getAccountNumber(), 5000.01));
        Account guncel = accountService.getAccount(account.getAccountNumber());
        assertEquals(6000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void withdraw_premiumGunlukLimitAsan_reddedilmeli(){
        Account account = accountService.createAccount("Test user", "PREMIUM", 40000.0);

        assertThrows(LimitExceededException.class, () ->
                accountService.withdraw(account.getAccountNumber(), 20000.01));
        Account guncel = accountService.getAccount(account.getAccountNumber());
        assertEquals(40000.0, guncel.getBalance(), 0.001);
    }
    // ===================== DURUM GEÇİŞ TESTLERİ =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        Account account= accountService.createAccount("Test user", "STANDARD", 1000.0);

        Account frozenaccount = accountService.freezeAccount(account.getAccountNumber());
        assertEquals(AccountStatus.FROZEN, frozenaccount.getStatus());
    }

    @Test
    void hesap_donduruldutanAktife() {
        Account account= accountService.createAccount("Test user", "STANDARD", 1000.0);

        Account frozenaccount = accountService.freezeAccount(account.getAccountNumber());
        frozenaccount = accountService.unfreezeAccount(frozenaccount.getAccountNumber());
        assertEquals(AccountStatus.ACTIVE, frozenaccount.getStatus());
    }

    @Test
    @Tag("hata")
    void hesap_aktiftenKapali() {
        Account account= accountService.createAccount("Test user", "STANDARD", 1000.0);
        assertThrows(InvalidAccountStateException.class, () ->
                accountService.closeAccount(account.getAccountNumber()));
        assertEquals(AccountStatus.ACTIVE,
                accountService.getAccount(account.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        Account account= accountService.createAccount("Test user", "STANDARD", 0.0);
        Account closedaccount = accountService.closeAccount(account.getAccountNumber());
        assertThrows(InvalidAccountStateException.class, () ->
                accountService.unfreezeAccount(closedaccount.getAccountNumber()));
        assertEquals(AccountStatus.CLOSED,
                accountService.getAccount(account.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        Account account= accountService.createAccount("Test user", "STANDARD", 0.0);
        Account frozenaccount = accountService.freezeAccount(account.getAccountNumber());
        Account closedaccount = accountService.closeAccount(frozenaccount.getAccountNumber());
        assertEquals(AccountStatus.CLOSED, closedaccount.getStatus());
    }

    @Test
    @Tag("hata")
     void hesap_dondurulmusHesapKapatma_bakiyeSifirdegilse() {
        Account account= accountService.createAccount("Test user", "STANDARD", 1000.0);
        Account frozenaccount = accountService.freezeAccount(account.getAccountNumber());
        assertThrows(InvalidAccountStateException.class, () ->
                accountService.closeAccount(frozenaccount.getAccountNumber()));
        assertEquals(AccountStatus.FROZEN,
                accountService.getAccount(account.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_aktifUnfreeze_reddedilmeli() {
        Account account = accountService.createAccount("Test user", "STANDARD", 1000.0);

        assertThrows(InvalidAccountStateException.class, () ->
                accountService.unfreezeAccount(account.getAccountNumber()));

        assertEquals(AccountStatus.ACTIVE,
                accountService.getAccount(account.getAccountNumber()).getStatus());
    }

    @Test
    @Tag("hata")
    void hesap_dondurulmusFreeze_reddedilmeli() {
        Account account = accountService.createAccount("Test user", "STANDARD", 1000.0);
        accountService.freezeAccount(account.getAccountNumber());

        assertThrows(InvalidAccountStateException.class, () ->
                accountService.freezeAccount(account.getAccountNumber()));

        assertEquals(AccountStatus.FROZEN,
                accountService.getAccount(account.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_kapaliFreeze_reddedilmeli() {
        Account account = accountService.createAccount("Test user", "STANDARD", 0.0);
        accountService.closeAccount(account.getAccountNumber());

        assertThrows(InvalidAccountStateException.class, () ->
                accountService.freezeAccount(account.getAccountNumber()));

        assertEquals(AccountStatus.CLOSED,
                accountService.getAccount(account.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_kapaliTekrarKapatilamaz() {
        Account account = accountService.createAccount("Test user", "STANDARD", 0.0);
        accountService.closeAccount(account.getAccountNumber());

        assertThrows(InvalidAccountStateException.class, () ->
                accountService.closeAccount(account.getAccountNumber()));

        assertEquals(AccountStatus.CLOSED,
                accountService.getAccount(account.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_aktiftenKapali_bakiyeSifirsa() {
        Account account = accountService.createAccount("Test user", "STANDARD", 0.0);

        Account closed = accountService.closeAccount(account.getAccountNumber());

        assertEquals(AccountStatus.CLOSED, closed.getStatus());
    }


    // ===================== KARAR TABLOSU — Transfer kuralları =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        Account sourceAccount = accountService.createAccount("Test user", "STANDARD", 1000.0);
        Account targetAccount = accountService.createAccount("Test user", "STANDARD", 2000.0);

        accountService.transfer(sourceAccount.getAccountNumber(), targetAccount.getAccountNumber(), 500.0);

        Account updatedSource = accountService.getAccount(sourceAccount.getAccountNumber());
        Account updatedTarget = accountService.getAccount(targetAccount.getAccountNumber());
        assertEquals(2500.0, updatedTarget.getBalance(), 0.001);
        assertEquals(500.0, updatedSource.getBalance(), 0.001);
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        Account sourceAccount = accountService.createAccount("Test user", "STANDARD", 1000.0);
        Account targetAccount = accountService.createAccount("Test user", "STANDARD", 2000.0);

        accountService.freezeAccount(sourceAccount.getAccountNumber());

        assertThrows(InvalidAccountStateException.class, () ->
                accountService.transfer(sourceAccount.getAccountNumber(), targetAccount.getAccountNumber(), 500.0));

        Account updatedSource = accountService.getAccount(sourceAccount.getAccountNumber());
        Account updatedTarget = accountService.getAccount(targetAccount.getAccountNumber());

        assertEquals(2000.0, updatedTarget.getBalance(), 0.001);
        assertEquals(1000.0, updatedSource.getBalance(), 0.001);
    }

    @Test
    @Tag("hata")
    void transfer_hedefDondurulmus_reddedilmeli() {
        Account sourceAccount = accountService.createAccount("Test user", "STANDARD", 1000.0);
        Account targetAccount = accountService.createAccount("Test user", "STANDARD", 2000.0);

        accountService.freezeAccount(targetAccount.getAccountNumber());

        assertThrows(InvalidAccountStateException.class, () ->
                accountService.transfer(sourceAccount.getAccountNumber(), targetAccount.getAccountNumber(), 500.0));

        Account updatedSource = accountService.getAccount(sourceAccount.getAccountNumber());
        Account updatedTarget = accountService.getAccount(targetAccount.getAccountNumber());

        assertEquals(2000.0, updatedTarget.getBalance(), 0.001);
        assertEquals(1000.0, updatedSource.getBalance(), 0.001);
    }

    @Test
    @Tag("hata")
    void transfer_ayniHesap_reddedilmeli() {
        Account sourceAccount = accountService.createAccount("Test user", "STANDARD", 1000.0);

        assertThrows(IllegalArgumentException.class, () ->
                accountService.transfer(sourceAccount.getAccountNumber(), sourceAccount.getAccountNumber(), 500.0));

        Account updatedSource = accountService.getAccount(sourceAccount.getAccountNumber());

        assertEquals(1000.0, updatedSource.getBalance(), 0.001);
    }

    @Test
    @Tag("hata")
    void withdraw_dondurulmusHesap_reddedilmeli() {
        Account account = accountService.createAccount("Test user", "STANDARD", 1000.0);

        accountService.freezeAccount(account.getAccountNumber());

        assertThrows(InvalidAccountStateException.class, () ->
                accountService.withdraw(account.getAccountNumber(), 100.0));

        Account updatedAccount = accountService.getAccount(account.getAccountNumber());

        assertEquals(1000.0, updatedAccount.getBalance(), 0.001);
        assertEquals(AccountStatus.FROZEN, updatedAccount.getStatus());
    }

    @Test
    void calculateInterest_premiumHesap_dogruHesaplanmali() {
        Account account = accountService.createAccount("Test user", "PREMIUM", 12000.0);

        Account result = accountService.calculateInterest(account.getAccountNumber());

        assertEquals(12050.0, result.getBalance(), 0.001);
    }

    @Test
    void withdraw_standartLimitTam_5000TL_basarili() {
        Account account = accountService.createAccount("Test user", "STANDARD", 6000.0);

        Account result = accountService.withdraw(account.getAccountNumber(), 5000.0);

        assertEquals(1000.0, result.getBalance(), 0.001);
    }

    @Test
    void withdraw_gunlukLimitBirikimli_reddedilmeli() {
        Account account = accountService.createAccount("Test user", "STANDARD", 10000.0);
        accountService.withdraw(account.getAccountNumber(), 3000.0);

        assertThrows(LimitExceededException.class, () ->
                accountService.withdraw(account.getAccountNumber(), 2000.01));

        Account guncel = accountService.getAccount(account.getAccountNumber());
        assertEquals(7000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void transfer_yetersizBakiye_reddedilmeli() {
        Account source = accountService.createAccount("Test user", "STANDARD", 1000.0);
        Account target = accountService.createAccount("Test user", "STANDARD", 2000.0);

        assertThrows(InsufficientBalanceException.class, () ->
                accountService.transfer(source.getAccountNumber(), target.getAccountNumber(), 1000.01));

        assertEquals(1000.0, accountService.getAccount(source.getAccountNumber()).getBalance(), 0.001);
        assertEquals(2000.0, accountService.getAccount(target.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void transfer_tamBakiye_basarili() {
        Account source = accountService.createAccount("Test user", "STANDARD", 1000.0);
        Account target = accountService.createAccount("Test user", "STANDARD", 2000.0);

        accountService.transfer(source.getAccountNumber(), target.getAccountNumber(), 1000.0);

        assertEquals(0.0, accountService.getAccount(source.getAccountNumber()).getBalance(), 0.001);
        assertEquals(3000.0, accountService.getAccount(target.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    @Tag("hata")
    void calculateInterest_standartHesap_dogruHesaplanmali() {
        Account account = accountService.createAccount("Test user", "STANDARD", 1000.0);

        Account result = accountService.calculateInterest(account.getAccountNumber());

        assertEquals(1002.50, result.getBalance(), 0.001);
    }

    @Test
    void calculateInterest_dondurulmusHesap_reddedilmeli() {
        Account account = accountService.createAccount("Test user", "STANDARD", 1000.0);
        accountService.freezeAccount(account.getAccountNumber());

        assertThrows(InvalidAccountStateException.class, () ->
                accountService.calculateInterest(account.getAccountNumber()));
    }
}
