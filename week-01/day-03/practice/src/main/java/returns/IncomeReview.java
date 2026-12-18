package returns;

public class IncomeReview {
    static int reviewDays(IncomeKind kind) {
        return switch (kind) {
            case WAGES -> 10;
            case INTEREST -> 10;
            case BUSINESS -> 30;
        };
    }

    public static void main(String[] args) {
        IncomeKind kind = IncomeKind.fromCode("B");
        System.out.println(kind + " (" + kind.getDescription() + "): " + reviewDays(kind) + " days");
    }
}
