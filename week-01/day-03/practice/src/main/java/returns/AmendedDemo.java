package returns;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AmendedDemo {
    public static void main(String[] args) {
        TaxReturn r1001 = new AmendedReturn("R-1001", "S", new BigDecimal("48250.00"),
                new BigDecimal("6120.00"), new BigDecimal("5100.00"),
                LocalDate.of(2027, 5, 3), LocalDate.of(2027, 6, 14),
                new BigDecimal("300.00"));
        System.out.println(r1001.balanceDue());
    }
}
