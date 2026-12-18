import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * The exercise's check. Run it in the exercise folder: java Check.java
 *
 * It reads prediction.txt, builds the project with the Maven wrapper, then makes TaxReturn objects
 * and calls the methods the README names, on the five cases the README shows and on returns it does
 * not show. It prints "Not yet: N left." and one line for each thing left, or a "Done:" line.
 * You do not need to read this code.
 */
public class Check {

    static final String FOLDER = "week-01/day-02/exercise-01-a-penalty-to-the-cent";
    /** The cases the given PenaltyByDouble prints a wrong amount for: -5.0 for the refund, 24.69 twice. */
    static final TreeSet<Integer> DOUBLE_WRONG = new TreeSet<>(List.of(1, 3, 4));

    record Case(String label, String status, String tax, String payments, int daysLate) {}

    // Cases 1 to 5 are the README's; the others are not shown to the learner. All are made up.
    static final List<Case> CASES = List.of(
        new Case("case 1 (SYN-0043, a refund, 45 days late)", "J", "1900.00", "2150.00", 45),
        new Case("case 2 (SYN-0042, 29 days late)", "S", "6584.25", "5350.00", 29),
        new Case("case 3 (SYN-0042, 30 days late)", "S", "6584.25", "5350.00", 30),
        new Case("case 4 (SYN-0042, 45 days late)", "S", "6584.25", "5350.00", 45),
        new Case("case 5 (SYN-0042, 75 days late)", "S", "6584.25", "5350.00", 75),
        new Case("a return with 1234.25 owed, 0 days late", "S", "6584.25", "5350.00", 0),
        new Case("a return with 1234.75 owed, 45 days late", "H", "2584.75", "1350.00", 45),
        new Case("a return with 7.25 owed, 90 days late", "S", "107.25", "100.00", 90),
        new Case("a return with 1234.25 owed, 365 days late", "S", "6584.25", "5350.00", 365),
        new Case("a return whose payments equal its tax, 60 days late", "J", "3000.00", "3000.00", 60),
        new Case("a return with a refund of 312.40, 90 days late", "H", "500.00", "812.40", 90));

    static final BigDecimal RATE = new BigDecimal("0.02");
    static final List<String> left = new ArrayList<>();
    static Class<?> taxReturn;
    static boolean fieldsReady;
    static boolean canMake;

    public static void main(String[] args) throws Exception {
        Path folder = Path.of("").toAbsolutePath();
        Path sources = folder.resolve("src/main/java");
        if (!Files.isRegularFile(folder.resolve("pom.xml")) || !Files.isRegularFile(sources.resolve("TaxReturn.java"))) {
            System.out.println("Not yet: run this check in the exercise folder, " + FOLDER
                + ", where TaxReturn.java is under src/main/java.");
            System.exit(1);
        }
        checkPrediction(folder.resolve("prediction.txt"));
        if (!build(folder)) {
            System.exit(1);
        }
        try (URLClassLoader loader = new URLClassLoader(new URL[] {folder.resolve("target/classes").toUri().toURL()}, null)) {
            taxReturn = loader.loadClass("TaxReturn");
            checkFields();
            checkLines();
            checkHasStatus();
            checkDeduction();
            checkOwedAndRefund();
            checkPenalty();
        }
        if (left.isEmpty()) {
            System.out.println("Done: your TaxReturn gives the rule's penalty to the cent for all " + CASES.size()
                + " returns, and each return keeps its own lines.");
            return;
        }
        System.out.println("Not yet: " + left.size() + " left.");
        for (String line : left) {
            System.out.println("- " + line);
        }
        System.exit(1);
    }

    // ---- prediction.txt -------------------------------------------------------------------------

    static void checkPrediction(Path file) throws Exception {
        if (!Files.isRegularFile(file)) {
            left.add("prediction.txt is missing. Get it again with the reset in the README, then do step 1.");
            left.add("prediction.txt: the line wrong: waits for the file (step 1).");
            return;
        }
        List<String> lines = Files.readAllLines(file);
        TreeSet<Integer> predicted = readCases(lines, "predicted:", "the cases you expect the given program to get wrong, before you run it");
        TreeSet<Integer> wrong = readCases(lines, "wrong:", "the cases the given program did get wrong, after you run it");
        if (predicted == null || wrong == null || wrong.equals(DOUBLE_WRONG)) {
            return;
        }
        for (int c : wrong) {
            if (!DOUBLE_WRONG.contains(c)) {
                left.add("prediction.txt, wrong: case " + c + " is on your line, but the program printed the same amount "
                    + "as the README's table for it (0.0 and 0.00 are the same amount). Take it off (step 1).");
                return;
            }
        }
        left.add("prediction.txt, wrong: your line leaves out a case whose printed penalty differs from the README's "
            + "table. Run the program again and compare each line with the table (step 1).");
    }

    /** The case numbers after a label; null (with a line added) when blank or not allowed. */
    static TreeSet<Integer> readCases(List<String> lines, String label, String what) {
        String value = null;
        for (String line : lines) {
            if (line.trim().startsWith(label)) {
                value = line.trim().substring(label.length()).trim();
            }
        }
        if (value == null) {
            left.add("prediction.txt has no line that starts " + label + " Get the file again with the reset in the README (step 1).");
            return null;
        }
        if (value.isEmpty()) {
            left.add("prediction.txt: after " + label + " type " + what + ": numbers from 1 to 5, or none (step 1).");
            return null;
        }
        TreeSet<Integer> cases = new TreeSet<>();
        if (value.equalsIgnoreCase("none")) {
            return cases;
        }
        for (String part : value.split("[\\s,]+")) {
            if (!part.matches("[1-5]")) {
                left.add("prediction.txt: \"" + part + "\" after " + label + " is not one of the case numbers 1 to 5. "
                    + "Type numbers from 1 to 5 with a space between them, or none (step 1).");
                return null;
            }
            cases.add(Integer.parseInt(part));
        }
        return cases;
    }

    // ---- the build ------------------------------------------------------------------------------

    /** Builds the project with the Maven wrapper; prints the compiler's errors when it fails. */
    static boolean build(Path folder) throws Exception {
        Process build = new ProcessBuilder("sh", "mvnw", "-q", "-B", "compile")
            .directory(folder.toFile()).redirectErrorStream(true).start();
        String output = new String(build.getInputStream().readAllBytes());
        if (build.waitFor() == 0) {
            return true;
        }
        List<String> errors = output.lines().filter(l -> l.startsWith("[ERROR]") && l.contains(".java"))
            .map(l -> l.replace(folder.toString() + "/", "")).distinct().limit(10).toList();
        (errors.isEmpty() ? output.lines().limit(15).toList() : errors).forEach(System.out::println);
        left.forEach(l -> System.out.println("- " + l));
        System.out.println("Not yet: the project does not build. Each [ERROR] line above names a file, "
            + "then [line,column]: the line number, then the place in the line. Fix the first one. "
            + "Then run java Check.java again.");
        return false;
    }

    // ---- TaxReturn ------------------------------------------------------------------------------

    /** The three fields the check fills: instance fields, with the README's names and types. */
    static void checkFields() {
        List<String> missing = new ArrayList<>();
        List<String> shared = new ArrayList<>();
        String[][] wanted = {{"statusCode", "String"}, {"tax", "BigDecimal"}, {"payments", "BigDecimal"}};
        for (String[] w : wanted) {
            try {
                Field f = taxReturn.getDeclaredField(w[0]);
                if (!f.getType().getSimpleName().equals(w[1])) {
                    missing.add(w[1] + " " + w[0] + " (yours is " + f.getType().getSimpleName() + ")");
                } else if (Modifier.isStatic(f.getModifiers())) {
                    shared.add(w[0]);
                } else if (Modifier.isFinal(f.getModifiers())) {
                    missing.add(w[1] + " " + w[0] + " (yours is final, so it cannot be filled after new TaxReturn())");
                }
            } catch (NoSuchFieldException e) {
                missing.add(w[1] + " " + w[0]);
            }
        }
        try {
            taxReturn.getDeclaredConstructor();
            canMake = true;
        } catch (NoSuchMethodException e) {
            left.add("TaxReturn.java: the check makes each return with new TaxReturn(), as the reading does. "
                + "Keep a way to make one with no arguments (step 2).");
            return;
        }
        if (!missing.isEmpty()) {
            left.add("TaxReturn.java: add these fields, with these names and types: " + String.join(", ", missing)
                + ". The check fills them for each return (step 2).");
        } else if (!shared.isEmpty()) {
            left.add("TaxReturn.java: " + String.join(", ", shared) + " is static, so all returns share one value. "
                + "Take static off: each return owns its own (step 2).");
        } else {
            fieldsReady = true;
        }
    }

    static Object newReturn(String status, String tax, String payments) throws Exception {
        Constructor<?> c = taxReturn.getDeclaredConstructor();
        c.setAccessible(true);
        Object r = c.newInstance();
        if (fieldsReady) {
            set(r, "statusCode", status == null ? null : new String(status)); // text made at run time, as a line read from a file gives it
            set(r, "tax", tax == null ? null : new BigDecimal(tax));
            set(r, "payments", payments == null ? null : new BigDecimal(payments));
        }
        return r;
    }

    static void set(Object r, String name, Object value) throws Exception {
        Field f = taxReturn.getDeclaredField(name);
        f.setAccessible(true);
        f.set(r, value);
    }

    static Method method(String name, Class<?>... parameters) {
        try {
            Method m = taxReturn.getDeclaredMethod(name, parameters);
            m.setAccessible(true);
            if (m.getReturnType() == void.class && !name.equals("addIncomeLine")) {
                return null;
            }
            return m;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /** Calls a method; a value, or the exception it stopped with. */
    static Object call(Method m, Object r, Object... args) throws Exception {
        try {
            return m.invoke(r, args);
        } catch (InvocationTargetException e) {
            return e.getCause();
        }
    }

    static boolean same(Object got, String want) {
        return got instanceof BigDecimal b && b.compareTo(new BigDecimal(want)) == 0;
    }

    static String shown(Object got) {
        if (got instanceof Throwable t) {
            return "stops with " + t.getClass().getSimpleName() + (t.getMessage() == null ? "" : " (" + t.getMessage() + ")");
        }
        return "gives " + (got == null ? "null" : got.toString());
    }

    /** addIncomeLine and incomeTotal: the sum of the lines, each return its own. */
    static void checkLines() throws Exception {
        Method add = method("addIncomeLine", BigDecimal.class);
        Method total = method("getIncomeTotal");
        if (add == null || total == null) {
            left.add("TaxReturn.java: add the methods void addIncomeLine(BigDecimal amount) and BigDecimal getIncomeTotal() (step 2).");
            return;
        }
        if (!canMake) {
            left.add("addIncomeLine and getIncomeTotal() wait for a way to make a return with new TaxReturn() (step 2).");
            return;
        }
        Object empty = newReturn("S", "0.00", "0.00");
        Object got = call(total, empty);
        if (!same(got, "0")) {
            String why = got instanceof NullPointerException
                ? "A slot that holds no line is null: add only the slots that hold lines"
                : "Start the sum at zero";
            left.add("getIncomeTotal() on a return with no lines " + shown(got) + ", not 0. " + why + " (step 2).");
            return;
        }
        Object first = newReturn("S", "6584.25", "5350.00");
        Object second = newReturn("J", "1900.00", "2150.00");
        Object stop = call(add, first, new BigDecimal("52400.00"));
        if (stop == null) {
            stop = call(add, first, new BigDecimal("318.75"));
        }
        if (stop instanceof Throwable) {
            left.add("addIncomeLine " + shown(stop) + " when a line is added to a new return (step 2).");
            return;
        }
        got = call(total, first);
        if (!same(got, "52718.75")) {
            left.add("After lines of 52400.00 and 318.75, getIncomeTotal() " + shown(got) + ", not 52718.75. "
                + "The total is the sum of the lines added (step 2).");
            return;
        }
        Object otherTotal = call(total, second);
        call(add, second, new BigDecimal("18000.00"));
        Object firstAgain = call(total, first);
        if (!same(otherTotal, "0") || !same(firstAgain, "52718.75")) {
            left.add("Two returns share their lines: lines added to one show in the other's getIncomeTotal(). "
                + "Each return owns its own lines, in an instance field, with no static (step 2).");
        }
    }

    /** hasStatus(code): the code compared by its content, each text made at run time, so == fails. */
    static void checkHasStatus() throws Exception {
        Method has = method("hasStatus", String.class);
        if (has == null || (has.getReturnType() != boolean.class && has.getReturnType() != Boolean.class)) {
            left.add("TaxReturn.java: add the method boolean hasStatus(String code) (step 3).");
            return;
        }
        if (!fieldsReady) {
            left.add("hasStatus(String code) waits for step 2 to pass.");
            return;
        }
        String[][] asks = {{"J", "J", "true"}, {"S", "S", "true"}, {"J", "S", "false"}, {"H", "J", "false"}};
        for (String[] a : asks) {
            // both texts made at run time, as a line read from a file gives them
            Object got = call(has, newReturn(a[0], "0.00", "0.00"), new String(a[1]));
            if (!(got instanceof Boolean b) || b != Boolean.parseBoolean(a[2])) {
                String why = a[2].equals("true") && Boolean.FALSE.equals(got)
                    ? ". Both codes hold the same characters but are two objects, made from text as a line read from a "
                        + "file gives them: == compares references, equals compares content"
                    : "";
                left.add("hasStatus(\"" + a[1] + "\") on a return whose code is " + a[0] + " " + shown(got) + ", not "
                    + a[2] + why + " (step 3).");
                return;
            }
        }
    }

    /** deduction(): a switch on the code; an unknown code refused. */
    static void checkDeduction() throws Exception {
        Method deduction = method("deduction");
        if (deduction == null) {
            left.add("TaxReturn.java: add the method BigDecimal deduction() (step 4).");
            return;
        }
        if (!fieldsReady) {
            left.add("deduction() waits for step 2 to pass.");
            return;
        }
        String[][] codes = {{"S", "10000.00"}, {"J", "20000.00"}, {"H", "15000.00"}};
        for (String[] c : codes) {
            Object got = call(deduction, newReturn(c[0], "0.00", "0.00"));
            if (got instanceof IllegalArgumentException || got instanceof IllegalStateException) {
                left.add("deduction() refused the code " + c[0] + ", made from text as a line read from a file gives it. Compare text "
                    + "by its content: == compares references (step 4).");
                return;
            }
            if (!same(got, c[1])) {
                left.add("deduction() for the code " + c[0] + " " + shown(got) + ", not " + c[1] + " (step 4).");
                return;
            }
        }
        Object got = call(deduction, newReturn("X", "0.00", "0.00"));
        if (!(got instanceof RuntimeException)) {
            left.add("deduction() for the unknown code X " + shown(got) + ". Refuse a code the rule does not know, "
                + "as the reading's default does (step 4).");
        } else if (!(got instanceof IllegalArgumentException)) {
            left.add("deduction() for the unknown code X " + shown(got) + ", not IllegalArgumentException. "
                + "End the switch with the last case step 4 gives: default -> throw new IllegalArgumentException(...) (step 4).");
        }
    }

    /** amountOwed() and refund(): never negative; one of them is 0.00. */
    static void checkOwedAndRefund() throws Exception {
        Method owed = method("amountOwed");
        Method refund = method("refund");
        if (owed == null || refund == null) {
            left.add("TaxReturn.java: add the methods BigDecimal amountOwed() and BigDecimal refund() (step 5).");
            return;
        }
        if (!fieldsReady) {
            left.add("amountOwed() and refund() wait for step 2 to pass.");
            return;
        }
        for (Case c : CASES) {
            BigDecimal diff = new BigDecimal(c.tax()).subtract(new BigDecimal(c.payments()));
            String wantOwed = diff.signum() > 0 ? diff.toPlainString() : "0.00";
            String wantRefund = diff.signum() < 0 ? diff.negate().toPlainString() : "0.00";
            Object r = newReturn(c.status(), c.tax(), c.payments());
            Object gotOwed = call(owed, r);
            Object gotRefund = call(refund, r);
            String who = "a return with tax " + c.tax() + " and payments " + c.payments();
            if (!same(gotOwed, wantOwed)) {
                String why = diff.signum() < 0 && gotOwed instanceof BigDecimal b && b.signum() < 0
                    ? ": when the payments are more than the tax, nothing is owed and the difference is a refund"
                    : "";
                left.add("amountOwed() for " + who + " " + shown(gotOwed) + ", not " + wantOwed + why + " (step 5).");
                return;
            }
            if (!same(gotRefund, wantRefund)) {
                String why = gotRefund instanceof BigDecimal b && b.signum() < 0
                    ? ": a refund is never negative, and with nothing paid back it is 0.00"
                    : "";
                left.add("refund() for " + who + " " + shown(gotRefund) + ", not " + wantRefund + why + " (step 5).");
                return;
            }
        }
    }

    /** penalty(daysLate): 2 percent for each full 30 days, on the whole amount owed, rounded once, half-even. */
    static void checkPenalty() throws Exception {
        Method penalty = method("penalty", int.class);
        if (penalty == null) {
            left.add("TaxReturn.java: add the method BigDecimal penalty(int daysLate) (step 6).");
            return;
        }
        if (!fieldsReady) {
            left.add("penalty(int daysLate) waits for step 2 to pass.");
            return;
        }
        for (Case c : CASES) {
            BigDecimal owed = new BigDecimal(c.tax()).subtract(new BigDecimal(c.payments())).max(BigDecimal.ZERO);
            int periods = c.daysLate() / 30;
            BigDecimal raw = owed.multiply(RATE).multiply(BigDecimal.valueOf(periods));
            BigDecimal want = raw.setScale(2, RoundingMode.HALF_EVEN);
            Object got = call(penalty, newReturn(c.status(), c.tax(), c.payments()), c.daysLate());
            if (same(got, want.toPlainString())) {
                continue;
            }
            String head = "penalty(" + c.daysLate() + ") for " + c.label() + " " + shown(got) + ", not " + want.toPlainString();
            left.add(head + diagnose(c, owed, periods, raw, got) + " (step 6).");
            return;
        }
    }

    /** The likely mistake behind a wrong penalty, in one clause. */
    static String diagnose(Case c, BigDecimal owed, int periods, BigDecimal raw, Object got) {
        if (!(got instanceof BigDecimal g)) {
            return "";
        }
        BigDecimal diff = new BigDecimal(c.tax()).subtract(new BigDecimal(c.payments()));
        if (diff.signum() <= 0) {
            return ". Nothing is owed here, and a refund carries no penalty";
        }
        if (periods == 0) {
            return ". " + c.daysLate() + " days is no full 30 days, so no period is charged";
        }
        if (g.scale() > 2 && g.compareTo(raw) == 0) {
            return ". Round the penalty to the cent";
        }
        BigDecimal perPeriod = owed.multiply(RATE).setScale(2, RoundingMode.HALF_EVEN).multiply(BigDecimal.valueOf(periods));
        if (g.compareTo(perPeriod) == 0) {
            return ". That rounds each period's charge on its own. The rule works on the whole amount and rounds once, at the end";
        }
        double d = owed.doubleValue() * 0.02 * periods;
        boolean byDouble = g.compareTo(BigDecimal.valueOf(d).setScale(2, RoundingMode.HALF_EVEN)) == 0
            || g.compareTo(new BigDecimal(d).setScale(2, RoundingMode.HALF_EVEN)) == 0
            || g.compareTo(BigDecimal.valueOf(Math.round(d * 100) / 100.0)) == 0;
        String doubleNote = byDouble ? ". If you worked it in double: a double cannot hold 0.02 exactly, so keep every "
            + "step in BigDecimal, built from text" : "";
        if (g.compareTo(raw.setScale(2, RoundingMode.HALF_UP)) == 0) {
            return ". " + raw.toPlainString() + " is a tie, and that rounds it up. The rule rounds half-even" + doubleNote;
        }
        if (g.compareTo(raw.setScale(2, RoundingMode.HALF_DOWN)) == 0 || g.compareTo(raw.setScale(2, RoundingMode.DOWN)) == 0) {
            return ". " + raw.toPlainString() + " is a tie, and that rounds it down. The rule rounds half-even" + doubleNote;
        }
        return doubleNote;
    }
}
