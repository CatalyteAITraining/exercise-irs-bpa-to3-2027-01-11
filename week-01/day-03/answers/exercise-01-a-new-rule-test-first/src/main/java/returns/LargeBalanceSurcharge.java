package returns;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A made-up surcharge: 1.5 percent of the balance due, rounded to the cent by the half-even rule.
 * It applies when the balance due is 5000.00 or more.
 */
public class LargeBalanceSurcharge implements TaxRule {
    private static final BigDecimal THRESHOLD = new BigDecimal("5000.00");
    private static final BigDecimal RATE = new BigDecimal("0.015");

    @Override
    public boolean appliesTo(TaxReturn taxReturn) {
        return taxReturn.balanceDue().compareTo(THRESHOLD) >= 0;
    }

    @Override
    public BigDecimal amountFor(TaxReturn taxReturn) {
        return taxReturn.balanceDue().multiply(RATE).setScale(2, RoundingMode.HALF_EVEN);
    }
}
