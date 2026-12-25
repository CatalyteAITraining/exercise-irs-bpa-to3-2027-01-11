package toolshed.loans;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import toolshed.TestDatabase;

/** Sends requests as the shed does. Every test starts with no loan. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class LoanApiTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void startWithNoLoan() {
        jdbc.sql("TRUNCATE loan RESTART IDENTITY").update();
    }

    @Test
    void lendsATool() throws Exception {
        lend("DRILL-1", "M-104").andExpect(status().isCreated())
                .andExpect(jsonPath("$.tool").value("DRILL-1"))
                .andExpect(jsonPath("$.lentOn").value("2027-02-15"))
                .andExpect(jsonPath("$.returnedOn").isEmpty());
    }

    @Test
    void refusesAToolThatIsOut() throws Exception {
        lend("DRILL-1", "M-104").andExpect(status().isCreated());
        lend("DRILL-1", "M-117").andExpect(status().isConflict());
    }

    @Test
    void lendsAToolAgainWhenItIsBack() throws Exception {
        lend("SAW-1", "M-104").andExpect(status().isCreated());
        mvc.perform(post("/api/loans/1/return").contentType(MediaType.APPLICATION_JSON).content("""
                        {"returnedOn": "2027-02-17"}""")).andExpect(status().isOk())
                .andExpect(jsonPath("$.returnedOn").value("2027-02-17"));
        lend("SAW-1", "M-117").andExpect(status().isCreated());
        mvc.perform(get("/api/loans")).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void refusesAMemberNumberOfAnotherForm() throws Exception {
        lend("SAW-1", "104").andExpect(status().isBadRequest());
        mvc.perform(get("/api/loans")).andExpect(jsonPath("$", hasSize(0)));
    }

    private ResultActions lend(String tool, String member) throws Exception {
        return mvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON).content("""
                {"tool": "%s", "member": "%s", "lentOn": "2027-02-15"}""".formatted(tool, member)));
    }
}
