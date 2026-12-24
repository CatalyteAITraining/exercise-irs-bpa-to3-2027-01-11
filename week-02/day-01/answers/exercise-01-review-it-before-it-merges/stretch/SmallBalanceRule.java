package cases;

import java.math.BigDecimal;

/** Decides whether a case may be closed because little is owed on it. */
public class SmallBalanceRule {

    private static final BigDecimal LIMIT = new BigDecimal("25.00");

    public boolean mayClose(TaxCase taxCase) {
        return taxCase.status() == CaseStatus.OPEN
                && taxCase.balanceDue().compareTo(LIMIT) <= 0;
    }
}
