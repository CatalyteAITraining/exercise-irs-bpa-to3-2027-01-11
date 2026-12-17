import java.math.BigDecimal;

/** A return that breaks a business rule: which return, which rule, and the amount that broke it. */
class InvalidReturnException extends RuntimeException {
    private final String returnId;
    private final String rule;
    private final BigDecimal amount;

    InvalidReturnException(String returnId, String rule, BigDecimal amount) {
        super(returnId + " breaks rule " + rule + " with amount " + amount);
        this.returnId = returnId;
        this.rule = rule;
        this.amount = amount;
    }

    String getReturnId() { return returnId; }
    String getRule() { return rule; }
    BigDecimal getAmount() { return amount; }
}
