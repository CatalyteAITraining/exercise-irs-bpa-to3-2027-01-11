import java.math.BigDecimal;

/** The payments made on one return, and their total. */
public class Payments {
    private BigDecimal total = BigDecimal.ZERO;

    /**
     * Records one payment.
     *
     * @param amount the payment, two places after the point
     */
    public void record(BigDecimal amount) {
        total = total.add(amount);
    }

    /** @return the sum of the payments recorded */
    public BigDecimal getTotal() {
        return total;
    }
}
