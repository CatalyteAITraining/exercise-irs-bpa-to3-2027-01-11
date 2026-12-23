package practice;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** One row of tax_return, and the taxpayer who filed it. */
@Entity
@Table(name = "tax_return")
public class FiledReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer returnId;

    private String returnNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taxpayer_id")
    private Taxpayer taxpayer;

    protected FiledReturn() {
    }

    public Integer getReturnId() {
        return returnId;
    }

    public String getReturnNo() {
        return returnNo;
    }

    public Taxpayer getTaxpayer() {
        return taxpayer;
    }
}
