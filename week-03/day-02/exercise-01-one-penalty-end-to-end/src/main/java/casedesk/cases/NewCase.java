package casedesk.cases;

import java.math.BigDecimal;

/** What a caller sends to open a case. */
public record NewCase(
        String returnNo,
        String issue,
        BigDecimal balanceDue) {
}
