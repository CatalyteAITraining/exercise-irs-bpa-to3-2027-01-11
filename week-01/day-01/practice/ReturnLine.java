/** Prints one line about an invented tax return. */
public class ReturnLine {
    public static void main(String[] args) {
        System.out.println("Return SYN-0042: " + incomeLines() + " income lines");
    }

    static int incomeLines() {
        return 2;
    }
}
