package returns;

import java.math.BigDecimal;

/** A made-up rule: a return must be filed when total income is 9,250.00 or more. */
public class FilingThreshold {
    static final BigDecimal THRESHOLD = new BigDecimal("9250.00");

    public static boolean mustFile(BigDecimal totalIncome) {
        if (totalIncome.signum() < 0) {
            throw new IllegalArgumentException("total income cannot be negative");
        }
        return totalIncome.compareTo(THRESHOLD) >= 0;
    }
}
