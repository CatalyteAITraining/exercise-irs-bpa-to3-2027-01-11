package returns;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PaymentDemo {
    public static void main(String[] args) {
        Payment first = new Payment("P-501", new BigDecimal("5100.00"), LocalDate.of(2027, 4, 1));
        System.out.println(first);
        System.out.println(first.amount());
    }
}
