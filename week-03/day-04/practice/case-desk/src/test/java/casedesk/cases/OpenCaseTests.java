package casedesk.cases;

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

/** Two tests open the same case, and a return may have only one case for each issue. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class OpenCaseTests {

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcClient jdbc;

    private final String json = """
        {"returnNo": "R-1004", "issue": "wrong year", "balanceDue": 45.00}""";

    @BeforeEach
    void startWithoutThisCase() {
        // Your turn, 1: delete this case
    }

    @Test
    void readsTheAnswer() throws Exception {
        mvc.perform(post("/api/cases")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isCreated());
        // Your turn, 3: the answer's field issue holds the text you sent
    }

    @Test
    void savesTheBalance() throws Exception {
        mvc.perform(post("/api/cases")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isCreated());
        List<BigDecimal> saved = jdbc.sql("""
            SELECT balance_due FROM tax_case
            WHERE issue = 'wrong year'""")
            .query(BigDecimal.class).list();
        // Your turn, 2: say what saved must hold
    }
}
