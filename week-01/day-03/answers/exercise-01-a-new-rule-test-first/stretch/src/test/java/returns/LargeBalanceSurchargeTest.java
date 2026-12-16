package returns;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LargeBalanceSurchargeTest {
    private static final LocalDate DUE = LocalDate.of(2028, 4, 17);

    private static TaxReturn returnOwing(String balanceDue) {
        return new TaxReturn("SYN-3191", "J", new BigDecimal("70000.00"),
                new BigDecimal(balanceDue), new BigDecimal("0.00"), DUE, DUE);
    }

    @ParameterizedTest(name = "{index}: balance due {0} -> applies {1}")
    @CsvSource({
        "0.00,     false",
        "4999.99,  false",
        "5000.00,  true",
        "5000.01,  true",
        "12000.00, true"
    })
    void decidesWhetherTheSurchargeApplies(String balanceDue, boolean expected) {
        assertEquals(expected, new LargeBalanceSurcharge().appliesTo(returnOwing(balanceDue)));
    }

    @ParameterizedTest(name = "{index}: balance due {0} -> surcharge {1}")
    @CsvSource({
        "5000.00,  75.00",
        "5003.00,  75.04",
        "12000.00, 180.00"
    })
    void surchargeIsOneAndAHalfPercent(String balanceDue, BigDecimal expected) {
        BigDecimal surcharge = new LargeBalanceSurcharge().amountFor(returnOwing(balanceDue));
        assertEquals(0, surcharge.compareTo(expected), "surcharge " + surcharge);
    }
}
