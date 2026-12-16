package returns;

import java.io.IOException;
import java.io.LineNumberReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Runs the batch on returns.txt and prints its report. */
public class Main {

    public static void main(String[] args) throws IOException, BadLineException {
        Path file = Path.of("returns.txt");
        try (var in = new LineNumberReader(Files.newBufferedReader(file, StandardCharsets.UTF_8))) {
            BatchResult result = BatchReport.run(in);
            System.out.println("Accepted: " + result.accepted().size());
            System.out.println("Balance due, accepted returns: " + result.totalDue());
            System.out.println("Rejected: " + result.rejects().size());
            for (Reject reject : result.rejects()) {
                System.out.println("line " + reject.lineNumber() + ": " + reject.reason());
            }
        }
    }
}
