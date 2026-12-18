package returns;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A made-up credit: 2 percent of the total income, rounded to the cent by the half-even rule.
 * It applies when the total income is below 21500.00.
 */
public class LowIncomeCredit implements TaxRule {
    private static final BigDecimal INCOME_LIMIT = new BigDecimal("21500.00");
    private static final BigDecimal RATE = new BigDecimal("0.02");

    @Override
    public boolean appliesTo(TaxReturn taxReturn) {
        return taxReturn.getTotalIncome().compareTo(INCOME_LIMIT) < 0;
    }

    @Override
    public BigDecimal amountFor(TaxReturn taxReturn) {
        return taxReturn.getTotalIncome().multiply(RATE).setScale(2, RoundingMode.HALF_EVEN);
    }
}
