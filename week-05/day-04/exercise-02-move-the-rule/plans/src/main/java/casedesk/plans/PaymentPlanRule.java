package casedesk.plans;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** The case desk's payment plan, to be moved from CDPLN100. Its tests come first. */
public class PaymentPlanRule {

    public PaymentPlan planFor(String office, BigDecimal balance, int monthsAsked) {
        throw new UnsupportedOperationException("The rule is not written yet");
    }
}
