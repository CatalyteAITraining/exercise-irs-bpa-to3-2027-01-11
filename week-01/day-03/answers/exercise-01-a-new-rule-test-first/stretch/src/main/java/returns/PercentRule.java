package returns;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A rule whose amount is a rate times a base amount of the return, rounded to the cent by the half-even rule.
 * Each subclass gives its base and its rate; this class keeps the steps in order.
 */
public abstract class PercentRule implements TaxRule {
    @Override
    public final BigDecimal amountFor(TaxReturn taxReturn) {
        return baseFor(taxReturn).multiply(rate()).setScale(2, RoundingMode.HALF_EVEN);
    }

    /** The amount of the return the rate applies to. */
    protected abstract BigDecimal baseFor(TaxReturn taxReturn);

    /** The rate, such as 0.02 for 2 percent. */
    protected abstract BigDecimal rate();
}
