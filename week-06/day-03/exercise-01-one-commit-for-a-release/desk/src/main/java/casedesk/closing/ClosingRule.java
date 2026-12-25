package casedesk.closing;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

/** When a case owes little enough to be closed. */
@Component
public class ClosingRule {

    private static final BigDecimal MOST_LEFT_OVER = new BigDecimal("5.00");

    public boolean mayClose(BigDecimal balanceDue) {
        return balanceDue.compareTo(MOST_LEFT_OVER) <= 0;
    }
}
