package tr.edu.sakarya.bil002.whitebox;

import java.time.LocalDateTime;

import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Beyaz kutu testleri: kaynak kodu inceleyerek dal kapsama (branch coverage) hedefleyin.
 * Her if-else dalı için en az bir test olmalı. Kapsama raporu: mvn test → target/site/jacoco/index.html
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountService accountService;

    private Account yeniHesap(String tip, double bakiye) {
        return accountService.createAccount("Beyaz Kutu", tip, bakiye);
    }

    private double bakiye(Account a) {
        return accountService.getAccount(a.getAccountNumber()).getBalance();
    }
    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        Account a = yeniHesap("STANDARD", 12000.0);
        accountService.calculateInterest(a.getAccountNumber());
        assertEquals(12030.0, bakiye(a), 0.001);
    }

    @Test
    void calculateInterest_premiumHesap_dogruFaiz() {
        Account a = yeniHesap("PREMIUM", 12000.0);
        accountService.calculateInterest(a.getAccountNumber());
        assertEquals(12050.0, bakiye(a), 0.001);
    }

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        Account a = yeniHesap("STANDARD", 10000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(a.getAccountNumber(), 5000.01));
        assertEquals(10000.0, bakiye(a), 0.001);
    }

    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        Account a = yeniHesap("PREMIUM", 30000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(a.getAccountNumber(), 20000.01));
        assertEquals(30000.0, bakiye(a), 0.001);
    }

    // ... devamı öğrenciye bırakılır

    @Test
    void createAccount_sahipNull_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount(null, "STANDARD", 100.0));
    }

    @Test
    void createAccount_baslangicBakiyesiNull_sifirOlmali() {
        Account a = accountService.createAccount("Beyaz Kutu", "STANDARD", null);
        assertEquals(0.0, a.getBalance(), 0.001);
    }

    @Test
    void getAccount_olmayanHesap_notFound() {
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getAccount("0000000000"));
    }

    @Test
    void findAccount_varOlanHesap_bulunmali() {
        Account a = yeniHesap("STANDARD", 100.0);
        Optional<Account> r = accountService.findAccount(a.getAccountNumber());
        assertTrue(r.isPresent());
    }

    @Test
    void findAccount_olmayanHesap_bosDonmeli() {
        assertFalse(accountService.findAccount("0000000000").isPresent());
    }

    @Test
    void getAllAccounts_olusturulanHesapListedeOlmali() {
        Account a = yeniHesap("STANDARD", 100.0);
        List<Account> liste = accountService.getAllAccounts();
        assertTrue(liste.stream()
                .anyMatch(x -> x.getAccountNumber().equals(a.getAccountNumber())));
    }

    @Test
    void deposit_nullTutar_reddedilmeli() {
        Account a = yeniHesap("STANDARD", 500.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(a.getAccountNumber(), null));
        assertEquals(500.0, bakiye(a), 0.001);
    }

    @Test
    void withdraw_nullTutar_reddedilmeli() {
        Account a = yeniHesap("STANDARD", 500.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(a.getAccountNumber(), null));
        assertEquals(500.0, bakiye(a), 0.001);
    }

    @Test
    void withdraw_sifirTutar_reddedilmeli() {
        Account a = yeniHesap("STANDARD", 500.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(a.getAccountNumber(), 0.0));
        assertEquals(500.0, bakiye(a), 0.001);
    }

    @Test
    void transfer_nullTutar_reddedilmeli() {
        Account a = yeniHesap("STANDARD", 500.0);
        Account b = yeniHesap("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), null));
        assertEquals(500.0, bakiye(a), 0.001);
        assertEquals(100.0, bakiye(b), 0.001);
    }

    @Test
    void transfer_sifirTutar_reddedilmeli() {
        Account a = yeniHesap("STANDARD", 500.0);
        Account b = yeniHesap("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 0.0));
        assertEquals(500.0, bakiye(a), 0.001);
        assertEquals(100.0, bakiye(b), 0.001);
    }

    @Test
    void withdraw_premiumLimitAltinda_basarili() {
        Account p = yeniHesap("PREMIUM", 30000.0);
        accountService.withdraw(p.getAccountNumber(), 1000.0);
        assertEquals(29000.0, bakiye(p), 0.001);
    }

    @Test
    @Tag("hata")
    void withdraw_premiumGunlukLimitTam_20000TL_basarili() {
        Account p = yeniHesap("PREMIUM", 30000.0);
        accountService.withdraw(p.getAccountNumber(), 20000.0);
        assertEquals(10000.0, bakiye(p), 0.001);
    }

    @Test
    @Tag("hata")
    void calculateInterest_premiumHesap_1000TL_kurusYuvarlama() {
        Account p = yeniHesap("PREMIUM", 1000.0);
        accountService.calculateInterest(p.getAccountNumber());
        assertEquals(1004.17, bakiye(p), 0.001);
    }


    @Test
    @Tag("hata")
    void withdraw_dunkuCekimlerGunlukLimiteSayilmamali() {
        Account a = yeniHesap("STANDARD", 20000.0);
        Transaction dun = new Transaction(a.getAccountNumber(), TransactionType.WITHDRAWAL,
                5000.0, 15000.0, "Dünkü çekim", TransactionStatus.SUCCESS);
        dun.setTimestamp(LocalDateTime.now().minusDays(1));
        transactionRepository.save(dun);

        accountService.withdraw(a.getAccountNumber(), 1000.0);
        assertEquals(19000.0, bakiye(a), 0.001);
    }

    @Test
    @Tag("hata")
    void deposit_reddedilenDeneme_failedKaydiOlusturulmali() {
        Account a = yeniHesap("STANDARD", 1000.0);
        accountService.freezeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(a.getAccountNumber(), 100.0));

        List<Transaction> gecmis = accountService.getTransactionHistory(a.getAccountNumber());
        assertTrue(gecmis.stream().anyMatch(t ->
                t.getType() == TransactionType.DEPOSIT && t.getStatus() == TransactionStatus.FAILED));
    }
}
