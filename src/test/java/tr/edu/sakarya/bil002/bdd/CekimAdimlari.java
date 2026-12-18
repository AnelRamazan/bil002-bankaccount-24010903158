package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/** para_cekme.feature için adım tanımları. */
public class CekimAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Exception hata;

    private double bakiye() {
        return accountService.getAccount(hesap.getAccountNumber()).getBalance();
    }

    @Given("çekim için bakiyesi {int} TL olan aktif bir hesap var")
    public void aktifHesapVar(int bakiye) {
        hesap = accountService.createAccount("Çekim Müşterisi", "STANDARD", (double) bakiye);
    }

    @Given("çekim için dondurulmuş ve bakiyesi {int} TL olan bir hesap var")
    public void dondurulmusHesapVar(int bakiye) {
        hesap = accountService.createAccount("Çekim Müşterisi", "STANDARD", (double) bakiye);
        accountService.freezeAccount(hesap.getAccountNumber());
    }

    @When("hesaptan {int} TL çekilmek istenir")
    public void cekimIstenir(int tutar) {
        try {
            accountService.withdraw(hesap.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            hata = e;
        }
    }

    @Then("çekim başarılı olmalı")
    public void cekimBasarili() {
        assertNull(hata, "Çekim başarılı olmalıydı ama hata alındı: " + hata);
    }

    @Then("çekim reddedilmiş olmalı")
    public void cekimReddedilmis() {
        assertNotNull(hata, "Çekimin reddedilmesi bekleniyordu ama başarılı oldu");
    }

    @Then("çekim sonucu {string} olmalı")
    public void cekimSonucu(String sonuc) {
        if (sonuc.equals("başarılı")) {
            assertNull(hata, "Çekim başarılı olmalıydı: " + hata);
        } else {
            assertNotNull(hata, "Çekim reddedilmeliydi");
        }
    }

    @Then("hesapta {int} TL kalmalı")
    public void hesaptaKalmali(int beklenen) {
        assertEquals(beklenen, bakiye(), 0.001);
    }

    @Then("çekim işlem geçmişinde WITHDRAWAL olarak görünmeli")
    public void gecmisteWithdrawal() {
        boolean varMi = accountService.getTransactionHistory(hesap.getAccountNumber()).stream()
                .anyMatch(t -> t.getType() == TransactionType.WITHDRAWAL);
        assertTrue(varMi, "İşlem geçmişinde WITHDRAWAL kaydı yok");
    }
}