package returns;

import java.math.BigDecimal;

/** 4 percent for each started 30 days late, at most five periods. */
public class LateFilingPenalty extends LatePenalty {
    @Override
    protected BigDecimal rateFor(long daysLate) {
        long startedPeriods = Math.min(5, (daysLate + 29) / 30);
        return new BigDecimal("0.04").multiply(BigDecimal.valueOf(startedPeriods));
    }
}
