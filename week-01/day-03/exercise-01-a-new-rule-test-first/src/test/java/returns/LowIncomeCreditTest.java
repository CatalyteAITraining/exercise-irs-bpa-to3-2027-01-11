package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LowIncomeCreditTest {
    private static final LocalDate DUE = LocalDate.of(2028, 4, 17);

    private static TaxReturn returnWithIncome(String totalIncome) {
        return new TaxReturn("SYN-3190", "S", new BigDecimal(totalIncome),
                new BigDecimal("900.00"), new BigDecimal("900.00"), DUE, DUE);
    }

    @Test
    void creditApplies_whenIncomeIsJustBelowTheLimit() {
        assertTrue(new LowIncomeCredit().appliesTo(returnWithIncome("21499.99")));
    }

    @Test
    void creditDoesNotApply_atTheLimit() {
        assertFalse(new LowIncomeCredit().appliesTo(returnWithIncome("21500.00")));
    }

    @Test
    void creditIsTwoPercentOfIncome() {
        BigDecimal credit = new LowIncomeCredit().amountFor(returnWithIncome("19700.00"));
        assertEquals(0, credit.compareTo(new BigDecimal("394.00")), "credit " + credit);
    }
}
