package returns;

import java.math.BigDecimal;

/** A made-up allowance by filing status code: S 8400.00, J 16800.00, H 12600.00. It applies to every return. */
public class StatusAllowance implements TaxRule {
    @Override
    public BigDecimal amountFor(TaxReturn taxReturn) {
        return switch (taxReturn.getFilingStatusCode()) {
            case "S" -> new BigDecimal("8400.00");
            case "J" -> new BigDecimal("16800.00");
            case "H" -> new BigDecimal("12600.00");
            default -> throw new IllegalArgumentException(
                    "unknown filing status code: " + taxReturn.getFilingStatusCode());
        };
    }
}
