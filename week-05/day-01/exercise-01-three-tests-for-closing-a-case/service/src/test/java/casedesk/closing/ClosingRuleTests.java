package casedesk.closing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tests of the closing rule alone. They need no web, no Spring and no database: build the rule with new. */
class ClosingRuleTests {

    private final ClosingRule rule = new ClosingRule();

    // Your first test goes here.

}
