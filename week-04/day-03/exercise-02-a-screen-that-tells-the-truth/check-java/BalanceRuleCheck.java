package casedesk.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.math.BigDecimal;

import casedesk.TestDatabase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/** Used by check.mjs, on a copy of the service. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class BalanceRuleCheck {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    private void send(String balance, int status, String words) throws Exception {
        var answer = mvc.perform(post("/api/cases").contentType(MediaType.APPLICATION_JSON).content(
                "{\"returnNo\": \"R-1003\", \"issue\": \"check " + balance + "\", \"balanceDue\": " + balance + "}"))
                .andReturn().getResponse();
        assertEquals(status, answer.getStatus(), balance);
        assertEquals(true, answer.getContentAsString().contains(words), answer.getContentAsString());
    }

    private void keep(String balance) {
        jdbc.sql("UPDATE tax_case SET balance_due = ? WHERE case_id = 1049").param(new BigDecimal(balance)).update();
    }

    @Test
    void serviceRefuses() throws Exception {
        send("500000.01", 400, "\"balanceDue\"");
        send("-0.01", 400, "\"balanceDue\"");
        send("9999999.00", 400, "\"balanceDue\"");
    }

    @Test
    void serviceTakes() throws Exception {
        send("0.00", 201, "caseId");
        send("500000.00", 201, "caseId");
    }

    @Test
    void databaseRefuses() {
        for (String balance : new String[] {"500000.01", "-0.01"}) {
            assertThrows(DataIntegrityViolationException.class, () -> keep(balance), balance);
        }
    }

    @Test
    void databaseTakes() {
        keep("0.00");
        keep("500000.00");
    }
}
