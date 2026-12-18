import java.util.function.Predicate;

public class Lambdas {
    /** Prints the ids of the six returns that pass the test. */
    static void show(String label, Predicate<TaxReturn> test) {
        StringBuilder ids = new StringBuilder();
        for (TaxReturn r : Sample.returns()) {
            if (test.test(r)) {
                ids.append(" ").append(r.id());
            }
        }
        System.out.println(label + ":" + ids);
    }

    public static void main(String[] args) {
        Predicate<TaxReturn> isLate = r -> r.received().isAfter(Sample.DUE);
        Predicate<TaxReturn> mustFile = r -> r.income().compareTo(Sample.THRESHOLD) >= 0;
        Predicate<TaxReturn> isJoint = r -> r.status() == FilingStatus.J;

        show("late", isLate);
        // Your turn: add your show(...) lines here.
    }
}
