package returns;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Your test: the message tells the reader what to do. */
class MessageTest {

    @Test
    void theMessageSaysWhatToDo() {
        String message = BalanceReview.check(new BigDecimal("5000.00"));
        assertTrue(message.startsWith("Send to a reviewer"), message);
    }
}
