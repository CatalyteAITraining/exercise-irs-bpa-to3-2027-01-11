package casedesk.cases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import casedesk.TestDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/** The same request twice: one test reads the answer, the other also looks in the table. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class CloseCaseTests {

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void openTheCaseAgain() {
        jdbc.sql("""
            UPDATE tax_case
            SET status = 'open', closed_on = NULL
            WHERE case_id = 1046""").update();
    }

    @Test
    void readsTheAnswer() throws Exception {
        mvc.perform(
                post("/api/cases/1046/closing"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status")
                .value("closed"));
    }

    @Test
    void looksInTheTable() throws Exception {
        mvc.perform(
                post("/api/cases/1046/closing"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status")
                .value("closed"));

        String saved = jdbc.sql("""
            SELECT status FROM tax_case
            WHERE case_id = 1046""")
            .query(String.class).single();

        assertEquals("closed", saved,
            "the status saved for case 1046");
    }
}
