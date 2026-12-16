package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LargeBalanceSurchargeTest {
    private static final LocalDate DUE = LocalDate.of(2028, 4, 17);

    private static TaxReturn returnOwing(String balanceDue) {
        return new TaxReturn("SYN-3191", "J", new BigDecimal("70000.00"),
                new BigDecimal(balanceDue), new BigDecimal("0.00"), DUE, DUE);
    }

    @Test
    void surchargeDoesNotApply_justBelow5000() {
        assertFalse(new LargeBalanceSurcharge().appliesTo(returnOwing("4999.99")));
    }

    @Test
    void surchargeApplies_atExactly5000() {
        assertTrue(new LargeBalanceSurcharge().appliesTo(returnOwing("5000.00")));
    }

    @Test
    void surchargeIs75_atExactly5000() {
        BigDecimal surcharge = new LargeBalanceSurcharge().amountFor(returnOwing("5000.00"));
        assertEquals(0, surcharge.compareTo(new BigDecimal("75.00")), "surcharge " + surcharge);
    }
}
