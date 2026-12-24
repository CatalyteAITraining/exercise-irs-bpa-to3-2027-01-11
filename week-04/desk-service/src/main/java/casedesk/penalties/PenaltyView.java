package casedesk.penalties;

import java.math.BigDecimal;

/** The answer to a recorded penalty. */
public record PenaltyView(Integer penaltyId, int caseId, int months, BigDecimal amount) {
}
