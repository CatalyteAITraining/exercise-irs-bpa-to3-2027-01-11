package casedesk.cases;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One case, as the service shows it. */
public record CaseView(int caseId, String returnNo, String issue, String status, LocalDate openedOn,
        BigDecimal balanceDue) {
}
