package returns;

import java.util.List;

/** What one run of the batch gives back: the returns it read, and the lines it could not read. */
public record BatchResult(List<TaxReturn> accepted, List<Reject> rejects) {
}
