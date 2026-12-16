package gov.example.penalty;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PenaltyRuleTest {

    @Test
    void daysPerPeriod_is30() {
        int days = PenaltyRule.daysPerPeriod;

        assertEquals(30, days);
    }
}
