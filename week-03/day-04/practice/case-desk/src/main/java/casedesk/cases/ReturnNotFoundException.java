package casedesk.cases;

/** The desk holds no tax return with this number. */
public class ReturnNotFoundException extends RuntimeException {

    public ReturnNotFoundException(String returnNo) {
        super("The desk has no return " + returnNo + ".");
    }
}
