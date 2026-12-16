package returns;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Sorts, totals and counts a batch of returns. */
public class ReturnStreams {

    /**
     * A new list of the returns: the largest balance due first; returns with the same balance due by
     * name, A to Z. The list given is not changed.
     */
    public static List<TaxReturn> byBalanceDueThenName(List<TaxReturn> returns) {
        // Step 2: write one stream pipeline that returns the sorted list.
        return List.of();
    }

    /**
     * The total balance due of the returns of one filing status that were received after the due
     * date, GivenReturns.DUE.
     */
    public static BigDecimal lateTotal(List<TaxReturn> returns, FilingStatus status) {
        // Step 3: replace this loop with one stream pipeline that gives the same total.
        BigDecimal total = BigDecimal.ZERO;
        for (TaxReturn r : returns) {
            if (r.status() == status && r.received().isAfter(GivenReturns.DUE)) {
                total = total.add(r.balanceDue());
            }
        }
        return total;
    }

    /** How many returns have each filing status. */
    public static Map<FilingStatus, Long> countByStatus(List<TaxReturn> returns) {
        // Step 4: write one stream pipeline that groups the returns by status and counts each group.
        return Map.of();
    }
}
