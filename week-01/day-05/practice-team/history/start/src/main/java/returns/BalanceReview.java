package returns;

import java.math.BigDecimal;

/** Sends a balance due over the limit for review. */
class BalanceReview {
    private static final BigDecimal LIMIT = new BigDecimal("1000.00");

    static String check(BigDecimal balanceDue) {
        if (balanceDue.compareTo(LIMIT) > 0) {
            return "REVIEW: balance due is over 1000.00";
        }
        return "OK";
    }
}
