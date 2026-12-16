package returns;

import java.math.BigDecimal;

/** One tax rule: whether it applies to a return, and its amount for that return. */
public interface TaxRule {
    BigDecimal amountFor(TaxReturn taxReturn);

    default boolean appliesTo(TaxReturn taxReturn) {
        return true;
    }
}
