package casedesk.penalties;

/** The case is closed, so nothing more is recorded on it. */
public class CaseClosedException extends RuntimeException {

    public CaseClosedException(int caseId) {
        super("Case " + caseId + " is closed.");
    }
}
