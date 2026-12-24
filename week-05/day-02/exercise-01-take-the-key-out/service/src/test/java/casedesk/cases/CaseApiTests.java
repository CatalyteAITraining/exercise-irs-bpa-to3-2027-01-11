package casedesk.cases;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

/** Starts the whole service on a real PostgreSQL, sends it a request and reads the answer. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class CaseApiTests {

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
    void showsACase() throws Exception {
        mvc.perform(get("/api/cases/1050").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnNo").value("R-1005"))
                .andExpect(jsonPath("$.status").value("open"));
    }

    @Test
    void listsTheNewestCaseFirst() throws Exception {
        mvc.perform(get("/api/cases").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.caseId == 1050 && @.returnNo == 'R-1005')]").exists())
                .andExpect(jsonPath("$[-1].caseId").value(1041));
    }

    @Test
    void findsCasesByAPartOfTheirIssue() throws Exception {
        mvc.perform(get("/api/cases").param("issue", "PAY").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].issue").value("late payment"));
    }

    @Test
    void aQuoteInTheSearchIsOnlyText() throws Exception {
        mvc.perform(get("/api/cases").param("issue", "zzz%' or 'a' like 'a").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void refusesABalanceAboveTheLimit() throws Exception {
        mvc.perform(post("/api/cases").contentType(MediaType.APPLICATION_JSON).content("""
                        {"returnNo": "R-1003", "issue": "math error", "balanceDue": 500000.01}""")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0]").value("balanceDue"));
    }
}
