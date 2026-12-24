package casedesk.closing;

/** Only an open case can be closed. This one is on hold, or closed already. */
public class CaseNotOpenException extends RuntimeException {

    public CaseNotOpenException(int caseId, String status) {
        super("Case " + caseId + " is " + status + ", so it can't be closed.");
    }
}
