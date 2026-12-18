package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/** faiz_hesaplama.feature için adım tanımları. */
public class FaizAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;

    @Given("{word} tipinde ve bakiyesi {int} TL olan bir hesap var")
    public void hesapVar(String tip, int bakiye) {
        hesap = accountService.createAccount("Faiz Müşterisi", tip, (double) bakiye);
    }

    @When("hesaba aylık faiz uygulanır")
    public void faizUygulanir() {
        accountService.calculateInterest(hesap.getAccountNumber());
    }

    @Then("hesap bakiyesi {double} TL olmalı")
    public void bakiyeOlmali(double beklenen) {
        double gercek = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        assertEquals(beklenen, gercek, 0.005);
    }
}