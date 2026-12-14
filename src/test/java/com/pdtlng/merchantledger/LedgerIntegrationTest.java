package com.pdtlng.merchantledger;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LedgerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createsAccountCreditsAndDebitsTheLedger() throws Exception {
        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"merchantId":"merchant-1","accountId":"settlement","currency":"USD"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balance", is(0)));

        mockMvc.perform(post("/api/v1/ledger/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"merchantId":"merchant-1","accountId":"settlement",
                                 "externalReference":"payment-100","entryType":"CREDIT",
                                 "amount":125.50,"currency":"USD","description":"Payment captured"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount", is(125.50)));

        mockMvc.perform(post("/api/v1/ledger/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"merchantId":"merchant-1","accountId":"settlement",
                                 "externalReference":"fee-100","entryType":"DEBIT",
                                 "amount":5.25,"currency":"USD","description":"Processing fee"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/merchants/merchant-1/accounts/settlement"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(120.25)));
    }

    @Test
    void duplicateExternalReferenceIsIdempotent() throws Exception {
        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"merchantId":"merchant-2","accountId":"settlement","currency":"EUR"}
                                """))
                .andExpect(status().isCreated());

        String entry = """
                {"merchantId":"merchant-2","accountId":"settlement",
                 "externalReference":"payment-200","entryType":"CREDIT",
                 "amount":20.00,"currency":"EUR"}
                """;

        mockMvc.perform(post("/api/v1/ledger/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entry))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/ledger/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entry))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/merchants/merchant-2/accounts/settlement"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(20.0)));
    }
}
