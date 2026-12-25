package casedesk.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import casedesk.TestDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/** Sends a payment like the nightly import, with its key and without. */
@SpringBootTest(properties = "casedesk.import-key=a-key-for-these-tests-only")
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class PaymentImportTests {

    private static final String KEY = "a-key-for-these-tests-only";
    private static final String PAYMENT = """
            {"caseId": 1049, "paidOn": "2027-02-08", "amount": 80.00}""";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void startWithNoPayment() {
        jdbc.sql("DELETE FROM payment WHERE case_id = 1049").update();
    }

    @Test
    void keepsAPaymentThatComesWithTheKey() throws Exception {
        mvc.perform(post("/api/imports/payments").header("X-Import-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(PAYMENT))
                .andExpect(status().isCreated());
        assertEquals(1, saved());
    }

    @Test
    void refusesAPaymentWithoutTheKey() throws Exception {
        mvc.perform(post("/api/imports/payments").contentType(MediaType.APPLICATION_JSON).content(PAYMENT))
                .andExpect(status().isUnauthorized());
        assertEquals(0, saved());
    }

    private int saved() {
        return jdbc.sql("SELECT count(*) FROM payment WHERE case_id = 1049").query(Integer.class).single();
    }
}
