package returns;

import java.math.BigDecimal;
import java.util.List;

/**
 * The course's made-up returns, in the order they arrived. TP-0104 filed twice for 2026: R-2004
 * first, then R-2007. TP-0101 filed for 2026 and for 2025.
 */
public class GivenReturns {

    /** The seven returns, in arrival order. */
    public static List<TaxReturn> all() {
        return List.of(
                new TaxReturn("R-2001", "TP-0101", 2026, "S", new BigDecimal("48250.00")),
                new TaxReturn("R-2002", "TP-0102", 2026, "J", new BigDecimal("91400.00")),
                new TaxReturn("R-2003", "TP-0103", 2026, "H", new BigDecimal("36800.00")),
                new TaxReturn("R-2004", "TP-0104", 2026, "S", new BigDecimal("22150.00")),
                new TaxReturn("R-2005", "TP-0101", 2025, "S", new BigDecimal("46900.00")),
                new TaxReturn("R-2006", "TP-0105", 2026, "J", new BigDecimal("18750.00")),
                new TaxReturn("R-2007", "TP-0104", 2026, "S", new BigDecimal("22450.00")));
    }
}
