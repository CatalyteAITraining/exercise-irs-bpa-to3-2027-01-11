package returns;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Loads the returns into the collections that the lookups need. */
public class ReturnLoader {

    /**
     * One entry for each taxpayer and tax year. When a taxpayer files twice for one year, the later
     * return in the list replaces the earlier one.
     */
    public static Map<TaxpayerYear, TaxReturn> byTaxpayer(List<TaxReturn> returns) {
        Map<TaxpayerYear, TaxReturn> byTaxpayer = new HashMap<>();
        for (TaxReturn r : returns) {
            byTaxpayer.put(new TaxpayerYear(r.getTaxpayerId(), r.getTaxYear()), r);
        }
        return byTaxpayer;
    }

    /** Every return in arrival order, both of TP-0104's included, as a copy no caller can change. */
    public static List<TaxReturn> inArrivalOrder(List<TaxReturn> returns) {
        List<TaxReturn> inOrder = new ArrayList<>();
        for (TaxReturn r : returns) {
            inOrder.add(r);
        }
        return List.copyOf(inOrder);
    }

    /** Each filing status that appears at least once. */
    public static Set<FilingStatus> statusesSeen(List<TaxReturn> returns) {
        Set<FilingStatus> seen = new HashSet<>();
        for (TaxReturn r : returns) {
            seen.add(r.getFilingStatus());
        }
        return seen;
    }
}
