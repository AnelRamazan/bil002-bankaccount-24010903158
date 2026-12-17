package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * TDD: GET /api/accounts/{no}/summary özelliği için test.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountSummaryTddTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Test
    void summary_yatirmaVeCekimSonrasi_ozetDogruDonmeli() throws Exception {
        Account a = accountService.createAccount("Tdd Kullanici", "STANDARD", 1000.0);
        accountService.deposit(a.getAccountNumber(), 500.0);
        accountService.deposit(a.getAccountNumber(), 250.0);
        accountService.withdraw(a.getAccountNumber(), 100.0);

        mockMvc.perform(get("/api/accounts/" + a.getAccountNumber() + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(a.getAccountNumber()))
                .andExpect(jsonPath("$.totalDeposited").value(750.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(100.0))
                .andExpect(jsonPath("$.transactionCount").value(3));
    }
}