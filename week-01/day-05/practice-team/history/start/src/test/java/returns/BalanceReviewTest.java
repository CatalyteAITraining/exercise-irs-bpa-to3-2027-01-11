package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class BalanceReviewTest {

    @Test
    void aSmallBalanceIsOk() {
        assertEquals("OK", BalanceReview.check(new BigDecimal("250.00")));
    }

    @Test
    void aLargeBalanceIsSentForReview() {
        assertNotEquals("OK", BalanceReview.check(new BigDecimal("5000.00")));
    }
}
