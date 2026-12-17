import java.math.BigDecimal;

/** The report of one return: its amounts, what is owed or refunded, and the late penalty. */
public class ReturnReport {

    /**
     * Returns the report's lines; the rules it prints come from TaxReturn, Payments and BalanceCalculator.
     *
     * @param taxReturn the return, with at least one income line
     * @param tax the tax, already computed, two places after the point
     * @param payments the payments made, each two places after the point (the array may be empty)
     * @param daysLate how many days late the payment is, zero or more
     * @return the report, one line for each amount, each line ending with a line break
     */
    public static String report(TaxReturn taxReturn, BigDecimal tax, BigDecimal[] payments, int daysLate) {
        StringBuilder text = new StringBuilder();
        text.append("Return ").append(taxReturn.getFilerId())
            .append(", filing status ").append(taxReturn.getFilingStatus()).append("\n");
        text.append("Income total: ").append(money(taxReturn.getIncomeTotal())).append("\n");

        // Standard deduction by filing status.
        BigDecimal deduction = switch (taxReturn.getFilingStatus()) {
            case "S" -> new BigDecimal("10000.00");
            case "J" -> new BigDecimal("20000.00");
            case "H" -> new BigDecimal("15000.00");
            default -> throw new IllegalArgumentException("unknown filing status: " + taxReturn.getFilingStatus());
        };
        text.append("Standard deduction: ").append(money(deduction)).append("\n");
        text.append("Tax: ").append(money(tax)).append("\n");

        Payments paid = new Payments();
        for (BigDecimal payment : payments) {
            paid.record(payment);
        }
        text.append("Payments total: ").append(money(paid.getTotal())).append("\n");

        BalanceCalculator calculator = new BalanceCalculator();
        int sign = calculator.difference(tax, paid).compareTo(BigDecimal.ZERO);
        String outcome = sign > 0 ? "amount owed" : sign < 0 ? "refund due" : "nothing owed";
        BigDecimal owed = calculator.amountOwed(tax, paid);
        BigDecimal penalty = calculator.penalty(owed, daysLate);
        text.append("Outcome: ").append(outcome).append("\n");
        text.append("Amount owed: ").append(money(owed)).append("\n");
        text.append("Refund: ").append(money(calculator.refund(tax, paid))).append("\n");
        text.append("Days late: ").append(daysLate).append("\n");
        text.append("Full periods late: ").append(BalanceCalculator.fullPeriods(daysLate)).append("\n");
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
