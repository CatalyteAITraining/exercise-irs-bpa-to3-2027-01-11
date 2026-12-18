import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

public class RecordFiles {
    static String toLine(TaxReturn r) {
        return String.join("|", r.id(), r.name(), r.status().name(),
                r.income().toPlainString(), r.balanceDue().toPlainString(),
                r.received().toString());
    }

    static TaxReturn fromLine(String line) {
        String[] f = line.split("\\|");
        return new TaxReturn(f[0], f[1], FilingStatus.valueOf(f[2]),
                new BigDecimal(f[3]), new BigDecimal(f[4]), LocalDate.parse(f[5]));
    }

    public static void main(String[] args) throws IOException {
        Path dir = Path.of("data");
        Path file = dir.resolve("returns.txt");
        Files.createDirectories(dir);

        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (TaxReturn r : Sample.returns()) {
                out.write(toLine(r));
                out.newLine();
            }
        }
        System.out.println("wrote " + file);

        List<TaxReturn> back;
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            back = lines.map(RecordFiles::fromLine).toList();
        }
        System.out.println("read back " + back.size() + " returns; equal to the six written: "
                + back.equals(Sample.returns()));
    }
}
