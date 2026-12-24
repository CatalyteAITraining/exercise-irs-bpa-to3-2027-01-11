package casedesk.reports;

import java.math.BigDecimal;

/** One office's line in the report of open cases. */
public record OfficeRow(String office, int openCases, BigDecimal balanceDue, int place) {
}
