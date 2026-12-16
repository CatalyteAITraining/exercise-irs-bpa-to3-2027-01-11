package gov.example.penalty;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;

class PeriodReadsWellTest {

    @Test
    void daysPerPeriod_is30() {
        assertThat(PenaltyRule.daysPerPeriod, is(30));
    }
}
