package returns;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RuleReport {
    public static void main(String[] args) {
        TaxReturn r1001 = new AmendedReturn("R-1001", "S", new BigDecimal("48250.00"),
                new BigDecimal("6120.00"), new BigDecimal("5100.00"),
                LocalDate.of(2027, 5, 3), LocalDate.of(2027, 6, 14),
                new BigDecimal("300.00"));

        TaxRule[] rules = { new StandardDeduction(), new FlatCredit(), new LateFilingPenalty() };

        for (TaxRule rule : rules) {
            if (rule.appliesTo(r1001)) {
                System.out.println(rule.amountFor(r1001));
            } else {
                System.out.println("does not apply");
            }
        }
    }
}
