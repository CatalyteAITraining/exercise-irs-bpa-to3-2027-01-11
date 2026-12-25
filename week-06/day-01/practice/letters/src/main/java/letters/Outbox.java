package letters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.stereotype.Component;

/** The folder "outbox", under the folder that the service was started from. A program of the post room takes the letters out of it. */
@Component
public class Outbox {

    private final Path folder = Path.of("outbox");

    public boolean isThere() {
        return Files.isWritable(folder);
    }

    /** Writes one letter, and gives back the name of its file. */
    public synchronized String put(String text) throws IOException {
        int number = 1;
        while (Files.exists(folder.resolve("letter-" + number + ".txt"))) { number++; }
        String name = "letter-" + number + ".txt";
        Files.writeString(folder.resolve(name), text);
        return name;
    }
}
