package returns;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class ReturnIndex {
    public static void main(String[] args) {
        LocalDate due = LocalDate.of(2027, 5, 3);
        List<TaxReturn> received = new ArrayList<>();
        received.add(new TaxReturn("R-1003", "J", new BigDecimal("91400.00"),
                new BigDecimal("9800.00"), new BigDecimal("9800.00"), due, LocalDate.of(2027, 4, 20)));
        received.add(new TaxReturn("R-1001", "S", new BigDecimal("48250.00"),
                new BigDecimal("6120.00"), new BigDecimal("5100.00"), due, LocalDate.of(2027, 6, 14)));

        Set<String> statusCodes = new HashSet<>();
        Map<String, TaxReturn> byId = new HashMap<>();
        Map<String, TaxReturn> sortedById = new TreeMap<>();
        for (TaxReturn r : received) {
            statusCodes.add(r.getFilingStatusCode());
            byId.put(r.getReturnId(), r);
            sortedById.put(r.getReturnId(), r);
        }

        System.out.println(received.get(0).getReturnId());
        System.out.println(byId.get("R-1001"));
        System.out.println(statusCodes.contains("J"));
        System.out.println(sortedById.keySet());
    }
}
