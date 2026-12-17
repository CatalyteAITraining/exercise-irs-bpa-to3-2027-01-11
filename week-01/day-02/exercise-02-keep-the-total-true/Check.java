import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The exercise's check. Run it in the exercise folder: java Check.java
 *
 * It builds the project with the Maven wrapper and then runs what you made. It reads numbers.txt and
 * placement.txt (the yes or no answer only for being one of the two), looks at TaxReturn's fields, asks TaxReturn and SampleReturns.syn0042() for their
 * totals, compares what ReturnReport.report returns with what the given routine returned for ten
 * made-up returns (most of them not shown in the README), checks that each rule in placement.txt is a
 * method of its own that ReturnReport.java calls, and runs the project's tests with ./mvnw test, where
 * the given refund test must run and pass, and a test of your own beside it must run, pass and call the method
 * placement.txt names for the penalty. It prints "Not yet: N left." and one line for each thing left, or a "Done:" line.
 * You do not need to read this code.
 */
public class Check {

    record Case(String label, String filerId, String status, String[] lines, String tax, String[] payments,
                int daysLate, String expected) {}

    static final String[] SYN_0042_LINES = {"52400.00", "318.75"};
    static final String[] SYN_0042_PAYMENTS = {"4950.00", "400.00"};

    /** What the given routine returned for each return; computed by the starting files. */
    static final List<Case> CASES = List.of(
        syn0042(45, "1", "24.68", "1258.93"),
        new Case("SYN-0043, a refund, at 60 days late", "SYN-0043", "J", new String[] {"30500.00"}, "1900.00",
            new String[] {"2000.00", "150.00"}, 60, """
            Return SYN-0043, filing status J
            Income total: 30500.00
            Standard deduction: 20000.00
            Tax: 1900.00
            Payments total: 2150.00
            Outcome: refund due
            Amount owed: 0.00
            Refund: 250.00
            Days late: 60
            Full periods late: 2
            Penalty: 0.00
            Total due: 0.00
            """),
        syn0042(75, "2", "49.37", "1283.62"),
        syn0042(0, "0", "0.00", "1234.25"),
        syn0042(29, "0", "0.00", "1234.25"),
        syn0042(30, "1", "24.68", "1258.93"),
        syn0042(400, "13", "320.90", "1555.15"),
        new Case("SYN-0051, 1,234.75 owed, at 40 days late", "SYN-0051", "H", new String[] {"41000.00", "1250.50"},
            "5484.75", new String[] {"4250.00"}, 40, """
            Return SYN-0051, filing status H
            Income total: 42250.50
            Standard deduction: 15000.00
            Tax: 5484.75
            Payments total: 4250.00
            Outcome: amount owed
            Amount owed: 1234.75
            Refund: 0.00
            Days late: 40
            Full periods late: 1
            Penalty: 24.70
            Total due: 1259.45
            """),
        new Case("SYN-0052, payments equal to the tax, at 90 days late", "SYN-0052", "S", new String[] {"24000.00"},
            "2000.00", new String[] {"1500.00", "500.00"}, 90, """
            Return SYN-0052, filing status S
            Income total: 24000.00
            Standard deduction: 10000.00
            Tax: 2000.00
            Payments total: 2000.00
            Outcome: nothing owed
            Amount owed: 0.00
            Refund: 0.00
            Days late: 90
            Full periods late: 3
            Penalty: 0.00
            Total due: 0.00
            """),
        new Case("SYN-0053, no payments, at 61 days late", "SYN-0053", "J",
            new String[] {"12000.00", "8000.00", "0.60"}, "845.50", new String[] {}, 61, """
            Return SYN-0053, filing status J
            Income total: 20000.60
            Standard deduction: 20000.00
            Tax: 845.50
            Payments total: 0.00
            Outcome: amount owed
            Amount owed: 845.50
            Refund: 0.00
            Days late: 61
            Full periods late: 2
            Penalty: 33.82
            Total due: 879.32
            """));

    static Case syn0042(int days, String periods, String penalty, String totalDue) {
        return new Case("SYN-0042 at " + days + " days late", "SYN-0042", "S", SYN_0042_LINES, "6584.25",
            SYN_0042_PAYMENTS, days, """
            Return SYN-0042, filing status S
            Income total: 52718.75
            Standard deduction: 10000.00
            Tax: 6584.25
            Payments total: 5350.00
            Outcome: amount owed
            Amount owed: 1234.25
            Refund: 0.00
            Days late: %d
            Full periods late: %s
            Penalty: %s
            Total due: %s
            """.formatted(days, periods, penalty, totalDue));
    }

    static final String GIVEN_TEST = "refundCase_printsRefundAndNoPenalty";
    static final Set<String> NOT_A_RULE_CLASS = Set.of("ReturnReport", "SampleReturns", "Main");

    static final List<String> left = new ArrayList<>();
    static int testsRun = 0;
    /** The penalty's Class.method from placement.txt, once that line names a method of a built class. */
    static Placement penaltyPlace;

    public static void main(String[] args) throws Exception {
        Path folder = Path.of("").toAbsolutePath();
        if (!Files.isRegularFile(folder.resolve("pom.xml"))
                || !Files.isRegularFile(folder.resolve("src/main/java/ReturnReport.java"))) {
            System.out.println("Not yet: run this check in the exercise folder, "
                + "week-01/day-02/exercise-02-keep-the-total-true, where pom.xml and src/main/java/ReturnReport.java are.");
            System.exit(1);
        }
        if (!Files.isRegularFile(folder.resolve("mvnw"))
                || !Files.isRegularFile(folder.resolve(".mvn/wrapper/maven-wrapper.properties"))) {
            System.out.println("Not yet: the Maven wrapper is missing: this folder needs mvnw and "
                + ".mvn/wrapper/maven-wrapper.properties. To get them back, run this in this folder: git restore mvnw .mvn");
            System.exit(1);
        }
        deleteTarget(folder.resolve("target"));
        if (!build(folder)) {
            System.exit(1);
        }
        checkNumbers(folder.resolve("numbers.txt"));
        try (URLClassLoader loader = new URLClassLoader(new URL[] {folder.resolve("target/classes").toUri().toURL()}, null)) {
            checkTaxReturn(loader);
            checkRefusals();
            checkReports(loader);
            checkPlacement(folder.resolve("placement.txt"), loader);
        }
        checkTests(folder);
        if (left.isEmpty()) {
            System.out.println("Done: TaxReturn's fields are private, its total matches its lines and its constructor refuses an invalid return, report returns the "
                + "same text for all " + CASES.size() + " returns, and " + testsRun + " test(s) passed, the given refund test among them.");
            return;
        }
        System.out.println("Not yet: " + left.size() + " left.");
        for (String line : left) {
            System.out.println("- " + line);
        }
        System.exit(1);
    }

    /** Builds the project with the Maven wrapper; prints the compiler's errors when it fails. */
    static boolean build(Path folder) throws Exception {
        Run build = run(folder, "sh", "mvnw", "-q", "-B", "compile");
        if (build.code() == 0) {
            return true;
        }
        printErrors(build.output(), folder);
        System.out.println("Not yet: the project does not build. Each [ERROR] line above names a file, "
            + "then [line,column]: the line number, then the place in the line. Fix the first one. "
            + "Then run java Check.java again.");
        return false;
    }

    /** Step 1: the two totals as the starting program prints them, and the line left out. */
    static void checkNumbers(Path file) throws Exception {
        if (!Files.isRegularFile(file)) {
            left.add("numbers.txt is missing. Get it back with: git restore numbers.txt (step 1).");
            return;
        }
        List<String> text = Files.readAllLines(file);
        number(text, "stored total of SYN-0042", "52400.00",
            "the program printed it on its first line, \"Stored income total of SYN-0042\"");
        number(text, "income total in the report of SYN-0042", "52718.75",
            "the program printed it on the report's line \"Income total\"");
        String word = value(text, "line the stored total leaves out");
        if (word == null || word.isEmpty()) {
            left.add("numbers.txt, \"line the stored total leaves out\": type wages or interest after the colon (step 1).");
        } else if (!word.equalsIgnoreCase("wages") && !word.equalsIgnoreCase("interest")) {
            left.add("numbers.txt, \"line the stored total leaves out\": \"" + word + "\" is not one of wages, interest (step 1).");
        } else if (!word.equalsIgnoreCase("interest")) {
            left.add("numbers.txt, \"line the stored total leaves out\": subtract the stored total from the report's total. "
                + "Which line of SYN-0042 has that amount? (step 1)");
        }
    }

    static void number(List<String> text, String label, String expected, String where) {
        String typed = value(text, label);
        if (typed == null || typed.isEmpty()) {
            left.add("numbers.txt, \"" + label + "\": type the number after the colon (step 1).");
            return;
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(typed.replace(",", ""));
        } catch (NumberFormatException e) {
            left.add("numbers.txt, \"" + label + "\": \"" + typed + "\" is not a number. Write it as the program prints it, "
                + "such as 1234.56 (step 1).");
            return;
        }
        if (amount.compareTo(new BigDecimal(expected)) != 0) {
            left.add("numbers.txt, \"" + label + "\": " + typed + " is not what the starting program printed. Step 1 runs it "
                + "before any change; " + where + " (step 1).");
        }
    }

    /** The text after "label:" on its line, or null when no line starts with the label. */
    static String value(List<String> text, String label) {
        for (String line : text) {
            String trimmed = line.strip();
            if (trimmed.toLowerCase().startsWith(label.toLowerCase() + ":")) {
                return trimmed.substring(label.length() + 1).strip();
            }
        }
        return null;
    }

    static Method addLine;
    static Method total;
    static java.lang.reflect.Constructor<?> make;

    /** Step 2: private fields, a total equal to the lines, two returns that share nothing. */
    static void checkTaxReturn(ClassLoader loader) throws Exception {
        Class<?> taxReturn = loader.loadClass("TaxReturn");
        List<String> open = new ArrayList<>();
        for (Field field : taxReturn.getDeclaredFields()) {
            int mods = field.getModifiers();
            boolean constant = Modifier.isStatic(mods) && Modifier.isFinal(mods);
            if (!constant && !Modifier.isPrivate(mods)) {
                open.add(field.getName());
            }
        }
        if (!open.isEmpty()) {
            left.add("TaxReturn.java: these fields are not private: " + String.join(", ", open) + " (step 2).");
        }
        try {
            make = taxReturn.getConstructor(String.class, String.class);
            addLine = taxReturn.getMethod("addIncomeLine", BigDecimal.class);
            total = taxReturn.getMethod("getIncomeTotal");
        } catch (NoSuchMethodException e) {
            left.add("TaxReturn.java: keep the public constructor TaxReturn(String, String) and the public methods "
                + "addIncomeLine(BigDecimal) and getIncomeTotal(). The check calls them.");
            make = null;
            return;
        }
        try {
            Object first = make.newInstance("SYN-0098", "S");
            Object second = make.newInstance("SYN-0099", "H");
            addLine.invoke(first, new BigDecimal("100.10"));
            addLine.invoke(first, new BigDecimal("0.25"));
            addLine.invoke(second, new BigDecimal("5.00"));
            BigDecimal firstTotal = (BigDecimal) total.invoke(first);
            BigDecimal secondTotal = (BigDecimal) total.invoke(second);
            if (firstTotal == null || firstTotal.compareTo(new BigDecimal("100.35")) != 0
                    || secondTotal == null || secondTotal.compareTo(new BigDecimal("5.00")) != 0) {
                left.add("TaxReturn.java: one return got lines of 100.10 and 0.25, another a line of 5.00, but getIncomeTotal() "
                    + "gives " + firstTotal + " and " + secondTotal + ", not 100.35 and 5.00. Each return keeps its own "
                    + "lines and total (step 2).");
            }
        } catch (InvocationTargetException e) {
            left.add("TaxReturn.java: adding the valid lines 100.10, 0.25 and 5.00 stopped with " + e.getCause() + " (step 2).");
        }
        try {
            Object sample = loader.loadClass("SampleReturns").getMethod("syn0042").invoke(null);
            BigDecimal stored = (BigDecimal) total.invoke(sample);
            if (stored == null || stored.compareTo(new BigDecimal("52718.75")) != 0) {
                left.add("SampleReturns.syn0042(): its stored total is not the sum of its two lines (step 2).");
            }
        } catch (NoSuchMethodException e) {
            left.add("SampleReturns.java: keep the public static method syn0042(). The check calls it.");
        } catch (InvocationTargetException e) {
            left.add("SampleReturns.syn0042() stopped with " + e.getCause() + " (step 2).");
        }
    }

    /** Step 3: the constructor refuses a blank filer id and a status other than S, J or H. */
    static void checkRefusals() throws Exception {
        if (make == null) {
            return;
        }
        String[][] bad = {{null, "S"}, {"", "S"}, {"   ", "J"}, {"SYN-0042", "X"}, {"SYN-0042", null}, {"SYN-0042", "s"}};
        List<String> made = new ArrayList<>();
        for (String[] args : bad) {
            String shown = "TaxReturn(" + quoted(args[0]) + ", " + quoted(args[1]) + ")";
            try {
                make.newInstance((Object) args[0], (Object) args[1]);
                made.add(shown);
            } catch (InvocationTargetException e) {
                if (!(e.getCause() instanceof IllegalArgumentException)) {
                    left.add("TaxReturn.java: " + shown + " stopped with " + e.getCause()
                        + ", not an IllegalArgumentException (step 3).");
                    return;
                }
            }
        }
        if (!made.isEmpty()) {
            left.add("TaxReturn.java: the constructor made a return it should refuse: " + String.join(", ", made)
                + ". Throw an IllegalArgumentException for a blank filer id or a status other than S, J or H (step 3).");
        }
    }

    static String quoted(String text) {
        return text == null ? "null" : "\"" + text + "\"";
    }

    /** Step 4: what report returns, line by line, against what the given routine returned. */
    static void checkReports(ClassLoader loader) throws Exception {
        if (make == null) {
            return;
        }
        Class<?> taxReturn = loader.loadClass("TaxReturn");
        Method report;
        try {
            report = loader.loadClass("ReturnReport").getMethod("report", taxReturn, BigDecimal.class,
                BigDecimal[].class, int.class);
        } catch (NoSuchMethodException e) {
            report = null;
        }
        if (report == null || !Modifier.isStatic(report.getModifiers()) || report.getReturnType() != String.class) {
            left.add("ReturnReport.java: keep the method public static String report(TaxReturn, BigDecimal, "
                + "BigDecimal[], int). The check calls it.");
            return;
        }
        for (Case c : CASES) {
            String returned;
            try {
                Object r = make.newInstance(c.filerId(), c.status());
                for (String line : c.lines()) {
                    addLine.invoke(r, new BigDecimal(line));
                }
                BigDecimal[] payments = new BigDecimal[c.payments().length];
                for (int i = 0; i < payments.length; i++) {
                    payments[i] = new BigDecimal(c.payments()[i]);
                }
                returned = (String) report.invoke(null, r, new BigDecimal(c.tax()), payments, c.daysLate());
            } catch (InvocationTargetException e) {
                left.add("report for " + c.label() + " stopped with " + e.getCause() + " (step 4).");
                continue;
            }
            List<String> want = c.expected().lines().toList();
            List<String> got = returned == null ? List.of() : returned.replace("\r\n", "\n").lines().toList();
            for (int i = 0; i < Math.max(want.size(), got.size()); i++) {
                String w = i < want.size() ? want.get(i) : "(no line)";
                String g = i < got.size() ? got.get(i) : "(no line)";
                if (!w.equals(g)) {
                    left.add("report for " + c.label() + ", line " + (i + 1) + ": the given routine returned \"" + w
                        + "\", yours returns \"" + g + "\" (step 4).");
                    break;
                }
            }
        }
    }

    static final Pattern PLACE = Pattern.compile("([A-Za-z_$][\\w$]*)\\.([A-Za-z_$][\\w$]*)(\\(\\))?");

    record Placement(String rule, String className, String methodName) {}

    /** Step 5: each rule names its own method, outside the report routine, and report calls it. */
    static void checkPlacement(Path file, ClassLoader loader) throws Exception {
        if (!Files.isRegularFile(file)) {
            left.add("placement.txt is missing. Get it back with: git restore placement.txt (step 5).");
            return;
        }
        List<String> text = Files.readAllLines(file);
        List<Placement> found = new ArrayList<>();
        for (String rule : List.of("balance", "refund", "penalty")) {
            String typed = value(text, rule);
            if (typed == null || typed.isEmpty()) {
                left.add("placement.txt, \"" + rule + "\": type Class.method after the colon (step 5).");
                continue;
            }
            Matcher m = PLACE.matcher(typed);
            if (!m.matches()) {
                left.add("placement.txt, \"" + rule + "\": \"" + typed + "\" is not Class.method, such as "
                    + "Penalties.lateCharge (step 5).");
                continue;
            }
            String className = m.group(1);
            String methodName = m.group(2);
            if (NOT_A_RULE_CLASS.contains(className)) {
                left.add("placement.txt, \"" + rule + "\": " + className + " is a given class. Move the " + rule
                    + " rule out of the report routine into a class you choose (step 4).");
                continue;
            }
            Class<?> cls;
            try {
                cls = loader.loadClass(className);
            } catch (ClassNotFoundException e) {
                left.add("placement.txt, \"" + rule + "\": no class " + className + " was built from src/main/java. "
                    + "Check the spelling and the capitals (step 5).");
                continue;
            }
            boolean hasMethod = false;
            for (Method method : cls.getDeclaredMethods()) {
                hasMethod |= !method.isSynthetic() && method.getName().equals(methodName);
            }
            if (!hasMethod) {
                boolean hasField = false;
                for (Field field : cls.getDeclaredFields()) {
                    hasField |= field.getName().equals(methodName);
                }
                left.add(hasField
                    ? "placement.txt, \"" + rule + "\": " + methodName + " is a field of " + className + ", not a method. "
                        + "Write the method that now holds the " + rule + " rule (step 5)."
                    : "placement.txt, \"" + rule + "\": class " + className + " has no method " + methodName
                        + ". Check the spelling and the capitals (step 5).");
                continue;
            }
            found.add(new Placement(rule, className, methodName));
            if (rule.equals("penalty")) {
                penaltyPlace = found.get(found.size() - 1);
            }
        }
        List<Placement> distinct = new ArrayList<>();
        for (Placement p : found) {
            List<String> same = new ArrayList<>();
            for (Placement q : found) {
                if (q.className().equals(p.className()) && q.methodName().equals(p.methodName())) {
                    same.add(q.rule());
                }
            }
            if (same.size() > 1) {
                if (same.get(0).equals(p.rule())) {
                    left.add("placement.txt: " + String.join(" and ", same) + (same.size() == 2 ? " both name " : " all name ") + p.className() + "."
                        + p.methodName() + ". Give each rule a method of its own, and write each method's name (step 5).");
                }
            } else {
                distinct.add(p);
            }
        }
        String report = codeOnly(Files.readString(file.resolveSibling("src/main/java/ReturnReport.java")));
        for (Placement p : distinct) {
            if (!Pattern.compile("\\b" + Pattern.quote(p.methodName()) + "\\s*\\(").matcher(report).find()) {
                left.add("placement.txt, \"" + p.rule() + "\": report does not call " + p.className() + "."
                    + p.methodName() + ". Make report in src/main/java/ReturnReport.java call it for the " + p.rule()
                    + " amount, in place of the rule's own lines (step 4).");
            }
        }
        String later = value(text, "later payment counted");
        if (later == null || later.isEmpty()) {
            left.add("placement.txt, \"later payment counted\": type yes or no after the colon (step 5).");
        } else if (!later.equalsIgnoreCase("yes") && !later.equalsIgnoreCase("no")) {
            left.add("placement.txt, \"later payment counted\": \"" + later + "\" is not one of yes, no (step 5).");
        }
    }

    /** Java source with its comments, strings and characters blanked, so only code is searched. */
    static String codeOnly(String source) {
        StringBuilder out = new StringBuilder(source.length());
        int i = 0;
        int n = source.length();
        while (i < n) {
            char c = source.charAt(i);
            if (source.startsWith("//", i)) {
                while (i < n && source.charAt(i) != '\n') {
                    i++;
                }
            } else if (source.startsWith("/*", i)) {
                int end = source.indexOf("*/", i + 2);
                i = end < 0 ? n : end + 2;
                out.append(' ');
            } else if (source.startsWith("\"\"\"", i)) {
                int end = source.indexOf("\"\"\"", i + 3);
                i = end < 0 ? n : end + 3;
                out.append("\"\"");
            } else if (c == '"' || c == '\'') {
                int j = i + 1;
                while (j < n && source.charAt(j) != c && source.charAt(j) != '\n') {
                    j += source.charAt(j) == '\\' ? 2 : 1;
                }
                i = Math.min(j + 1, n);
                out.append(c).append(c);
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    static final Pattern TESTS = Pattern.compile("Tests run: (\\d+), Failures: (\\d+), Errors: (\\d+), Skipped: (\\d+)\\s*$");

    /** The lines of the given test that the check needs still there, outside comments. */
    static final List<String> GIVEN_TEST_CODE = List.of("ReturnReport.report(", "\"Outcome: refund due\"",
        "\"Amount owed: 0.00\"", "\"Refund: 250.00\"", "\"Penalty: 0.00\"");

    /** Step 4: ./mvnw test passes, and the given refund test ran and passed, as it was given. */
    static void checkTests(Path folder) throws Exception {
        Run test = run(folder, "sh", "mvnw", "-B", "test");
        int run = -1;
        int failed = 0;
        int skipped = 0;
        for (String line : test.output().lines().toList()) {
            Matcher m = TESTS.matcher(line);
            if (m.find()) {
                run = Integer.parseInt(m.group(1));
                failed = Integer.parseInt(m.group(2)) + Integer.parseInt(m.group(3));
                skipped = Integer.parseInt(m.group(4));
            }
        }
        if (run < 0) {
            printErrors(test.output(), folder);
            left.add("./mvnw test ran no tests: the tests did not build. The [ERROR] lines above name the file and "
                + "line (step 4).");
            return;
        }
        testsRun = run - failed - skipped;
        boolean told = false;
        if (failed > 0) {
            List<String> names = test.output().lines().filter(l -> l.startsWith("[ERROR]   "))
                .map(l -> l.substring("[ERROR]".length()).strip())
                .distinct().limit(5).toList();
            boolean givenFailed = givenTestResult(folder.resolve("target/surefire-reports/TEST-ReturnReportTest.xml"))
                .equals("failed");
            left.add("./mvnw test: " + failed + " of " + run + " test(s) failed: " + String.join("; ", names)
                + (givenFailed ? " (step 4)." : " (step 6: fix the test, or the rule it tests, step 4)."));
            told = true;
        }
        String given = givenTestResult(folder.resolve("target/surefire-reports/TEST-ReturnReportTest.xml"));
        if (given.equals("missing")) {
            left.add("./mvnw test did not run the given test " + GIVEN_TEST + ". Keep it in "
                + "src/test/java/ReturnReportTest.java, as it was given (step 4).");
            told = true;
        } else if (given.equals("skipped")) {
            left.add("./mvnw test skipped the given test " + GIVEN_TEST + ". Take away what stops it, such as "
                + "@Disabled, so it runs as it was given (step 4).");
            told = true;
        } else if (given.equals("failed") && !told) {
            left.add("./mvnw test: the given test " + GIVEN_TEST + " failed. Its lines above say which line of the "
                + "report it expected (step 4).");
            told = true;
        }
        Path testFile = folder.resolve("src/test/java/ReturnReportTest.java");
        if (Files.isRegularFile(testFile)) {
            String code = Files.readString(testFile);
            String plain = codeOnlyKeepStrings(code);
            List<String> gone = GIVEN_TEST_CODE.stream().filter(line -> !plain.contains(line)).toList();
            if (!gone.isEmpty()) {
                left.add("src/test/java/ReturnReportTest.java: the given test " + GIVEN_TEST + " no longer has "
                    + String.join(", ", gone) + ". Get it back with: git restore src/test/java/ReturnReportTest.java (step 4).");
                told = true;
            }
        }
        if (test.code() != 0 && !told) {
            printErrors(test.output(), folder);
            left.add("./mvnw test did not end with BUILD SUCCESS. The [ERROR] lines above say why (step 4).");
        }
        checkOwnTest(folder);
    }

    /** Step 6: a test of the learner's own, beside the given one, ran and passed, and its class calls the penalty method. */
    static void checkOwnTest(Path folder) throws Exception {
        List<String[]> own = new ArrayList<>(); // {class, method, result}
        Path reports = folder.resolve("target/surefire-reports");
        if (Files.isDirectory(reports)) {
            try (var files = Files.list(reports)) {
                for (Path xml : files.filter(f -> f.getFileName().toString().matches("TEST-.*\\.xml")).sorted().toList()) {
                    org.w3c.dom.NodeList cases = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
                        .parse(xml.toFile()).getElementsByTagName("testcase");
                    for (int i = 0; i < cases.getLength(); i++) {
                        org.w3c.dom.Element c = (org.w3c.dom.Element) cases.item(i);
                        String cls = c.getAttribute("classname");
                        String name = c.getAttribute("name");
                        if (cls.equals("ReturnReportTest") && name.equals(GIVEN_TEST)) {
                            continue;
                        }
                        String result = c.getElementsByTagName("skipped").getLength() > 0 ? "skipped"
                            : c.getElementsByTagName("failure").getLength() > 0 || c.getElementsByTagName("error").getLength() > 0
                                ? "failed" : "passed";
                        own.add(new String[] {cls, name, result});
                    }
                }
            }
        }
        if (own.isEmpty()) {
            left.add("src/test/java: ./mvnw test ran no test of your own beside the given one. Write one that calls the "
                + "method placement.txt names for the penalty and checks the amount it gives (step 6).");
            return;
        }
        List<String> passedClasses = own.stream().filter(t -> t[2].equals("passed")).map(t -> t[0]).distinct().toList();
        if (passedClasses.isEmpty()) {
            List<String> skipped = own.stream().filter(t -> t[2].equals("skipped")).map(t -> t[0] + "." + t[1]).toList();
            if (!skipped.isEmpty()) {
                left.add("./mvnw test skipped your test " + String.join(", ", skipped) + ", so it did not run. Take away "
                    + "what stops it, such as @Disabled (step 6).");
            }
            // a failed test of the learner's own already has its line, from the count of failures
            return;
        }
        if (penaltyPlace == null) {
            left.add("Your test passed, and waits for placement.txt to name the penalty's Class.method: the check looks "
                + "for a call to it in your test (step 5).");
            return;
        }
        Pattern call = Pattern.compile("\\b" + Pattern.quote(penaltyPlace.methodName()) + "\\s*\\(");
        Pattern assertion = Pattern.compile("\\bassert[A-Z]\\w*\\s*\\(");
        for (String cls : passedClasses) {
            Path source = folder.resolve("src/test/java/" + cls.replace('.', '/') + ".java");
            if (Files.isRegularFile(source)) {
                String code = codeOnly(Files.readString(source));
                if (call.matcher(code).find() && assertion.matcher(code).find()) {
                    return;
                }
            }
        }
        left.add((passedClasses.size() == 1 ? "Your test class " + passedClasses.get(0) + " passed, but it does not both call "
                : "Your test classes " + String.join(", ", passedClasses) + " passed, but none of them both calls ")
            + penaltyPlace.className() + "." + penaltyPlace.methodName() + ", where placement.txt puts the penalty, and "
            + "check the amount with an assert, such as assertEquals (step 6).");
    }

    /** passed, failed, skipped or missing: what the Surefire report says of the given test. */
    static String givenTestResult(Path xml) throws Exception {
        if (!Files.isRegularFile(xml)) {
            return "missing";
        }
        org.w3c.dom.Document doc = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(xml.toFile());
        org.w3c.dom.NodeList cases = doc.getElementsByTagName("testcase");
        for (int i = 0; i < cases.getLength(); i++) {
            org.w3c.dom.Element c = (org.w3c.dom.Element) cases.item(i);
            if (!c.getAttribute("name").equals(GIVEN_TEST) || !c.getAttribute("classname").equals("ReturnReportTest")) {
                continue;
            }
            if (c.getElementsByTagName("skipped").getLength() > 0) {
                return "skipped";
            }
            if (c.getElementsByTagName("failure").getLength() > 0 || c.getElementsByTagName("error").getLength() > 0) {
                return "failed";
            }
            return "passed";
        }
        return "missing";
    }

    /** Java source with its comments blanked and its strings kept. */
    static String codeOnlyKeepStrings(String source) {
        StringBuilder out = new StringBuilder(source.length());
        int i = 0;
        int n = source.length();
        while (i < n) {
            char c = source.charAt(i);
            if (source.startsWith("//", i)) {
                while (i < n && source.charAt(i) != '\n') {
                    i++;
                }
            } else if (source.startsWith("/*", i)) {
                int end = source.indexOf("*/", i + 2);
                i = end < 0 ? n : end + 2;
                out.append(' ');
            } else if (c == '"' || c == '\'') {
                int j = i + 1;
                while (j < n && source.charAt(j) != c && source.charAt(j) != '\n') {
                    j += source.charAt(j) == '\\' ? 2 : 1;
                }
                j = Math.min(j + 1, n);
                out.append(source, i, j);
                i = j;
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    /** Removes what an earlier build left, so the check reads only what this build makes. */
    static void deleteTarget(Path target) throws Exception {
        if (!Files.exists(target)) {
            return;
        }
        try (var paths = Files.walk(target)) {
            for (Path p : paths.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.delete(p);
            }
        }
    }

    record Run(int code, String output) {}

    static Run run(Path folder, String... command) throws Exception {
        Process p = new ProcessBuilder(command).directory(folder.toFile()).redirectErrorStream(true).start();
        String output = new String(p.getInputStream().readAllBytes());
        return new Run(p.waitFor(), output);
    }

    static void printErrors(String output, Path folder) {
        List<String> errors = output.lines().filter(l -> l.startsWith("[ERROR]") && l.contains(".java"))
            .map(l -> l.replace(folder.toString() + "/", "")).distinct().limit(20).toList();
        (errors.isEmpty() ? output.lines().limit(15).toList() : errors).forEach(System.out::println);
    }
}
