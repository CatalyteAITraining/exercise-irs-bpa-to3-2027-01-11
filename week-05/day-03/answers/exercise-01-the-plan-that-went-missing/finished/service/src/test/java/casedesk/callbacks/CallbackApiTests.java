package casedesk.callbacks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

/** Plans calls through the whole service, with a real database behind it. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class CallbackApiTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void startWithNoCallbacks() {
        jdbc.sql("DELETE FROM callback").update();
    }

    @Test
    void plansACall() throws Exception {
        plan(1043, "W07", "2027-02-18", "Ask for the late notice.");

        mvc.perform(get("/api/cases/1043/callback").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.callOn").value("2027-02-18"))
                .andExpect(jsonPath("$.note").value("Ask for the late notice."));
    }

    @Test
    void movesTheCallToAnotherDay() throws Exception {
        plan(1043, "W07", "2027-02-18", "Ask for the late notice.");
        plan(1043, "W07", "2027-02-25", "Ask again.");

        mvc.perform(get("/api/cases/1043/callback").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.callOn").value("2027-02-25"));
    }

    @Test
    void oneWorkerPlansCallsForTwoCases() throws Exception {
        plan(1042, "W07", "2027-02-16", "Ask for the second pay slip.");
        plan(1043, "W07", "2027-02-18", "Ask for the late notice.");

        assertEquals(List.of("1042 2027-02-16", "1043 2027-02-18"),
                jdbc.sql("SELECT case_id || ' ' || call_on FROM callback ORDER BY case_id").query(String.class).list());
    }

    private void plan(int caseId, String workerNo, String callOn, String note) throws Exception {
        String body = "{\"workerNo\": \"%s\", \"callOn\": \"%s\", \"note\": \"%s\"}".formatted(workerNo, callOn, note);
        mvc.perform(put("/api/cases/" + caseId + "/callback").contentType(MediaType.APPLICATION_JSON).content(body)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isOk());
    }
}
