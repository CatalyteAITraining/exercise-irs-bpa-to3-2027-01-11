package supplies;

import java.math.BigDecimal;

/** An order may cost 50.00. A cent more, and a supervisor must sign it. */
public class SignatureRule {

    private static final BigDecimal WITHOUT_SIGNATURE = new BigDecimal("50.00");

    public boolean needsSignature(BigDecimal amount) {
        return amount.compareTo(WITHOUT_SIGNATURE) > 0;
    }
}
