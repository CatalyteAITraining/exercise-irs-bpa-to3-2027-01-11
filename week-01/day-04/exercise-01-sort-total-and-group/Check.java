import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The exercise's check. Run it in the exercise folder: java Check.java
 *
 * It reads prediction.txt, builds the project with the Maven wrapper, reads the source of the three
 * methods of ReturnStreams for loops, and then calls them: on the 20 given returns and on 6 returns you
 * are not shown. It prints "Not yet: N left." and one line for each thing left, or a "Done:" line.
 * You do not need to read this code.
 */
public class Check {

    static final String P = "returns.";
    static final List<String> left = new ArrayList<>();
    static final LocalDate DUE = LocalDate.of(2027, 5, 3);

    /** One return as the check knows it: id, name, status, income, balance due, date received. */
    record Row(String id, String name, String status, String income, String due, String received) {
        BigDecimal balance() { return new BigDecimal(due); }
        LocalDate date() { return LocalDate.parse(received); }
        String text() { return String.join(", ", id, name, status, income, due, received); }
    }

    /** The 20 given returns, as GivenReturns holds them. */
    static final List<Row> GIVEN = List.of(
            new Row("R-2001", "Morgan Hale", "S", "52400.00", "1875.00", "2027-04-21"),
            new Row("R-2002", "Jordan Reyes", "J", "88100.00", "0.00", "2027-04-30"),
            new Row("R-2003", "Quinn Abbott", "H", "31750.00", "640.25", "2027-05-11"),
            new Row("R-2004", "Riley Chen", "J", "104300.00", "2210.00", "2027-05-03"),
            new Row("R-2005", "Taylor Brooks", "S", "27900.00", "0.00", "2027-05-14"),
            new Row("R-2006", "Casey Nolan", "J", "67250.00", "1875.00", "2027-05-07"),
            new Row("R-2007", "Avery Grant", "S", "15600.00", "310.40", "2027-04-09"),
            new Row("R-2008", "Parker Doyle", "J", "142800.00", "4980.75", "2027-05-19"),
            new Row("R-2009", "Emerson Vale", "H", "22400.00", "0.00", "2027-04-26"),
            new Row("R-2010", "Skyler Ruiz", "S", "49300.00", "1875.00", "2027-05-05"),
            new Row("R-2011", "Drew Holloway", "J", "73900.00", "0.00", "2027-05-21"),
            new Row("R-2012", "Rowan Ellis", "H", "58200.00", "2950.00", "2027-04-15"),
            new Row("R-2013", "Logan Price", "S", "9400.00", "0.00", "2027-05-02"),
            new Row("R-2014", "Harper Quist", "J", "96600.00", "2950.00", "2027-05-09"),
            new Row("R-2015", "Blair Kemp", "S", "38800.00", "455.60", "2027-05-26"),
            new Row("R-2016", "Sage Whitford", "H", "44100.00", "1120.00", "2027-05-04"),
            new Row("R-2017", "Ellis Monroe", "J", "59700.00", "780.00", "2027-04-18"),
            new Row("R-2018", "Jamie Okafor", "S", "21300.00", "0.00", "2027-04-29"),
            new Row("R-2019", "Robin Castell", "J", "81500.00", "1120.00", "2027-05-12"),
            new Row("R-2020", "Alex Mercer", "H", "12900.00", "95.00", "2027-05-30"));

    /**
     * Six returns the README does not show. No H return, so H's late total is a total of nothing and H has
     * no returns to count. Three owe 500.00 and arrived in the order Z to A by name. U-02 arrived on the due
     * date. They are passed as a list that cannot be changed.
     */
    static final List<Row> UNSEEN = List.of(
            new Row("U-01", "Kai Brandt", "J", "61000.00", "500.00", "2027-05-10"),
            new Row("U-02", "Ann Lowe", "S", "33000.00", "300.00", "2027-05-03"),
            new Row("U-03", "Bo Fenn", "J", "45000.00", "500.00", "2027-04-01"),
            new Row("U-04", "Ada Lund", "J", "99000.00", "500.00", "2027-06-01"),
            new Row("U-05", "Cy Marsh", "S", "18000.00", "0.00", "2027-05-04"),
            new Row("U-06", "Dee Park", "S", "26000.00", "75.50", "2027-05-20"));

    static final String[] STATUSES = {"S", "J", "H"};

    static Class<?> statusClass;
    static Constructor<?> makeReturn;

    public static void main(String[] args) throws Exception {
        Path folder = Path.of("").toAbsolutePath();
        if (!Files.isRegularFile(folder.resolve("pom.xml"))
                || !Files.isDirectory(folder.resolve("src/main/java/returns"))) {
            System.out.println("Not yet: run this check in the exercise folder, "
                    + "week-01/day-04/exercise-01-sort-total-and-group, where pom.xml and src/main/java/returns are.");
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
        Map<String, String> sources = methodBodies(folder.resolve("src/main/java/returns/ReturnStreams.java"));
        try (URLClassLoader loader = new URLClassLoader(new URL[] {folder.resolve("target/classes").toUri().toURL()}, null)) {
            if (setUp(loader)) {
                Class<?> streams = loader.loadClass(P + "ReturnStreams");
                checkSort(streams, sources.get("byBalanceDueThenName"));
                checkTotal(streams, sources.get("lateTotal"));
                checkCount(streams, sources.get("countByStatus"));
            }
        }
        if (left.isEmpty()) {
            System.out.println("Done: the 20 given returns and 6 you were not shown sort with the largest balance due "
                    + "first and then by name, each status's late total and count match, and none of the three "
                    + "methods has a loop.");
            return;
        }
        System.out.println("Not yet: " + left.size() + " left.");
        for (String line : left) {
            System.out.println("- " + line);
        }
        System.exit(1);
    }

    // ---- prediction.txt ---------------------------------------------------------------------------

    static final List<String> TIED = List.of("R-2001", "R-2006", "R-2010");

    static void checkPrediction(Path file) throws Exception {
        if (!Files.isRegularFile(file)) {
            left.add("prediction.txt is missing. Get it back with: git restore prediction.txt (step 2).");
            return;
        }
        List<String> text = Files.readAllLines(file);
        String predicted = value(text, "predicted");
        if (predicted == null || predicted.isEmpty()) {
            left.add("prediction.txt, \"predicted\": type the id you expect first of R-2001, R-2006 and R-2010, "
                    + "before you run Main in step 2. Any of the three is accepted (step 2).");
        } else if (!TIED.contains(predicted.toUpperCase())) {
            left.add("prediction.txt, \"predicted\": \"" + predicted + "\" is not one of R-2001, R-2006 and R-2010. "
                    + "Type one of the three ids (step 2).");
        }
        String seen = value(text, "seen");
        if (seen == null || seen.isEmpty()) {
            left.add("prediction.txt, \"seen\": type the id Main prints first of R-2001, R-2006 and R-2010, once "
                    + "your sort is right (step 2).");
        } else if (!TIED.contains(seen.toUpperCase())) {
            left.add("prediction.txt, \"seen\": \"" + seen + "\" is not one of R-2001, R-2006 and R-2010. "
                    + "Type one of the three ids (step 2).");
        } else if (!seen.equalsIgnoreCase("R-2006")) {
            left.add("prediction.txt, \"seen\": " + seen + " is not first of the three in a queue sorted by name "
                    + "among equal balances. Fix the sort, run Main again, and type the id it prints first of the "
                    + "three (step 2).");
        }
        String why = value(text, "why");
        if (why == null) {
            left.add("prediction.txt has no \"why:\" line. Add one at the end, then your choice and one sentence on why "
                    + "(step 4).");
        } else if (why.split("\\s+").length < 6) {
            left.add("prediction.txt, \"why\": write your choice, the method or the report, and one sentence on why, "
                    + "six words or more. Either choice is accepted (step 4).");
        }
    }

    /** The text after "label:" on its line, or null when no line starts with the label. */
    static String value(List<String> text, String label) {
        for (String line : text) {
            String trimmed = line.strip();
            if (trimmed.toLowerCase().startsWith(label + ":")) {
                return trimmed.substring(label.length() + 1).strip();
            }
        }
        return null;
    }

    // ---- the source of the three methods ----------------------------------------------------------

    /** Each method's body, with comments and text in quotes taken out; a method not found is not in the map. */
    static Map<String, String> methodBodies(Path file) throws Exception {
        Map<String, String> bodies = new LinkedHashMap<>();
        if (!Files.isRegularFile(file)) {
            return bodies;
        }
        String code = stripCommentsAndText(Files.readString(file));
        for (String name : List.of("byBalanceDueThenName", "lateTotal", "countByStatus")) {
            Matcher m = Pattern.compile("\\b" + name + "\\s*\\([^)]*\\)\\s*(throws[^{]*)?\\{").matcher(code);
            if (!m.find()) {
                continue;
            }
            int depth = 1;
            int i = m.end();
            while (i < code.length() && depth > 0) {
                char c = code.charAt(i);
                if (c == '{') depth++;
                if (c == '}') depth--;
                i++;
            }
            bodies.put(name, code.substring(m.end(), Math.max(m.end(), i - 1)));
        }
        return bodies;
    }

    static String stripCommentsAndText(String s) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            if (s.startsWith("//", i)) {
                while (i < s.length() && s.charAt(i) != '\n') i++;
            } else if (s.startsWith("/*", i)) {
                int end = s.indexOf("*/", i + 2);
                i = end < 0 ? s.length() : end + 2;
            } else if (s.charAt(i) == '"' || s.charAt(i) == '\'') {
                char q = s.charAt(i++);
                while (i < s.length() && s.charAt(i) != q) {
                    if (s.charAt(i) == '\\') i++;
                    i++;
                }
                i++;
                out.append(q).append(q);
            } else {
                out.append(s.charAt(i++));
            }
        }
        return out.toString();
    }

    static final Pattern FOR = Pattern.compile("\\bfor\\s*\\(");
    static final Pattern WHILE = Pattern.compile("\\bwhile\\s*\\(|\\bdo\\s*\\{");
    static final Pattern FOR_EACH = Pattern.compile("\\.\\s*forEach(Ordered)?\\s*\\(");

    /** Adds a line when the method's body has a loop or a forEach; true when it has neither. */
    static boolean noLoop(String name, String body, String step) {
        if (body == null) {
            return true;
        }
        String found = FOR.matcher(body).find() ? "a for loop" : WHILE.matcher(body).find() ? "a while loop"
                : FOR_EACH.matcher(body).find() ? "a forEach" : null;
        if (found == null) {
            return true;
        }
        String why = found.equals("a forEach")
                ? " A forEach that adds to a list or a map outside the stream is the side effect section 9 says to"
                        + " avoid: let the stream build and return the result"
                : " Write the method as one stream pipeline, with no for or while loop: that is what the exercise"
                        + " practises";
        left.add("ReturnStreams." + name + " has " + found + "." + why + " (step " + step + ").");
        return false;
    }

    // ---- setting up -------------------------------------------------------------------------------

    static boolean setUp(ClassLoader loader) throws Exception {
        try {
            statusClass = loader.loadClass(P + "FilingStatus");
            Class<?> taxReturn = loader.loadClass(P + "TaxReturn");
            makeReturn = taxReturn.getConstructor(String.class, String.class, statusClass, BigDecimal.class,
                    BigDecimal.class, LocalDate.class);
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            left.add("TaxReturn or FilingStatus was changed. Get them back with: git restore src/main/java/returns "
                    + "(the README, What you have).");
            return false;
        }
        List<Object> given;
        try {
            given = new ArrayList<>((List<?>) loader.loadClass(P + "GivenReturns").getMethod("all").invoke(null));
        } catch (ReflectiveOperationException e) {
            given = null;
        }
        if (given == null || !rows(given).equals(GIVEN)) {
            left.add("GivenReturns.java was changed: the check needs the 20 returns as given. Get it back with: git "
                    + "restore src/main/java/returns/GivenReturns.java (the README, What you have).");
            return false;
        }
        return true;
    }

    static Object status(String code) {
        for (Object c : statusClass.getEnumConstants()) {
            if (((Enum<?>) c).name().equals(code)) {
                return c;
            }
        }
        throw new IllegalStateException("no status " + code);
    }

    /** The returns as the learner's classes hold them, made from the check's rows. */
    static List<Object> make(List<Row> rows) throws Exception {
        List<Object> out = new ArrayList<>();
        for (Row r : rows) {
            out.add(makeReturn.newInstance(r.id(), r.name(), status(r.status()), new BigDecimal(r.income()),
                    r.balance(), r.date()));
        }
        return out;
    }

    static Row row(Object r) throws Exception {
        Class<?> c = r.getClass();
        return new Row((String) c.getMethod("id").invoke(r), (String) c.getMethod("name").invoke(r),
                ((Enum<?>) c.getMethod("status").invoke(r)).name(),
                ((BigDecimal) c.getMethod("income").invoke(r)).toPlainString(),
                ((BigDecimal) c.getMethod("balanceDue").invoke(r)).toPlainString(),
                c.getMethod("received").invoke(r).toString());
    }

    static List<Row> rows(List<?> returns) throws Exception {
        List<Row> out = new ArrayList<>();
        for (Object r : returns) {
            out.add(r == null ? null : row(r));
        }
        return out;
    }

    static List<String> ids(List<Row> rows) {
        return rows.stream().map(r -> r == null ? "null" : r.id()).toList();
    }

    static Method method(Class<?> streams, String name, Class<?> returns, Class<?>... params) {
        try {
            Method m = streams.getMethod(name, params);
            if (Modifier.isStatic(m.getModifiers()) && returns.isAssignableFrom(m.getReturnType())) {
                return m;
            }
        } catch (NoSuchMethodException e) {
            // reported by the caller
        }
        return null;
    }

    // ---- step 2: the sort -------------------------------------------------------------------------

    static final Comparator<Row> RIGHT = Comparator.comparing(Row::balance).reversed().thenComparing(Row::name);

    static void checkSort(Class<?> streams, String body) throws Exception {
        Method sort = method(streams, "byBalanceDueThenName", List.class, List.class);
        if (sort == null) {
            left.add("ReturnStreams: keep public static List<TaxReturn> byBalanceDueThenName(List<TaxReturn> returns). "
                    + "The check calls it (step 2).");
            return;
        }
        if (!noLoop("byBalanceDueThenName", body, "2")) {
            return;
        }
        if (!sorts(sort, GIVEN, "the 20 given returns", true)) {
            return;
        }
        sorts(sort, UNSEEN, "6 returns you were not shown", false);
    }

    /** Sorts one set; adds one line for the first thing wrong. The given set goes in as a list that can change. */
    static boolean sorts(Method sort, List<Row> set, String which, boolean changeable) throws Exception {
        List<Object> input = changeable ? new ArrayList<>(make(set)) : List.copyOf(make(set));
        List<Row> got;
        try {
            List<?> result = (List<?>) sort.invoke(null, input);
            got = result == null ? null : rows(result);
        } catch (InvocationTargetException e) {
            String extra = e.getCause() instanceof UnsupportedOperationException
                    ? ". The list given cannot be changed, so a sort in place fails on it: return a new list, as "
                            + "sorted(...) and toList() do"
                    : "";
            left.add("ReturnStreams.byBalanceDueThenName on " + which + " stopped with " + e.getCause() + extra
                    + " (step 2).");
            return false;
        }
        List<Row> after = rows(input);
        if (!ids(after).equals(ids(set))) {
            left.add("ReturnStreams.byBalanceDueThenName changed the order of the list it was given. Leave it as it "
                    + "is and return a new list: a stream \"does not modify its source\" (step 2).");
            return false;
        }
        if (!after.equals(set)) {
            left.add("ReturnStreams.byBalanceDueThenName changed a return in the list it was given. Leave each "
                    + "return as it is and return a new list of the same returns (step 2).");
            return false;
        }
        if (got == null) {
            left.add("ReturnStreams.byBalanceDueThenName returns null for " + which + ". Return the sorted list (step 2).");
            return false;
        }
        if (got.isEmpty()) {
            left.add("ReturnStreams.byBalanceDueThenName returns an empty list for " + which + ". Return every return, "
                    + "sorted (step 2).");
            return false;
        }
        if (got.size() != set.size() || !new java.util.HashSet<>(ids(got)).equals(new java.util.HashSet<>(ids(set)))) {
            left.add("ReturnStreams.byBalanceDueThenName returns " + got.size() + " returns for " + which + ", not the "
                    + set.size() + " it was given. Sort them all, and drop none (step 2).");
            return false;
        }
        List<Row> rightRows = sorted(set, RIGHT);
        List<String> right = ids(rightRows);
        if (ids(got).equals(right)) {
            if (got.equals(rightRows)) {
                return true;
            }
            int i = 0;
            while (got.get(i).equals(rightRows.get(i))) i++;
            left.add("ReturnStreams.byBalanceDueThenName on " + which + " returns " + got.get(i).id() + " with other "
                    + "values than it was given: " + got.get(i).text() + ", not " + rightRows.get(i).text() + ". Return the same "
                    + "returns, only in a new order (step 2).");
            return false;
        }
        Comparator<Row> byBalance = Comparator.comparing(Row::balance);
        String why;
        if (ids(got).equals(ids(sorted(set, byBalance.thenComparing(Row::name))))
                || ids(got).equals(ids(sorted(set, byBalance)))) {
            why = "puts the smallest balance due first. The largest comes first: reverse the balance key with "
                    + "reversed(), as section 5's work queue does";
        } else if (ids(got).equals(ids(sorted(set, byBalance.thenComparing(Row::name).reversed())))) {
            why = "puts returns with the same balance due by name Z to A. A reversed() after thenComparing "
                    + "reverses both keys: call reversed() on the balance key, then thenComparing(TaxReturn::name)";
        } else if (ids(got).equals(ids(sorted(set, byBalance.reversed())))) {
            why = "puts returns with the same balance due in the order they arrived, which is also the order of "
                    + "their ids. Break ties by name, A to Z, with thenComparing(TaxReturn::name)";
        } else if (ids(got).equals(ids(sorted(set, byBalance.reversed().thenComparing(Row::date))))) {
            why = "breaks ties by the date received. Break them by name, A to Z, with thenComparing(TaxReturn::name)";
        } else {
            int i = 0;
            while (ids(got).get(i).equals(right.get(i))) i++;
            why = "has " + ids(got).get(i) + " at place " + (i + 1) + ", where " + right.get(i) + " goes: the largest "
                    + "balance due first, and returns with the same balance due by name, A to Z";
        }
        left.add("ReturnStreams.byBalanceDueThenName on " + which + " " + why + " (step 2).");
        return false;
    }

    static List<Row> sorted(List<Row> set, Comparator<Row> order) {
        List<Row> copy = new ArrayList<>(set);
        copy.sort(order);
        return copy;
    }

    // ---- step 3: the late total -------------------------------------------------------------------

    static BigDecimal total(List<Row> set, java.util.function.Predicate<Row> keep) {
        return set.stream().filter(keep).map(Row::balance).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    static void checkTotal(Class<?> streams, String body) throws Exception {
        Method late = method(streams, "lateTotal", BigDecimal.class, List.class, statusClass);
        if (late == null) {
            left.add("ReturnStreams: keep public static BigDecimal lateTotal(List<TaxReturn> returns, FilingStatus "
                    + "status). The check calls it (step 3).");
            return;
        }
        boolean noLoop = noLoop("lateTotal", body, "3");
        BigDecimal empty;
        try {
            empty = (BigDecimal) late.invoke(null, List.of(), status("J"));
        } catch (InvocationTargetException e) {
            left.add("ReturnStreams.lateTotal on no returns stopped with " + e.getCause() + " (step 3).");
            return;
        }
        if (empty == null || empty.signum() != 0) {
            left.add("ReturnStreams.lateTotal on no returns gives " + empty + ", not 0. The starting value of reduce "
                    + "is the total of no returns, so it must be the identity for add, BigDecimal.ZERO (step 3).");
            return;
        }
        for (List<Row> set : List.of(GIVEN, UNSEEN)) {
            String which = set == GIVEN ? "the 20 given returns" : "6 returns you were not shown";
            List<Object> input = List.copyOf(make(set));
            for (String code : STATUSES) {
                BigDecimal got;
                try {
                    got = (BigDecimal) late.invoke(null, input, status(code));
                } catch (InvocationTargetException e) {
                    left.add("ReturnStreams.lateTotal on " + which + ", status " + code + ", stopped with "
                            + e.getCause() + " (step 3).");
                    return;
                }
                BigDecimal want = total(set, r -> r.status().equals(code) && r.date().isAfter(DUE));
                if (got != null && got.compareTo(want) == 0) {
                    continue;
                }
                String why;
                if (got == null) {
                    why = "gives null. Return the total";
                } else if (got.compareTo(total(set, r -> r.status().equals(code) && !r.date().isBefore(DUE))) == 0) {
                    why = "gives " + got + ", not " + want + ": it counts a return received on the due date. A return "
                            + "received on the due date is on time: keep r.received().isAfter(GivenReturns.DUE)";
                } else if (got.compareTo(total(set, r -> r.status().equals(code))) == 0) {
                    why = "gives " + got + ", not " + want + ": it adds every return of status " + code + ", late or "
                            + "not. Keep only those received after GivenReturns.DUE";
                } else if (got.compareTo(total(set, r -> r.date().isAfter(DUE))) == 0) {
                    why = "gives " + got + ", not " + want + ": it adds the late returns of every status. Keep only "
                            + "those of the status given";
                } else if (got.compareTo(total(set, r -> true)) == 0) {
                    why = "gives " + got + ", not " + want + ": it adds every return. Keep only the late returns of "
                            + "the status given";
                } else {
                    why = "gives " + got + ", not " + want + ", the balance due of its returns received after "
                            + "GivenReturns.DUE, added";
                }
                left.add("ReturnStreams.lateTotal on " + which + ", status " + code + ", " + why + " (step 3).");
                return;
            }
        }
    }

    // ---- step 4: the count by status --------------------------------------------------------------

    static void checkCount(Class<?> streams, String body) throws Exception {
        Method count = method(streams, "countByStatus", Map.class, List.class);
        if (count == null) {
            left.add("ReturnStreams: keep public static Map<FilingStatus, Long> countByStatus(List<TaxReturn> returns). "
                    + "The check calls it (step 4).");
            return;
        }
        if (!noLoop("countByStatus", body, "4")) {
            return;
        }
        for (List<Row> set : List.of(GIVEN, UNSEEN)) {
            String which = set == GIVEN ? "the 20 given returns" : "6 returns you were not shown";
            Map<?, ?> got;
            try {
                got = (Map<?, ?>) count.invoke(null, List.copyOf(make(set)));
            } catch (InvocationTargetException e) {
                left.add("ReturnStreams.countByStatus on " + which + " stopped with " + e.getCause() + " (step 4).");
                return;
            }
            if (got == null) {
                left.add("ReturnStreams.countByStatus returns null for " + which + ". Return the map (step 4).");
                return;
            }
            if (got.isEmpty()) {
                left.add("ReturnStreams.countByStatus returns an empty map for " + which + ". Group the returns by "
                        + "status and count each group (step 4).");
                return;
            }
            List<String> wrong = new ArrayList<>();
            for (Object key : got.keySet()) {
                if (!statusClass.isInstance(key)) {
                    wrong.add("the key " + (key == null ? "null" : key + " is a " + key.getClass().getSimpleName()
                            + ",") + " not a FilingStatus");
                }
            }
            if (!wrong.isEmpty()) {
                left.add("ReturnStreams.countByStatus on " + which + ": " + String.join("; ", wrong) + ". Group by "
                        + "TaxReturn::status, so each key is a status (step 4).");
                return;
            }
            boolean notLong = false;
            for (String code : STATUSES) {
                long want = set.stream().filter(r -> r.status().equals(code)).count();
                Object value = got.get(status(code));
                if (value == null && want == 0) {
                    continue;
                }
                if (value != null && !(value instanceof Long)) {
                    notLong = true;
                    wrong.add(code + " is the " + value.getClass().getSimpleName() + " " + value + ", not the Long "
                            + want);
                } else if (value == null || (Long) value != want) {
                    wrong.add(code + " " + (value == null ? "has no entry" : "is " + value) + ", not " + want);
                }
            }
            if (notLong) {
                wrong.add("each count is a Long, as the method's Map<FilingStatus, Long> says and Collectors.counting() "
                        + "gives");
            }
            if (got.size() > 3) {
                wrong.add("the map has " + got.size() + " entries, more than the three statuses");
            }
            if (!wrong.isEmpty()) {
                left.add("ReturnStreams.countByStatus on " + which + ": " + String.join("; ", wrong) + ". Each status's "
                        + "entry is how many returns have it (step 4).");
                return;
            }
        }
    }

    // ---- building ---------------------------------------------------------------------------------

    /** Builds the project with the Maven wrapper; prints the compiler's errors when it fails. */
    static boolean build(Path folder) throws Exception {
        Process p = new ProcessBuilder("sh", "mvnw", "-q", "-B", "compile").directory(folder.toFile())
                .redirectErrorStream(true).start();
        String output = new String(p.getInputStream().readAllBytes());
        if (p.waitFor() == 0) {
            return true;
        }
        List<String> errors = output.lines().filter(l -> l.startsWith("[ERROR]") && l.contains(".java"))
                .map(l -> l.replace(folder.toString() + "/", "")).distinct().limit(20).toList();
        (errors.isEmpty() ? output.lines().limit(15).toList() : errors).forEach(System.out::println);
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
            for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(p);
            }
        }
    }
}
