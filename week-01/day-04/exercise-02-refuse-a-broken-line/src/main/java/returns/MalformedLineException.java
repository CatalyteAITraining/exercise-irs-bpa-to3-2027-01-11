package returns;

/**
 * A line of a return file that cannot become a return. It names the field and the value that
 * broke it, and keeps the NumberFormatException that broke it as its cause.
 */
public class MalformedLineException {   // Step 3: make this class an unchecked exception.
    private final String field;
    private final String value;

    /**
     * Makes the exception for one field of one line.
     *
     * @param field the field's name, as the record names it, such as income
     * @param value the field's text, as the line holds it
     * @param cause the exception that new BigDecimal threw for the text
     */
    public MalformedLineException(String field, String value, Throwable cause) {
        // Step 3: pass a message and the cause to super(...), then keep the field and the value.
        this.field = null;
        this.value = null;
    }

    /** @return the field's name, as the record names it, such as income */
    public String getField() {
        return field;
    }

    /** @return the field's text, as the line holds it */
    public String getValue() {
        return value;
    }
}
