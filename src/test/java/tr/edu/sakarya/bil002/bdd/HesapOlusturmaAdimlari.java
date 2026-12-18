package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/** hesap_olusturma.feature için adım tanımları. */
public class HesapOlusturmaAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Account ikinciHesap;
    private Exception hata;

    @When("{string} adına {word} tipinde ve {int} TL bakiyeli hesap açılmak istenir")
    public void hesapAcilir(String ad, String tip, int bakiye) {
        try {
            hesap = accountService.createAccount(ad, tip, (double) bakiye);
        } catch (Exception e) {
            hata = e;
        }
    }

    @When("aynı müşteri için iki hesap açılır")
    public void ikiHesapAcilir() {
        hesap = accountService.createAccount("Çift Hesap Müşterisi", "STANDARD", 100.0);
        ikinciHesap = accountService.createAccount("Çift Hesap Müşterisi", "STANDARD", 100.0);
    }

    @Then("hesap açılmış olmalı")
    public void hesapAcilmis() {
        assertNull(hata, "Hesap açılmalıydı ama hata alındı: " + hata);
        assertNotNull(hesap);
        assertNotNull(accountService.getAccount(hesap.getAccountNumber()));
    }

    @Then("hesabın bakiyesi {int} TL olmalı")
    public void hesapBakiyesi(int beklenen) {
        double gercek = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        assertEquals(beklenen, gercek, 0.001);
    }

    @Then("iki hesabın numarası farklı olmalı")
    public void numaralarFarkli() {
        assertNotEquals(hesap.getAccountNumber(), ikinciHesap.getAccountNumber());
    }

    @Then("hesap açılması reddedilmiş olmalı")
    public void acilmaReddedilmis() {
        assertNotNull(hata, "Hesap açılmasının reddedilmesi bekleniyordu ama açıldı");
    }
}
