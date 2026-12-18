package returns;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One made-up tax return. Every name, number and date in this project is made up for the course. */
public class TaxReturn {
    private final String returnId;
    private final String filingStatusCode;
    private final BigDecimal totalIncome;
    private final BigDecimal taxAssessed;
    private final BigDecimal paymentsMade;
    private final LocalDate dueDate;
    private final LocalDate receivedDate;

    public TaxReturn(String returnId, String filingStatusCode, BigDecimal totalIncome,
                     BigDecimal taxAssessed, BigDecimal paymentsMade,
                     LocalDate dueDate, LocalDate receivedDate) {
        if (returnId == null || filingStatusCode == null || totalIncome == null
                || taxAssessed == null || paymentsMade == null
                || dueDate == null || receivedDate == null) {
            throw new IllegalArgumentException("every field of a return is required");
        }
        if (totalIncome.signum() < 0) {
            throw new IllegalArgumentException("total income cannot be negative");
        }
        this.returnId = returnId;
        this.filingStatusCode = filingStatusCode;
        this.totalIncome = totalIncome;
        this.taxAssessed = taxAssessed;
        this.paymentsMade = paymentsMade;
        this.dueDate = dueDate;
        this.receivedDate = receivedDate;
    }

    public String getReturnId() { return returnId; }
    public String getFilingStatusCode() { return filingStatusCode; }
    public BigDecimal getTotalIncome() { return totalIncome; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReceivedDate() { return receivedDate; }

    /** The tax assessed less the payments made; below zero when the return paid too much. */
    public BigDecimal balanceDue() {
        return taxAssessed.subtract(paymentsMade);
    }

    @Override
    public String toString() {
        return "TaxReturn " + returnId + ", balance due " + balanceDue();
    }
}
