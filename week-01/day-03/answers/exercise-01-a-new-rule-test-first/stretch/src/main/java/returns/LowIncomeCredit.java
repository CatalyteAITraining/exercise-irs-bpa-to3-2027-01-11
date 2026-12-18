package returns;

import java.math.BigDecimal;

/**
 * A made-up credit: 2 percent of the total income, rounded to the cent by the half-even rule.
 * It applies when the total income is below 21500.00.
 */
public class LowIncomeCredit extends PercentRule {
    private static final BigDecimal INCOME_LIMIT = new BigDecimal("21500.00");
    private static final BigDecimal RATE = new BigDecimal("0.02");

    @Override
    public boolean appliesTo(TaxReturn taxReturn) {
        return taxReturn.getTotalIncome().compareTo(INCOME_LIMIT) < 0;
    }

    @Override
    protected BigDecimal baseFor(TaxReturn taxReturn) {
        return taxReturn.getTotalIncome();
    }

    @Override
    protected BigDecimal rate() {
        return RATE;
    }
}
