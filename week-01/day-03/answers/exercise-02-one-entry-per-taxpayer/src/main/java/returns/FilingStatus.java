package returns;

import java.math.BigDecimal;

/** A return's filing status: a fixed set of three, each with its made-up standard deduction. */
public enum FilingStatus {
    SINGLE("S", new BigDecimal("10000.00")),
    JOINT("J", new BigDecimal("20000.00")),
    HEAD_OF_HOUSEHOLD("H", new BigDecimal("15000.00"));

    private final String code;
    private final BigDecimal standardDeduction;

    FilingStatus(String code, BigDecimal standardDeduction) {
        this.code = code;
        this.standardDeduction = standardDeduction;
    }

    public String code() { return code; }
    public BigDecimal getStandardDeduction() { return standardDeduction; }

    /** The status for a code, S, J or H; any other code is refused. */
    public static FilingStatus fromCode(String code) {
        for (FilingStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("unknown filing status code: " + code);
    }
}
