package casedesk.reports;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import casedesk.cases.CaseView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Writes the open cases to a CSV file, which the desk's supervisor opens each morning. */
public class OpenCaseFile {

    private static final Logger log = LoggerFactory.getLogger(OpenCaseFile.class);

    // One bad row must not stop the morning file, whatever is wrong with it. It is logged by its case number.
    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    public void write(List<CaseView> cases, Path file) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("caseId,returnNo,issue,balanceDue\n");
            for (CaseView one : cases) {
                String line;
                try {
                    line = line(one);
                } catch (Exception e) {
                    log.warn("Left out of the morning file caseId={}", one.caseId());
                    continue;
                }
                writer.write(line);
            }
        }
    }

    private static String line(CaseView one) {
        if (one.issue().contains(",")) {
            throw new IllegalArgumentException("A comma in the issue would move the columns.");
        }
        BigDecimal balance = one.balanceDue().setScale(2, RoundingMode.HALF_UP);
        return one.caseId() + "," + one.returnNo() + "," + one.issue() + "," + balance + "\n";
    }
}
