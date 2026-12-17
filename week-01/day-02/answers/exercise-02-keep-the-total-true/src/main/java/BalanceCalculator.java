import java.math.BigDecimal;
import java.math.RoundingMode;

/** The balance, refund and late penalty rules of a return. */
public class BalanceCalculator {
    static final int DAYS_PER_PERIOD = 30;
    static final BigDecimal RATE_PER_PERIOD = new BigDecimal("0.02");

    /**
     * @param daysLate days late, zero or more
     * @return the number of full 30-day periods in those days
     */
    static int fullPeriods(int daysLate) {
        return daysLate / DAYS_PER_PERIOD;
    }

    /**
     * @param tax the tax
     * @param payments the payments made
     * @return the tax minus the payments: negative when the payments are more than the tax
     */
    public BigDecimal difference(BigDecimal tax, Payments payments) {
        return tax.subtract(payments.getTotal());
    }

    /**
     * @param tax the tax
     * @param payments the payments made
     * @return the amount owed, zero or more
     */
    public BigDecimal amountOwed(BigDecimal tax, Payments payments) {
        return difference(tax, payments).max(BigDecimal.ZERO);
    }

    /**
     * @param tax the tax
     * @param payments the payments made
     * @return the refund, zero or more
     */
    public BigDecimal refund(BigDecimal tax, Payments payments) {
        return difference(tax, payments).negate().max(BigDecimal.ZERO);
    }

    /**
     * The penalty is 2 percent of the amount owed for each full 30 days late, worked out on the whole
     * amount and rounded once, at the end, to the cent by the half-even rule.
     *
     * @param amountOwed the amount owed, zero or more
     * @param daysLate days late, zero or more
     * @return the penalty, two places after the point
     * @throws IllegalArgumentException when the days late are negative
     */
    public BigDecimal penalty(BigDecimal amountOwed, int daysLate) {
        if (daysLate < 0) {
            throw new IllegalArgumentException("days late is negative: " + daysLate);
        }
        int periods = fullPeriods(daysLate);
        return amountOwed.multiply(RATE_PER_PERIOD)
                .multiply(BigDecimal.valueOf(periods))
                .setScale(2, RoundingMode.HALF_EVEN);
    }
}
