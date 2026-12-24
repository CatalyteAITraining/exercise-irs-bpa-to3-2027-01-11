package cases;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Decides whether a taxpayer gets a reminder about a case. */
public class ReminderRule {

    private static final int DAYS = 60;

    public boolean isDue(TaxCase taxCase, LocalDate today) {
        long daysOpen = ChronoUnit.DAYS.between(taxCase.openedOn(), today);
        return taxCase.status() != CaseStatus.CLOSED
                && taxCase.balanceDue().signum() > 0
                && daysOpen >= DAYS;
    }
}
