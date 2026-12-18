package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import tr.edu.sakarya.bil002.service.AccountService;

/** TransactionController entegrasyon testleri: transfer ve işlem geçmişi endpoint'leri. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class TransactionControllerIntegrationTest {

    private static final String YOK = "000000000000";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    private String yeniHesap(double bakiye) {
        return accountService.createAccount("API Müşterisi", "STANDARD", bakiye).getAccountNumber();
    }

    private String transferJson(String kaynak, String hedef, double tutar) {
        return "{\"fromAccount\": \"" + kaynak + "\", \"toAccount\": \"" + hedef
                + "\", \"amount\": " + tutar + "}";
    }

    @Test
    void transfer_gecerliIstek_200Donmeli() throws Exception {
        String kaynak = yeniHesap(1000.0);
        String hedef = yeniHesap(200.0);
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson(kaynak, hedef, 100.0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fromAccount").value(kaynak))
                .andExpect(jsonPath("$.amount").value(100.0));
    }

    @Test
    void transfer_yetersizBakiye_422Donmeli() throws Exception {
        String kaynak = yeniHesap(1000.0);
        String hedef = yeniHesap(200.0);
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson(kaynak, hedef, 1500.0)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void transfer_olmayanKaynakHesap_404Donmeli() throws Exception {
        String hedef = yeniHesap(200.0);
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson(YOK, hedef, 100.0)))
                .andExpect(status().isNotFound());
    }

    @Test
    @Tag("hata")
    void transfer_hedefDondurulmus_409Donmeli() throws Exception {
        String kaynak = yeniHesap(1000.0);
        String hedef = yeniHesap(200.0);
        accountService.freezeAccount(hedef);
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson(kaynak, hedef, 100.0)))
                .andExpect(status().isConflict());
    }

    @Test
    void getHistory_islemSonrasi_200Donmeli() throws Exception {
        String no = yeniHesap(1000.0);
        accountService.withdraw(no, 100.0);
        mockMvc.perform(get("/api/transactions/" + no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("WITHDRAWAL"));
    }

    @Test
    void getHistory_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/transactions/" + YOK))
                .andExpect(status().isNotFound());
    }
}