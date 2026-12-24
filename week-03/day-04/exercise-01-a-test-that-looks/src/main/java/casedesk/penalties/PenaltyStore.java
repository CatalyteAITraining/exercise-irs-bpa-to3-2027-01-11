package casedesk.penalties;

/** Where the penalties are kept. */
public interface PenaltyStore {

    boolean existsForCase(int caseId);

    /** Keeps the penalty, and sets its number on it. */
    void save(LatePaymentPenalty penalty);
}
