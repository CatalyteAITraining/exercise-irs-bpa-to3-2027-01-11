package casedesk.plans;

import java.math.BigDecimal;

/** The plan for one case: the output half of CDPLNREC. Every amount has two decimals. */
public record PaymentPlan(PlanStatus status, int months, BigDecimal charge, BigDecimal payment, BigDecimal lastPayment) {
}
