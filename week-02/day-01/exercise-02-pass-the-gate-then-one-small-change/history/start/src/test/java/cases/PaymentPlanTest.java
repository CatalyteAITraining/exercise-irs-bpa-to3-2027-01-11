package cases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class PaymentPlanTest {

    private static List<BigDecimal> amounts(String... amounts) {
        return List.of(amounts).stream().map(BigDecimal::new).toList();
    }

    @Test
    void splitsABalanceThatDividesEvenly() {
        assertEquals(amounts("30.00", "30.00", "30.00"), PaymentPlan.split(new BigDecimal("90.00"), 3));
    }

    @Test
    void lastPaymentTakesWhatIsLeft() {
        assertEquals(amounts("33.33", "33.33", "33.34"), PaymentPlan.split(new BigDecimal("100.00"), 3));
    }

    @Test
    void everyOtherPaymentIsCutDownToTheCent() {
        assertEquals(amounts("66.66", "66.66", "66.68"), PaymentPlan.split(new BigDecimal("200.00"), 3));
    }

    @Test
    void onePaymentIsTheWholeBalance() {
        assertEquals(amounts("1875.00"), PaymentPlan.split(new BigDecimal("1875.00"), 1));
    }
}
