package returns;

public enum IncomeKind {
    WAGES("W", "wages from an employer"),
    INTEREST("I", "interest from a bank"),
    BUSINESS("B", "net income from a business");

    private final String code;
    private final String description;

    IncomeKind(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() { return code; }
    public String getDescription() { return description; }

    public static IncomeKind fromCode(String code) {
        for (IncomeKind kind : values()) {
            if (kind.code.equals(code)) {
                return kind;
            }
        }
        throw new IllegalArgumentException("unknown income code: " + code);
    }
}
