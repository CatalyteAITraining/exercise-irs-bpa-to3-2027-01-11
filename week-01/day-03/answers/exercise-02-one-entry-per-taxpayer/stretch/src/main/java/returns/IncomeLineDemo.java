package returns;

import java.math.BigDecimal;

/** Makes one valid income line, then one with a negative amount, which the record refuses. */
public class IncomeLineDemo {

    /** Prints the valid line, then stops on the refused one. */
    public static void main(String[] args) {
        System.out.println(new IncomeLine("interest", new BigDecimal("318.75")));
        System.out.println(new IncomeLine("interest", new BigDecimal("-5.00")));
    }
}
