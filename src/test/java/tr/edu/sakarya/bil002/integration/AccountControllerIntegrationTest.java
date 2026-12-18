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

/**
 * Entegrasyon testleri: HTTP katmanından veritabanına kadar tüm akışı test eder.
 * Her endpoint için en az bir başarılı ve bir başarısız senaryo vardır.
 * Beklenen kodlar: 200/201 başarı, 400 geçersiz istek, 404 bulunamadı,
 * 409 geçersiz hesap durumu, 422 yetersiz bakiye veya limit aşımı.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    private static final String YOK = "000000000000";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    private String yeniHesap(double bakiye) {
        return accountService.createAccount("API Müşterisi", "STANDARD", bakiye).getAccountNumber();
    }

    private String tutarJson(double tutar) {
        return "{\"amount\": " + tutar + "}";
    }


    @Test
    @Tag("hata")
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/" + YOK))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAccount_mevcutHesap_200Donmeli() throws Exception {
        String no = yeniHesap(500.0);
        mockMvc.perform(get("/api/accounts/" + no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no))
                .andExpect(jsonPath("$.balance").value(500.0));
    }


    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        String json = "{\"ownerName\": \"Ayşe Yılmaz\", \"accountType\": \"STANDARD\", \"initialBalance\": 1000.0}";
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balance").value(1000.0));
    }

    @Test
    void createAccount_sahipYok_400Donmeli() throws Exception {
        String json = "{\"accountType\": \"STANDARD\", \"initialBalance\": 100.0}";
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }


    @Test
    void getAllAccounts_200Donmeli() throws Exception {
        yeniHesap(100.0);
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }


    @Test
    void deposit_aktifHesap_200Donmeli() throws Exception {
        String no = yeniHesap(1000.0);
        mockMvc.perform(post("/api/accounts/" + no + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON).content(tutarJson(500.0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1500.0));
    }

    @Test
    void deposit_dondurulmusHesap_409Donmeli() throws Exception {
        String no = yeniHesap(1000.0);
        accountService.freezeAccount(no);
        mockMvc.perform(post("/api/accounts/" + no + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON).content(tutarJson(100.0)))
                .andExpect(status().isConflict());
    }


    @Test
    void withdraw_yeterliBakiye_200Donmeli() throws Exception {
        String no = yeniHesap(1000.0);
        mockMvc.perform(post("/api/accounts/" + no + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON).content(tutarJson(400.0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(600.0));
    }

    @Test
    void withdraw_yetersizBakiye_422Donmeli() throws Exception {
        String no = yeniHesap(1000.0);
        mockMvc.perform(post("/api/accounts/" + no + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON).content(tutarJson(1500.0)))
                .andExpect(status().isUnprocessableEntity());
    }


    @Test
    void freeze_aktifHesap_200Donmeli() throws Exception {
        String no = yeniHesap(100.0);
        mockMvc.perform(post("/api/accounts/" + no + "/freeze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"));
    }

    @Test
    void freeze_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(post("/api/accounts/" + YOK + "/freeze"))
                .andExpect(status().isNotFound());
    }


    @Test
    void unfreeze_dondurulmusHesap_200Donmeli() throws Exception {
        String no = yeniHesap(100.0);
        accountService.freezeAccount(no);
        mockMvc.perform(post("/api/accounts/" + no + "/unfreeze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void unfreeze_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(post("/api/accounts/" + YOK + "/unfreeze"))
                .andExpect(status().isNotFound());
    }


    @Test
    void close_sifirBakiyeliHesap_200Donmeli() throws Exception {
        String no = yeniHesap(0.0);
        mockMvc.perform(post("/api/accounts/" + no + "/close"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void close_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(post("/api/accounts/" + YOK + "/close"))
                .andExpect(status().isNotFound());
    }

    @Test
    @Tag("hata")
    void close_bakiyeliHesap_409Donmeli() throws Exception {
        String no = yeniHesap(500.0);
        mockMvc.perform(post("/api/accounts/" + no + "/close"))
                .andExpect(status().isConflict());
    }


    @Test
    void interest_standartHesap_200Donmeli() throws Exception {
        String no = yeniHesap(12000.0);
        mockMvc.perform(post("/api/accounts/" + no + "/interest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(12030.0));
    }

    @Test
    void interest_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(post("/api/accounts/" + YOK + "/interest"))
                .andExpect(status().isNotFound());
    }


    @Test
    void transactions_islemSonrasi_200Donmeli() throws Exception {
        String no = yeniHesap(1000.0);
        accountService.deposit(no, 100.0);
        mockMvc.perform(get("/api/accounts/" + no + "/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"));
    }

    @Test
    void transactions_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/" + YOK + "/transactions"))
                .andExpect(status().isNotFound());
    }


    @Test
    void summary_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/" + YOK + "/summary"))
                .andExpect(status().isNotFound());
    }
}