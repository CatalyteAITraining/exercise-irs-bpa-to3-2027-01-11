package returns;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Turns one line of the return file, id|name|status|income|balanceDue|received, into a return. */
public final class ReturnFile {

    private ReturnFile() {
    }

    /**
     * Turns one line into a return.
     *
     * @throws BadLineException when the income or the balance due is not an amount; its message names
     *         the field and the value
     */
    public static TaxReturn fromLine(String line) throws BadLineException {
        String[] f = line.split("\\|", -1);
        return new TaxReturn(f[0], f[1], FilingStatus.valueOf(f[2]),
                amount("income", f[3]), amount("balanceDue", f[4]), LocalDate.parse(f[5]));
    }

    private static BigDecimal amount(String field, String text) throws BadLineException {
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new BadLineException(field + " is not an amount: '" + text + "'", e);
        }
    }
}
