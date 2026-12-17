import java.util.ArrayList;
import java.util.List;

public class Batch {
    public static void main(String[] args) {
        List<TaxReturn> returns = new ArrayList<>(Sample.returns());
        returns.add(Sample.broken());

        List<TaxReturn> accepted = new ArrayList<>();
        List<TaxReturn> rejected = new ArrayList<>();
        for (TaxReturn r : returns) {
            // Your turn: put the next two lines in a try, and catch InvalidReturnException.
            Rules.check(r);
            accepted.add(r);
        }
        System.out.println("accepted " + accepted.size() + ", set aside " + rejected.size()
                + ", of " + returns.size());
    }
}
