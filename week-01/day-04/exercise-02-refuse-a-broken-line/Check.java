import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The exercise's check. Run it in the exercise folder: java Check.java
 *
 * It reads prediction.txt and decisions.txt, builds the project with the Maven wrapper, and then calls what you made:
 * it makes a MalformedLineException and reads its parts, calls ReturnFile.read on a file of good lines
 * you are not shown, on a file that does not exist, on returns.txt and on two broken files you are not
 * shown, and sees whether read leaves the file open. It reads ReturnFile.java for a try-with-resources
 * and the encoding, runs ./mvnw test, and runs your tests again against three wrong versions of
 * fromLine, on each of which one of your tests must fail. If you wrote ReturnJson and ReturnJsonTest
 * ("Finished early?", item 2), it calls ReturnJson.of on a return you are not shown, and sees that
 * ReturnJsonTest ran and passed. It prints "Not yet: N left." and one line
 * for each thing left, or a "Done:" line. You do not need to read this code.
 */
public class Check {

    static final String P = "returns.";
    static final List<String> left = new ArrayList<>();
    /** The test runner's own lines for each failed test, printed after the list. */
    static final List<String> failures = new ArrayList<>();
    static final String GIVEN_TEST = "fromLine_readsAGoodLine";
    /** SHA-256 of src/main/resources/returns.txt as it was supplied, its lines ended with LF. */
    static final String GIVEN_SHA = "3e40b4ede8965d609a3b57f4175deab92e7e2dd4e5569722df769c2bc5c9fffe";
    /** The name the wrong versions give your fromLine, which their own fromLine calls. */
    static final String YOURS = "fromLineBeforeTheCheck";

    static int testsPassed = 0;

    /** One good line: what the return read from it must hold. */
    record Want(String id, String name, String status, String income, String balanceDue, String received) {
        String line() {
            return String.join("|", id, name, status, income, balanceDue, received);
        }
    }

    /**
     * Four good lines the README does not show: one of each status, a 0.00 income, a 0.00 balance, and a
     * name with letters outside ASCII, which comes out wrong when the file is read in another encoding.
     */
    static final List<Want> CLEAN = List.of(
            new Want("R-4101", "Robin Hale", "S", "9250.00", "0.00", "2027-04-01"),
            new Want("R-4102", "Renée Müller", "J", "120000.50", "3400.50", "2027-05-20"),
            new Want("R-4103", "Toby Marsh", "H", "0.00", "12.00", "2027-05-03"),
            new Want("R-4104", "Uma Reyes", "S", "75300.00", "1250.00", "2027-04-30"));

    /** A file with one broken line: its lines, which line is broken, and the field and value it must name. */
    record Broken(String which, List<String> lines, String where, String field, String value) {}

    public static void main(String[] args) throws Exception {
        Path folder = Path.of("").toAbsolutePath();
        if (!Files.isRegularFile(folder.resolve("pom.xml"))
                || !Files.isDirectory(folder.resolve("src/main/java/returns"))) {
            System.out.println("Not yet: run this check in the exercise folder, "
                    + "week-01/day-04/exercise-02-refuse-a-broken-line, where pom.xml and src/main/java/returns are.");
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
        checkDecisions(folder.resolve("decisions.txt"));
        boolean givenIntact = givenFileIntact(folder.resolve("src/main/resources/returns.txt"));
        Path work = Files.createTempDirectory("check-returns");
        boolean exceptionWorks;
        boolean readWorks;
        try (URLClassLoader loader = new URLClassLoader(new URL[] {folder.resolve("target/classes").toUri().toURL()}, null)) {
            exceptionWorks = checkException(loader);
            readWorks = checkRead(loader, exceptionWorks, givenIntact, folder, work);
            checkJson(loader);
        }
        boolean jsonWritten = Files.isRegularFile(folder.resolve("src/main/java/returns/ReturnJson.java"));
        checkJsonTestSource(folder.resolve("src/test/java/returns/ReturnJsonTest.java"));
        checkSource(folder.resolve("src/main/java/returns/ReturnFile.java"));
        checkTests(folder, exceptionWorks && readWorks);
        deleteTarget(work);
        if (left.isEmpty()) {
            System.out.println("Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as "
                    + "UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown "
                    + "with MalformedLineException, which names the field and the value and keeps the "
                    + "NumberFormatException as its cause; "
                    + (jsonWritten ? "ReturnJson keeps money as plain digits and your JSON test passed; " : "")
                    + "and " + testsPassed + " test(s) passed, yours among them, "
                    + "each wrong version of fromLine failing one of yours.");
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
            left.add("prediction.txt, \"predicted\": type 50, 49 or stops after the colon, before you run Main in "
                    + "step 2. Any of the three is accepted (step 2).");
        } else if (!List.of("50", "49", "stops").contains(predicted.toLowerCase())) {
            left.add("prediction.txt, \"predicted\": \"" + predicted + "\" is not one of 50, 49 or stops. Type one of "
                    + "the three (step 2).");
        }
        String seen = value(text, "seen");
        if (seen == null || seen.isEmpty()) {
            left.add("prediction.txt, \"seen\": type the name of the exception on the first line Main printed in "
                    + "step 2, after \"Exception in thread \"main\"\" (step 2).");
        } else {
            String name = seen.endsWith(":") ? seen.substring(0, seen.length() - 1) : seen;
            if (!name.equals("java.lang.NumberFormatException") && !name.equals("NumberFormatException")) {
                left.add("prediction.txt, \"seen\": " + seen + " is not the exception step 2's run printed, before "
                        + (name.contains("Malformed") ? "your own exception of steps 3 to 5" : "any change of yours to "
                        + "fromLine") + ". Copy the name from the first line of step 2's output, after \"Exception in "
                        + "thread \"main\"\" (step 2).");
            }
        }
    }

    /** Step 5: where the catch is, and one sentence on why. */
    static void checkDecisions(Path file) throws Exception {
        if (!Files.isRegularFile(file)) {
            left.add("decisions.txt is missing. Get it back with: git restore decisions.txt (step 5).");
            return;
        }
        List<String> text = Files.readAllLines(file);
        String where = value(text, "catch is in");
        if (where == null || where.isEmpty()) {
            left.add("decisions.txt, \"catch is in\": write the method where you catch the NumberFormatException "
                    + "(step 5).");
        }
        String why = value(text, "why");
        if (why == null || why.split("\\s+").length < 6) {
            left.add("decisions.txt, \"why\": write one sentence, six words or more, on why the catch is there and "
                    + "not in the other two places (step 5).");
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

    // ---- ReturnJson -------------------------------------------------------------------------------

    static final List<String> JSON_PARTS = List.of("id", "name", "status", "income", "balanceDue", "received");

    /** "Finished early?" item 2, when ReturnJson exists: a record of six String parts whose of keeps money as plain digits. */
    static void checkJson(ClassLoader loader) throws Exception {
        Class<?> rj;
        try {
            rj = loader.loadClass(P + "ReturnJson");
        } catch (ClassNotFoundException e) {
            return;   // "Finished early?" item 2 is not started: nothing to check
        }
        if (!Modifier.isPublic(rj.getModifiers())) {
            left.add("ReturnJson is not public. Write public record ReturnJson(...): the check is outside package "
                    + "returns and can only call a public record (Finished early?, item 2).");
            return;
        }
        if (!rj.isRecord()) {
            left.add("ReturnJson is a class, not a record. Write it as public record ReturnJson(String id, String name, "
                    + "String status, String income, String balanceDue, String received) (Finished early?, item 2).");
            return;
        }
        List<String> names = new ArrayList<>();
        boolean allStrings = true;
        for (var c : rj.getRecordComponents()) {
            names.add(c.getName());
            allStrings &= c.getType() == String.class;
        }
        if (!names.equals(JSON_PARTS) || !allStrings) {
            left.add("ReturnJson's parts are " + names + ". Give it six String parts, in this order: " + JSON_PARTS
                    + ", so money stays a string (Finished early?, item 2).");
            return;
        }
        Class<?> tr = loader.loadClass(P + "TaxReturn");
        Method of;
        try {
            of = rj.getMethod("of", tr);
        } catch (NoSuchMethodException e) {
            of = null;
        }
        if (of == null || !Modifier.isStatic(of.getModifiers()) || of.getReturnType() != rj) {
            left.add("ReturnJson: write public static ReturnJson of(TaxReturn r). The check calls it (Finished early?, item 2).");
            return;
        }
        // A return the README does not show. Its income, 1E+3, is 1000 written as a power of ten:
        // toPlainString gives 1000, and toString gives it back as 1E+3.
        Object r;
        try {
            r = loader.loadClass(P + "ReturnFile").getMethod("fromLine", String.class)
                    .invoke(null, "R-4105|Kai Lund|J|1E+3|0.50|2027-04-15");
        } catch (ReflectiveOperationException e) {
            return;   // the read's own lines above say what is wrong with fromLine
        }
        Object made;
        try {
            made = of.invoke(null, r);
        } catch (InvocationTargetException e) {
            left.add("ReturnJson.of stopped with " + e.getCause() + " (Finished early?, item 2).");
            return;
        }
        List<String> want = List.of("R-4105", "Kai Lund", "J", "1000", "0.50", "2027-04-15");
        for (int i = 0; i < JSON_PARTS.size(); i++) {
            Object got = rj.getMethod(JSON_PARTS.get(i)).invoke(made);
            if (!want.get(i).equals(got)) {
                String hint = switch (JSON_PARTS.get(i)) {
                    case "income", "balanceDue" -> "Write each amount with toPlainString(), which gives plain digits "
                            + "and never a power of ten";
                    case "status" -> "Write the status with r.status().name()";
                    case "received" -> "Write the date with r.received().toString()";
                    default -> "Copy it from the return";
                };
                left.add("ReturnJson.of on a return you were not shown, income 1E+3 (1000): " + JSON_PARTS.get(i) + " is "
                        + quote(got) + ", not \"" + want.get(i) + "\". " + hint + " (Finished early?, item 2).");
                return;
            }
        }
    }

    /** "Finished early?" item 2, when ReturnJsonTest.java exists: the JSON test goes through Jackson both ways; checkTests sees that it passed. */
    static void checkJsonTestSource(Path file) throws Exception {
        if (!Files.isRegularFile(file)) {
            return;   // "Finished early?" item 2 is not started: nothing to check
        }
        String src = Files.readString(file);
        if (!src.contains("writeValueAsString") || !src.contains("readValue")) {
            left.add("ReturnJsonTest.java: write the return with writeValueAsString and read it back with readValue, "
                    + "so the test goes through Jackson both ways (Finished early?, item 2).");
        }
    }

    static boolean givenFileIntact(Path file) throws Exception {
        if (!Files.isRegularFile(file)) {
            left.add("src/main/resources/returns.txt is missing. Get it back with: git restore "
                    + "src/main/resources/returns.txt (step 2).");
            return false;
        }
        // The lines are hashed with LF endings, so a checkout that turns them into CRLF still matches.
        String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8).replace("\r\n", "\n");
        String sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(text.getBytes(StandardCharsets.UTF_8)));
        if (!sha.equals(GIVEN_SHA)) {
            left.add("src/main/resources/returns.txt is not as it was supplied. Keep line 27 broken: your reader must "
                    + "refuse it. Get the file back with: git restore src/main/resources/returns.txt (step 2).");
            return false;
        }
        return true;
    }

    // ---- MalformedLineException -------------------------------------------------------------------

    /** The public constructor (String, String, T), T a type a NumberFormatException can be passed as, or null. */
    static Constructor<?> threePart(Class<?> c) {
        for (Constructor<?> k : c.getConstructors()) {
            Class<?>[] p = k.getParameterTypes();
            if (p.length == 3 && p[0] == String.class && p[1] == String.class
                    && p[2].isAssignableFrom(NumberFormatException.class)) {
                return k;
            }
        }
        return null;
    }

    /** Step 3: an unchecked exception that keeps a field, a value and a cause, and gives them back. */
    static boolean checkException(ClassLoader loader) throws Exception {
        Class<?> c;
        try {
            c = loader.loadClass(P + "MalformedLineException");
        } catch (ClassNotFoundException e) {
            left.add("src/main/java/returns/MalformedLineException.java: no MalformedLineException was built. Get the "
                    + "supplied file back with: git restore src/main/java/returns/MalformedLineException.java (step 3).");
            return false;
        }
        if (!RuntimeException.class.isAssignableFrom(c)) {
            left.add(Exception.class.isAssignableFrom(c)
                    ? "MalformedLineException extends Exception, so it is a checked exception. Step 3 asks for an "
                            + "unchecked one: extend RuntimeException (step 3)."
                    : "MalformedLineException is not an exception yet. Add extends RuntimeException to the line "
                            + "public class MalformedLineException (step 3).");
            return false;
        }
        Constructor<?> make = threePart(c);
        Method field;
        Method value;
        try {
            field = c.getMethod("getField");
            value = c.getMethod("getValue");
        } catch (NoSuchMethodException e) {
            field = null;
            value = null;
        }
        if (make == null || field == null) {
            left.add("MalformedLineException: keep the constructor public MalformedLineException(String field, String "
                    + "value, Throwable cause) and the methods public String getField() and public String getValue(), as the "
                    + "supplied file has them. The check calls them (step 3).");
            return false;
        }
        NumberFormatException nfe = new NumberFormatException("Character , is neither a decimal digit number");
        Object e;
        try {
            e = make.newInstance("income", "48,200.00", nfe);
        } catch (InvocationTargetException x) {
            left.add("new MalformedLineException(\"income\", \"48,200.00\", cause) stopped with " + x.getCause()
                    + " (step 3).");
            return false;
        }
        Object f = field.invoke(e);
        Object v = value.invoke(e);
        if (!"income".equals(f) || !"48,200.00".equals(v)) {
            left.add("new MalformedLineException(\"income\", \"48,200.00\", cause) gives getField() " + quote(f)
                    + " and getValue() " + quote(v) + ", not \"income\" and \"48,200.00\". In the constructor, set "
                    + "this.field = field; and this.value = value; in place of the two lines that set null (step 3).");
            return false;
        }
        boolean works = true;
        String message = ((Throwable) e).getMessage();
        if (message == null || !message.contains("income") || !message.contains("48,200.00")) {
            left.add("new MalformedLineException(\"income\", \"48,200.00\", cause).getMessage() is " + quote(message)
                    + ". Pass super(...) a message that holds the field and the value, so a stack trace shows both "
                    + "(step 3).");
        }
        if (((Throwable) e).getCause() != nfe) {
            left.add("new MalformedLineException(\"income\", \"48,200.00\", cause).getCause() is "
                    + (((Throwable) e).getCause() == null ? "null" : "not the cause it was given")
                    + ". Pass the cause to super(...) after the message: super(message, cause), as section 13's "
                    + "BatchFailedException does (step 3).");
            works = false;
        }
        return works;
    }

    static String quote(Object o) {
        return o == null ? "null" : "\"" + o + "\"";
    }

    // ---- ReturnFile.read ----------------------------------------------------------------------------

    /**
     * How many times this program has the file open now, read from /proc/self/fd; -1 where the system
     * has no such folder, and the check then judges closing from ReturnFile.java alone.
     */
    static long openCount(Path file) {
        Path fds = Path.of("/proc/self/fd");
        if (!Files.isDirectory(fds)) {
            return -1;
        }
        try {
            Path real = file.toRealPath();
            long n = 0;
            try (var list = Files.list(fds)) {
                for (Path fd : list.toList()) {
                    try {
                        if (Files.readSymbolicLink(fd).equals(real)) {
                            n++;
                        }
                    } catch (IOException | UnsupportedOperationException gone) {
                        // the descriptor closed while the folder was listed
                    }
                }
            }
            return n;
        } catch (IOException e) {
            return -1;
        }
    }

    /** True, and a line added, when read left the file open. */
    static boolean leftOpen(Path file, String when) {
        if (openCount(file) > 0) {
            left.add("ReturnFile.read leaves the file open " + when + ". Open the file in the parentheses after try, "
                    + "so Java closes it when the block ends, also when a line throws (step 2).");
            return true;
        }
        return false;
    }

    /** Steps 2 and 5: one return a good line, the file closed, IOException for a missing file, each broken line refused. */
    static boolean checkRead(ClassLoader loader, boolean exceptionWorks, boolean givenIntact, Path folder, Path work)
            throws Exception {
        Class<?> rf = loader.loadClass(P + "ReturnFile");
        Method read;
        Method fromLine;
        try {
            read = rf.getMethod("read", Path.class);
            fromLine = rf.getMethod("fromLine", String.class);
        } catch (NoSuchMethodException e) {
            read = null;
            fromLine = null;
        }
        if (read == null || !Modifier.isStatic(read.getModifiers()) || !List.class.isAssignableFrom(read.getReturnType())
                || !Modifier.isStatic(fromLine.getModifiers())) {
            left.add("ReturnFile.java: keep public static List<TaxReturn> read(Path file) throws IOException and public "
                    + "static TaxReturn fromLine(String line). The check calls them (step 2).");
            return false;
        }
        // A file of good lines.
        Path clean = work.resolve("clean-returns.txt");
        Files.write(clean, CLEAN.stream().map(Want::line).toList(), StandardCharsets.UTF_8);
        List<?> got;
        try {
            got = (List<?>) read.invoke(null, clean);
        } catch (InvocationTargetException e) {
            left.add("ReturnFile.read on a file of 4 good lines you were not shown stopped with " + e.getCause()
                    + " (step 2).");
            return true;
        }
        if (got == null || got.isEmpty()) {
            left.add("ReturnFile.read gives " + (got == null ? "null" : "an empty list") + " for a file of 4 good lines "
                    + "you were not shown. Read the file's lines inside try-with-resources and turn each into a return "
                    + "with fromLine (step 2).");
            return true;
        }
        if (leftOpen(clean, "after it returns")) {
            return true;
        }
        if (got.size() != CLEAN.size()) {
            left.add("ReturnFile.read gives " + got.size() + " returns for a file of 4 good lines you were not shown. "
                    + "Give one return for each line (step 2).");
            return true;
        }
        for (int i = 0; i < CLEAN.size(); i++) {
            String problem = differs(got.get(i), CLEAN.get(i));
            if (problem != null) {
                left.add("ReturnFile.read on a file of 4 good lines you were not shown: return " + (i + 1) + " " + problem
                        + " (step 2).");
                return true;
            }
        }
        // A file that is not there.
        Path missing = work.resolve("no-such-returns.txt");
        try {
            Object none = read.invoke(null, missing);
            left.add("ReturnFile.read on a file that does not exist gives " + (none == null ? "null"
                    : "a list of " + ((List<?>) none).size() + " returns") + ", with no exception. Let the IOException "
                    + "go to the caller: the method declares throws IOException (step 2).");
        } catch (InvocationTargetException e) {
            if (!(e.getCause() instanceof IOException)) {
                left.add("ReturnFile.read on a file that does not exist stopped with " + e.getCause().getClass().getName()
                        + ", not an IOException. A missing file stays the library's checked IOException, which read "
                        + "declares: let it go to the caller (step 2).");
            }
        }
        if (!exceptionWorks) {
            return true;
        }
        // Broken lines: returns.txt's line 27, and two files the README does not show.
        Class<?> mle = loader.loadClass(P + "MalformedLineException");
        List<Broken> broken = new ArrayList<>();
        if (givenIntact) {
            broken.add(new Broken("src/main/resources/returns.txt", Files.readAllLines(
                    folder.resolve("src/main/resources/returns.txt")), "line 27, R-3027", "income", "52,400.00"));
        }
        broken.add(new Broken("a file of 3 lines you were not shown", List.of(
                "R-4201|Vera Lund|S|30500.00|0.00|2027-04-12",
                "R-4202|Wade Ellery|J|88000.00|3400.5O|2027-04-15",
                "R-4203|Xia Brook|H|41000.00|75.25|2027-05-01"), "line 2, R-4202", "balanceDue", "3400.5O"));
        broken.add(new Broken("a file of 2 lines you were not shown", List.of(
                "R-4301|Yuri Bell|S||0.00|2027-04-02",
                "R-4302|Zoe Pryce|J|61000.00|0.00|2027-04-03"), "line 1, R-4301", "income", ""));
        int n = 0;
        for (Broken b : broken) {
            Path file = work.resolve("broken-" + (++n) + ".txt");
            Files.write(file, b.lines(), StandardCharsets.UTF_8);
            String at = b.which() + " (" + b.where() + ": the " + b.field() + " " + quote(b.value())
                    + ", not a number)";
            try {
                Object list = read.invoke(null, file);
                int count = list == null ? 0 : ((List<?>) list).size();
                left.add("ReturnFile.read gives " + count + " returns for " + at + ", and no exception: the broken line "
                        + "was let through or skipped. Refuse it with MalformedLineException (step 5).");
                return true;
            } catch (InvocationTargetException e) {
                Throwable thrown = e.getCause();
                if (leftOpen(file, "when a broken line stops it")) {
                    return true;
                }
                if (!mle.isInstance(thrown)) {
                    left.add("ReturnFile.read on " + at + " stopped with " + thrown.getClass().getName()
                            + (thrown instanceof NumberFormatException
                                    ? ", which names neither the field nor the value. Catch it where the amount is made, "
                                    : ", not MalformedLineException. Your own exception carries the field and the value: ")
                            + "throw new MalformedLineException(field, text, e) there (step 5).");
                    return true;
                }
                Object f = mle.getMethod("getField").invoke(thrown);
                Object v = mle.getMethod("getValue").invoke(thrown);
                if (!b.field().equals(f)) {
                    left.add("ReturnFile.read on " + at + ": MalformedLineException names the field " + quote(f)
                            + ", not \"" + b.field() + "\". Name the field as the record names it: income or balanceDue "
                            + "(step 5).");
                    return true;
                }
                if (!b.value().equals(v)) {
                    left.add("ReturnFile.read on " + at + ": MalformedLineException names the value " + quote(v)
                            + ", not " + quote(b.value()) + ". Pass the field's text as the line holds it (step 5).");
                    return true;
                }
                if (!(thrown.getCause() instanceof NumberFormatException)) {
                    left.add("ReturnFile.read on " + at + ": MalformedLineException's getCause() is "
                            + (thrown.getCause() == null ? "null" : thrown.getCause().getClass().getName())
                            + ", not the NumberFormatException that new BigDecimal threw. In the catch, pass e as the "
                            + "third part: throw new MalformedLineException(field, text, e) (step 5).");
                    return true;
                }
            }
        }
        return true;
    }

    /** What differs between a return and the line it was read from, with what to do, or null. */
    static String differs(Object r, Want w) throws Exception {
        Class<?> c = r.getClass();
        String id = (String) c.getMethod("id").invoke(r);
        String name = (String) c.getMethod("name").invoke(r);
        String status = String.valueOf(c.getMethod("status").invoke(r));
        BigDecimal income = (BigDecimal) c.getMethod("income").invoke(r);
        BigDecimal due = (BigDecimal) c.getMethod("balanceDue").invoke(r);
        LocalDate received = (LocalDate) c.getMethod("received").invoke(r);
        if (!w.id().equals(id)) {
            return "is " + id + ", not " + w.id() + ". Give one return for each line, in the file's order, made by "
                    + "fromLine";
        }
        if (!w.name().equals(name) && w.name().chars().anyMatch(ch -> ch > 127)) {
            return "(" + id + ") has the name " + quote(name) + ", not " + quote(w.name()) + ". The file is UTF-8: "
                    + "name StandardCharsets.UTF_8 where you open it";
        }
        if (!w.name().equals(name) || !w.status().equals(status) || income.compareTo(new BigDecimal(w.income())) != 0
                || due.compareTo(new BigDecimal(w.balanceDue())) != 0 || !LocalDate.parse(w.received()).equals(received)) {
            return "(" + id + ") holds " + name + ", " + status + ", " + income + ", " + due + ", " + received
                    + ", not the line's " + String.join(", ", w.name(), w.status(), w.income(), w.balanceDue(), w.received())
                    + ". Make each return with fromLine";
        }
        return null;
    }

    // ---- ReturnFile.java's source -------------------------------------------------------------------

    static final Pattern TRY = Pattern.compile("\\btry\\s*\\(");
    static final Pattern OPEN = Pattern.compile("Files\\s*\\.\\s*(lines|newBufferedReader|newInputStream)\\s*\\(");
    static final Pattern UTF8 = Pattern.compile("UTF_8|\"utf-?8\"", Pattern.CASE_INSENSITIVE);
    static final Pattern OTHER = Pattern.compile("StandardCharsets\\s*\\.\\s*(\\w+)");

    /**
     * Step 2: ReturnFile.java holds a try-with-resources and names UTF-8. Where it does so is yours: in
     * read or in a method read calls, the charset written out or as a constant of any name. Whether the
     * file is closed, and read as UTF-8, is judged by running read (checkRead), not from this text.
     */
    static void checkSource(Path file) throws Exception {
        if (!Files.isRegularFile(file)) {
            return;
        }
        String code = stripComments(Files.readString(file));
        String shape = blankLiterals(code);
        if (!TRY.matcher(shape).find()) {
            if (shape.contains("readAllLines")) {
                left.add("ReturnFile.java reads the file with Files.readAllLines. This exercise practises "
                        + "try-with-resources: read the lines with Files.lines in the parentheses after try (step 2).");
            } else if (OPEN.matcher(shape).find()) {
                left.add("ReturnFile.java opens the file with no try-with-resources. The stream holds the file open "
                        + "until it is closed: open it in the parentheses after try, so it is closed when the block "
                        + "ends (step 2).");
            } else {
                left.add("ReturnFile.java: no try-with-resources opens the file. Open it with Files.lines(file, "
                        + "StandardCharsets.UTF_8) in the parentheses after try (step 2).");
            }
            return;
        }
        if (!UTF8.matcher(code).find()) {
            Matcher other = OTHER.matcher(shape);
            left.add(other.find()
                    ? "ReturnFile.java names the encoding StandardCharsets." + other.group(1) + ". The file is UTF-8: "
                            + "name StandardCharsets.UTF_8 where you open it (step 2)."
                    : "ReturnFile.java names no encoding. Name it where you open the file: Files.lines(file, "
                            + "StandardCharsets.UTF_8) (step 2).");
        }
    }

    /** The code with the text inside each string and character literal made spaces; its length is kept. */
    static String blankLiterals(String s) {
        StringBuilder out = new StringBuilder(s);
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '"' || c == '\'') {
                int j = i + 1;
                while (j < s.length() && s.charAt(j) != c) {
                    j += s.charAt(j) == '\\' ? 2 : 1;
                }
                for (int k = i + 1; k < Math.min(j, s.length()); k++) {
                    out.setCharAt(k, ' ');
                }
                i = j + 1;
            } else {
                i++;
            }
        }
        return out.toString();
    }

    /** The source with its comments taken out; string and character literals are kept. */
    static String stripComments(String s) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '"' || c == '\'') {
                int j = i + 1;
                while (j < s.length() && s.charAt(j) != c) {
                    j += s.charAt(j) == '\\' ? 2 : 1;
                }
                out.append(s, i, Math.min(j + 1, s.length()));
                i = j + 1;
            } else if (s.startsWith("//", i)) {
                while (i < s.length() && s.charAt(i) != '\n') {
                    i++;
                }
            } else if (s.startsWith("/*", i)) {
                int j = s.indexOf("*/", i + 2);
                i = j < 0 ? s.length() : j + 2;
                out.append(' ');
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    // ---- ./mvnw test, and the wrong versions of fromLine ---------------------------------------------

    /** Step 4: the given test and the learner's tests run and pass, and one of the learner's fails on each wrong version. */
    static void checkTests(Path folder, boolean canSwap) throws Exception {
        Run test = run(folder, "sh", "mvnw", "-B", "test");
        List<String[]> cases = results(folder.resolve("target/surefire-reports"));
        if (cases.isEmpty()) {
            printErrors(test.output(), folder);
            left.add("./mvnw test ran no tests: the tests did not build. The [ERROR] lines above name the file and line "
                    + "(step 4).");
            return;
        }
        String given = null;
        List<String> ownPassed = new ArrayList<>();
        List<String> ownSkipped = new ArrayList<>();
        List<String> ownFailed = new ArrayList<>();
        for (String[] c : cases) {
            String name = c[0].substring(c[0].lastIndexOf('.') + 1) + "." + c[1];
            if (c[0].equals(P + "ReturnFileTest") && c[1].equals(GIVEN_TEST)) {
                given = c[2];
                continue;
            }
            if (c[0].equals(P + "ReturnJsonTest")) {
                continue;   // "Finished early?" item 2's test: judged on its own below, not against the wrong versions
            }
            switch (c[2]) {
                case "skipped" -> ownSkipped.add(name);
                case "failed" -> ownFailed.add(name);
                default -> ownPassed.add(name);
            }
        }
        testsPassed = ownPassed.size() + ("passed".equals(given) ? 1 : 0)
                + (int) cases.stream().filter(c -> c[0].equals(P + "ReturnJsonTest") && c[2].equals("passed")).count();
        boolean jsonRan = cases.stream().anyMatch(c -> c[0].equals(P + "ReturnJsonTest"));
        boolean jsonPassed = cases.stream().filter(c -> c[0].equals(P + "ReturnJsonTest"))
                .allMatch(c -> c[2].equals("passed"));
        if (jsonRan && !jsonPassed) {
            left.add("./mvnw test: ReturnJsonTest did not pass. The lines below this list say what it expected "
                    + "(Finished early?, item 2).");
        } else if (!jsonRan && Files.isRegularFile(folder.resolve("src/test/java/returns/ReturnJsonTest.java"))) {
            left.add("./mvnw test ran no test in ReturnJsonTest. Give it a method marked @Test (Finished early?, item 2).");
        }
        if (given == null) {
            left.add("./mvnw test did not run the given test ReturnFileTest." + GIVEN_TEST + ". Get it back with: git "
                    + "restore src/test/java, then add your test beside it (step 4).");
        } else if (given.equals("skipped")) {
            left.add("./mvnw test skipped the given test ReturnFileTest." + GIVEN_TEST + ". Take away what stops it, "
                    + "such as @Disabled (step 4).");
        } else if (given.equals("failed")) {
            left.add("./mvnw test: the given test ReturnFileTest." + GIVEN_TEST + " failed, so fromLine no longer reads "
                    + "a good line. The lines below this list say what it expected (step 5).");
        }
        if (!ownSkipped.isEmpty()) {
            left.add("./mvnw test skipped " + String.join(", ", ownSkipped) + ". Take away what stops it, such as "
                    + "@Disabled, so your test runs (step 4).");
        }
        if (!ownFailed.isEmpty()) {
            left.add("./mvnw test: your test " + String.join(", ", ownFailed) + " failed on your own code. Step 4's test "
                    + "fails until step 5 is written; after step 5 it must pass. The lines below this list say what it "
                    + "expected (step 5).");
        }
        if (given != null && given.equals("failed") || !ownFailed.isEmpty() || jsonRan && !jsonPassed) {
            test.output().lines().filter(l -> l.startsWith("[ERROR]   ")).distinct().limit(6).forEach(failures::add);
        }
        if (ownPassed.isEmpty() && ownSkipped.isEmpty() && ownFailed.isEmpty()) {
            left.add("./mvnw test ran only the given test. Write the test of step 4: a line whose balance due is not a "
                    + "number, refused with MalformedLineException (step 4).");
            return;
        }
        if (ownPassed.isEmpty() || !ownFailed.isEmpty() || !canSwap) {
            return;
        }
        Set<String> own = new HashSet<>(ownPassed);
        for (Wrong w : WRONG) {
            String verdict = runAgainst(folder, w, own);
            if (verdict != null) {
                left.add(verdict);
                return;
            }
        }
    }

    /**
     * A wrong version of fromLine: what it does in place of throwing your MalformedLineException for a
     * broken balance due, and the line printed when none of your tests fails on it. Each changes one
     * behaviour: the type, the field or the value. Everything else is yours: a good line and a broken
     * income go through your fromLine unchanged, and a wrong field or value keeps your exception's type
     * and your cause. As nothing else changes, a test of yours that fails on it is one that tests the
     * refusal of a broken balance due.
     */
    record Wrong(String name, String instead, String passes) {}

    static final List<Wrong> WRONG = List.of(
            new Wrong("lets NumberFormatException out",
                    "            if (e.getCause() instanceof NumberFormatException n) {\n"
                            + "                throw n;\n            }\n"
                            + "            throw new NumberFormatException(e.getValue());\n",
                    "Your tests all pass when fromLine lets NumberFormatException out for a balance due that is not a "
                            + "number, and never throws MalformedLineException. In your test, call ReturnFile.fromLine on "
                            + "a line whose balance due is not a number, inside assertThrows(MalformedLineException.class, "
                            + "...) (step 4)."),
            new Wrong("names the field \"amount\"",
                    "            throw " + YOURS + "Copy(e, \"amount\", e.getValue());\n",
                    "Your tests all pass when fromLine throws MalformedLineException naming the field \"amount\" for "
                            + "a balance due that is not a number, not balanceDue. After assertThrows, check the field the "
                            + "exception carries with assertEquals (step 4)."),
            new Wrong("names the whole line as the value",
                    "            throw " + YOURS + "Copy(e, e.getField(), line);\n",
                    "Your tests all pass when fromLine throws MalformedLineException carrying the whole line as its "
                            + "value, not the field's text. After assertThrows, check the value the exception carries "
                            + "with assertEquals (step 4)."));

    /** Declares a static method named fromLine that returns TaxReturn: group 2 is its name. */
    static final Pattern FROM_LINE = Pattern.compile("(\\bstatic\\s+(?:final\\s+)?TaxReturn\\s+)(fromLine)(\\s*\\()");

    /**
     * Your ReturnFile.java with one change at the conversion under test: your fromLine is renamed, and a
     * fromLine that calls it and changes only what it throws for a broken balance due is put before the
     * class's last brace. Every other method of yours stays, so each test of yours still builds. Null
     * when the source has no such fromLine.
     */
    static String wrongSource(String source, Wrong w) {
        Matcher m = FROM_LINE.matcher(source);
        if (!m.find()) {
            return null;
        }
        String renamed = source.substring(0, m.start(2)) + YOURS + source.substring(m.end(2));
        int last = renamed.lastIndexOf('}');
        String added = "\n    /** A wrong version the check puts in, to see whether one of your tests fails on it. */\n"
                + "    public static TaxReturn fromLine(String line) {\n"
                + "        try {\n"
                + "            return " + YOURS + "(line);\n"
                + "        } catch (MalformedLineException e) {\n"
                + "            if (!\"balanceDue\".equals(e.getField())) {\n"
                + "                throw e;\n            }\n"
                + w.instead()
                + "        }\n    }\n\n"
                + "    /** Your exception, with your cause, that differs from e only in the field or the value. */\n"
                + "    private static MalformedLineException " + YOURS + "Copy(MalformedLineException e, String field, "
                + "String value) {\n"
                + "        MalformedLineException x = new MalformedLineException(field, value, "
                + "(NumberFormatException) e.getCause());\n"
                + "        x.setStackTrace(e.getStackTrace());\n"
                + "        return x;\n    }\n";
        return renamed.substring(0, last) + added + renamed.substring(last);
    }

    /**
     * Copies the project, puts in the wrong fromLine, runs the tests: null when one of your own tests that
     * passed on your code fails on it. The given test reads a good line, which the wrong version reads as
     * yours does, and does not count.
     */
    static String runAgainst(Path folder, Wrong w, Set<String> own) throws Exception {
        Path copy = Files.createTempDirectory("check-wrong");
        try {
            try (var paths = Files.walk(folder)) {
                for (Path p : paths.toList()) {
                    Path rel = folder.relativize(p);
                    if (rel.toString().isEmpty() || rel.startsWith("target")) {
                        continue;
                    }
                    if (Files.isDirectory(p)) {
                        Files.createDirectories(copy.resolve(rel.toString()));
                    } else {
                        Files.copy(p, copy.resolve(rel.toString()));
                    }
                }
            }
            Path mine = copy.resolve("src/main/java/returns/ReturnFile.java");
            String wrong = wrongSource(Files.readString(mine), w);
            if (wrong == null) {
                return "The check could not find public static TaxReturn fromLine(String line) in ReturnFile.java, "
                        + "so it could not run your tests against wrong versions of it. Keep that method (step 5).";
            }
            Files.writeString(mine, wrong);
            Run test = run(copy, "sh", "mvnw", "-B", "test");
            List<String[]> cases = results(copy.resolve("target/surefire-reports"));
            if (cases.isEmpty()) {
                String error = test.output().lines().filter(l -> l.startsWith("[ERROR]") && l.contains(".java"))
                        .map(l -> l.replace(copy.toString() + "/", "")).findFirst().orElse("");
                return "The check could not build your project with a wrong version of fromLine put in: " + error
                        + ". Keep public static TaxReturn fromLine(String line) in ReturnFile.java, and the constructor "
                        + "MalformedLineException(String field, String value, Throwable cause) (step 5).";
            }
            for (String[] c : cases) {
                String name = c[0].substring(c[0].lastIndexOf('.') + 1) + "." + c[1];
                if (c[2].equals("failed") && own.contains(name)) {
                    return null;
                }
            }
            return w.passes();
        } finally {
            deleteTarget(copy);
        }
    }

    /** class, name, and passed, failed or skipped: one row for each test case in the Surefire reports. */
    static List<String[]> results(Path reports) throws Exception {
        List<String[]> out = new ArrayList<>();
        if (!Files.isDirectory(reports)) {
            return out;
        }
        try (var files = Files.list(reports)) {
            for (Path xml : files.filter(p -> p.getFileName().toString().startsWith("TEST-")
                    && p.toString().endsWith(".xml")).sorted().toList()) {
                org.w3c.dom.NodeList list = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
                        .parse(xml.toFile()).getElementsByTagName("testcase");
                for (int i = 0; i < list.getLength(); i++) {
                    org.w3c.dom.Element c = (org.w3c.dom.Element) list.item(i);
                    String result = c.getElementsByTagName("skipped").getLength() > 0 ? "skipped"
                            : c.getElementsByTagName("failure").getLength() > 0
                                    || c.getElementsByTagName("error").getLength() > 0 ? "failed" : "passed";
                    out.add(new String[] {c.getAttribute("classname"), c.getAttribute("name"), result});
                }
            }
        }
        return out;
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

    /** Removes a folder and everything in it. */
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
