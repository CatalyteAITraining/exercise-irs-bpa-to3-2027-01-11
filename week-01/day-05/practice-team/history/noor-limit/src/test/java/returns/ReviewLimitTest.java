package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Noor's test of the new limit, 1500.00. */
class ReviewLimitTest {

    @Test
    void exactlyTheLimitIsOk() {
        assertEquals("OK", BalanceReview.check(new BigDecimal("1500.00")));
    }

    @Test
    void theMessageNamesTheNewLimit() {
        String message = BalanceReview.check(new BigDecimal("1500.01"));
        assertTrue(message.endsWith("over 1500.00"), message);
    }
}
