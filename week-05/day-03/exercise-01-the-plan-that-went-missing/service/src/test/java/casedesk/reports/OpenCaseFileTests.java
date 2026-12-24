package casedesk.reports;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import casedesk.cases.CaseView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OpenCaseFileTests {

    @TempDir
    Path folder;

    @Test
    void writesEveryGoodRowAndLeavesOutABadOne() throws Exception {
        Path file = folder.resolve("open-cases.csv");
        new OpenCaseFile().write(List.of(
                openCase(1042, "income mismatch", "1250.00"),
                openCase(1044, "missing form, second notice", "90.00"),
                openCase(1045, "income mismatch", "2400.00")), file);

        assertEquals(List.of(
                "caseId,returnNo,issue,balanceDue",
                "1042,R-1001,income mismatch,1250.00",
                "1045,R-1001,income mismatch,2400.00"), Files.readAllLines(file));
    }

    private static CaseView openCase(int caseId, String issue, String balanceDue) {
        return new CaseView(caseId, "R-1001", issue, "open", LocalDate.parse("2026-06-02"), new BigDecimal(balanceDue));
    }
}
