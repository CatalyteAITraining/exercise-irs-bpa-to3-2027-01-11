package returns;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Reads a return file and sets each broken line aside, so the other lines are still read. */
public final class Batch {

    private Batch() {
    }

    /**
     * Reads every good line of the file as a return, and prints each line it sets aside. It holds one
     * line at a time, not the whole file.
     *
     * @param file the file to read
     * @return the returns of the good lines, in the file's order
     * @throws IOException when the file cannot be read
     */
    public static List<TaxReturn> readGood(Path file) throws IOException {
        List<TaxReturn> good = new ArrayList<>();
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = in.readLine();
            while (line != null) {
                try {
                    good.add(ReturnFile.fromLine(line));
                } catch (MalformedLineException e) {          // one line: set it aside, read the next
                    System.out.println("set aside: " + e.getMessage());
                }
                line = in.readLine();
            }
        }
        return good;
    }
}
