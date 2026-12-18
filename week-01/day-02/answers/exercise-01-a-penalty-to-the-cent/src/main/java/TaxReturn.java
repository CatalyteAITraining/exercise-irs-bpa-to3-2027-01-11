import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * One made-up tax return: its income lines, its filing-status code, its tax and its payments, and
 * the rules that use them. You write its fields and methods (steps 2 to 6 of the README).
 */
public class TaxReturn {

    BigDecimal[] incomeLines = new BigDecimal[20];
    int lineCount = 0;
    String statusCode;
    BigDecimal tax;
    BigDecimal payments;

    void addIncomeLine(BigDecimal amount) {
        this.incomeLines[this.lineCount] = amount;
        this.lineCount++;
    }

    BigDecimal getIncomeTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < lineCount; i++) {
            total = total.add(incomeLines[i]);
        }
        return total;
    }

    boolean hasStatus(String code) {
        return statusCode.equals(code);
    }

    BigDecimal deduction() {
        return switch (statusCode) {
            case "S" -> new BigDecimal("10000.00");
            case "J" -> new BigDecimal("20000.00");
            case "H" -> new BigDecimal("15000.00");
            default -> throw new IllegalArgumentException("unknown filing status: " + statusCode);
        };
    }

    BigDecimal amountOwed() {
        BigDecimal difference = tax.subtract(payments);
        if (difference.compareTo(BigDecimal.ZERO) > 0) {
            return difference;
        }
        return new BigDecimal("0.00");
    }

    BigDecimal refund() {
        BigDecimal difference = payments.subtract(tax);
        if (difference.compareTo(BigDecimal.ZERO) > 0) {
            return difference;
        }
        return new BigDecimal("0.00");
    }

    BigDecimal penalty(int daysLate) {
        int periods = daysLate / 30;
        BigDecimal raw = amountOwed().multiply(new BigDecimal("0.02")).multiply(BigDecimal.valueOf(periods));
        return raw.setScale(2, RoundingMode.HALF_EVEN);
    }
}
