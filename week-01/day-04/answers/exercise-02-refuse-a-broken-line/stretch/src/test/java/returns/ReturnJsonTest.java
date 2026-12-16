package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
