package casedesk.copies;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** What CDCPY040 does today. Every expected value comes from samples/copies-trusted.csv. */
class CopyFeeRuleTests {

    private final CopyFeeRule rule = new CopyFeeRule();

    /** Case 600102. */
    @Test
    void aHundredPagesCostEightFifty() {
        CopyFee answer = rule.feeFor(100, new BigDecimal("0.00"));

        assertEquals(new BigDecimal("8.50"), answer.fee());
        assertEquals(new BigDecimal("8.50"), answer.due());
        assertEquals(2, answer.coupons());
    }
}
