package casedesk.copies;

import java.math.BigDecimal;

/** What the routine answers for one request: the fee, what is still due, and how many coupons pay for it. */
public record CopyFee(BigDecimal fee, BigDecimal due, int coupons) {
}
