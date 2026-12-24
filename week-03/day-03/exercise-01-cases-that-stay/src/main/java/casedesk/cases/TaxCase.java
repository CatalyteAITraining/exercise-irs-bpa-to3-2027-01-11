package casedesk.cases;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One row of tax_case, and the return it is about. */
public class TaxCase {

    // Write two fields here: the case's key, caseId, and the return it is about, taxReturn.

    private String issue;
    private String status;
    private LocalDate openedOn;
    private LocalDate closedOn;
    private BigDecimal balanceDue;

    protected TaxCase() {
    }

    // When your two fields are written, delete the line with /* below, and the line with */ further down.
    /*
    // A new case, open from today. The database gives it its number.
    public TaxCase(TaxReturn taxReturn, String issue, BigDecimal balanceDue) {
        this.taxReturn = taxReturn;
        this.issue = issue;
        this.status = "open";
        this.openedOn = LocalDate.now();
        this.balanceDue = balanceDue;
    }

    public Integer getCaseId() {
        return caseId;
    }

    public TaxReturn getTaxReturn() {
        return taxReturn;
    }
    */

    public String getIssue() {
        return issue;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getOpenedOn() {
        return openedOn;
    }

    public LocalDate getClosedOn() {
        return closedOn;
    }

    public BigDecimal getBalanceDue() {
        return balanceDue;
    }
}
