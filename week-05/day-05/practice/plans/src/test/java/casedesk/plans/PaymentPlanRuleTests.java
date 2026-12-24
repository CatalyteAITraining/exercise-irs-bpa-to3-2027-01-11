package casedesk.plans;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** What CDPLN100 does today. Every expected value comes from samples/a-trusted.csv, which the COBOL wrote. */
class PaymentPlanRuleTests {

    private final PaymentPlanRule rule = new PaymentPlanRule();

    /** Case 500101. */
    @Test
    void splitsABalanceIntoTwelvePayments() {
        PaymentPlan plan = rule.planFor("07", new BigDecimal("1200.00"), 12);

        assertEquals("00", plan.status().code());
        assertEquals(12, plan.months());
        assertEquals(new BigDecimal("15.00"), plan.charge());
        assertEquals(new BigDecimal("101.25"), plan.payment());
        assertEquals(new BigDecimal("101.25"), plan.lastPayment());
    }

    @ParameterizedTest(name = "case {0}")
    @CsvFileSource(files = "samples/a-trusted.csv", numLinesToSkip = 1)
    void givesWhatTheRoutineGives(String caseNo, String office, BigDecimal balance, int monthsAsked,
            String status, int months, BigDecimal charge, BigDecimal payment, BigDecimal lastPayment) {
        PaymentPlan plan = rule.planFor(office, balance, monthsAsked);

        assertEquals(status, plan.status().code());
        assertEquals(months, plan.months());
        assertEquals(charge, plan.charge());
        assertEquals(payment, plan.payment());
        assertEquals(lastPayment, plan.lastPayment());
    }

    // The odd results. The routine does this today, and only its owner can say whether it should.

    /** Case 500103: 1.25 percent of 1000.50 is 12.50625. */
    @Test
    void odd_theChargeIsCutOffAfterTheCent() {
        assertEquals(new BigDecimal("12.50"), rule.planFor("07", new BigDecimal("1000.50"), 10).charge());
    }

    /** Cases 500109 and 500110. */
    @Test
    void odd_exactlyTenThousandGetsTheShorterPlan() {
        assertEquals(24, rule.planFor("07", new BigDecimal("10000.00"), 36).months());
        assertEquals(36, rule.planFor("07", new BigDecimal("10000.01"), 36).months());
    }

    /** Case 500117. */
    @Test
    void odd_office14GetsElevenMonthsForTwelve() {
        assertEquals(11, rule.planFor("14", new BigDecimal("3000.00"), 0).months());
    }

    /** Case 500126: 18 months asked for. */
    @Test
    void odd_theSmallestPaymentCanShortenThePlan() {
        assertEquals(17, rule.planFor("07", new BigDecimal("400.00"), 18).months());
    }

    /** Case 500124. */
    @Test
    void odd_theLastPaymentCanBeOneCent() {
        assertEquals(new BigDecimal("0.01"), rule.planFor("07", new BigDecimal("74.09"), 12).lastPayment());
    }
}
