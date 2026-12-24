package casedesk.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

/** Who may record a penalty: nobody without a sign-in, no worker, but a supervisor. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class AccessTests {

    /** A good request. Send it to /api/cases/1050/penalties. */
    private static final String PENALTY = """
            {"unpaidTax": 1480.00, "dueOn": "2026-04-15", "paidOn": "2026-07-02", "workerNo": "W15",
             "note": "Paid in full by check."}""";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void startWithNoPenalties() {
        jdbc.sql("DELETE FROM case_note").update();
        jdbc.sql("DELETE FROM late_payment_penalty").update();
    }

    @Test
    void nobodySignedInIsRefused() throws Exception {
        mvc.perform(post("/api/cases/1050/penalties").contentType(MediaType.APPLICATION_JSON).content(PENALTY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aWorkerIsRefused() throws Exception {
        mvc.perform(post("/api/cases/1050/penalties").contentType(MediaType.APPLICATION_JSON).content(PENALTY)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void aSupervisorRecordsAPenalty() throws Exception {
        mvc.perform(post("/api/cases/1050/penalties").contentType(MediaType.APPLICATION_JSON).content(PENALTY)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR"))))
                .andExpect(status().isCreated());
    }

    @Test
    void aWorkerMayNotReadTheReport() throws Exception {
        mvc.perform(get("/api/reports/open-cases-by-office")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void aSupervisorReadsTheReport() throws Exception {
        mvc.perform(get("/api/reports/open-cases-by-office")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR"))))
                .andExpect(status().isOk());
    }
}
