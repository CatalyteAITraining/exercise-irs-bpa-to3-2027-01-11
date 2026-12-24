package casedesk.cases;

/** The desk has no case with this number. */
public class CaseNotFoundException extends RuntimeException {

    public CaseNotFoundException(int caseId) {
        super("The desk has no case " + caseId + ".");
    }
}
