package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.LineNumberReader;
import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.Test;

class GoodFileTest {

    @Test
    void run_acceptsEveryLineOfAGoodFile() throws Exception {
        String text = "R-9001|Ira Moss|S|41000.00|75.00|2027-03-01\n"
                + "R-9002|Jo Penn|J|88000.00|0.00|2027-03-02\n";

        BatchResult result = BatchReport.run(new LineNumberReader(new StringReader(text)));

        assertEquals(List.of("R-9001", "R-9002"), result.accepted().stream().map(TaxReturn::id).toList());
        assertEquals(List.of(), result.rejects());
    }
}
