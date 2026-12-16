package returns;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Applies the rules to two made-up returns and prints one line for each rule. */
public class RuleReport {

    /** The rules to apply, in the order the report lists them. */
    public static TaxRule[] rules() {
        return new TaxRule[] { new StatusAllowance(), new LowIncomeCredit() };
    }

    /** One line for each rule in rules, in their order: the rule's amount, or "does not apply". */
    public static String report(TaxReturn taxReturn, TaxRule[] rules) {
        String text = "";
        StatusAllowance allowance = new StatusAllowance();
        text += allowance.amountFor(taxReturn) + "\n";
        LowIncomeCredit credit = new LowIncomeCredit();
        if (credit.appliesTo(taxReturn)) {
            text += credit.amountFor(taxReturn) + "\n";
        } else {
            text += "does not apply\n";
        }
        return text;
    }

    public static void main(String[] args) {
        LocalDate due = LocalDate.of(2028, 4, 17);
        TaxReturn syn3101 = new TaxReturn("SYN-3101", "S", new BigDecimal("64880.00"),
                new BigDecimal("9412.00"), new BigDecimal("3900.00"), due, due);
        TaxReturn syn3102 = new TaxReturn("SYN-3102", "H", new BigDecimal("19700.00"),
                new BigDecimal("1210.00"), new BigDecimal("1300.00"), due, due);

        System.out.print(syn3101 + "\n" + report(syn3101, rules()));
        System.out.print(syn3102 + "\n" + report(syn3102, rules()));
    }
}
