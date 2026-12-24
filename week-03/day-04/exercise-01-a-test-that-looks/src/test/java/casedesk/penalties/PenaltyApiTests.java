package casedesk.penalties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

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

/** Sends a penalty to the whole service, then looks in the database for what it left. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class PenaltyApiTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void startWithNoPenalties() {
        jdbc.sql("DELETE FROM case_note").update();
        // Yours: the line that deletes the penalties.
    }

    @Test
    void savesThePenaltyAndItsNote() throws Exception {
        mvc.perform(post("/api/cases/1050/penalties").contentType(MediaType.APPLICATION_JSON).content("""
                        {"unpaidTax": 1480.00, "dueOn": "2026-04-15", "paidOn": "2026-07-02", "workerNo": "W15",
                         "note": "Paid in full by check."}"""));

        // Yours: what the answer must say, and what the two tables must hold.
    }

    // Yours: a second test, with a request that must be refused.

    private List<String> savedNotes() {
        return jdbc.sql("SELECT note FROM case_note WHERE case_id = 1050").query(String.class).list();
    }
}
