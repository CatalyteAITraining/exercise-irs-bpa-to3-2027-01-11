import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Generics {
    public static void main(String[] args) {
        List<TaxReturn> batch = new ArrayList<>(Sample.returns());
        // Your turn, step 2: add an income line to batch here.

        System.out.println("Returns in the batch: " + batch.size());
        TaxReturn first = batch.get(0);
        System.out.println("First: " + first.id());

        Map<FilingStatus, Long> byStatus = new HashMap<>();
        byStatus.put(FilingStatus.J, 3L);
        // Your turn, step 3: put "J" in as a key here.

        System.out.println("Joint returns: " + byStatus.get(FilingStatus.J));
    }
}
