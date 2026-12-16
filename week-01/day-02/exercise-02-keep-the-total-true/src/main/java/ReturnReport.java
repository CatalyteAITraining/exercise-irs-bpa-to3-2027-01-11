import java.math.BigDecimal;
import java.math.RoundingMode;

/** The report of one return: its amounts, what is owed or refunded, and the late penalty. */
public class ReturnReport {

    /**
     * Works out the return's balance, refund and late penalty, and returns the report's lines.
     *
     * @param taxReturn the return, with at least one income line
     * @param tax the tax, already computed, two places after the point
     * @param payments the payments made, each two places after the point (the array may be empty)
     * @param daysLate how many days late the payment is, zero or more
     * @return the report, one line for each amount, each line ending with a line break
     */
    public static String report(TaxReturn taxReturn, BigDecimal tax, BigDecimal[] payments, int daysLate) {
        StringBuilder text = new StringBuilder();
        text.append("Return ").append(taxReturn.filerId)
            .append(", filing status ").append(taxReturn.filingStatus).append("\n");

        // Income: add up the lines.
        BigDecimal income = BigDecimal.ZERO;
        for (int i = 0; i < taxReturn.lineCount; i++) {
            income = income.add(taxReturn.incomeLines[i]);
        }
        text.append("Income total: ").append(money(income)).append("\n");

        // Standard deduction by filing status.
        BigDecimal deduction = switch (taxReturn.filingStatus) {
            case "S" -> new BigDecimal("10000.00");
            case "J" -> new BigDecimal("20000.00");
            case "H" -> new BigDecimal("15000.00");
            default -> throw new IllegalArgumentException("unknown filing status: " + taxReturn.filingStatus);
        };
        text.append("Standard deduction: ").append(money(deduction)).append("\n");
        text.append("Tax: ").append(money(tax)).append("\n");

        // Payments: add them up.
        BigDecimal paid = BigDecimal.ZERO;
        for (BigDecimal payment : payments) {
            paid = paid.add(payment);
        }
        text.append("Payments total: ").append(money(paid)).append("\n");

        // Balance and refund: tax minus payments, then split by its sign.
        BigDecimal difference = tax.subtract(paid);
        BigDecimal owed = BigDecimal.ZERO;
        BigDecimal refund = BigDecimal.ZERO;
        String outcome;
        if (difference.compareTo(BigDecimal.ZERO) > 0) {
            owed = difference;
            outcome = "amount owed";
        } else if (difference.compareTo(BigDecimal.ZERO) < 0) {
            refund = difference.negate();
            outcome = "refund due";
        } else {
            outcome = "nothing owed";
        }
        text.append("Outcome: ").append(outcome).append("\n");
        text.append("Amount owed: ").append(money(owed)).append("\n");
        text.append("Refund: ").append(money(refund)).append("\n");

        // Penalty: 2 percent of the amount owed for each full 30 days late, rounded once.
        if (daysLate < 0) {
            throw new IllegalArgumentException("days late is negative: " + daysLate);
        }
        int periods = daysLate / 30;
        BigDecimal penalty = owed.multiply(new BigDecimal("0.02"))
            .multiply(BigDecimal.valueOf(periods))
            .setScale(2, RoundingMode.HALF_EVEN);
        text.append("Days late: ").append(daysLate).append("\n");
        text.append("Full periods late: ").append(periods).append("\n");
        text.append("Penalty: ").append(money(penalty)).append("\n");
        text.append("Total due: ").append(money(owed.add(penalty))).append("\n");
        return text.toString();
    }

    /**
     * Writes an amount with two places after the point.
     *
     * @param amount an amount that needs no rounding to two places
     * @return the amount as text, such as 0.00 or 1234.25
     */
    static String money(BigDecimal amount) {
        return amount.setScale(2).toPlainString();
    }
}
