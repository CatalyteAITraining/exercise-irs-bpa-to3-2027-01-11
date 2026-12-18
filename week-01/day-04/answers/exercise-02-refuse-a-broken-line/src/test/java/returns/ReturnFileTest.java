package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ReturnFileTest {

    @Test
    void fromLine_readsAGoodLine() {
        TaxReturn r = ReturnFile.fromLine("R-3999|Rowan Example|J|48200.00|1250.00|2027-04-28");

        assertEquals("R-3999", r.id());
        assertEquals(FilingStatus.J, r.status());
        assertEquals(0, new BigDecimal("48200.00").compareTo(r.income()), "income " + r.income());
        assertEquals(0, new BigDecimal("1250.00").compareTo(r.balanceDue()), "balance due " + r.balanceDue());
        assertEquals(LocalDate.of(2027, 4, 28), r.received());
    }

    @Test
    void fromLine_refusesABalanceDueThatIsNotANumber() {
        String line = "R-3998|Sky Example|S|9100.00|1,250.00|2027-04-17";

        MalformedLineException e = assertThrows(MalformedLineException.class,
                () -> ReturnFile.fromLine(line));

        assertEquals("balanceDue", e.getField());
        assertEquals("1,250.00", e.getValue());
    }
}
