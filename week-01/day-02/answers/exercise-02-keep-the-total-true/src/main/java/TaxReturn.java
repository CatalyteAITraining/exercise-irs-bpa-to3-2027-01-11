import java.math.BigDecimal;
import java.util.Arrays;

/**
 * One filer's return: who files it, the filing status code, and the income lines with their total.
 * All names and amounts in this exercise are made up for the course.
 */
public class TaxReturn {
    private final String filerId;
    private final String filingStatus;
    private final BigDecimal[] incomeLines = new BigDecimal[20];
    private int lineCount = 0;
    private BigDecimal incomeTotal = BigDecimal.ZERO;

    /**
     * Makes a return with no income lines yet.
     *
     * @param filerId the filer's made-up identifier, such as SYN-0042
     * @param filingStatus the filing status code: S, J or H
     * @throws IllegalArgumentException when the filer id is missing or the status is not S, J or H
     */
    public TaxReturn(String filerId, String filingStatus) {
        if (filerId == null || filerId.isBlank()) {
            throw new IllegalArgumentException("filer id is required");
        }
        if (filingStatus == null
                || !(filingStatus.equals("S") || filingStatus.equals("J") || filingStatus.equals("H"))) {
            throw new IllegalArgumentException("unknown filing status: " + filingStatus);
        }
        this.filerId = filerId;
        this.filingStatus = filingStatus;
    }

    /** @return the filer's identifier */
    public String getFilerId() {
        return filerId;
    }

    /** @return the filing status code */
    public String getFilingStatus() {
        return filingStatus;
    }

    /**
     * Adds one income line and adds its amount to the income total. It checks the amount and the room
     * left before it changes anything, so a refused line leaves the return as it was.
     *
     * @param amount the line's amount, two places after the point, zero or more
     * @throws IllegalArgumentException when the amount is missing or negative
     * @throws IllegalStateException when the return already holds 20 lines
     */
    public void addIncomeLine(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("income line is missing or negative: " + amount);
        }
        if (lineCount == incomeLines.length) {
            throw new IllegalStateException("no room for another income line");
        }
        incomeLines[lineCount] = amount;
        lineCount++;
        incomeTotal = incomeTotal.add(amount);
    }

    /** @return the income total, always the sum of the lines */
    public BigDecimal getIncomeTotal() {
        return incomeTotal;
    }

    /** @return a copy of the income lines, never the array itself */
    public BigDecimal[] getIncomeLines() {
        return Arrays.copyOf(incomeLines, lineCount);
    }
}
