package supplies;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tests of the rule alone: no web, no Spring, no database. */
class SignatureRuleTests {

    private final SignatureRule rule = new SignatureRule();

    // Morning: one test, with a row for each amount.

}
