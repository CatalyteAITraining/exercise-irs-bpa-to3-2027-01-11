package casedesk.penalties;

/** A case has one late-payment penalty at most, and this one has it. */
public class PenaltyExistsException extends RuntimeException {

    public PenaltyExistsException(int caseId) {
        super("Case " + caseId + " already has its late-payment penalty.");
    }
}
