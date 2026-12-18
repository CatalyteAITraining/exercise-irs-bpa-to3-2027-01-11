package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RulesTest {
    private static TaxReturn filed(String income, String balanceDue) {
        return new TaxReturn("R-1007", "Gale Hart", FilingStatus.S,
                new BigDecimal(income), new BigDecimal(balanceDue),
                LocalDate.of(2027, 4, 1));
    }

    @Test
    void refusesABalanceUnderTheThreshold() {
        TaxReturn broken = filed("8000.00", "300.00");

        InvalidReturnException e = assertThrows(InvalidReturnException.class,
                () -> Rules.check(broken));

        assertEquals("R-1007", e.getReturnId());
        assertEquals("under-threshold-owes-nothing", e.getRule());
        assertEquals(0, new BigDecimal("300.00").compareTo(e.getAmount()));
    }

    @ParameterizedTest
    @CsvSource({"8000.00, 300.00", "9249.99, 0.01", "0.00, 12.00"})
    void refusesEveryBrokenCase(String income, String balanceDue) {
        assertThrows(InvalidReturnException.class,
                () -> Rules.check(filed(income, balanceDue)));
    }

    @Test
    void acceptsABalanceOnTheThreshold() {
        Rules.check(filed("9250.00", "0.01"));        // a throw here fails the test
    }
}
