import java.lang.reflect.Constructor;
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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The exercise's check. Run it in the exercise folder: java Check.java
 *
 * It reads prediction.txt, builds the project with the Maven wrapper, and then calls what you made:
 * it makes TaxpayerYear keys and compares them, loads the 7 given returns and 6 returns you are not
 * shown with ReturnLoader.byTaxpayer and looks up each taxpayer and year, asks FilingStatus for each
 * code's deduction, makes TaxReturn objects and asks for their taxable income, and runs ./mvnw test,
 * where the 4 given tests must run and pass. It prints "Not yet: N left." and one line for each
 * thing left, or a "Done:" line. You do not need to read this code.
 */
public class Check {

    static final String P = "returns.";
    static final List<String> left = new ArrayList<>();
    /** True once prediction.txt holds the count from step 2, so no message tells the count before then. */
    static boolean countSeen = false;
    /** The test runner's own lines for each failed test, printed after the list. */
    static final List<String> failures = new ArrayList<>();

    static Constructor<?> makeReturn;
    static Constructor<?> makeKey;
    static int testsPassed = 0;

    /** One return: id, taxpayer, year, status code, total income. */
    record R(String id, String taxpayer, int year, String code, String income) {}

    /**
     * Six returns the README does not show. TP-0201 filed three times for 2026: H-05, then H-06, then H-01. The
     * last to arrive has the smallest id, so a loader that keeps the greatest id, or the first, keeps the wrong one.
     */
    static final List<R> UNSEEN = List.of(
            new R("H-05", "TP-0201", 2026, "J", "50000.00"),
            new R("H-02", "TP-0202", 2026, "H", "15000.00"),
            new R("H-03", "TP-0201", 2025, "J", "47000.00"),
            new R("H-06", "TP-0201", 2026, "J", "50500.00"),
            new R("H-04", "TP-0203", 2026, "S", "9999.99"),
            new R("H-01", "TP-0201", 2026, "J", "51000.00"));

    /** What each taxpayer and year must find in the map: the return's id and its total income, in the order asked. */
    static final Map<String, String[]> GIVEN_KEPT = new LinkedHashMap<>();
    static final Map<String, String[]> UNSEEN_KEPT = new LinkedHashMap<>();

    static {
        GIVEN_KEPT.put("TP-0104 2026", new String[] {"R-2007", "22450.00"});
        GIVEN_KEPT.put("TP-0101 2026", new String[] {"R-2001", "48250.00"});
        GIVEN_KEPT.put("TP-0101 2025", new String[] {"R-2005", "46900.00"});
        GIVEN_KEPT.put("TP-0102 2026", new String[] {"R-2002", "91400.00"});
        GIVEN_KEPT.put("TP-0103 2026", new String[] {"R-2003", "36800.00"});
        GIVEN_KEPT.put("TP-0105 2026", new String[] {"R-2006", "18750.00"});
        UNSEEN_KEPT.put("TP-0201 2026", new String[] {"H-01", "51000.00"});
        UNSEEN_KEPT.put("TP-0201 2025", new String[] {"H-03", "47000.00"});
        UNSEEN_KEPT.put("TP-0202 2026", new String[] {"H-02", "15000.00"});
        UNSEEN_KEPT.put("TP-0203 2026", new String[] {"H-04", "9999.99"});
    }

    /** The given tests: class, method. */
    static final List<String[]> GIVEN_TESTS = List.of(
            new String[] {"returns.ReturnLoaderTest", "byTaxpayer_putsSevenReturnsOnSixEntries"},
            new String[] {"returns.ReturnLoaderTest", "byTaxpayer_keepsTheLaterReturnOfOneTaxpayerAndYear"},
            new String[] {"returns.TaxReturnTest", "taxableIncome_subtractsEachStatusDeduction"},
            new String[] {"returns.TaxReturnTest", "taxableIncome_isZeroWhenTheDeductionIsMoreThanTheIncome"});

    public static void main(String[] args) throws Exception {
        Path folder = Path.of("").toAbsolutePath();
        if (!Files.isRegularFile(folder.resolve("pom.xml"))
                || !Files.isDirectory(folder.resolve("src/main/java/returns"))) {
            System.out.println("Not yet: run this check in the exercise folder, "
                    + "week-01/day-03/exercise-02-one-entry-per-taxpayer, where pom.xml and src/main/java/returns are.");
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
        checkPrediction(folder.resolve("prediction.txt"));
        try (URLClassLoader loader = new URLClassLoader(new URL[] {folder.resolve("target/classes").toUri().toURL()}, null)) {
            boolean keyWorks = checkKey(loader);
            checkLoader(loader, keyWorks);
            boolean enumWorks = checkEnum(loader);
            checkTaxReturn(loader, enumWorks);
        }
        checkTests(folder);
        if (left.isEmpty()) {
            System.out.println("Done: TaxpayerYear is a record, the 7 given returns load into 6 entries with R-2007 kept "
                    + "for TP-0104 in 2026, 6 returns you were not shown load into 4, FilingStatus carries each "
                    + "deduction, and " + testsPassed + " test(s) passed, the 4 given tests among them.");
            return;
        }
        System.out.println("Not yet: " + left.size() + " left.");
        for (String line : left) {
            System.out.println("- " + line);
        }
        if (!failures.isEmpty()) {
            System.out.println("What ./mvnw test said of each failed test:");
            failures.forEach(System.out::println);
        }
        System.exit(1);
    }

    // ---- prediction.txt ---------------------------------------------------------------------------

    static void checkPrediction(Path file) throws Exception {
        if (!Files.isRegularFile(file)) {
            left.add("prediction.txt is missing. Get it back with: git restore prediction.txt (step 2).");
            return;
        }
        List<String> text = Files.readAllLines(file);
        String predicted = value(text, "predicted");
        if (predicted == null || predicted.isEmpty()) {
            left.add("prediction.txt, \"predicted\": type a whole number after the colon, before you run Main in step 2. "
                    + "Any number is accepted (step 2).");
        } else if (!predicted.matches("\\d+")) {
            left.add("prediction.txt, \"predicted\": \"" + predicted + "\" is not a whole number, such as 5 (step 2).");
        }
        String entries = value(text, "entries");
        if (entries == null || entries.isEmpty()) {
            left.add("prediction.txt, \"entries\": type the number Main prints on \"Entries in the map\" at the end of "
                    + "step 2, with the given key class (step 2).");
        } else if (!entries.matches("\\d+")) {
            left.add("prediction.txt, \"entries\": \"" + entries + "\" is not a whole number, such as 5 (step 2).");
        } else if (entries.equals("7")) {
            countSeen = true;
        } else {
            left.add("prediction.txt, \"entries\": " + entries + " is not what Main prints at the end of step 2, with the "
                    + "given key class. Step 3's record changes the count; write the count from before it (step 2).");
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

    // ---- TaxpayerYear -----------------------------------------------------------------------------

    /** Step 3: equal keys for one taxpayer and year, unequal otherwise, a record, a null id refused. */
    static boolean checkKey(ClassLoader loader) throws Exception {
        Class<?> key;
        try {
            key = loader.loadClass(P + "TaxpayerYear");
        } catch (ClassNotFoundException e) {
            left.add("src/main/java/returns/TaxpayerYear.java: no TaxpayerYear was built. Write it as a record in "
                    + "package returns (step 3).");
            return false;
        }
        try {
            makeKey = key.getConstructor(String.class, int.class);
        } catch (NoSuchMethodException e) {
            left.add("TaxpayerYear: keep the parts String taxpayerId, then int taxYear, in that order. The check makes "
                    + "keys with them (step 3).");
            return false;
        }
        boolean works = true;
        try {
            Object a = makeKey.newInstance("TP-0104", 2026);
            Object b = makeKey.newInstance("TP-0104", 2026);
            Object otherYear = makeKey.newInstance("TP-0104", 2025);
            Object otherTaxpayer = makeKey.newInstance("TP-0105", 2026);
            if (!a.equals(b)) {
                left.add(countSeen
                        ? "TaxpayerYear: two keys made from TP-0104 and 2026 are not equal, so a map holds them as two "
                                + "taxpayers. Write TaxpayerYear as a record (step 3)."
                        : "TaxpayerYear is not a record yet. Write TaxpayerYear as a record (step 3).");
                works = false;
            } else if (a.hashCode() != b.hashCode()) {
                left.add("TaxpayerYear: two equal keys made from TP-0104 and 2026 give different hash codes (" + a.hashCode()
                        + " and " + b.hashCode() + "), so a map can look in the wrong slot. A record writes equals and "
                        + "hashCode together (step 3).");
                works = false;
            }
            if (a.equals(otherYear) || a.equals(otherTaxpayer)) {
                left.add("TaxpayerYear: the key for TP-0104 in 2026 is equal to "
                        + (a.equals(otherYear) ? "the key for TP-0104 in 2025" : "the key for TP-0105 in 2026")
                        + ". Keys are equal only when the taxpayer id and the tax year are both the same (step 3).");
                works = false;
            }
        } catch (InvocationTargetException e) {
            left.add("TaxpayerYear: making a key for TP-0104 and 2026 stopped with " + e.getCause() + " (step 3).");
            return false;
        }
        if (works && !key.isRecord()) {
            left.add("TaxpayerYear works as a key, but it is a class with its own equals and hashCode. Step 3 asks for "
                    + "a record, which gets equals and hashCode from Java (step 3).");
        }
        try {
            makeKey.newInstance(null, 2026);
            left.add("TaxpayerYear: a key with no taxpayer id (null) was made. The given class refused it: refuse it "
                    + "with IllegalArgumentException in a compact constructor (step 3).");
        } catch (InvocationTargetException e) {
            if (!(e.getCause() instanceof IllegalArgumentException)) {
                left.add("TaxpayerYear: a key with no taxpayer id (null) stopped with " + e.getCause().getClass().getName()
                        + ". Refuse it with IllegalArgumentException, as the given class did (step 3).");
            }
        }
        return works;
    }

    // ---- ReturnLoader.byTaxpayer ------------------------------------------------------------------

    /** Steps 2 and 3: one entry per taxpayer and year, the later return kept, on the given and unseen returns. */
    static void checkLoader(ClassLoader loader, boolean keyWorks) throws Exception {
        Class<?> taxReturn = loader.loadClass(P + "TaxReturn");
        try {
            makeReturn = taxReturn.getConstructor(String.class, String.class, int.class, String.class, BigDecimal.class);
        } catch (NoSuchMethodException e) {
            left.add("TaxReturn: keep the public constructor TaxReturn(String, String, int, String, BigDecimal). The "
                    + "check calls it (step 4).");
            return;
        }
        Method byTaxpayer;
        try {
            byTaxpayer = loader.loadClass(P + "ReturnLoader").getMethod("byTaxpayer", List.class);
        } catch (NoSuchMethodException | ClassNotFoundException e) {
            byTaxpayer = null;
        }
        if (byTaxpayer == null || !Modifier.isStatic(byTaxpayer.getModifiers())
                || !Map.class.isAssignableFrom(byTaxpayer.getReturnType())) {
            left.add("ReturnLoader.java: keep public static Map<TaxpayerYear, TaxReturn> byTaxpayer(List<TaxReturn>). "
                    + "The check calls it (step 2).");
            return;
        }
        if (makeKey == null) {
            return;
        }
        List<?> given;
        try {
            given = (List<?>) loader.loadClass(P + "GivenReturns").getMethod("all").invoke(null);
        } catch (ReflectiveOperationException e) {
            left.add("GivenReturns.java: keep it as it was given. Get it back with: git restore "
                    + "src/main/java/returns/GivenReturns.java (step 2).");
            return;
        }
        boolean givenRight = loads(byTaxpayer, given, GIVEN_KEPT, "the 7 given returns", "TP-0104 filed twice for 2026",
                keyWorks);
        if (!givenRight) {
            return;
        }
        List<Object> unseen = new ArrayList<>();
        try {
            for (R r : UNSEEN) {
                unseen.add(makeReturn.newInstance(r.id(), r.taxpayer(), r.year(), r.code(), new BigDecimal(r.income())));
            }
        } catch (InvocationTargetException e) {
            left.add("TaxReturn: making a valid return stopped with " + e.getCause() + " (step 4).");
            return;
        }
        loads(byTaxpayer, unseen, UNSEEN_KEPT, "6 returns you were not shown",
                "TP-0201 filed three times for 2026: H-05, then H-06, then H-01, the last to arrive", keyWorks);
    }

    /** Loads one set of returns and looks up each taxpayer and year; adds one line for the first thing wrong. */
    static boolean loads(Method byTaxpayer, List<?> returns, Map<String, String[]> kept, String which, String why,
                         boolean keyWorks) throws Exception {
        Map<?, ?> map;
        try {
            map = (Map<?, ?>) byTaxpayer.invoke(null, returns);
        } catch (InvocationTargetException e) {
            left.add("ReturnLoader.byTaxpayer on " + which + " stopped with " + e.getCause() + " (step 2).");
            return false;
        }
        if (map == null) {
            left.add("ReturnLoader.byTaxpayer returns null for " + which + ". Return the map (step 2).");
            return false;
        }
        if (map.isEmpty()) {
            left.add("ReturnLoader.byTaxpayer returns an empty map for " + which + ". Put each return in the map under "
                    + "a new TaxpayerYear of its taxpayer id and tax year (step 2).");
            return false;
        }
        if (map.size() != kept.size()) {
            boolean keyFault = map.size() > kept.size() && !keyWorks;
            if (keyFault && !countSeen) {
                left.add("ReturnLoader.byTaxpayer on " + which + ": finish step 2 (run Main and fill in "
                        + "prediction.txt), then make TaxpayerYear a record (step 3).");
                return false;
            }
            left.add("ReturnLoader.byTaxpayer holds " + map.size() + " entries for " + which + ", not " + kept.size()
                    + ": " + why + "." + (keyFault
                            ? " The keys of one taxpayer and year are not equal yet: make TaxpayerYear a record (step 3)."
                            : " Put each return under a key of its own taxpayer id and tax year (step 2)."));
            return false;
        }
        for (Map.Entry<String, String[]> want : kept.entrySet()) {
            String[] parts = want.getKey().split(" ");
            Object key = makeKey.newInstance(parts[0], Integer.parseInt(parts[1]));
            Object found = map.get(key);
            String foundId = found == null ? null : (String) found.getClass().getMethod("getReturnId").invoke(found);
            if (foundId == null) {
                left.add("ReturnLoader.byTaxpayer on " + which + ": a lookup with a new key for " + parts[0] + " in "
                        + parts[1] + " finds no entry (step " + (keyWorks ? "2" : "3") + ").");
                return false;
            }
            if (!foundId.equals(want.getValue()[0])) {
                left.add("ReturnLoader.byTaxpayer on " + which + ": the entry for " + parts[0] + " in " + parts[1]
                        + " holds " + foundId + ", not " + want.getValue()[0] + ". " + why + ", and the later return "
                        + "replaces the earlier one, as put does when the key is in the map already (step 2).");
                return false;
            }
            Object taxpayer = found.getClass().getMethod("getTaxpayerId").invoke(found);
            Object year = found.getClass().getMethod("getTaxYear").invoke(found);
            Object income = found.getClass().getMethod("getTotalIncome").invoke(found);
            if (!parts[0].equals(taxpayer) || !Integer.valueOf(parts[1]).equals(year)
                    || !(income instanceof BigDecimal b && b.compareTo(new BigDecimal(want.getValue()[1])) == 0)) {
                left.add("ReturnLoader.byTaxpayer on " + which + ": the entry for " + parts[0] + " in " + parts[1]
                        + " holds " + foundId + " for " + taxpayer + " in " + year + " with a total income of " + income
                        + ", not the return " + foundId + " as it arrived (" + parts[0] + ", " + parts[1] + ", "
                        + want.getValue()[1] + "). Put each return in the map as it is (step 2).");
                return false;
            }
        }
        return true;
    }

    // ---- FilingStatus -----------------------------------------------------------------------------

    static final String[][] DEDUCTIONS = {{"S", "10000.00"}, {"J", "20000.00"}, {"H", "15000.00"}};

    /** Step 4: an enum of three constants, fromCode for each code, the deduction each carries, X refused. */
    static boolean checkEnum(ClassLoader loader) throws Exception {
        Class<?> status;
        try {
            status = loader.loadClass(P + "FilingStatus");
        } catch (ClassNotFoundException e) {
            left.add("src/main/java/returns/FilingStatus.java: no FilingStatus was built. Write it as an enum in "
                    + "package returns, one constant for each code, each carrying its standard deduction (step 4).");
            return false;
        }
        if (!status.isEnum()) {
            left.add("FilingStatus is a " + (status.isRecord() ? "record" : status.isInterface() ? "interface" : "class")
                    + ", not an enum. Declare it with enum (step 4).");
            return false;
        }
        Method fromCode;
        Method deduction;
        try {
            fromCode = status.getMethod("fromCode", String.class);
            deduction = status.getMethod("getStandardDeduction");
        } catch (NoSuchMethodException e) {
            left.add("FilingStatus: write public static FilingStatus fromCode(String code) and public BigDecimal "
                    + "getStandardDeduction(). The check calls them (step 4).");
            return false;
        }
        if (!Modifier.isStatic(fromCode.getModifiers()) || fromCode.getReturnType() != status
                || deduction.getReturnType() != BigDecimal.class) {
            left.add("FilingStatus: write public static FilingStatus fromCode(String code) and public BigDecimal "
                    + "getStandardDeduction(). The check calls them (step 4).");
            return false;
        }
        int constants = status.getEnumConstants().length;
        if (constants != 3) {
            left.add("FilingStatus has " + constants + " constants. Write one for each code, S, J and H (step 4).");
            return false;
        }
        Set<Object> seen = new HashSet<>();
        for (String[] d : DEDUCTIONS) {
            Object constant;
            try {
                constant = fromCode.invoke(null, d[0]);
            } catch (InvocationTargetException e) {
                left.add("FilingStatus.fromCode(\"" + d[0] + "\") stopped with " + e.getCause() + ". Each code S, J and H "
                        + "gives its constant (step 4).");
                return false;
            }
            if (constant == null) {
                left.add("FilingStatus.fromCode(\"" + d[0] + "\") returns null. Each code S, J and H gives its constant "
                        + "(step 4).");
                return false;
            }
            if (!seen.add(constant)) {
                left.add("FilingStatus.fromCode gives " + constant + " for two codes. Each code S, J and H gives a "
                        + "constant of its own (step 4).");
                return false;
            }
            BigDecimal amount = (BigDecimal) deduction.invoke(constant);
            if (amount == null || amount.compareTo(new BigDecimal(d[1])) != 0) {
                left.add("FilingStatus.fromCode(\"" + d[0] + "\").getStandardDeduction() gives " + amount + ", not " + d[1]
                        + ", the deduction for " + d[0] + " (step 4).");
                return false;
            }
        }
        for (String code : UNKNOWN_CODES) {
            try {
                Object x = fromCode.invoke(null, code);
                left.add("FilingStatus.fromCode(\"" + code + "\") returns " + x + ". Refuse every code that is not S, J or "
                        + "H, such as X or a blank, with IllegalArgumentException (step 4).");
                return false;
            } catch (InvocationTargetException e) {
                if (!(e.getCause() instanceof IllegalArgumentException)) {
                    left.add("FilingStatus.fromCode(\"" + code + "\") stopped with " + e.getCause().getClass().getName()
                            + ". Refuse every code that is not S, J or H with IllegalArgumentException (step 4).");
                    return false;
                }
            }
        }
        return true;
    }

    /** Codes that are not S, J or H: each must be refused. */
    static final String[] UNKNOWN_CODES = {"X", "Q", ""};

    // ---- TaxReturn --------------------------------------------------------------------------------

    /** One return each: status, income, the taxable income it must give. */
    static final String[][] TAXABLE = {
        {"S", "48250.00", "38250.00"}, {"J", "50000.00", "30000.00"}, {"H", "15000.01", "0.01"},
        {"H", "15000.00", "0.00"}, {"S", "9999.99", "0.00"}};

    /** Step 4: TaxReturn holds a FilingStatus, still takes a code, refuses X, Q and a blank, gives back the status of its code, and gives the taxable income. */
    static void checkTaxReturn(ClassLoader loader, boolean enumWorks) throws Exception {
        Class<?> taxReturn = loader.loadClass(P + "TaxReturn");
        boolean holdsEnum = false;
        for (Field field : taxReturn.getDeclaredFields()) {
            holdsEnum |= !Modifier.isStatic(field.getModifiers()) && field.getType().getName().equals(P + "FilingStatus");
        }
        Method getter = null;
        try {
            getter = taxReturn.getMethod("getFilingStatus");
        } catch (NoSuchMethodException e) {
            // reported below
        }
        if (!holdsEnum || getter == null || !getter.getReturnType().getName().equals(P + "FilingStatus")) {
            String now = getter == null ? "it has no method getFilingStatus()"
                    : "its getFilingStatus() returns " + getter.getReturnType().getSimpleName();
            left.add("TaxReturn: " + (holdsEnum ? "" : "no field holds a FilingStatus, and ") + now + ". Hold the "
                    + "filing status as a FilingStatus, made once from the code in the constructor, and return it from "
                    + "getFilingStatus() (step 4).");
            return;
        }
        if (makeReturn == null || !enumWorks) {
            return;
        }
        for (String code : UNKNOWN_CODES) {
            try {
                makeReturn.newInstance("R-X", "TP-X", 2026, code, new BigDecimal("100.00"));
                left.add("TaxReturn: a return with the code \"" + code + "\" was made. The constructor refuses every "
                        + "code that is not S, J or H with IllegalArgumentException, as fromCode does (step 4).");
                break;
            } catch (InvocationTargetException e) {
                if (!(e.getCause() instanceof IllegalArgumentException)) {
                    left.add("TaxReturn: a return with the code \"" + code + "\" stopped with "
                            + e.getCause().getClass().getName() + ". Refuse it with IllegalArgumentException, as fromCode "
                            + "does (step 4).");
                    break;
                }
            }
        }
        Method fromCode = loader.loadClass(P + "FilingStatus").getMethod("fromCode", String.class);
        for (String[] d : DEDUCTIONS) {
            Object want;
            Object got;
            try {
                want = fromCode.invoke(null, d[0]);
                got = getter.invoke(makeReturn.newInstance("R-S", "TP-S", 2026, d[0], new BigDecimal("100.00")));
            } catch (InvocationTargetException e) {
                left.add("TaxReturn: a return with the code " + d[0] + " stopped with " + e.getCause() + " (step 4).");
                return;
            }
            if (got != want) {
                left.add("TaxReturn.getFilingStatus() for a return made with the code " + d[0] + " gives " + got + ", not "
                        + want + ", the status FilingStatus.fromCode(\"" + d[0] + "\") gives. Keep the status made from "
                        + "the return's own code, and return it (step 4).");
                return;
            }
        }
        Method taxable = taxReturn.getMethod("taxableIncome");
        for (String[] t : TAXABLE) {
            BigDecimal got;
            try {
                Object r = makeReturn.newInstance("R-T", "TP-T", 2026, t[0], new BigDecimal(t[1]));
                got = (BigDecimal) taxable.invoke(r);
            } catch (InvocationTargetException e) {
                left.add("TaxReturn: a return with status " + t[0] + " and income " + t[1] + " stopped with "
                        + e.getCause() + " (step 4).");
                return;
            }
            if (got == null || got.compareTo(new BigDecimal(t[2])) != 0) {
                left.add("TaxReturn.taxableIncome() for status " + t[0] + " and income " + t[1] + " gives " + got
                        + ", not " + t[2] + ": the income less the status's deduction, never below 0.00 (step 4).");
                return;
            }
        }
    }

    // ---- ./mvnw test ------------------------------------------------------------------------------

    static final Pattern TESTS = Pattern.compile("Tests run: (\\d+), Failures: (\\d+), Errors: (\\d+), Skipped: (\\d+)\\s*$");

    /** Step 5: ./mvnw test builds, and each given test ran and passed. */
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
            left.add("./mvnw test ran no tests: the tests did not build. The [ERROR] lines above name the file and line "
                    + "(step 6).");
            return;
        }
        testsPassed = run - failed - skipped;
        List<String> missing = new ArrayList<>();
        List<String> skippedGiven = new ArrayList<>();
        List<String> failedGiven = new ArrayList<>();
        for (String[] t : GIVEN_TESTS) {
            String result = result(folder.resolve("target/surefire-reports/TEST-" + t[0] + ".xml"), t[0], t[1]);
            String name = t[0].substring(P.length()) + "." + t[1];
            switch (result) {
                case "missing" -> missing.add(name);
                case "skipped" -> skippedGiven.add(name);
                case "failed" -> failedGiven.add(name);
                default -> { }
            }
        }
        if (!failedGiven.isEmpty()) {
            left.add("./mvnw test: " + failedGiven.size() + " of the 4 given tests failed: " + String.join(", ", failedGiven)
                    + ". The lines below this list name what each expected (steps 2 to 4).");
        }
        if (!skippedGiven.isEmpty()) {
            left.add("./mvnw test skipped " + String.join(", ", skippedGiven) + ". Take away what stops it, such as "
                    + "@Disabled, so it runs as it was given (step 6).");
        }
        if (!missing.isEmpty()) {
            left.add("./mvnw test did not run " + String.join(", ", missing) + ". Get the given tests back with: git restore "
                    + "src/test/java (step 6).");
        }
        if (test.code() != 0 && failedGiven.isEmpty() && skippedGiven.isEmpty() && missing.isEmpty()) {
            test.output().lines().filter(l -> l.startsWith("[ERROR]   ")).distinct().limit(6)
                    .forEach(failures::add);
            left.add("./mvnw test did not end with BUILD SUCCESS: " + failed + " test(s) of your own failed. The lines "
                    + "below this list say which (step 6).");
        }
        if (!failedGiven.isEmpty()) {
            test.output().lines().filter(l -> l.startsWith("[ERROR]   ")).distinct().limit(6)
                    .forEach(failures::add);
        }
    }

    /** passed, failed, skipped or missing: what the Surefire report says of one test. */
    static String result(Path xml, String cls, String name) throws Exception {
        if (!Files.isRegularFile(xml)) {
            return "missing";
        }
        org.w3c.dom.NodeList cases = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(xml.toFile()).getElementsByTagName("testcase");
        for (int i = 0; i < cases.getLength(); i++) {
            org.w3c.dom.Element c = (org.w3c.dom.Element) cases.item(i);
            if (!c.getAttribute("classname").equals(cls) || !c.getAttribute("name").equals(name)) {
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

    // ---- building and running ---------------------------------------------------------------------

    /** Builds the project with the Maven wrapper; prints the compiler's errors when it fails. */
    static boolean build(Path folder) throws Exception {
        Run build = run(folder, "sh", "mvnw", "-q", "-B", "compile");
        if (build.code() == 0) {
            return true;
        }
        printErrors(build.output(), folder);
        System.out.println("Not yet: the project does not build. Each [ERROR] line above names a file, then "
                + "[line,column]: the line number, then the place in the line. Fix the first one. Then run java "
                + "Check.java again.");
        return false;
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
