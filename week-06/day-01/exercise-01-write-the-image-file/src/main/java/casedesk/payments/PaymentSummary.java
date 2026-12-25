package casedesk.payments;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A case's payments in one line. Without a posted payment, lastPostedOn is empty. */
public record PaymentSummary(int caseId, int payments, BigDecimal paid, LocalDate lastPostedOn) {
}
