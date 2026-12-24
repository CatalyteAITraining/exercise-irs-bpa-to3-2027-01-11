package casedesk.penalties;

import org.springframework.stereotype.Repository;

/** Keeps the penalties in PostgreSQL. */
@Repository
public class JpaPenaltyStore implements PenaltyStore {

    private final PenaltyRepository penalties;

    public JpaPenaltyStore(PenaltyRepository penalties) {
        this.penalties = penalties;
    }

    @Override
    public boolean existsForCase(int caseId) {
        return penalties.existsByCaseId(caseId);
    }

    @Override
    public void save(LatePaymentPenalty penalty) {
        penalties.save(penalty);
    }
}
