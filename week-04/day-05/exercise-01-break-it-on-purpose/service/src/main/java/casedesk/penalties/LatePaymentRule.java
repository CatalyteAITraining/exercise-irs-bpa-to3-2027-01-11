package casedesk.penalties;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import org.springframework.stereotype.Component;

/** The late-payment penalty, as the desk's page states it. */
@Component
public class LatePaymentRule {

    private final LatePaymentSettings settings;

    public LatePaymentRule(LatePaymentSettings settings) {
        this.settings = settings;
    }

    /** The months from the due date to the payment. Part of a month counts as a month. */
    public int months(LocalDate dueOn, LocalDate paidOn) {
        int months = 0;
        // Always counted from dueOn: adding one month at a time to a moving date could drift.
        while (dueOn.plusMonths(months).isBefore(paidOn)) {
            months++;
        }
        return months;
    }

    public BigDecimal amount(BigDecimal unpaidTax, int months) {
        BigDecimal rate = settings.monthlyRate().multiply(BigDecimal.valueOf(months)).min(settings.maxRate());
        return unpaidTax.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
