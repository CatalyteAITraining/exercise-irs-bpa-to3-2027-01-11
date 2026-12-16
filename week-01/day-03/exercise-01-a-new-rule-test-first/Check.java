import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The exercise's check. Run it in the exercise folder: java Check.java
 *
 * It builds the project with the Maven wrapper, then:
 * - calls your LargeBalanceSurcharge's appliesTo and amountFor on made-up returns, most of them not
 *   shown in the README;
 * - runs ./mvnw test: it must end in BUILD SUCCESS, your LargeBalanceSurchargeTest must run (none skipped)
 *   and pass, and so must the given LowIncomeCreditTest;
 * - runs your LargeBalanceSurchargeTest again, in a copy of this folder that holds only TaxReturn, TaxRule,
 *   your test and another version of LargeBalanceSurcharge (with your class's superclass, if it has one): on a
 *   right version whose amounts carry four places (75.0000) every test must pass, and each of three wrong
 *   versions must make one of your tests fail an assertion;
 * - asks RuleReport.rules() for its rules, in their order, and gives RuleReport.report arrays of rules the
 *   check makes, to see that report gives one line for each rule in the array it is given, in its order.
 * It prints "Not yet: N left." and one line for each thing left, or a "Done:" line.
 * You do not need to read this code.
 */
public class Check {

    static final String RULE = "returns.LargeBalanceSurcharge";
    static final String TEST_CLASS = "returns.LargeBalanceSurchargeTest";
    static final String TEST_FILE = "src/test/java/returns/LargeBalanceSurchargeTest.java";
    static final String RULE_FILE = "src/main/java/returns/LargeBalanceSurcharge.java";
    static final BigDecimal THRESHOLD = new BigDecimal("5000.00");
    static final BigDecimal RATE = new BigDecimal("0.015");

    /** Balances due the check gives the rule; most are not in the README. */
    static final String[] BALANCES = {
        "-90.00", "0.00", "1200.00", "4999.99", "5000.00", "5000.01", "5001.00", "5003.00", "5512.00", "12345.67",
        "80000.00"
    };
    // 5001.00 x 0.015 = 75.015 and 5003.00 x 0.015 = 75.045: half-even gives 75.02 and 75.04, half-up 75.02 and
    // 75.05, half-down 75.01 and 75.04, so only half-even gives both. 5000.01 (75.00015) finds no rounding.

    /** Three wrong versions of the rule (their methods). Each must make one of the learner's tests fail an assertion. */
    record Mutant(String what, String fix, String body) {}

    /** The start of a version of the rule, extending the learner's own superclass when it has one. */
    static String head(String superclass) {
        return "package returns;\n\nimport java.math.BigDecimal;\nimport java.math.RoundingMode;\n\n"
            + "public class LargeBalanceSurcharge" + (superclass == null ? "" : " extends " + superclass)
            + " implements TaxRule {\n";
    }
    static final String RIGHT_AMOUNT = "    @Override\n    public BigDecimal amountFor(TaxReturn taxReturn) {\n"
        + "        return taxReturn.balanceDue().multiply(new BigDecimal(\"0.015\")).setScale(2, RoundingMode.HALF_EVEN);\n    }\n";
    static final String RIGHT_APPLIES = "    @Override\n    public boolean appliesTo(TaxReturn taxReturn) {\n"
        + "        return taxReturn.balanceDue().compareTo(new BigDecimal(\"5000.00\")) >= 0;\n    }\n";

    static final List<Mutant> MUTANTS = List.of(
        new Mutant("does not apply at exactly 5000.00 (> written for >=)",
            "Add a test that it applies to a balance due of 5000.00 (step 4).",
            "    @Override\n    public boolean appliesTo(TaxReturn taxReturn) {\n"
                + "        return taxReturn.balanceDue().compareTo(new BigDecimal(\"5000.00\")) > 0;\n    }\n"
                + RIGHT_AMOUNT),
        new Mutant("applies to every return, below 5000.00 too",
            "Add a test that it does not apply to a balance due of 4999.99 (step 1).",
            RIGHT_AMOUNT),
        new Mutant("is 1.5 percent of only the part above 5000.00 (0.00 at 5000.00)",
            "Add a test that the surcharge on a balance due of 5000.00 is 75.00, compared with compareTo (step 5).",
            RIGHT_APPLIES + "    @Override\n    public BigDecimal amountFor(TaxReturn taxReturn) {\n"
                + "        return taxReturn.balanceDue().subtract(new BigDecimal(\"5000.00\"))"
                + ".multiply(new BigDecimal(\"0.015\")).setScale(2, RoundingMode.HALF_EVEN);\n    }\n"));

    /** A right version of the rule whose amounts carry four places (75.0000): the learner's tests must pass on it. */
    static final String RIGHT_FOUR_PLACES = RIGHT_APPLIES
        + "    @Override\n    public BigDecimal amountFor(TaxReturn taxReturn) {\n"
        + "        return taxReturn.balanceDue().multiply(new BigDecimal(\"0.015\")).setScale(2, RoundingMode.HALF_EVEN)"
        + ".setScale(4);\n    }\n";

    static final List<String> left = new ArrayList<>();
    static int ownTests = 0;
    /** The learner's LargeBalanceSurcharge, as built; its superclasses are kept in the check's versions. */
    static Class<?> learnerRule;

    public static void main(String[] args) throws Exception {
        Path folder = Path.of("").toAbsolutePath();
        if (!Files.isRegularFile(folder.resolve("pom.xml"))
                || !Files.isRegularFile(folder.resolve("src/main/java/returns/RuleReport.java"))) {
            System.out.println("Not yet: run this check in the exercise folder, "
                + "week-01/day-03/exercise-01-a-new-rule-test-first, where pom.xml and src/main/java/returns/RuleReport.java are.");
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
        boolean testFile = Files.isRegularFile(folder.resolve(TEST_FILE));
        if (!testFile) {
            left.add(TEST_FILE + " is not there yet. Write your first test there (step 1).");
        }
        boolean ruleImplements;
        try (URLClassLoader loader = new URLClassLoader(new URL[] {folder.resolve("target/classes").toUri().toURL()}, null)) {
            ruleImplements = checkRule(loader);
            boolean testsPassed = checkTests(folder, testFile);
            if (testsPassed && ruleImplements) {
                checkMutants(folder);
            }
            checkRules(loader);
            checkReport(loader);
        }
        if (left.isEmpty()) {
            System.out.println("Done: LargeBalanceSurcharge gives the rule's answer on " + BALANCES.length
                + " balances due, your " + ownTests + " test(s) pass on it and catch each of " + MUTANTS.size()
                + " wrong versions of the rule, and RuleReport applies all three rules through one TaxRule array.");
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

    static Object taxReturn(ClassLoader loader, String id, String status, String income, String tax, String payments)
            throws Exception {
        Class<?> c = Class.forName("returns.TaxReturn", true, loader);
        LocalDate due = LocalDate.of(2028, 4, 17);
        return c.getConstructor(String.class, String.class, BigDecimal.class, BigDecimal.class, BigDecimal.class,
                LocalDate.class, LocalDate.class)
            .newInstance(id, status, new BigDecimal(income), new BigDecimal(tax), new BigDecimal(payments), due, due);
    }

    /** Steps 2 to 4: the rule is a TaxRule, and gives the rule's answer on each balance due. */
    static boolean checkRule(ClassLoader loader) throws Exception {
        Class<?> rule;
        try {
            rule = Class.forName(RULE, true, loader);
        } catch (ClassNotFoundException e) {
            left.add(RULE_FILE + ": there is no class LargeBalanceSurcharge in package returns yet (step 2).");
            return false;
        }
        Class<?> taxRule = Class.forName("returns.TaxRule", true, loader);
        Class<?> taxReturn = Class.forName("returns.TaxReturn", true, loader);
        if (!taxRule.isAssignableFrom(rule)) {
            left.add("LargeBalanceSurcharge does not implement TaxRule. Declare it as "
                + "public class LargeBalanceSurcharge implements TaxRule (step 2).");
            return false;
        }
        learnerRule = rule;
        Object instance;
        try {
            instance = rule.getConstructor().newInstance();
        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException e) {
            left.add("LargeBalanceSurcharge: the check makes one with new LargeBalanceSurcharge(), so it needs a public "
                + "class that is not abstract, with a public constructor that takes nothing (step 2).");
            return true;
        }
        Method applies = taxRule.getMethod("appliesTo", taxReturn);
        Method amount = taxRule.getMethod("amountFor", taxReturn);
        String appliesWrong = null;
        String amountWrong = null;
        for (String balance : BALANCES) {
            // tax assessed is the balance due, and payments are 0.00, so balanceDue() is the balance.
            Object r = taxReturn(loader, "SYN-3150", "J", "70000.00", balance, "0.00");
            boolean expected = new BigDecimal(balance).compareTo(THRESHOLD) >= 0;
            if (appliesWrong == null) {
                try {
                    boolean got = (Boolean) applies.invoke(instance, r);
                    if (got != expected) {
                        appliesWrong = "LargeBalanceSurcharge.appliesTo: for a balance due of " + balance + " it gives "
                            + got + "; the rule applies at 5000.00 or more, and not below, so it should give " + expected
                            + " (step 3).";
                    }
                } catch (InvocationTargetException e) {
                    appliesWrong = "LargeBalanceSurcharge.appliesTo: for a balance due of " + balance + " it stopped with "
                        + e.getCause() + " (step 3).";
                }
            }
            if (expected && amountWrong == null) {
                BigDecimal raw = new BigDecimal(balance).multiply(RATE);
                BigDecimal want = raw.setScale(2, RoundingMode.HALF_EVEN);
                try {
                    BigDecimal got = (BigDecimal) amount.invoke(instance, r);
                    if (got == null || got.compareTo(want) != 0) {
                        amountWrong = "LargeBalanceSurcharge.amountFor: for a balance due of " + balance + " it gives "
                            + got + "; 1.5 percent of " + balance + " is " + plain(raw)
                            + ", which is " + want + " rounded to the cent by the half-even rule (step 6).";
                    }
                } catch (InvocationTargetException e) {
                    amountWrong = "LargeBalanceSurcharge.amountFor: for a balance due of " + balance + " it stopped with "
                        + e.getCause() + " (step 6).";
                }
            }
        }
        if (appliesWrong != null) {
            left.add(appliesWrong);
        }
        if (amountWrong != null) {
            left.add(amountWrong);
        }
        return true;
    }

    static final Pattern TESTS = Pattern.compile("Tests run: (\\d+), Failures: (\\d+), Errors: (\\d+), Skipped: (\\d+)\\s*$");

    /** Steps 1 to 4: ./mvnw test builds, runs the learner's test class (none skipped) and passes. */
    static boolean checkTests(Path folder, boolean testFile) throws Exception {
        Run test = run(folder, "sh", "mvnw", "-B", "test");
        int before = left.size();
        boolean own = ownTestsPass(test, folder, testFile);
        if (test.code() != 0 && left.size() == before) {
            printFailures(test.output(), folder);
            left.add("./mvnw test did not end with BUILD SUCCESS, though LargeBalanceSurchargeTest and the given "
                + "LowIncomeCreditTest passed. The [ERROR] lines above name what failed, such as a test in another "
                + "class. Fix it or take that class away (step 6).");
        }
        return own && test.code() == 0;
    }

    static boolean ownTestsPass(Run test, Path folder, boolean testFile) throws Exception {
        boolean summary = test.output().lines().anyMatch(l -> TESTS.matcher(l).find());
        if (!summary) {
            printErrors(test.output(), folder);
            left.add("./mvnw test ran no tests: the tests do not build. The [ERROR] lines above name the file and "
                + "line. A test that names a class not written yet is step 1's red; step 2 makes it build.");
            return false;
        }
        Path reports = folder.resolve("target/surefire-reports");
        List<String[]> given = cases(reports.resolve("TEST-returns.LowIncomeCreditTest.xml"));
        if (given.size() != 3 || given.stream().anyMatch(c -> !c[1].equals("passed"))) {
            left.add("./mvnw test: the given LowIncomeCreditTest should run its 3 tests and pass, as it was given. "
                + "Get it back with: git restore src/test/java/returns/LowIncomeCreditTest.java");
        }
        if (!testFile) {
            return false;
        }
        List<String[]> own = cases(reports.resolve("TEST-" + TEST_CLASS + ".xml"));
        if (own.isEmpty()) {
            left.add("./mvnw test ran no test of LargeBalanceSurchargeTest. Mark each test method @Test, with "
                + "import org.junit.jupiter.api.Test; at the top (step 1).");
            return false;
        }
        List<String> skipped = own.stream().filter(c -> c[1].equals("skipped")).map(c -> c[0]).toList();
        List<String> failed = own.stream().filter(c -> c[1].equals("failed") || c[1].equals("error")).map(c -> c[0]).toList();
        if (!skipped.isEmpty()) {
            left.add("./mvnw test skipped " + (skipped.size() == 1 ? "this test of yours, so it did not run: "
                : "these tests of yours, so they did not run: ") + String.join(", ", skipped)
                + ". Take away what stops it, such as @Disabled (step 1).");
        }
        if (!failed.isEmpty()) {
            left.add("./mvnw test: " + (failed.size() == 1 ? "this test of yours failed: " : "these tests of yours failed: ")
                + String.join(", ", failed) + ". Its [ERROR] line in ./mvnw test gives what it expected and what it got "
                + "(steps 3 to 6).");
        }
        ownTests = own.size();
        return skipped.isEmpty() && failed.isEmpty();
    }

    /**
     * Your test class, run in a copy of this folder against another version of the rule: it must pass on a right
     * version whose amounts carry four places, and fail on each wrong version.
     */
    static void checkMutants(Path folder) throws Exception {
        String superclass = superclassName();
        List<String[]> right = runAgainst(folder, head(superclass) + RIGHT_FOUR_PLACES + "}\n");
        if (right.isEmpty()) {
            left.add("The check could not run your test against another version of LargeBalanceSurcharge. "
                + "Your test may use more of the class than new LargeBalanceSurcharge(), appliesTo and "
                + "amountFor. Use only those three (step 1).");
            return;
        }
        if (right.stream().anyMatch(c -> !c[1].equals("passed"))) {
            left.add("Your tests fail on a right version of the rule that gives 75.0000 where yours gives 75.00. "
                + "Compare amounts with compareTo, as in assertEquals(0, surcharge.compareTo(new BigDecimal(\"75.00\"))): "
                + "assertEquals on two BigDecimals compares their places too (step 5).");
        }
        for (Mutant m : MUTANTS) {
            List<String[]> own = runAgainst(folder, head(superclass) + m.body() + "}\n");
            if (own.isEmpty()) {
                left.add("The check could not run your test against a version of LargeBalanceSurcharge that "
                    + m.what() + ": it did not build. Use only new LargeBalanceSurcharge(), appliesTo and amountFor "
                    + "(step 1).");
            } else if (own.stream().noneMatch(c -> c[1].equals("failed"))) {
                List<String> errors = own.stream().filter(c -> c[1].equals("error")).map(c -> c[0] + " (" + c[2] + ")")
                    .toList();
                left.add(errors.isEmpty()
                    ? "Your tests still pass when the surcharge " + m.what() + ". " + m.fix()
                    : "Your tests do not catch the surcharge that " + m.what() + " with an assertion: "
                        + String.join(", ", errors) + " stopped with an error, which is not a failed assert. "
                        + m.fix());
            }
        }
    }

    /** The learner's class's superclass, kept in the check's versions so the test still builds; null for none. */
    static String superclassName() {
        if (learnerRule == null) {
            return null;
        }
        Class<?> s = learnerRule.getSuperclass();
        return s == null || s == Object.class || !s.getPackageName().equals("returns") ? null : s.getSimpleName();
    }

    /**
     * Stand-ins for the learner's superclasses: abstract, empty, each a TaxRule, so a test that holds the rule as
     * its superclass still builds against the check's version.
     */
    static List<String[]> superclassStubs() {
        List<String[]> stubs = new ArrayList<>();
        if (learnerRule == null) {
            return stubs;
        }
        for (Class<?> s = learnerRule.getSuperclass(); s != null && s != Object.class
                && s.getPackageName().equals("returns"); s = s.getSuperclass()) {
            Class<?> up = s.getSuperclass();
            String ext = up == null || up == Object.class || !up.getPackageName().equals("returns")
                ? "" : " extends " + up.getSimpleName();
            stubs.add(new String[] {s.getSimpleName(), "package returns;\n\npublic abstract class " + s.getSimpleName()
                + ext + " implements TaxRule {\n}\n"});
        }
        return stubs;
    }

    /**
     * Runs LargeBalanceSurchargeTest in a copy of this folder with this source for the rule; its test cases. The
     * copy keeps only TaxReturn, TaxRule and the test, so the learner's other classes need not build against it.
     */
    static List<String[]> runAgainst(Path folder, String source) throws Exception {
        Path copy = Files.createTempDirectory("check-a-new-rule-");
        try {
            copyFolder(folder, copy);
            Path main = copy.resolve("src/main/java/returns");
            Path test = copy.resolve("src/test/java/returns");
            deleteTarget(copy.resolve("src/main/java"));
            deleteTarget(copy.resolve("src/test/java"));
            Files.createDirectories(main);
            Files.createDirectories(test);
            for (String keep : List.of("TaxReturn.java", "TaxRule.java")) {
                Files.copy(folder.resolve("src/main/java/returns").resolve(keep), main.resolve(keep));
            }
            Files.copy(folder.resolve(TEST_FILE), copy.resolve(TEST_FILE));
            for (String[] stub : superclassStubs()) {
                Files.writeString(main.resolve(stub[0] + ".java"), stub[1]);
            }
            Files.writeString(copy.resolve(RULE_FILE), source);
            run(copy, "sh", "mvnw", "-q", "-B", "test", "-Dtest=LargeBalanceSurchargeTest",
                "-Dsurefire.failIfNoSpecifiedTests=false");
            return cases(copy.resolve("target/surefire-reports/TEST-" + TEST_CLASS + ".xml"));
        } finally {
            deleteTarget(copy);
        }
    }

    /** Step 5: RuleReport.rules() holds the two given rules and LargeBalanceSurcharge, one of each. */
    static void checkRules(ClassLoader loader) throws Exception {
        Class<?> report = Class.forName("returns.RuleReport", true, loader);
        Class<?> taxRule = Class.forName("returns.TaxRule", true, loader);
        Method rules;
        try {
            rules = report.getMethod("rules");
        } catch (NoSuchMethodException e) {
            rules = null;
        }
        if (rules == null || !Modifier.isStatic(rules.getModifiers())
                || rules.getReturnType() != taxRule.arrayType()) {
            left.add("RuleReport.java: keep the method public static TaxRule[] rules(). The check calls it (step 7).");
            return;
        }
        Object[] array;
        try {
            array = (Object[]) rules.invoke(null);
        } catch (InvocationTargetException e) {
            left.add("RuleReport.rules() stopped with " + e.getCause() + " (step 7).");
            return;
        }
        if (array == null) {
            left.add("RuleReport.rules() returns null. Return the array of the three rules (step 7).");
            return;
        }
        List<String> names = new ArrayList<>();
        for (Object o : array) {
            names.add(o == null ? "null" : o.getClass().getSimpleName());
        }
        if (!names.contains("LargeBalanceSurcharge")) {
            left.add("RuleReport.rules() does not hold a LargeBalanceSurcharge yet. Add new LargeBalanceSurcharge() "
                + "at the end of its array (step 7).");
        } else if (!names.equals(List.of("StatusAllowance", "LowIncomeCredit", "LargeBalanceSurcharge"))) {
            left.add("RuleReport.rules() should hold StatusAllowance, LowIncomeCredit, then LargeBalanceSurcharge, in "
                + "that order, one of each, as the report lists them in the array's order; it holds "
                + String.join(", ", names) + ". Add new LargeBalanceSurcharge() at the end of the given array (step 7).");
        }
    }

    /** Step 5: report gives one line for each rule in the array it is given, through the TaxRule type. */
    static void checkReport(ClassLoader loader) throws Exception {
        Class<?> report = Class.forName("returns.RuleReport", true, loader);
        Class<?> taxRule = Class.forName("returns.TaxRule", true, loader);
        Class<?> taxReturn = Class.forName("returns.TaxReturn", true, loader);
        Method method;
        try {
            method = report.getMethod("report", taxReturn, taxRule.arrayType());
        } catch (NoSuchMethodException e) {
            method = null;
        }
        if (method == null || !Modifier.isStatic(method.getModifiers()) || method.getReturnType() != String.class) {
            left.add("RuleReport.java: keep the method public static String report(TaxReturn taxReturn, TaxRule[] rules). "
                + "The check calls it (step 7).");
            return;
        }
        // Three rules the check makes: one applies with 12.34, one does not apply (its amountFor must not be
        // called), one applies with 56.78. A report that visits them in reverse order gives another list.
        Object first = madeRule(loader, taxRule, true, "12.34");
        Object notApplies = madeRule(loader, taxRule, false, null);
        Object last = madeRule(loader, taxRule, true, "56.78");
        Object r = taxReturn(loader, "SYN-3160", "S", "64880.00", "9412.00", "3900.00");
        Object three = java.lang.reflect.Array.newInstance(taxRule, 3);
        java.lang.reflect.Array.set(three, 0, first);
        java.lang.reflect.Array.set(three, 1, notApplies);
        java.lang.reflect.Array.set(three, 2, last);
        Object none = java.lang.reflect.Array.newInstance(taxRule, 0);
        List<String> want = List.of("12.34", "does not apply", "56.78");
        try {
            List<String> got = lines((String) method.invoke(null, r, three));
            List<String> gotNone = lines((String) method.invoke(null, r, none));
            if (!got.equals(want) || !gotNone.isEmpty()) {
                left.add("RuleReport.report does not apply the rules it is given, in their order. Given three rules (one "
                    + "that applies with 12.34, one that does not apply, then one that applies with 56.78), it returned "
                    + (got.isEmpty() ? "no lines" : String.join(" | ", got)) + "; it should return 12.34 | does not apply | "
                    + "56.78. Make report one loop over rules, through the TaxRule type (step 7).");
            }
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof IllegalStateException && NOT_APPLIES.equals(e.getCause().getMessage())) {
                left.add("RuleReport.report called amountFor on a rule whose appliesTo gave false. Call amountFor only "
                    + "when appliesTo gives true, and add \"does not apply\" otherwise (step 7).");
            } else {
                left.add("RuleReport.report stopped with " + e.getCause() + " when given three rules (step 7).");
            }
        }
    }

    static final String NOT_APPLIES = "amountFor was called on a rule that does not apply";

    /** A rule the check makes; amount null means it does not apply, and its amountFor throws. */
    static Object madeRule(ClassLoader loader, Class<?> taxRule, boolean applies, String amount) {
        return Proxy.newProxyInstance(loader, new Class<?>[] {taxRule}, (proxy, m, a) -> switch (m.getName()) {
            case "appliesTo" -> applies;
            case "amountFor" -> {
                if (amount == null) {
                    throw new IllegalStateException(NOT_APPLIES);
                }
                yield new BigDecimal(amount);
            }
            case "toString" -> "a rule the check made";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == a[0];
            default -> null;
        });
    }

    /** A number with no trailing zeros past the cent: 75.045, 75.00. */
    static String plain(BigDecimal n) {
        BigDecimal s = n.stripTrailingZeros();
        return (s.scale() < 2 ? n.setScale(2) : s).toPlainString();
    }

    static List<String> lines(String text) {
        return text == null ? List.of("null") : text.lines().map(String::strip).filter(l -> !l.isEmpty()).toList();
    }

    /**
     * {name, passed|failed|error|skipped, type} for each test case in a Surefire report; empty when there is no
     * report. "failed" is a failed assertion (Surefire's failure); "error" is any other exception, its type given.
     */
    static List<String[]> cases(Path xml) throws Exception {
        List<String[]> out = new ArrayList<>();
        if (!Files.isRegularFile(xml)) {
            return out;
        }
        org.w3c.dom.NodeList list = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(xml.toFile()).getElementsByTagName("testcase");
        for (int i = 0; i < list.getLength(); i++) {
            org.w3c.dom.Element c = (org.w3c.dom.Element) list.item(i);
            org.w3c.dom.NodeList failure = c.getElementsByTagName("failure");
            org.w3c.dom.NodeList error = c.getElementsByTagName("error");
            String result = c.getElementsByTagName("skipped").getLength() > 0 ? "skipped"
                : failure.getLength() > 0 ? "failed" : error.getLength() > 0 ? "error" : "passed";
            String type = failure.getLength() > 0 ? ((org.w3c.dom.Element) failure.item(0)).getAttribute("type")
                : error.getLength() > 0 ? ((org.w3c.dom.Element) error.item(0)).getAttribute("type") : "";
            out.add(new String[] {c.getAttribute("name"), result, type});
        }
        return out;
    }

    static void copyFolder(Path from, Path to) throws Exception {
        try (var paths = Files.walk(from)) {
            for (Path p : paths.toList()) {
                Path rel = from.relativize(p);
                if (rel.toString().isEmpty() || rel.startsWith("target")) {
                    continue;
                }
                Path dest = to.resolve(rel.toString());
                if (Files.isDirectory(p)) {
                    Files.createDirectories(dest);
                } else {
                    Files.copy(p, dest);
                }
            }
        }
    }

    /** Removes a folder and everything in it; used for what an earlier build left, and for the check's copies. */
    static void deleteTarget(Path target) throws Exception {
        if (!Files.exists(target)) {
            return;
        }
        try (var paths = Files.walk(target)) {
            for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) {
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

    /** Prints the lines of ./mvnw test that name a failed test or a failed build. */
    static void printFailures(String output, Path folder) {
        output.lines().filter(l -> l.startsWith("[ERROR]") && !l.startsWith("[ERROR] -> ") && !l.equals("[ERROR] ")
                && !l.contains("Re-run Maven") && !l.contains("For more information") && !l.contains("full stack trace")
                && !l.contains("debug logging") && !l.contains("Help 1"))
            .map(l -> l.replace(folder.toString() + "/", "")).distinct().limit(12).forEach(System.out::println);
    }

    static void printErrors(String output, Path folder) {
        List<String> errors = output.lines().filter(l -> l.startsWith("[ERROR]") && l.contains(".java"))
            .map(l -> l.replace(folder.toString() + "/", "")).distinct().limit(20).toList();
        (errors.isEmpty() ? output.lines().limit(15).toList() : errors).forEach(System.out::println);
    }
}
