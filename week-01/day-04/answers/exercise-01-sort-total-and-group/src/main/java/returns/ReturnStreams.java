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
        return returns.stream()
                .sorted(Comparator.comparing(TaxReturn::balanceDue).reversed()
                        .thenComparing(TaxReturn::name))
                .toList();
    }

    /**
     * The total balance due of the returns of one filing status that were received after the due
     * date, GivenReturns.DUE.
     */
    public static BigDecimal lateTotal(List<TaxReturn> returns, FilingStatus status) {
        return returns.stream()
                .filter(r -> r.status() == status)
                .filter(r -> r.received().isAfter(GivenReturns.DUE))
                .map(TaxReturn::balanceDue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** How many returns have each filing status. */
    public static Map<FilingStatus, Long> countByStatus(List<TaxReturn> returns) {
        return returns.stream()
                .collect(Collectors.groupingBy(TaxReturn::status, Collectors.counting()));
    }
}
