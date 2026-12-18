package returns;

import java.math.BigDecimal;

public class FlatCredit implements TaxRule {
    private static final BigDecimal INCOME_LIMIT = new BigDecimal("30000.00");

    @Override
    public boolean appliesTo(TaxReturn taxReturn) {
        return taxReturn.getTotalIncome().compareTo(INCOME_LIMIT) < 0;
    }

    @Override
    public BigDecimal amountFor(TaxReturn taxReturn) {
        return new BigDecimal("250.00");
    }
}
