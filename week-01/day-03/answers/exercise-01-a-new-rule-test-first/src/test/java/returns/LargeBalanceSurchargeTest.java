package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

// Test list for the large-balance surcharge (5000.00 or more, 1.5 percent):
// - 0.00: inside the partition where the surcharge does not apply
// - 4999.99: the last balance below the edge
// - 5000.00: the edge itself, "5000.00 or more"
// - 5000.01: the first balance above the edge
// - at 5000.00 the surcharge is 75.00
class LargeBalanceSurchargeTest {
    private static final LocalDate DUE = LocalDate.of(2028, 4, 17);

    private static TaxReturn returnOwing(String balanceDue) {
        return new TaxReturn("SYN-3191", "J", new BigDecimal("70000.00"),
                new BigDecimal(balanceDue), new BigDecimal("0.00"), DUE, DUE);
    }

    @ParameterizedTest(name = "{index}: balance due {0} -> applies {1}")
    @CsvSource({
        "0.00,    false",
        "4999.99, false",
        "5000.00, true",
        "5000.01, true"
    })
    void surchargeApplies_fromTheEdgeUp(String balanceDue, boolean expected) {
        assertEquals(expected, new LargeBalanceSurcharge().appliesTo(returnOwing(balanceDue)));
    }

    @Test
    void surchargeIs75_atExactly5000() {
        BigDecimal surcharge = new LargeBalanceSurcharge().amountFor(returnOwing("5000.00"));
        assertEquals(0, surcharge.compareTo(new BigDecimal("75.00")), "surcharge " + surcharge);
    }
}
