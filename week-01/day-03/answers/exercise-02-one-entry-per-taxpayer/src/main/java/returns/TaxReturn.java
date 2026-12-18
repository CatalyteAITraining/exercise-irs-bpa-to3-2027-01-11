package returns;

import java.math.BigDecimal;

/** One made-up return: who filed it, for which tax year, its filing status and its total income. */
public class TaxReturn {
    private final String returnId;
    private final String taxpayerId;
    private final int taxYear;
    private final FilingStatus filingStatus;
    private final BigDecimal totalIncome;

    /** Makes a return. The filing status arrives as a one-letter code, S, J or H, as a file gives it. */
    public TaxReturn(String returnId, String taxpayerId, int taxYear, String filingStatusCode,
                     BigDecimal totalIncome) {
        if (returnId == null || taxpayerId == null || filingStatusCode == null || totalIncome == null) {
            throw new IllegalArgumentException("every field of a return is required");
        }
        if (totalIncome.signum() < 0) {
            throw new IllegalArgumentException("total income cannot be negative");
        }
        this.returnId = returnId;
        this.taxpayerId = taxpayerId;
        this.taxYear = taxYear;
        this.filingStatus = FilingStatus.fromCode(filingStatusCode);
        this.totalIncome = totalIncome;
    }

    public String getReturnId() { return returnId; }
    public String getTaxpayerId() { return taxpayerId; }
    public int getTaxYear() { return taxYear; }
    public FilingStatus getFilingStatus() { return filingStatus; }
    public BigDecimal getTotalIncome() { return totalIncome; }

    /** The standard deduction of this return's filing status. */
    public BigDecimal standardDeduction() {
        return filingStatus.getStandardDeduction();
    }

    /** Total income less the standard deduction, never below 0.00. */
    public BigDecimal taxableIncome() {
        return totalIncome.subtract(standardDeduction()).max(new BigDecimal("0.00"));
    }
}
