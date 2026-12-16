package returns;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

    /** Stretch 1: each status's balance due, added. */
    public static Map<FilingStatus, BigDecimal> totalByStatus(List<TaxReturn> returns) {
        return returns.stream()
                .collect(Collectors.groupingBy(TaxReturn::status,
                        Collectors.reducing(BigDecimal.ZERO, TaxReturn::balanceDue, BigDecimal::add)));
    }

    /** Stretch 2: the late return of one status with the largest balance due, or none. */
    public static Optional<TaxReturn> largestLate(List<TaxReturn> returns, FilingStatus status) {
        return returns.stream()
                .filter(r -> r.status() == status)
                .filter(r -> r.received().isAfter(GivenReturns.DUE))
                .max(Comparator.comparing(TaxReturn::balanceDue));
    }

    /** Stretch 4: the largest item of any list, by its natural order, and how many it was picked from. */
    public static <T extends Comparable<T>> Optional<Largest<T>> largestOf(List<T> items) {
        return items.stream()
                .max(Comparator.naturalOrder())
                .map(largest -> new Largest<>(largest, items.size()));
    }
}
