package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.LineNumberReader;
import java.io.StringReader;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TotalDueTest {

    @Test
    void run_totalsTheBalanceDueOfTheAcceptedReturns() throws Exception {
        String text = "R-9201|Pat Quill|S|41000.00|1250.00|2027-03-01\n"
                + "R-9202|Rae Stone|J|88000.00|80.50|2027-03-02\n";

        BatchResult result = BatchReport.run(new LineNumberReader(new StringReader(text)));

        assertEquals(0, new BigDecimal("1330.50").compareTo(result.totalDue()),
                "the total is " + result.totalDue() + ", not 1330.50;");
    }
}
