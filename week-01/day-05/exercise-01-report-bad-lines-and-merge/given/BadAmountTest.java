package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.LineNumberReader;
import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.Test;

class BadAmountTest {

    @Test
    void run_reportsEachBadAmountAndGoesOn() throws Exception {
        String text = "R-9101|Kit Lowe|S|41000.00|75.00|2027-03-01\n"
                + "R-9102|Lee Marsh|J|88x00.00|0.00|2027-03-02\n"
                + "R-9103|Max Nolan|H|52000.00|9,50|2027-03-02\n"
                + "R-9104|Noa Orr|S|36000.00|20.00|2027-03-03\n";

        BatchResult result = BatchReport.run(new LineNumberReader(new StringReader(text)));

        assertEquals(List.of("R-9101", "R-9104"), result.accepted().stream().map(TaxReturn::id).toList());
        assertEquals(List.of(new Reject(2, "income is not an amount: '88x00.00'"),
                new Reject(3, "balanceDue is not an amount: '9,50'")), result.rejects());
    }
}
