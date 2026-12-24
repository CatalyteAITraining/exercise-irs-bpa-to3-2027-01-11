package practice;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One row of taxpayer. The database makes its key. */
@Entity
@Table(name = "taxpayer")
public class Taxpayer {
    @Id
    @GeneratedValue(
        strategy = GenerationType.IDENTITY)
    private Integer taxpayerId;

    private String taxpayerRef;
    private String fullName;
    private String city;

    protected Taxpayer() { }

    public Taxpayer(String taxpayerRef, String fullName, String city) {
        this.taxpayerRef = taxpayerRef;
        this.fullName = fullName;
        this.city = city;
    }

    public Integer getTaxpayerId() {
        return taxpayerId;
    }

    public String getTaxpayerRef() {
        return taxpayerRef;
    }

    public String getFullName() {
        return fullName;
    }

    public String getCity() {
        return city;
    }
}
