package returns;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * One return, as one line of the return file holds it. The compact constructor refuses a missing
 * part or a negative amount, the shape check. Do not change this file.
 */
public record TaxReturn(String id, String name, FilingStatus status,
                        BigDecimal income, BigDecimal balanceDue, LocalDate received) {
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
