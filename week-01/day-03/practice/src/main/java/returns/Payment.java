package returns;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Payment(String paymentId, BigDecimal amount, LocalDate receivedOn) {
    public Payment {
        if (paymentId == null || amount == null || receivedOn == null) {
            throw new IllegalArgumentException("every part of a payment is required");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("a payment must be more than zero: " + amount);
        }
    }
}
