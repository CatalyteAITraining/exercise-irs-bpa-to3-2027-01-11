package phoneduty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

/** Sets duties through the whole service, with a real database behind it. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class DutyApiTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void startWithNoDuties() {
        jdbc.sql("DELETE FROM phone_duty").update();
    }

    @Test
    void setsADuty() throws Exception {
        set("2027-02-12", "W07", "4107");

        assertEquals(List.of("2027-02-12 W07 4107"), rows());
    }

    // Your turn: a test named after what the person did

    private void set(String day, String workerNo, String extension) throws Exception {
        String body = "{\"workerNo\": \"%s\", \"extension\": \"%s\"}".formatted(workerNo, extension);
        mvc.perform(put("/api/duties/" + day).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
    }

    private List<String> rows() {
        return jdbc.sql("SELECT duty_day || ' ' || worker_no || ' ' || extension FROM phone_duty ORDER BY duty_day")
                .query(String.class).list();
    }
}
