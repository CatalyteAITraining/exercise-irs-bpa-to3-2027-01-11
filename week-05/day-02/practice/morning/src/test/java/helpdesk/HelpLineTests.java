package helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class HelpLineTests {

    @Autowired
    MockMvc mvc;

    @Test
    void saysWhomToCall() throws Exception {
        mvc.perform(get("/api/help-line").header("X-Caller", "test"))
                .andExpect(content().string("Call extension 4410.\n"));
    }
}
