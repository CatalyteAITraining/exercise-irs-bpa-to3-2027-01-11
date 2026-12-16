package returns;

import java.math.BigDecimal;
import java.util.List;

/** What one run of the batch gives back: the returns it read, the lines it could not read, and a total. */
public record BatchResult(List<TaxReturn> accepted, List<Reject> rejects, BigDecimal totalDue) {
}
