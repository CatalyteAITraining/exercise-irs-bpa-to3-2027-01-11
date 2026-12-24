package casedesk.penalties;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tests of the late-payment rule. They need no web, no Spring and no store: build the rule with new. */
class LatePaymentRuleTests {

    private final LatePaymentRule rule = new LatePaymentRule(
            new LatePaymentSettings(new BigDecimal("0.005"), new BigDecimal("0.25")));

    @ParameterizedTest
    @CsvSource({
            "2026-04-15, 2026-04-15,  0",
            "2026-04-15, 2026-04-16,  1",
            "2026-04-15, 2026-05-15,  1",
            "2026-04-15, 2026-05-16,  2",
            "2026-04-15, 2026-07-02,  3",
            "2022-04-15, 2026-06-15, 50",
            "2022-04-15, 2026-07-20, 52"
    })
    void countsPartOfAMonthAsAMonth(LocalDate dueOn, LocalDate paidOn, int months) {
        assertEquals(months, rule.months(dueOn, paidOn));
    }

    @ParameterizedTest
    @CsvSource({
            "1480.00,  1,   7.40",
            "1480.00,  2,  14.80",
            "1480.00,  3,  22.20",
            " 101.00,  1,   0.51",
            " 101.00,  3,   1.52",
            " 840.00, 50, 210.00",
            " 840.00, 52, 210.00"
    })
    void worksOutTheAmountAndRoundsOnce(BigDecimal unpaidTax, int months, BigDecimal amount) {
        assertEquals(amount, rule.amount(unpaidTax, months));
    }
}
