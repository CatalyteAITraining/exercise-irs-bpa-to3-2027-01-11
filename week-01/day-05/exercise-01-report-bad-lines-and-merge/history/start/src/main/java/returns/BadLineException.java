package returns;

/** A line of the return file that cannot be read. Its message says why. */
public class BadLineException extends Exception {

    /** Makes the exception with a reason. */
    public BadLineException(String reason) {
        super(reason);
    }

    /** Makes the exception with a reason and the exception that caused it. */
    public BadLineException(String reason, Throwable cause) {
        super(reason, cause);
    }
}
