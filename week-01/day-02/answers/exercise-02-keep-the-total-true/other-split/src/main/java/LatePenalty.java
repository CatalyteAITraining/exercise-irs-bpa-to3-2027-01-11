import java.math.BigDecimal;
import java.math.RoundingMode;

/** The late penalty rule. */
public class LatePenalty {
    public static int periods(int daysLate) {
        return switch (daysLate / 30) {
            case 0 -> 0;
            default -> daysLate / 30;
        };
    }

    public static BigDecimal of(BigDecimal owed, int daysLate) {
        return owed.multiply(new BigDecimal("0.02")).multiply(BigDecimal.valueOf(periods(daysLate)))
            .setScale(2, RoundingMode.HALF_EVEN);
    }
}
