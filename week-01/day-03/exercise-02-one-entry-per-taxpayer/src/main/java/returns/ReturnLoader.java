package returns;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Loads the returns into the collections that the lookups need. */
public class ReturnLoader {

    /**
     * One entry for each taxpayer and tax year. When a taxpayer files twice for one year, the later
     * return in the list replaces the earlier one.
     */
    public static Map<TaxpayerYear, TaxReturn> byTaxpayer(List<TaxReturn> returns) {
        Map<TaxpayerYear, TaxReturn> byTaxpayer = new HashMap<>();
        // Step 2: put each return in the map, under a new TaxpayerYear of its taxpayer id and tax year.
        return byTaxpayer;
    }
}
