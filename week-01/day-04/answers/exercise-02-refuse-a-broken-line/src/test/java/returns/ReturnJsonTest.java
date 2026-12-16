package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

class ReturnJsonTest {

    @Test
    void aReturn_survivesJson() {
        ReturnJson written = ReturnJson.of(ReturnFile.fromLine("R-3001|Avery Eastwood|S|117478.05|0.00|2027-05-01"));
        ObjectMapper mapper = new ObjectMapper();

        String json = mapper.writeValueAsString(written);
        ReturnJson back = mapper.readValue(json, ReturnJson.class);

        assertTrue(json.contains("\"balanceDue\":\"0.00\""), json);
        assertEquals(written, back);
    }
}
