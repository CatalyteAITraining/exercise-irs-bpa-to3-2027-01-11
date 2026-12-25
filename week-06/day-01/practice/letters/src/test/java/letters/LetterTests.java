package letters;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** This test needs the folder outbox. The build of the image doesn't have it, so the tests run before the build, and not in it. */
@SpringBootTest
class LetterTests {

    @Autowired
    LetterController letters;

    @Test
    void aLetterLandsInTheOutbox() throws Exception {
        String file = letters.write("A test").split(" ")[0];
        Path letter = Path.of("outbox", file);
        assertTrue(Files.readString(letter).startsWith("A test"));
        Files.delete(letter);
    }
}
