package returns;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Runs the three methods of ReturnStreams on the 20 given returns and prints what they give. */
public class Main {

    /** Prints the work queue's first 8 returns, the late total of each status and the count of each status. */
    public static void main(String[] args) {
        List<TaxReturn> returns = GivenReturns.all();
        System.out.println("Returns given: " + returns.size());

        List<TaxReturn> queue = ReturnStreams.byBalanceDueThenName(returns);
        System.out.println("Work queue: " + queue.size() + " returns. The first 8:");
        for (TaxReturn r : queue.subList(0, Math.min(8, queue.size()))) {
            System.out.println("  " + r.id() + "  " + r.balanceDue() + "  " + r.name());
        }

        for (FilingStatus status : FilingStatus.values()) {
            BigDecimal late = ReturnStreams.lateTotal(returns, status);
            System.out.println("Late balance due, " + status + ": " + late);
        }

        Map<FilingStatus, Long> counts = ReturnStreams.countByStatus(returns);
        long counted = 0;
        StringBuilder line = new StringBuilder("Count by status:");
        for (FilingStatus status : FilingStatus.values()) {
            long count = counts.getOrDefault(status, 0L);
            counted += count;
            line.append(" ").append(status).append(" ").append(count).append(",");
        }
        System.out.println(line + " " + counted + " of " + returns.size() + " counted");
    }
}
