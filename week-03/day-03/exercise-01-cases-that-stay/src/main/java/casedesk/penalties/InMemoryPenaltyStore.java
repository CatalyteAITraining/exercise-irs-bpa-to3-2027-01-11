package casedesk.penalties;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Repository;

/** Keeps the penalties in memory. They are gone when the service stops. */
@Repository
public class InMemoryPenaltyStore implements PenaltyStore {

    private final Map<Integer, LatePaymentPenalty> penaltiesByCase = new HashMap<>();
    private int nextPenaltyId = 1;

    @Override
    public synchronized boolean existsForCase(int caseId) {
        return penaltiesByCase.containsKey(caseId);
    }

    @Override
    public synchronized void save(LatePaymentPenalty penalty) {
        penalty.setPenaltyId(nextPenaltyId);
        penaltiesByCase.put(penalty.getCaseId(), penalty);
        nextPenaltyId++;
    }
}
