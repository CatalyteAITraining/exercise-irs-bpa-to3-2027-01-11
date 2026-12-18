package returns;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;

/** The steps every late penalty shares. Each penalty supplies only its rate. */
public abstract class LatePenalty implements TaxRule {
    @Override
    public final BigDecimal amountFor(TaxReturn taxReturn) {
        long daysLate = ChronoUnit.DAYS.between(taxReturn.getDueDate(), taxReturn.getReceivedDate());
        BigDecimal balance = taxReturn.balanceDue();
        if (daysLate <= 0 || balance.signum() <= 0) {
            return new BigDecimal("0.00");
        }
        return balance.multiply(rateFor(daysLate)).setScale(2, RoundingMode.HALF_UP);
    }

    protected abstract BigDecimal rateFor(long daysLate);
}
