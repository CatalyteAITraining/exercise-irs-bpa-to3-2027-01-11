package cases;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class SmallBalanceRuleTest {

    private final SmallBalanceRule rule = new SmallBalanceRule();

    private static TaxCase owing(String balance) {
        return new TaxCase(1042, "late payment", CaseStatus.OPEN, LocalDate.of(2026, 11, 2), new BigDecimal(balance));
    }

    @Test
    void closesACaseThatOwesLittle() {
        assertTrue(rule.mayClose(owing("10.00")));
    }

    @Test
    void closesACaseThatOwesExactlyTheLimit() {
        assertTrue(rule.mayClose(owing("25.00")));
    }

    @Test
    void keepsACaseThatOwesMore() {
        assertFalse(rule.mayClose(owing("40.00")));
    }
}
