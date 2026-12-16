package returns;

import java.math.BigDecimal;

/** One income line of a return: what it is, and its amount, zero or more. */
public record IncomeLine(String description, BigDecimal amount) {
    public IncomeLine {
        if (description == null || amount == null) {
            throw new IllegalArgumentException("every part of an income line is required");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("an income line cannot be negative: " + amount);
        }
    }
}
