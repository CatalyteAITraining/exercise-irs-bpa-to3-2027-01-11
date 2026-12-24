package supplies;

import java.math.BigDecimal;

/** One order, as the table holds it. */
public record SupplyOrder(int orderId, String item, BigDecimal amount, String orderedBy, String status) {
}
