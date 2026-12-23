package cases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class TaxCaseTest {

    private static TaxCase owing(String balance) {
        return new TaxCase(1042, "late payment", CaseStatus.OPEN, LocalDate.of(2026, 11, 2), new BigDecimal(balance));
    }

    @Test
    void keepsTheBalanceItIsGiven() {
        assertEquals(new BigDecimal("1875.00"), owing("1875.00").balanceDue());
    }

    @Test
    void refusesABalanceBelowZero() {
        assertThrows(IllegalArgumentException.class, () -> owing("-0.01"));
    }
}
