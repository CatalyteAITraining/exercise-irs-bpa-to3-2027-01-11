package returns;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class WageLookup {
    public static void main(String[] args) {
        Map<EmployerYear, BigDecimal> wages = new HashMap<>();
        wages.put(new EmployerYear("EMP-0042", 2026), new BigDecimal("48250.00"));

        BigDecimal found = wages.get(new EmployerYear("EMP-0042", 2026));
        System.out.println("wages found: " + found);
    }
}
