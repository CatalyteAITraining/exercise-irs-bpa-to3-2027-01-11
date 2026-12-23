package cases;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Shows one case with the balance you type: java -cp target/classes cases.Main 40.00 */
public class Main {

    public static void main(String[] args) {
        TaxCase taxCase = new TaxCase(1042, "late payment", CaseStatus.OPEN, LocalDate.of(2026, 11, 2),
                new BigDecimal(args[0]));
        String answer = new SmallBalanceRule().mayClose(taxCase) ? "may close" : "stays open";
        System.out.println("Case " + taxCase.caseId() + ", balance " + taxCase.balanceDue() + ": " + answer);
    }
}
