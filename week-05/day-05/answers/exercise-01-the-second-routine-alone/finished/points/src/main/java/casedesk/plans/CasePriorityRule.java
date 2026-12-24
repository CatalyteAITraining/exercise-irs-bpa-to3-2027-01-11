package casedesk.plans;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** The points that put open cases in order, moved from CDPRI200. It does what the routine does today, odd results included. */
public class CasePriorityRule {

    private static final BigDecimal DOLLARS_A_POINT = new BigDecimal("250.00");
    private static final int LAST_DAY_WITHOUT_EXTRA = 90;

    public int points(BigDecimal balance, int daysOpen) {
        if (balance.signum() <= 0) {
            return 0;
        }
        int points = balance.divide(DOLLARS_A_POINT, 0, RoundingMode.DOWN).intValueExact();
        if (daysOpen > LAST_DAY_WITHOUT_EXTRA) {
            points += 10;
        }
        // PR-POINTS is PIC 9(02): only the last two digits are kept, so 100 points become 0.
        return points % 100;
    }
}
