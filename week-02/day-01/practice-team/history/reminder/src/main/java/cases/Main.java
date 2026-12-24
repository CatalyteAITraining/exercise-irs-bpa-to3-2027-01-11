package cases;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Shows case 1042 with a status and a number of days open: java -cp target/classes cases.Main OPEN 60 */
public class Main {

    public static void main(String[] args) {
        LocalDate openedOn = LocalDate.of(2026, 11, 2);
        TaxCase taxCase = new TaxCase(1042, "late payment", CaseStatus.valueOf(args[0]), openedOn,
                new BigDecimal("1875.00"));
        LocalDate today = openedOn.plusDays(Integer.parseInt(args[1]));
        System.out.println("Case " + taxCase.caseId() + ", " + taxCase.status() + ", day " + args[1]
                + ": " + (new ReminderRule().isDue(taxCase, today) ? "reminder due" : "no reminder"));
    }
}
