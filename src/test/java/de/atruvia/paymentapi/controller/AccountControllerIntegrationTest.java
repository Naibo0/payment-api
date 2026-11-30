package de.atruvia.paymentapi.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
public class AccountControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup(){
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void fullPaymentFlow_shouldCreateAccountDebitAndReturnTransactions() throws Exception{
        //Konto anlegen -> 201 Created
        String createJson = """
        {"ownerName": "API Integration User", "initialBalanceCents": 10000}
        """;

        String responseBody = mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerName").value("API Integration User"))
                .andExpect(jsonPath("$.balanceCents").value(10000))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long accountId = Long.parseLong(
                responseBody.replaceAll(".*\"id\":(\\d+).*", "$1")
        );

        //Zahlung abbuchen -> 200 OK
        String paymentJson = """
                {"amountCents": 3500, "reference": "Bahnticket"}
                """;

        mockMvc.perform(post("/api/v1/accounts/" + accountId + "/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(paymentJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amountCents").value(-3500))
                .andExpect(jsonPath("$.remainingBalanceCents").value(6500));

        //Kontoauszug mit Pagination abrufen -> 200 OK
        mockMvc.perform(get("/api/v1/accounts/" + accountId + "/transactions?page=0&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].reference").value("Bahnticket"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void createAccount_shouldReturn400_whenBalanceNegative() throws Exception{
        String invalidJson = """
                {"ownerName": "Fehler Test", "initialBalanceCents": -50}
                """;

        mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
