import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Step 5, the other split's test: the penalty on SYN-0042's amount owed at 45 days late. */
class LatePenaltyTest {

    @Test
    void of_givesOnePeriod_at45DaysLate() {
        // arrange
        BigDecimal owed = new BigDecimal("1234.25");

        // act
        BigDecimal penalty = LatePenalty.of(owed, 45);

        // assert
        assertEquals(0, penalty.compareTo(new BigDecimal("24.68")), "penalty " + penalty);
    }
}
