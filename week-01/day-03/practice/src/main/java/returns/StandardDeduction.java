package returns;

import java.math.BigDecimal;

public class StandardDeduction implements TaxRule {
    @Override
    public BigDecimal amountFor(TaxReturn taxReturn) {
        return switch (taxReturn.getFilingStatusCode()) {
            case "S" -> new BigDecimal("10000.00");
            case "J" -> new BigDecimal("20000.00");
            case "H" -> new BigDecimal("15000.00");
            default -> throw new IllegalArgumentException(
                    "unknown filing status code: " + taxReturn.getFilingStatusCode());
        };
    }
}
