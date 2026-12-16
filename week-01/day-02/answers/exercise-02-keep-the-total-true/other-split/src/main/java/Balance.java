import java.math.BigDecimal;

/** What one return owes or gets back, from its tax and payments. */
public class Balance {
    private final BigDecimal difference;

    public Balance(BigDecimal tax, BigDecimal[] payments) {
        BigDecimal paid = BigDecimal.ZERO;
        for (BigDecimal payment : payments) {
            paid = paid.add(payment);
        }
        this.difference = tax.subtract(paid);
    }

    public int sign() { return difference.signum(); }
    public BigDecimal owed() { return difference.max(BigDecimal.ZERO).setScale(2); }
    public BigDecimal refund() { return difference.negate().max(BigDecimal.ZERO).setScale(2); }
}
