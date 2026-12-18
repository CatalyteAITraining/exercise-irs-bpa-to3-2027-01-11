import java.math.BigDecimal;

/** One line of income on a return. Not a TaxReturn. */
record IncomeLine(String returnId, String kind, BigDecimal amount) { }
