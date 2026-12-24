package casedesk.plans;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** What CDPRI200 does today. Every expected value comes from samples/b-trusted.csv, which the COBOL wrote. */
class CasePriorityRuleTests {

    private final CasePriorityRule rule = new CasePriorityRule();

    @ParameterizedTest(name = "case {0}")
    @CsvFileSource(files = "samples/b-trusted.csv", numLinesToSkip = 1)
    void givesWhatTheRoutineGives(String caseNo, BigDecimal balance, int daysOpen, int points) {
        assertEquals(points, rule.points(balance, daysOpen));
    }

    /** Cases 500310 and 500311: one cent more, and the case goes from the top of the list to its end. */
    @Test
    void odd_aHundredPointsBecomeNone() {
        assertEquals(99, rule.points(new BigDecimal("24999.99"), 90));
        assertEquals(0, rule.points(new BigDecimal("25000.00"), 30));
    }
}
