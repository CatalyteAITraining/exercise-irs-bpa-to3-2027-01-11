package casedesk.cases;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** The desk's 12 made-up cases, 1041 to 1052. The next case opened is 1053. */
public class SampleCases {

    public static List<CaseView> all() {
        return List.of(
                sample(1041, "R-1002", "late filing", "closed", "2026-05-04", "0.00"),
                sample(1042, "R-1001", "income mismatch", "open", "2026-06-02", "1250.00"),
                sample(1043, "R-1001", "late filing", "on hold", "2026-06-09", "310.40"),
                sample(1044, "R-1003", "missing form", "open", "2026-06-22", "90.00"),
                sample(1045, "R-1002", "income mismatch", "open", "2026-07-06", "2400.00"),
                sample(1046, "R-1004", "late filing", "open", "2026-07-13", "75.00"),
                sample(1047, "R-1004", "missing form", "closed", "2026-07-13", "120.00"),
                sample(1048, "R-1002", "missing form", "on hold", "2026-07-20", "560.00"),
                sample(1049, "R-1002", "math error", "open", "2026-08-24", "180.00"),
                sample(1050, "R-1005", "late payment", "open", "2026-07-27", "0.00"),
                sample(1051, "R-1006", "late payment", "open", "2026-08-03", "0.00"),
                sample(1052, "R-1004", "late payment", "closed", "2026-08-10", "0.00"));
    }

    private static CaseView sample(int caseId, String returnNo, String issue, String status, String openedOn,
            String balanceDue) {
        return new CaseView(caseId, returnNo, issue, status, LocalDate.parse(openedOn), new BigDecimal(balanceDue));
    }
}
