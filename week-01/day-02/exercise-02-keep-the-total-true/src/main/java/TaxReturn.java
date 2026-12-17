import java.math.BigDecimal;

/**
 * One filer's return: who files it, the filing status code, and the income lines with their total.
 * All names and amounts in this exercise are made up for the course.
 */
public class TaxReturn {
    String filerId;
    String filingStatus;
    BigDecimal[] incomeLines = new BigDecimal[20];
    int lineCount = 0;
    BigDecimal incomeTotal = BigDecimal.ZERO;

    /**
     * Makes a return with no income lines yet.
     *
     * @param filerId the filer's made-up identifier, such as SYN-0042
     * @param filingStatus the filing status code: S, J or H
     */
    public TaxReturn(String filerId, String filingStatus) {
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
     * Adds one income line and adds its amount to the income total.
     *
     * @param amount the line's amount, two places after the point
     */
    public void addIncomeLine(BigDecimal amount) {
        incomeLines[lineCount] = amount;
        lineCount++;
        incomeTotal = incomeTotal.add(amount);
    }

    /** @return the income total the return stores */
    public BigDecimal getIncomeTotal() {
        return incomeTotal;
    }
}
