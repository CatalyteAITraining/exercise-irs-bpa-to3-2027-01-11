package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

class JsonTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();   // create once, reuse

    @Test
    void aReturnGoesToJsonAndBack() {
        TaxReturn r1004 = Sample.returns().get(3);
        ReturnJson out = ReturnJson.of(r1004);

        String json = MAPPER.writeValueAsString(out);
        System.out.println("JSON: " + json);

        ReturnJson back = MAPPER.readValue(json, ReturnJson.class);
        System.out.println("Read back equal: " + back.equals(out));
        assertEquals(out, back);
    }
}
