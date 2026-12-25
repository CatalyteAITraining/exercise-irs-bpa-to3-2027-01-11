package casedesk.cases;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** One row of tax_case, and the return it is about. */
@Entity
@Table(name = "tax_case")
public class TaxCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer caseId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "return_id")
    private TaxReturn taxReturn;

    private String issue;
    private String status;
    private LocalDate openedOn;
    private LocalDate closedOn;
    private BigDecimal balanceDue;

    protected TaxCase() {
    }

    /** A new case, open from today. The database gives it its number. */
    public TaxCase(TaxReturn taxReturn, String issue, BigDecimal balanceDue) {
        this.taxReturn = taxReturn;
        this.issue = issue;
        this.status = "open";
        this.openedOn = LocalDate.now();
        this.balanceDue = balanceDue;
    }

    /** The database wants both: the status "closed", and the closing date. */
    public void close(LocalDate day) {
        this.status = "closed";
        this.closedOn = day;
    }

    public Integer getCaseId() {
        return caseId;
    }

    public TaxReturn getTaxReturn() {
        return taxReturn;
    }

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
