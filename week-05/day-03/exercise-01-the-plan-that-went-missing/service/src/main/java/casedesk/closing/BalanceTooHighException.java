package casedesk.closing;

/** The case still owes too much to be closed. */
public class BalanceTooHighException extends RuntimeException {

    public BalanceTooHighException(int caseId) {
        super("Case " + caseId + " still owes too much to be closed.");
    }
}
