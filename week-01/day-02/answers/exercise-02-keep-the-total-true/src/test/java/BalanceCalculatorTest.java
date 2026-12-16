import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Step 5: a test of my own, of the penalty rule on an amount owed. */
class BalanceCalculatorTest {

    @Test
    void penalty_isOnePeriod_at45DaysLate() {
        // arrange
        BalanceCalculator calculator = new BalanceCalculator();

        // act
        BigDecimal penalty = calculator.penalty(new BigDecimal("1234.25"), 45);

        // assert
        assertEquals(0, new BigDecimal("24.68").compareTo(penalty), "penalty " + penalty);
    }
}
