package casedesk.callbacks;

/** No call is planned for this case. */
public class CallbackNotFoundException extends RuntimeException {

    public CallbackNotFoundException(int caseId) {
        super("No call is planned for case " + caseId + ".");
    }
}
