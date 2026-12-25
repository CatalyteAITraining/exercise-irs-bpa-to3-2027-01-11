package casedesk.payments;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One payment on a case, as the desk keeps it. */
public record Payment(LocalDate paidOn, LocalDate postedOn, BigDecimal amount) {
}
