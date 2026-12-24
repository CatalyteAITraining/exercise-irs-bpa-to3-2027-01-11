package casedesk.closing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tests of the closing rule alone. They need no web, no Spring and no database: build the rule with new. */
class ClosingRuleTests {

    private final ClosingRule rule = new ClosingRule();

    @ParameterizedTest
    @CsvSource({"0.00, true", "4.99, true", "5.00, true", "5.01, false"})
    void aCaseMayStillOweFiveDollars(BigDecimal balanceDue, boolean mayClose) {
        assertEquals(mayClose, rule.mayClose(balanceDue));
    }
}
