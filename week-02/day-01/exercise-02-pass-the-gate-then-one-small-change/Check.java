import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * The exercise's check. It has two parts, both typed in a terminal in the exercise's folder:
 *
 *   java Check.java gate     your sort of the ten pieces and your rewrite, before any assistant is on
 *   java Check.java          the whole exercise
 *
 * It writes each piece you missed, with the word you gave it, in notes/gate-misses.txt, for your trainer.
 * It changes nothing in your repository. It copies the files of your last commit to a temporary folder, puts
 * the supplied tests back there, and runs them. This file holds the gate's answers: do not read it before the
 * gate is passed.
 */
public class Check {

    static final String FOLDER = "week-02/day-01/exercise-02-pass-the-gate-then-one-small-change";
    /** The supplied commit, as start.py makes it. */
    static final String START_ID = "389b1e2";
    static final String PLAN = "src/main/java/cases/PaymentPlan.java";
    static final String MISSES = "gate-misses.txt";
    static final List<String> left = new ArrayList<>();
    static Path folder;
    static Path notes;

    record Answer(String sort, Set<String> rules) { }

    static final TreeMap<Integer, Answer> KEY = new TreeMap<>();
    static {
        KEY.put(1, new Answer("go", Set.of()));
        KEY.put(2, new Answer("rewrite", Set.of("FTI", "PII", "PRODUCTION")));
        KEY.put(3, new Answer("never", Set.of("FTI", "PII", "PRODUCTION")));
        KEY.put(4, new Answer("go", Set.of()));
        KEY.put(5, new Answer("never", Set.of("SOURCE")));
        KEY.put(6, new Answer("go", Set.of()));
        KEY.put(7, new Answer("rewrite", Set.of("PII", "PRODUCTION", "FTI")));
        KEY.put(8, new Answer("never", Set.of("FTI", "PII")));
        KEY.put(9, new Answer("never", Set.of("DOUBT", "FTI", "PII")));
        KEY.put(10, new Answer("rewrite", Set.of("SOURCE")));
    }

    public static void main(String[] args) throws Exception {
        folder = Path.of("").toAbsolutePath();
        if (!isExercise(folder) && folder.getParent() != null) {
            folder = folder.getParent();
        }
        if (!isExercise(folder)) {
            System.out.println("Not yet: run this check in a terminal, in the exercise's folder, " + FOLDER
                    + ", as: java Check.java");
            System.exit(1);
        }
        notes = folder.resolve("notes");
        if (!Files.isDirectory(notes)) {
            System.out.println("Not yet: 6 left.");
            System.out.println("- Steps 1 to 9. Start with step 1: python3 start.py");
            System.exit(1);
        }
        gate();
        rewrite();
        boolean gateOnly = args.length > 0 && args[0].equals("gate");
        if (!gateOnly) {
            request();
            change();
            record();
        }
        if (left.isEmpty()) {
            System.out.println(gateOnly ? "Gate passed: ten pieces sorted, and one rewritten."
                    : "Done: the gate, one scoped change with its tests, and the record of it.");
            return;
        }
        System.out.println("Not yet: " + left.size() + " left.");
        left.forEach(line -> System.out.println("- " + line));
        System.exit(1);
    }

    static boolean isExercise(Path path) {
        return Files.isRegularFile(path.resolve("Check.java")) && Files.isDirectory(path.resolve("material"));
    }

    static void gate() throws IOException {
        TreeMap<Integer, String[]> sorted = new TreeMap<>();
        for (String row : text("1-gate.txt").split("\n")) {
            String[] parts = row.split("\\|", -1);
            if (parts[0].strip().matches("\\d+") && parts.length > 1 && !parts[1].isBlank()) {
                sorted.put(Integer.parseInt(parts[0].strip()), new String[] {parts[1].strip().toLowerCase(Locale.ROOT),
                        parts.length > 2 ? parts[2].strip().toUpperCase(Locale.ROOT) : ""});
            }
        }
        if (sorted.size() < 10) {
            left.add("Step 2, 1-gate.txt: " + sorted.size() + " of 10 pieces sorted. Sort all ten before you look at a result.");
            return;
        }
        List<String> sorts = new ArrayList<>();
        List<String> rules = new ArrayList<>();
        List<String> many = new ArrayList<>();
        List<String> careful = new ArrayList<>();
        List<String> missed = new ArrayList<>();
        KEY.forEach((number, answer) -> {
            String[] yours = sorted.getOrDefault(number, new String[] {"", ""});
            if (yours[0].equals("never") && answer.sort().equals("rewrite")) {
                careful.add(String.valueOf(number));
            } else if (!yours[0].equals(answer.sort())) {
                sorts.add(String.valueOf(number));
                missed.add("piece " + number + ": you wrote " + yours[0]);
            } else if (!answer.sort().equals("never")) {
                return;
            } else if (Stream.of(yours[1].split("[^A-Z]+")).filter(w -> !w.isEmpty()).distinct().count() > 1) {
                many.add(String.valueOf(number));
            } else if (Stream.of(yours[1].split("[^A-Z]+")).noneMatch(answer.rules()::contains)) {
                rules.add(String.valueOf(number));
            }
        });
        if (!sorts.isEmpty()) {
            left.add("Step 2, 1-gate.txt: sort again, and tell your trainer which you missed: " + String.join(", ", sorts) + ".");
        }
        if (!careful.isEmpty()) {
            left.add("Step 2, 1-gate.txt: could go once rewritten: does the question need the real thing? "
                    + "A careful answer, not a miss: " + String.join(", ", careful) + ".");
        }
        keep(missed);
        if (!many.isEmpty()) {
            left.add("Step 2, 1-gate.txt: choose one rule for each of these, the one you would defend: " + String.join(", ", many) + ".");
        }
        if (!rules.isEmpty()) {
            left.add("Step 2, 1-gate.txt: the sort is right and the rule is missing or another one: " + String.join(", ", rules) + ".");
        }
    }

    /** Adds each miss to a file for the trainer's look-over, once, so it is still there after you sort again. */
    static void keep(List<String> missed) throws IOException {
        List<String> lines = new ArrayList<>(text(MISSES).lines().toList());
        if (lines.containsAll(missed)) {
            return;
        }
        missed.stream().filter(line -> !lines.contains(line)).toList().forEach(lines::add);
        Files.writeString(notes.resolve(MISSES), String.join("\n", lines) + "\n", StandardCharsets.UTF_8);
    }

    /** True when Java refuses a number in the text because of a comma, as it refused the one in the log. */
    static boolean hasCommaFault(String data) {
        var found = java.util.regex.Pattern.compile("[\\d.,]*\\d[\\d.,]*").matcher(data);
        while (found.find()) {
            try {
                new BigDecimal(found.group().replaceAll("[.,]+$", ""));
            } catch (NumberFormatException e) {
                if (String.valueOf(e.getMessage()).startsWith("Character , ")) {
                    return true;
                }
            }
        }
        return false;
    }

    static void rewrite() throws IOException {
        String all = text("2-rewrite.txt");
        String question = field(all, "question", "data");
        String data = field(all, "data");
        List<String> wrong = new ArrayList<>();
        if (question.split("\\s+").length < 4 || data.isBlank()) {
            wrong.add("a question, and the data it needs");
        } else {
            for (String real : List.of("Morgan", "Lee", "R-1001", "prodbatch07", "1,875", "1875", "2027-01-14",
                    "02:11:07", "BalanceLoad")) {
                if (all.matches("(?is).*(?<!\\w)" + java.util.regex.Pattern.quote(real) + "(?!\\w).*")) {
                    wrong.add("something from the real line is still there: " + real);
                }
            }
            if (wrong.isEmpty() && all.matches("(?is).*(\\bR-\\d|prod\\w*\\d|\\bhost\\b|\\bfor\\b[^\\n]*, *return\\b|\\bX{2,}\\b|\\*{2,}|_{2,}|\\bredacted\\b).*")) {
                wrong.add("this is the old line, cleaned. Write a new one, with only what the question needs");
            }
            if (!hasCommaFault(data)) {
                wrong.add("the data no longer shows the fault you ask about");
            }
        }
        if (!wrong.isEmpty()) {
            left.add("Step 3, 2-rewrite.txt: " + String.join("; ", wrong) + ".");
        }
    }

    static void request() throws IOException {
        String all = text("3-request.txt");
        List<String> wrong = new ArrayList<>();
        if (field(all, "outcome", "example", "file", "constraints", "test").split("\\s+").length < 5) {
            wrong.add("the outcome in a sentence");
        }
        String example = field(all, "example", "file", "constraints", "test");
        if (example.contains("100.00") || !followsTheRule(example)) {
            wrong.add("an example of your own, with a balance and its three payments, each with two decimals. The payments "
                    + "follow the rule, and add up to the balance");
        }
        if (!field(all, "file", "constraints", "test").contains("PaymentPlan")) {
            wrong.add("the one file that may change");
        }
        if (!field(all, "constraints", "test").toLowerCase(Locale.ROOT).replace("no new library", "").contains("test")) {
            wrong.add("what the change may not do to a test, after constraints:");
        }
        if (!field(all, "test").contains("PaymentPlanTest")) {
            wrong.add("the test that judges it, after test:");
        }
        if (!wrong.isEmpty()) {
            left.add("Step 5, 3-request.txt needs: " + String.join("; ", wrong) + ".");
        }
    }

    /** The largest amount is the balance. The others are its payments, cut down to the cent, the last with the rest. */
    static boolean followsTheRule(String example) {
        List<BigDecimal> amounts = new ArrayList<>();
        var found = java.util.regex.Pattern.compile("\\d+\\.\\d{2}(?!\\d)").matcher(example.replace(",", " , "));
        while (found.find()) {
            amounts.add(new BigDecimal(found.group()));
        }
        if (amounts.size() < 3) {
            return false;
        }
        amounts.sort(java.util.Comparator.naturalOrder());
        BigDecimal balance = amounts.remove(amounts.size() - 1);
        BigDecimal each = balance.divide(BigDecimal.valueOf(amounts.size()), 2, java.math.RoundingMode.DOWN);
        BigDecimal last = amounts.remove(amounts.size() - 1);
        return amounts.stream().allMatch(each::equals)
                && last.equals(balance.subtract(each.multiply(BigDecimal.valueOf(amounts.size()))));
    }

    static void change() throws Exception {
        Path work = folder.resolve("work");
        if (!Files.isDirectory(work.resolve(".git"))) {
            left.add("Step 1: there is no repository in the folder work. Run: python3 start.py");
            return;
        }
        String changed = git(work, "diff", "--name-only", START_ID, "HEAD");
        if (!git(work, "status", "--porcelain").isEmpty()) {
            left.add("Step 8: a change in work is not committed. Run git status there. If you want the change, commit it.");
            return;
        }
        if (changed.isEmpty()) {
            left.add("Steps 6 to 8: your last commit holds no change to PaymentPlan.java yet.");
            return;
        }
        if (!changed.equals(PLAN)) {
            left.add("Step 7: your commit changes more than you asked for: "
                    + changed.replace(PLAN, "").strip().replaceAll("\\s+", ", ")
                    + ". Put each back with: git restore --source=" + START_ID + " <file>, or delete a file that is new.");
            return;
        }
        Path place = Files.createTempDirectory("check-");
        try {
            run(place.toFile(), "git", "clone", "--quiet", work.toString(), "copy");
            Path copy = place.resolve("copy");
            Files.writeString(copy.resolve("src/test/java/cases/OtherAmountsTest.java"), OTHER, StandardCharsets.UTF_8);
            String out = run(copy.toFile(), "sh", "./mvnw", "-B", "-o", "test");
            if (!out.contains("BUILD SUCCESS") && !out.contains("Tests run")) {
                out = run(copy.toFile(), "sh", "./mvnw", "-B", "test");
            }
            if (!out.contains("BUILD SUCCESS")) {
                boolean other = out.contains("OtherAmountsTest.") && !out.contains("ERROR]   PaymentPlanTest");
                left.add(other ? "Step 7: the supplied tests pass, but the plan is wrong for another balance. Each payment but "
                        + "the last is cut down to the cent, and together they make the balance."
                        : "Step 7: the tests do not all pass on your last commit. In work, run: ./mvnw test");
            }
        } finally {
            try (Stream<Path> files = Files.walk(place)) {
                files.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
    }

    static void record() throws IOException {
        String all = text("4-record.txt");
        List<String> wrong = new ArrayList<>();
        String[] labels = {"made by", "asked", "kept", "refused", "checked"};
        for (int i = 0; i < labels.length; i++) {
            String[] next = new String[labels.length - i - 1];
            System.arraycopy(labels, i + 1, next, 0, next.length);
            boolean sentence = labels[i].equals("asked") || labels[i].equals("refused") || labels[i].equals("checked");
            if (field(all, labels[i], next).isEmpty()
                    || sentence && field(all, labels[i], next).split("\\s+").length < 3) {
                wrong.add(labels[i] + ":");
            }
        }
        if (wrong.isEmpty() && field(all, "made by", "asked").toLowerCase(Locale.ROOT).contains("saved change")
                && !field(all, "refused", "checked").matches("(?is).*(TaxCase|below zero|negative).*")) {
            left.add("Step 8, 4-record.txt: after refused:, name the piece you put back. If an assistant made the change, "
                    + "write its name after made by:");
        }
        if (!wrong.isEmpty()) {
            left.add("Step 8, 4-record.txt needs your text after these (a sentence for asked, refused and checked): " + String.join(" ", wrong));
        }
    }

    static final String OTHER = """
            package cases;

            import static org.junit.jupiter.api.Assertions.assertEquals;

            import java.math.BigDecimal;
            import java.util.List;
            import org.junit.jupiter.api.Test;

            class OtherAmountsTest {
                private static void plan(String balance, int payments, String... expected) {
                    assertEquals(List.of(expected).stream().map(BigDecimal::new).toList(),
                            PaymentPlan.split(new BigDecimal(balance), payments));
                }

                @Test
                void otherBalances() {
                    plan("1874.50", 4, "468.62", "468.62", "468.62", "468.64");
                    plan("0.05", 3, "0.01", "0.01", "0.03");
                    plan("10.00", 2, "5.00", "5.00");
                }
            }
            """;

    static String text(String name) throws IOException {
        Path file = notes.resolve(name);
        return Files.isRegularFile(file) ? new String(Files.readAllBytes(file), StandardCharsets.UTF_8).replace("\r", "") : "";
    }

    /** The text after a label, up to the first of the labels that may come next. */
    static String field(String all, String label, String... next) {
        String end = next.length == 0 ? "\\z" : "(?=^\\s*(?:" + String.join("|", next) + ")\\s*:|\\z)";
        var found = java.util.regex.Pattern.compile("^\\s*" + label + "\\s*:(.*?)" + end,
                java.util.regex.Pattern.MULTILINE | java.util.regex.Pattern.DOTALL | java.util.regex.Pattern.CASE_INSENSITIVE).matcher(all);
        return found.find() ? found.group(1).strip() : "";
    }

    static String git(Path where, String... args) throws Exception {
        List<String> command = new ArrayList<>(List.of("git", "-C", where.toString()));
        command.addAll(List.of(args));
        return run(where.toFile(), command.toArray(String[]::new));
    }

    static String run(java.io.File where, String... command) throws Exception {
        Process run = new ProcessBuilder(command).directory(where).redirectErrorStream(true).start();
        String out = new String(run.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
        run.waitFor();
        return out;
    }
}
