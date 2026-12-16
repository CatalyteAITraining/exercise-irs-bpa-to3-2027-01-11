// import static lets the test write assertEquals(...) without the class name Assertions.
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The given test: the refund case's report. */
class ReturnReportTest {

    @Test
    void refundCase_printsRefundAndNoPenalty() {
        // arrange
        TaxReturn taxReturn = new TaxReturn("SYN-0043", "J");
        taxReturn.addIncomeLine(new BigDecimal("30500.00"));
        BigDecimal[] payments = {new BigDecimal("2000.00"), new BigDecimal("150.00")};

        // act
        String report = ReturnReport.report(taxReturn, new BigDecimal("1900.00"), payments, 60);

        // assert
        // lines() splits the text at each line break; toList() keeps the lines in a List,
        // where get(5) is the sixth line.
        List<String> lines = report.lines().toList();
        assertEquals("Outcome: refund due", lines.get(5), report);
        assertEquals("Amount owed: 0.00", lines.get(6), report);
        assertEquals("Refund: 250.00", lines.get(7), report);
        assertEquals("Penalty: 0.00", lines.get(10), report);
    }
}
