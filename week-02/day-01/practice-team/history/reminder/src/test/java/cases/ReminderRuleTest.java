package cases;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ReminderRuleTest {

    private static final LocalDate OPENED = LocalDate.of(2026, 11, 2);
    private final ReminderRule rule = new ReminderRule();
    private final TaxCase open =
            new TaxCase(1042, "late payment", CaseStatus.OPEN, OPENED, new BigDecimal("1875.00"));

    @Test
    void remindsAfterNinetyDays() {
        assertTrue(rule.isDue(open, OPENED.plusDays(90)));
    }

    @Test
    void waitsOnTheFirstDays() {
        assertFalse(rule.isDue(open, OPENED.plusDays(5)));
    }
}
