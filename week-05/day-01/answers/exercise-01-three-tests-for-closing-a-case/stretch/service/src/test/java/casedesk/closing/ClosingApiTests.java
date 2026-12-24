package casedesk.closing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import casedesk.TestDatabase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

/** Sends a request to the whole service, with a real database behind it. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class ClosingApiTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    /** Case 1050 is open and owes nothing, before each test and after it. Other tests use the same database. */
    @BeforeEach
    @AfterEach
    void openCase1050() {
        jdbc.sql("UPDATE tax_case SET status = 'open', closed_on = NULL WHERE case_id = 1050").update();
    }

    @Test
    void aSupervisorClosesACaseAndTheRowSaysSo() throws Exception {
        mvc.perform(post("/api/cases/1050/closing")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR"))))
                .andExpect(status().isOk());

        assertEquals("closed", jdbc.sql("SELECT status FROM tax_case WHERE case_id = 1050").query(String.class).single());
        assertEquals(LocalDate.now(), jdbc.sql("SELECT closed_on FROM tax_case WHERE case_id = 1050").query(LocalDate.class).single());
    }

    /** Case 1048 is on hold, and owes more than the limit too. So the test looks at the reason, and not only at 409. */
    @Test
    void aCaseOnHoldStaysOnHold() throws Exception {
        mvc.perform(post("/api/cases/1048/closing")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CASE_NOT_OPEN"));

        assertEquals("on hold", jdbc.sql("SELECT status FROM tax_case WHERE case_id = 1048").query(String.class).single());
    }

    /** Case 1047 is closed already. */
    @Test
    void aClosedCaseCannotBeClosedAgain() throws Exception {
        mvc.perform(post("/api/cases/1047/closing")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CASE_NOT_OPEN"));
    }
}
