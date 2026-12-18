package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

class ReturnJsonTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();   // create once, reuse

    @Test
    void aReturn_survivesJson() {
        ReturnJson written = ReturnJson.of(ReturnFile.fromLine("R-3001|Avery Eastwood|S|117478.05|0.00|2027-05-01"));

        String json = MAPPER.writeValueAsString(written);
        ReturnJson back = MAPPER.readValue(json, ReturnJson.class);

        assertTrue(json.contains("\"balanceDue\":\"0.00\""), json);
        assertEquals(written, back);
    }

    @Test
    void goodReturns_surviveAJsonFile() throws IOException {
        List<ReturnJson> written = Batch.readGood(Path.of("src", "main", "resources", "returns.txt"))
                .stream().map(ReturnJson::of).toList();
        Path saved = Path.of("target", "good-returns.json");

        String json = MAPPER.writeValueAsString(written);
        Files.write(saved, List.of(json), StandardCharsets.UTF_8);
        String fromFile = Files.readString(saved, StandardCharsets.UTF_8);
        ReturnJson[] back = MAPPER.readValue(fromFile, ReturnJson[].class);

        assertEquals(49, back.length);
        assertEquals(written, List.of(back));
    }
}
