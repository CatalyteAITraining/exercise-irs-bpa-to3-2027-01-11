package casedesk.copies;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** What CDCPY040 does today. Every expected value comes from samples/copies-trusted.csv. */
class CopyFeeRuleTests {

    private final CopyFeeRule rule = new CopyFeeRule();

    @ParameterizedTest(name = "case {0}")
    @CsvFileSource(files = "samples/copies-trusted.csv", numLinesToSkip = 1)
    void givesWhatTheRoutineGives(String caseNo, int pages, BigDecimal deposit,
            BigDecimal fee, BigDecimal due, int coupons) {
        CopyFee answer = rule.feeFor(pages, deposit);

        assertEquals(fee, answer.fee());
        assertEquals(due, answer.due());
        assertEquals(coupons, answer.coupons());
    }

    /** Case 600103: 101 pages at .085 are 8.585. */
    @Test
    void odd_theFeeIsCutOffAfterTheCent() {
        assertEquals(new BigDecimal("8.58"), rule.feeFor(101, new BigDecimal("0.00")).fee());
    }

    /** Case 600108: 4.80 too much was paid, and the answer does not say so. */
    @Test
    void odd_aDepositThatIsTooLargeIsNotMentioned() {
        assertEquals(new BigDecimal("0.00"), rule.feeFor(120, new BigDecimal("15.00")).due());
    }

    /** Cases 600105 and 600106. */
    @Test
    void odd_oneCentMoreNeedsAnotherCoupon() {
        assertEquals(2, rule.feeFor(120, new BigDecimal("0.20")).coupons());
        assertEquals(3, rule.feeFor(120, new BigDecimal("0.19")).coupons());
    }
}
