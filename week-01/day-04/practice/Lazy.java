import java.util.List;
import java.util.stream.Stream;

public class Lazy {
    public static void main(String[] args) {
        List<TaxReturn> returns = Sample.returns();
        Stream<TaxReturn> owing = returns.stream().filter(r -> {
            System.out.println("checking " + r.id());
            return r.balanceDue().signum() > 0;
        });
        System.out.println("pipeline built");
        System.out.println("owing: " + owing.count());
        owing.count();   // second use
    }
}
