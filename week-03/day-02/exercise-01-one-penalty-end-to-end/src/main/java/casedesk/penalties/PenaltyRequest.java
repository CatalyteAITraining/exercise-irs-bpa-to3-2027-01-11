package casedesk.penalties;

import java.math.BigDecimal;
import java.time.LocalDate;

/** What a caller sends to record a late-payment penalty on a case. */
public record PenaltyRequest(
        BigDecimal unpaidTax,
        LocalDate dueOn,
        LocalDate paidOn,
        String workerNo,
        String note) {
}
