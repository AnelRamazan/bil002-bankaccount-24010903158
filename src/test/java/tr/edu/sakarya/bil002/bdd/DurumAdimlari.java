package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/** hesap_durumu.feature için adım tanımları. */
public class DurumAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Exception hata;

    @Given("durum işlemi için bakiyesi {int} TL olan aktif bir hesap var")
    public void aktifHesap(int bakiye) {
        hesap = accountService.createAccount("Durum Müşterisi", "STANDARD", (double) bakiye);
    }

    @Given("durum işlemi için bakiyesi {int} TL olan dondurulmuş bir hesap var")
    public void dondurulmusHesap(int bakiye) {
        hesap = accountService.createAccount("Durum Müşterisi", "STANDARD", (double) bakiye);
        accountService.freezeAccount(hesap.getAccountNumber());
    }

    @When("hesap dondurulmak istenir")
    public void dondurulur() {
        try {
            accountService.freezeAccount(hesap.getAccountNumber());
        } catch (Exception e) {
            hata = e;
        }
    }

    @When("hesap tekrar aktifleştirilmek istenir")
    public void aktiflestirilir() {
        try {
            accountService.unfreezeAccount(hesap.getAccountNumber());
        } catch (Exception e) {
            hata = e;
        }
    }

    @When("hesap kapatılmak istenir")
    public void kapatilir() {
        try {
            accountService.closeAccount(hesap.getAccountNumber());
        } catch (Exception e) {
            hata = e;
        }
    }

    @Then("hesap durumu {string} olmalı")
    public void durumOlmali(String beklenen) {
        String gercek = String.valueOf(accountService.getAccount(hesap.getAccountNumber()).getStatus());
        assertEquals(beklenen, gercek);
    }

    @Then("durum değişikliği reddedilmiş olmalı")
    public void degisiklikReddedilmis() {
        assertNotNull(hata, "Durum değişikliğinin reddedilmesi bekleniyordu ama başarılı oldu");
    }
}