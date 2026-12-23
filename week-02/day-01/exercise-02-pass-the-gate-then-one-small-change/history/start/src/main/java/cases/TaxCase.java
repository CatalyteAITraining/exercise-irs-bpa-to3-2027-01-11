package cases;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One case about a tax return. It holds the few facts that today's rules read. */
public record TaxCase(int caseId, String issue, CaseStatus status, LocalDate openedOn, BigDecimal balanceDue) {

    public TaxCase {
        if (balanceDue.signum() < 0) {
            throw new IllegalArgumentException("balance due is below zero: " + balanceDue);
        }
    }
}
