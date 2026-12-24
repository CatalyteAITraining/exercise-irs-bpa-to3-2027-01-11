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
}
