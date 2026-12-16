package returns;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

/** Reads a file of return lines. Each line is id|name|status|income|balanceDue|received. */
public final class ReturnFile {

    private ReturnFile() {
    }

    /**
     * Reads every line of the file and gives back one return for each line, in the file's order.
     *
     * @param file the file to read
     * @return the returns, one for each line
     * @throws IOException when the file cannot be read
     * @throws java.io.UncheckedIOException when a line cannot be read once the file is open, such as a
     *         byte that is not valid in UTF-8
     */
    public static List<TaxReturn> read(Path file) throws IOException {
        // Step 2: read the lines of file inside try-with-resources, and turn each into a return.
        return List.of();
    }

    /**
     * Turns one line of the file into a return. The six fields are split on "|".
     *
     * @param line one line of the file
     * @return the return the line holds
     */
    public static TaxReturn fromLine(String line) {
        String[] f = line.split("\\|");
        return new TaxReturn(f[0], f[1], FilingStatus.valueOf(f[2]),
                new BigDecimal(f[3]), new BigDecimal(f[4]), LocalDate.parse(f[5]));
    }
}
