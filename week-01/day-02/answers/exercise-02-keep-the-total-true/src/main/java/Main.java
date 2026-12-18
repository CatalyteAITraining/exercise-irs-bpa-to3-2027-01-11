import java.math.BigDecimal;

/** Prints each sample return's stored income total, then its report. */
public class Main {

    /** @param args not used */
    public static void main(String[] args) {
        TaxReturn first = SampleReturns.syn0042();
        System.out.println("Stored income total of " + first.getFilerId() + ": " + first.getIncomeTotal());
        System.out.print(ReturnReport.report(first, new BigDecimal("6584.25"),
                new BigDecimal[] {new BigDecimal("4950.00"), new BigDecimal("400.00")}, 45));
        System.out.println();

        TaxReturn second = SampleReturns.syn0043();
        System.out.println("Stored income total of " + second.getFilerId() + ": " + second.getIncomeTotal());
        System.out.print(ReturnReport.report(second, new BigDecimal("1900.00"),
                new BigDecimal[] {new BigDecimal("2000.00"), new BigDecimal("150.00")}, 60));
    }
}
