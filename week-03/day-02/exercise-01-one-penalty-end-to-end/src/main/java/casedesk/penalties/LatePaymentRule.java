package casedesk.penalties;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Component;

/** The late-payment penalty, worked out by the rule on the desk's page. It knows nothing about requests or cases. */
@Component
public class LatePaymentRule {

    private final LatePaymentSettings settings;

    public LatePaymentRule(LatePaymentSettings settings) {
        this.settings = settings;
    }

    /** The months from dueOn to paidOn. Part of a month counts as a month. */
    public int months(LocalDate dueOn, LocalDate paidOn) {
        throw new UnsupportedOperationException("Not written yet.");
    }

    /** The penalty on the unpaid tax for that many months, in cents. */
    public BigDecimal amount(BigDecimal unpaidTax, int months) {
        throw new UnsupportedOperationException("Not written yet.");
    }
}
