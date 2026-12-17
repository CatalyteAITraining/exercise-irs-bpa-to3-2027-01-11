package returns;

import java.math.BigDecimal;

/** The contract every tax rule today keeps. */
public interface TaxRule {
    BigDecimal amountFor(TaxReturn taxReturn);

    default boolean appliesTo(TaxReturn taxReturn) {
        return true;
    }
}
