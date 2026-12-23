package casedesk.cases;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One row of tax_return. Only the columns this service reads are mapped. */
@Entity
@Table(name = "tax_return")
public class TaxReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer returnId;

    private String returnNo;
    private int taxYear;

    protected TaxReturn() {
    }

    public Integer getReturnId() {
        return returnId;
    }

    public String getReturnNo() {
        return returnNo;
    }

    public int getTaxYear() {
        return taxYear;
    }
}
