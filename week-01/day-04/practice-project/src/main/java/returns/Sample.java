package returns;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Today's six invented returns, the due date and the filing threshold. Every value is made up. */
public final class Sample {
    public static final LocalDate DUE = LocalDate.of(2027, 5, 3);
    public static final BigDecimal THRESHOLD = new BigDecimal("9250.00");

    public static List<TaxReturn> returns() {
        return List.of(
            r("R-1001", "Avery Lin",   FilingStatus.S, "48200.00",  "1250.00", "2027-04-28"),
            r("R-1002", "Blake Ortiz", FilingStatus.J, "96500.00",  "0.00",    "2027-05-02"),
            r("R-1003", "Casey Moore", FilingStatus.H, "8900.00",   "0.00",    "2027-05-08"),
            r("R-1004", "Dana Patel",  FilingStatus.J, "120000.00", "3400.50", "2027-05-20"),
            r("R-1005", "Emery Shaw",  FilingStatus.S, "9100.00",   "0.00",    "2027-04-17"),
            r("R-1006", "Finley Ward", FilingStatus.J, "75300.00",  "1250.00", "2027-05-06"));
    }

    /** R-1007: under the threshold, yet it owes 300.00. The afternoon's rule refuses it. */
    public static TaxReturn broken() {
        return r("R-1007", "Gale Hart", FilingStatus.S, "8000.00", "300.00", "2027-04-01");
    }

    private static TaxReturn r(String id, String name, FilingStatus s,
                               String income, String due, String received) {
        return new TaxReturn(id, name, s, new BigDecimal(income),
                             new BigDecimal(due), LocalDate.parse(received));
    }
}
