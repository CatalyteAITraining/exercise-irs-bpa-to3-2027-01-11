package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.LineNumberReader;
import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.Test;

class ShortLineTest {

    @Test
    void run_reportsALineWithFourFieldsAndGoesOn() throws Exception {
        String text = "R-9501|Sol Tate|J|51300.00\n"
                + "R-9502|Uma Voss|S|27500.00|80.00|2027-03-03\n";

        BatchResult result = BatchReport.run(new LineNumberReader(new StringReader(text)));

        assertEquals(List.of(new Reject(1, "expected 6 fields, found 4")), result.rejects());
        assertEquals(List.of("R-9502"), result.accepted().stream().map(TaxReturn::id).toList());
    }
}
