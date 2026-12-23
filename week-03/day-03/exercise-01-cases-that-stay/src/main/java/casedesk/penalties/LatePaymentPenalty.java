package casedesk.penalties;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One late-payment penalty on one case. The store gives it its number when it saves it. */
public class LatePaymentPenalty {

    private Integer penaltyId;
    private int caseId;
    private BigDecimal unpaidTax;
    private LocalDate dueOn;
    private LocalDate paidOn;
    private int months;
    private BigDecimal amount;

    /** Not for our code. Wednesday's library needs a constructor with no arguments. */
    protected LatePaymentPenalty() {
    }

    public LatePaymentPenalty(int caseId, BigDecimal unpaidTax, LocalDate dueOn, LocalDate paidOn, int months,
            BigDecimal amount) {
        this.caseId = caseId;
        this.unpaidTax = unpaidTax;
        this.dueOn = dueOn;
        this.paidOn = paidOn;
        this.months = months;
        this.amount = amount;
    }

    /** Empty until the penalty is saved. */
    public Integer getPenaltyId() {
        return penaltyId;
    }

    void setPenaltyId(Integer penaltyId) {
        this.penaltyId = penaltyId;
    }

    public int getCaseId() {
        return caseId;
    }

    public BigDecimal getUnpaidTax() {
        return unpaidTax;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }

    public LocalDate getPaidOn() {
        return paidOn;
    }

    public int getMonths() {
        return months;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
