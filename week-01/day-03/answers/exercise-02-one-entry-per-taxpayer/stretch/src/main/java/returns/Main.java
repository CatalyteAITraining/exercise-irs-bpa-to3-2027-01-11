package returns;

import java.util.List;
import java.util.Map;

/** Loads the given returns into the map and looks up the taxpayer who filed twice. */
public class Main {

    /** Prints the count of returns, the count of entries in the map, and one lookup. */
    public static void main(String[] args) {
        List<TaxReturn> returns = GivenReturns.all();
        Map<TaxpayerYear, TaxReturn> byTaxpayer = ReturnLoader.byTaxpayer(returns);
        System.out.println("Returns given: " + returns.size());
        System.out.println("Entries in the map: " + byTaxpayer.size());

        TaxReturn found = byTaxpayer.get(new TaxpayerYear("TP-0104", 2026));
        if (found == null) {
            System.out.println("TP-0104 for 2026: no entry found");
        } else {
            System.out.println("TP-0104 for 2026: " + found.getReturnId() + ", taxable income " + found.taxableIncome());
        }

        // Finished early? steps 2 and 3.
        List<TaxReturn> inOrder = ReturnLoader.inArrivalOrder(returns);
        System.out.println("In arrival order: " + inOrder.size() + " returns, the first " + inOrder.get(0).getReturnId());
        System.out.println("Statuses seen: " + ReturnLoader.statusesSeen(returns).size());
        inOrder.add(returns.get(0));
    }
}
