import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Queue {
    public static void main(String[] args) {
        List<TaxReturn> queue = new ArrayList<>(Sample.returns());
        queue.sort(Comparator.comparing(TaxReturn::balanceDue).reversed()
                .thenComparing(TaxReturn::received)
                .thenComparing(TaxReturn::id));
        for (TaxReturn r : queue) {
            System.out.println(r.id() + "  " + r.balanceDue() + "  " + r.received());
        }
    }
}
