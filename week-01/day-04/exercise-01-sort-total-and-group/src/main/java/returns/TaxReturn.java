package returns;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** One return: its id, the taxpayer's name, filing status, income, balance due and the date it was received. */
public record TaxReturn(String id, String name, FilingStatus status,
                        BigDecimal income, BigDecimal balanceDue, LocalDate received) {

    /** Refuses a missing part or a negative amount. */
    public TaxReturn {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(income, "income");
        Objects.requireNonNull(balanceDue, "balanceDue");
        Objects.requireNonNull(received, "received");
        if (income.signum() < 0 || balanceDue.signum() < 0) {
            throw new IllegalArgumentException("negative amount on " + id);
        }
    }
}
