package returns;

import java.math.BigDecimal;

/** A return that breaks a business rule: which return, which rule, and the amount that broke it. */
public class InvalidReturnException extends RuntimeException {
    private final String returnId;
    private final String rule;
    private final BigDecimal amount;

    public InvalidReturnException(String returnId, String rule, BigDecimal amount) {
        super(returnId + " breaks rule " + rule + " with amount " + amount);
        this.returnId = returnId;
        this.rule = rule;
        this.amount = amount;
    }

    public String returnId() { return returnId; }
    public String rule()     { return rule; }
    public BigDecimal amount() { return amount; }
}
