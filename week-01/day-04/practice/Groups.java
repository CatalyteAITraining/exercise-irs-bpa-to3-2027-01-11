import java.math.BigDecimal;
import java.time.Month;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Groups {
    public static void main(String[] args) {
        List<TaxReturn> returns = Sample.returns();

        Map<Month, Long> countByMonth = returns.stream()
                .collect(Collectors.groupingBy(r -> r.received().getMonth(),
                         TreeMap::new, Collectors.counting()));
        System.out.println("Count by month: " + countByMonth);

        Map<Month, BigDecimal> totalByMonth = returns.stream()
                .collect(Collectors.groupingBy(r -> r.received().getMonth(),
                         TreeMap::new,
                         Collectors.reducing(BigDecimal.ZERO,
                                 TaxReturn::balanceDue, BigDecimal::add)));
        System.out.println("Balance due by month: " + totalByMonth);

        // Your turn: count the returns by filing status here, the same way.
    }
}
