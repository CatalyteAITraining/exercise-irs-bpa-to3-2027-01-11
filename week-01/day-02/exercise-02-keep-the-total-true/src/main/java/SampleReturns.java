import java.math.BigDecimal;

/** The two made-up returns the program prints. */
public class SampleReturns {

    /** @return the return SYN-0042: wages of 52,400.00 and interest of 318.75 */
    public static TaxReturn syn0042() {
        TaxReturn taxReturn = new TaxReturn("SYN-0042", "S");
        taxReturn.addIncomeLine(new BigDecimal("52400.00"));
        // The interest line comes from the old import step, which writes it into the array.
        taxReturn.incomeLines[taxReturn.lineCount] = new BigDecimal("318.75");
        taxReturn.lineCount++;
        return taxReturn;
    }

    /** @return the return SYN-0043: wages of 30,500.00 */
    public static TaxReturn syn0043() {
        TaxReturn taxReturn = new TaxReturn("SYN-0043", "J");
        taxReturn.addIncomeLine(new BigDecimal("30500.00"));
        return taxReturn;
    }
}
