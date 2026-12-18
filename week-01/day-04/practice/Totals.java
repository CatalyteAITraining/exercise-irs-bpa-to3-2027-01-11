import java.math.BigDecimal;
import java.util.List;

public class Totals {
    public static void main(String[] args) {
        List<TaxReturn> returns = Sample.returns();

        BigDecimal lateTotal = returns.stream()
                .filter(r -> r.received().isAfter(Sample.DUE))
                .map(TaxReturn::balanceDue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("Late balance due: " + lateTotal);

        BigDecimal headOwing = returns.stream()
                .filter(r -> r.status() == FilingStatus.H)
                .filter(r -> r.balanceDue().signum() > 0)
                .map(TaxReturn::balanceDue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("Head of household owing: " + headOwing);
    }
}
