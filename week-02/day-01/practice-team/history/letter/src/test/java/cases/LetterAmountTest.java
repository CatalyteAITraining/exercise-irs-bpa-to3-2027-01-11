package cases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class LetterAmountTest {

    @Test
    void roundsHalfADollarUp() {
        assertEquals(new BigDecimal("1875"), LetterAmount.wholeDollars(new BigDecimal("1874.50")));
    }

    @Test
    void roundsLessThanHalfDown() {
        assertEquals(new BigDecimal("1875"), LetterAmount.wholeDollars(new BigDecimal("1875.49")));
    }
}
