package casedesk.copies;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** A colleague's version in Java. Nobody has compared it with the routine yet. */
public class CopyFeeRule {

    private static final BigDecimal PAGE_RATE = new BigDecimal("0.085");
    private static final BigDecimal PACKING = new BigDecimal("4.00");
    private static final BigDecimal COUPON = new BigDecimal("5.00");

    public CopyFee feeFor(int pages, BigDecimal deposit) {
        BigDecimal fee = BigDecimal.valueOf(pages).multiply(PAGE_RATE).setScale(2, RoundingMode.DOWN);
        if (pages > 200) {
            fee = fee.add(PACKING);
        }
        BigDecimal due = fee.subtract(deposit);
        if (due.signum() <= 0) {
            due = new BigDecimal("0.00");
        }
        int coupons = due.divide(COUPON, 0, RoundingMode.DOWN).intValue();
        return new CopyFee(fee, due, coupons);
    }
}
