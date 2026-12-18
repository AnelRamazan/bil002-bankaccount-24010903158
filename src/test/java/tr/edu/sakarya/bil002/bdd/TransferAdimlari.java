package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/** para_transferi.feature için adım tanımları. */
public class TransferAdimlari {

    @Autowired
    private AccountService accountService;

    private Account gonderen;
    private Account alici;
    private double gonderenIlk;
    private double aliciIlk;
    private Exception hata;

    private double bakiye(Account a) {
        return accountService.getAccount(a.getAccountNumber()).getBalance();
    }

    @Given("gönderen hesapta {int} TL ve alıcı hesapta {int} TL var")
    public void ikiAktifHesap(int gonderenBakiye, int aliciBakiye) {
        gonderen = accountService.createAccount("Gönderen", "STANDARD", (double) gonderenBakiye);
        alici = accountService.createAccount("Alıcı", "STANDARD", (double) aliciBakiye);
        gonderenIlk = gonderenBakiye;
        aliciIlk = aliciBakiye;
    }

    @Given("gönderen hesapta {int} TL var ve alıcı hesap dondurulmuş")
    public void aliciDondurulmus(int gonderenBakiye) {
        gonderen = accountService.createAccount("Gönderen", "STANDARD", (double) gonderenBakiye);
        alici = accountService.createAccount("Alıcı", "STANDARD", 200.0);
        accountService.freezeAccount(alici.getAccountNumber());
        gonderenIlk = gonderenBakiye;
        aliciIlk = 200.0;
    }

    @Given("gönderen hesapta {int} TL var")
    public void sadeceGonderen(int gonderenBakiye) {
        gonderen = accountService.createAccount("Gönderen", "STANDARD", (double) gonderenBakiye);
        gonderenIlk = gonderenBakiye;
    }

    @When("gönderen hesaptan alıcı hesaba {int} TL transfer edilmek istenir")
    public void transferEdilir(int tutar) {
        try {
            accountService.transfer(gonderen.getAccountNumber(), alici.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            hata = e;
        }
    }

    @When("gönderen hesaptan kendi hesabına {int} TL transfer edilmek istenir")
    public void kendineTransfer(int tutar) {
        try {
            accountService.transfer(gonderen.getAccountNumber(), gonderen.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            hata = e;
        }
    }

    @Then("gönderen hesapta {int} TL kalmalı")
    public void gonderenKalan(int beklenen) {
        assertEquals(beklenen, bakiye(gonderen), 0.001);
    }

    @Then("alıcı hesapta {int} TL olmalı")
    public void aliciSon(int beklenen) {
        assertEquals(beklenen, bakiye(alici), 0.001);
    }

    @Then("transfer reddedilmiş olmalı")
    public void transferReddedilmis() {
        assertNotNull(hata, "Transferin reddedilmesi bekleniyordu ama başarılı oldu");
    }

    @Then("iki hesabın bakiyesi de ilk değerinde kalmalı")
    public void bakiyelerDegismemis() {
        assertEquals(gonderenIlk, bakiye(gonderen), 0.001);
        assertEquals(aliciIlk, bakiye(alici), 0.001);
    }
}