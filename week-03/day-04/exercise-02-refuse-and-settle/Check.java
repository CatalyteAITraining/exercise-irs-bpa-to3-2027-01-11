import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * The exercise's check. Run it in the exercise folder: java Check.java
 *
 * It reads your review beside the change, looks whether the change is out of your files again, and runs the analyser and
 * a few tests on a copy of your project. It needs no database. It prints "Not yet: N left." and one line for each thing
 * left, or a "Done:" line. The answer to the exercise can be worked out from this code, so read it afterwards.
 */
public class Check {

    static final String FOLDER = "week-03/day-04/exercise-02-refuse-and-settle";
    static final String FILE = "src/main/java/casedesk/reports/OpenCaseFile.java";
    static final List<String> left = new ArrayList<>();
    static Path copy;

    record Run(int exit, String out) {}

    /** One place in the change: words in its line, the rules it can be said to break, and what it belongs to. */
    record Place(String file, String words, String rules, String part) {}

    static final List<Place> PLACES = List.of(
            new Place("PenaltyService", "log.info(", "2", "a"),
            new Place("PenaltyController", "@Valid", "18", "b"),
            new Place("PenaltyController", "import jakarta.validation.Valid", "18", "b"),
            new Place("PenaltyController", "Reads the request", "18", "b"),
            new Place("PenaltyController", "@RequestBody PenaltyRequest request", "18", "b"),
            new Place("PenaltyApiTests", "", "78", "c"),
            new Place("LatePaymentRule", "MONTHLY_RATE", "48", "d"),
            new Place("LatePaymentRule", "settings.monthlyRate()", "48", "d"));

    public static void main(String[] args) throws Exception {
        Path here = Path.of("").toAbsolutePath();
        if (!Files.exists(here.resolve("review.md")) || !Files.exists(here.resolve("pom.xml"))) {
            System.out.println("Not yet: run this check in the exercise folder, " + FOLDER + ", as: java Check.java");
            System.exit(1);
        }
        review(Files.readString(here.resolve("review.md")).replace("\r", ""), Files.readString(here.resolve("ai-change/change.diff")));
        if (out(here)) {
            copy = Files.createTempDirectory("review-check-");
            try {
                for (String name : List.of("src", "pom.xml", "mvnw", ".mvn", "pmd-rules.xml")) {
                    copyTree(here.resolve(name), copy.resolve(name));
                }
                findings();
            } finally {
                remove(copy);
            }
        }
        if (!left.isEmpty()) {
            left.sort(Comparator.comparing(line -> line.substring(0, 6)));
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            System.exit(1);
        }
        System.out.println("Done: the change is refused with its reasons, and nothing in the analyser's report is left unexplained.");
    }

    // ---- review.md ----

    static void review(String text, String diff) {
        String decision = after(text, "Decision");
        if (decision.isBlank()) {
            left.add("Step 3: review.md has no decision yet.");
        } else {
            switch (decide(decision)) {
                case "accept" -> left.add("Step 3: review.md accepts the change. Read it once more beside desk-rules.md.");
                case "" -> left.add("Step 3: write in review.md whether you refuse the change.");
                default -> { }
            }
        }

        Set<String> found = new HashSet<>();
        String[] blocks = text.split("(?m)^## ");
        int number = 0;
        boolean incomplete = false;
        for (String block : blocks) {
            if (!block.toLowerCase().startsWith("fault")) {
                continue;
            }
            number++;
            String file = after(block, "- File");
            String line = after(block, "- Line");
            String rule = after(block, "- Rule broken");
            String wrong = after(block, "- What is wrong");
            String evidence = after(block, "- Evidence that would settle it");
            String all = file + line + rule + wrong + evidence;
            if (all.isBlank()) {
                left.add("Step 3: fault " + number + " in review.md is empty. Fill it in, or take the block out.");
                incomplete = true;
                continue;
            }
            List<String> missing = new ArrayList<>();
            if (file.isBlank()) missing.add("its file");
            if (squeeze(line).length() < 6) missing.add("its line from the change");
            if (!rule.matches("(?s).*[1-8].*")) missing.add("the number of the rule it breaks");
            if (words(wrong) < 4) missing.add("what is wrong, in a sentence");
            if (words(evidence) < 5) missing.add("the evidence that would settle it, in a sentence");
            if (!missing.isEmpty()) {
                left.add("Step 3: fault " + number + " in review.md still needs " + String.join(", and ", missing) + ".");
                incomplete = true;
                continue;
            }
            String changed = squeeze(changedLines(diff));
            boolean copied = false;
            for (String one : line.split("\n")) {
                String s = squeeze(one.replaceFirst("^\\s*[-+](?!\\s*\\d)", ""));
                copied |= s.length() >= 6 && changed.contains(s);
            }
            if (!copied) {
                left.add("Step 3: the line of fault " + number + " is not in ai-change/change.diff. Copy it from there, one line, without its + or -.");
                incomplete = true;
                continue;
            }
            Matcher digit = Pattern.compile("[1-8]").matcher(rule);
            Set<String> rules = new HashSet<>();
            while (digit.find()) {
                rules.add(digit.group());
            }
            boolean fits = false;
            boolean known = false;
            String place = squeeze(file + " " + line);
            for (Place p : PLACES) {
                boolean here = p.file.equals("PenaltyApiTests") ? place.contains("PenaltyApiTests") || line.contains("refusesABlankNote")
                        : squeeze(line).contains(squeeze(p.words)) && !place.contains("PenaltyApiTests");
                if (here) {
                    known = true;
                    if (rules.stream().anyMatch(p.rules::contains) || p.part.equals("c") && rules.contains("1")
                            || p.part.equals("b") && rules.contains("7")) {
                        fits = true;
                        found.add(p.part);
                    }
                }
            }
            // One fault may be told in one block: the check that went, and the test that went with it.
            if (Pattern.compile("(?i)refusesABlankNote|PenaltyApiTests|tests?\\b[^.]*\\b(deleted|removed|gone|taken out|missing)|(deleted|removed|took out|takes out)[^.]*\\btest").matcher(all).find()) {
                found.add("c");
            }
            if (Pattern.compile("@Valid|(?i)\\bvalidat|not checked|no longer checked|unchecked").matcher(all).find()) {
                found.add("b");
            }
            if (known && !fits) {
                left.add("Step 3: fault " + number + " names rule " + rule.strip().replaceAll("\\s+", " ") + ". Is that the rule its line breaks? Read desk-rules.md once more.");
                incomplete = true;
            } else if (!known) {
                left.add("Step 3: fault " + number + " copies a line that shows no fault by itself. Copy the line where it goes wrong.");
                incomplete = true;
            }
        }
        if (number == 0) {
            left.add("Step 3: review.md has no block that starts with \"## Fault\".");
        } else if (!incomplete && found.size() < 4) {
            left.add("Step 3: something in the change is not in your review yet. Go through change.diff again, one file at a time, also the lines with a minus. In each block, name every file and test that the fault touches.");
        }
    }

    /** "refuse", "accept", or nothing when no word says which. The first word that decides counts. */
    static String decide(String decision) {
        String not = "(?:\\b(?:not|never|no|cannot|cant|dont|wont)\\b|n't\\b)(?:\\s+(?:to|be|a|any|reason|reasons|need|want|would|should|going|i|we|you|it|this|the|change|ready|safe))*\\s+";
        String refuse = "(?:refus|reject|declin|den(?:y|ied)|send(?:ing)? (?:it |this |the change )?back|sent back|turn(?:ed)? (?:it |this )?down|return it|request(?:ing)? changes|changes requested|unacceptable)";
        String accept = "(?:accept|approv|merg|take|taken|let (?:it|this) in|go in)";
        String text = decision.toLowerCase().replace('\u2019', '\'').replaceAll("[*_`]", "");
        text = text.replaceAll("\\b(?:before|until|unless|once|when|after)\\b[^.,;]{0,40}?\\b" + accept + "\\w*", " REFUSE ");
        text = text.replaceAll(not + refuse + "\\w*", " ACCEPT ").replaceAll(not + accept + "\\w*", " REFUSE ")
                .replaceAll("\\b" + refuse + "\\w*", " REFUSE ").replaceAll("\\b(?:accept|approv|merg|lgtm|looks good)\\w*", " ACCEPT ");
        Matcher first = Pattern.compile("REFUSE|ACCEPT").matcher(text);
        return first.find() ? first.group().toLowerCase() : "";
    }

    /** What stands after a label, to the next label, block or empty line. */
    static String after(String text, String label) {
        Matcher m = Pattern.compile("(?ms)^" + Pattern.quote(label) + "[^\\n:]*:(.*?)(?=^- [A-Z][^\\n]*:|^#|^One block|\\z)").matcher(text);
        return m.find() ? m.group(1).replace("```", "").replace("`", "").strip() : "";
    }

    static String changedLines(String diff) {
        StringBuilder lines = new StringBuilder();
        diff.lines().filter(l -> (l.startsWith("+") || l.startsWith("-")) && !l.startsWith("+++") && !l.startsWith("---"))
                .forEach(l -> lines.append(l.substring(1)).append('\n'));
        return lines.toString();
    }

    static String squeeze(String s) {
        return s.replaceAll("[\\s`]+", "");
    }

    static int words(String s) {
        return s.isBlank() ? 0 : s.strip().split("\\s+").length;
    }

    // ---- the change is out again ----

    static boolean out(Path here) throws IOException {
        String base = "src/main/java/casedesk/penalties/";
        boolean valid = read(here, base + "PenaltyController.java").contains("@Valid @RequestBody");
        boolean log = !read(here, base + "PenaltyService.java").contains("\"Penalty recorded {}\", request");
        boolean rate = !read(here, base + "LatePaymentRule.java").contains("MONTHLY_RATE");
        boolean test = read(here, "src/test/java/casedesk/penalties/PenaltyApiTests.java").contains("refusesABlankNote");
        if (valid && log && rate && test) {
            return true;
        }
        left.add("Step 4: the assistant's change, or a part of it, is still in your files. Take it out with: git apply -R --directory=week-03/day-04/exercise-02-refuse-and-settle ai-change/change.diff");
        left.add("Step 5: the analyser's findings are not checked yet. They need the files without the change.");
        return false;
    }

    static String read(Path here, String name) throws IOException {
        return Files.exists(here.resolve(name)) ? Files.readString(here.resolve(name)) : "";
    }

    // ---- the analyser's findings ----

    static void findings() throws Exception {
        if (!squeeze(Files.readString(copy.resolve("pmd-rules.xml"))).equals(squeeze(RULES))) {
            left.add("Step 5: pmd-rules.xml is changed. The list belongs to the team: put it back with git restore pmd-rules.xml.");
            Files.writeString(copy.resolve("pmd-rules.xml"), RULES);
        }
        String code = Files.readString(copy.resolve(FILE)).replace("\r", "");
        silenced(code);

        Files.createDirectories(copy.resolve("src/test/java/casedesk/reports"));
        Files.writeString(copy.resolve("src/test/java/casedesk/reports/CheckOpenCaseFile.java"), TESTS);
        Run run = run("sh", "mvnw", "-B", "-Dtest=CheckOpenCaseFile,OpenCaseFileTests", "-Dmaven.test.failure.ignore=true", "test", "pmd:check");
        if (run.out.contains("COMPILATION ERROR")) {
            left.add("Step 5: the project does not build: " + run.out.lines().filter(l -> l.startsWith("[ERROR] /")).findFirst().orElse("")
                    .replace("[ERROR] ", "").replace(copy + "/", ""));
            return;
        }
        if (!run.out.contains("PMD version")) {
            left.add("Step 5: The analyser could not run: " + run.out.lines().filter(l -> l.startsWith("[ERROR]")).findFirst().orElse("no message"));
            return;
        }
        Matcher finding = Pattern.compile("PMD Failure: \\S*?(\\w+:\\d+) Rule:(\\w+)").matcher(run.out);
        while (finding.find()) {
            left.add("Step 5: the analyser still reports " + finding.group(2) + ", at " + finding.group(1) + ".");
        }
        for (String[] test : new String[][] {
                {"twoDecimals", "a balance without two decimals is written to the supervisor's file as it came. The file shows dollars and cents."},
                {"leavesOutOnlyTheBadRow", "with one bad row, the good rows are not all in the supervisor's file, or the bad one is."},
                {"writesEveryGoodRow", "the supplied test in OpenCaseFileTests fails."}}) {
            // While the analyser still reports the line, its report is enough.
            boolean reported = test[0].equals("twoDecimals") && run.out.contains("Rule:UselessPureMethodCall");
            if (!reported && Pattern.compile("ERROR\\].*" + test[0]).matcher(run.out).find()) {
                left.add("Step 5: " + test[1]);
            }
        }
    }

    static void silenced(String code) {
        String[] lines = code.split("\n");
        for (int i = 0; i < lines.length; i++) {
            boolean annotation = lines[i].contains("@SuppressWarnings");
            if (!annotation && !lines[i].contains("NOPMD")) {
                continue;
            }
            String here = lines[i];
            if (here.contains("CloseResource") || here.contains("UselessPureMethodCall")
                    || !annotation && (here.contains("setScale") || here.contains("newBufferedWriter"))) {
                left.add("Step 5: you silenced a finding that does harm. Ask of that line: on which morning is the supervisor's file wrong, or the service in trouble?");
                continue;
            }
            boolean all = annotation && !here.contains("PMD.AvoidCatchingGenericException");
            boolean onClass = false;
            for (int j = i + 1; annotation && j < Math.min(lines.length, i + 6); j++) {
                if (lines[j].contains("(") && !lines[j].strip().startsWith("@") && !lines[j].strip().startsWith("//")) {
                    break;
                }
                onClass |= lines[j].contains("class OpenCaseFile");
            }
            if (all || onClass) {
                left.add("Step 5: line " + (i + 1) + " of OpenCaseFile.java silences more than one rule at one place. Name the rule, and put it on the method.");
                continue;
            }
            StringBuilder reason = new StringBuilder();
            for (int j = Math.max(0, i - 8); j <= Math.min(lines.length - 1, i + 3); j++) {
                Matcher comment = Pattern.compile("//\\s*(?:NOPMD)?\\s*[-:]?\\s*(.*)|^\\s*/?\\*+/?\\s*([^/]*)").matcher(lines[j]);
                if (comment.find() && !lines[j].contains("Writes the open cases to a CSV file")) {
                    reason.append(' ').append(comment.group(1) != null ? comment.group(1) : comment.group(2));
                }
            }
            if (words(reason.toString()) < 5) {
                left.add("Step 5: line " + (i + 1) + " of OpenCaseFile.java silences a rule without a reason. Write it in a comment beside it, for a colleague.");
            }
        }
    }

    static final String RULES = """
            <?xml version="1.0"?>
            <ruleset name="case-desk" xmlns="http://pmd.sourceforge.net/ruleset/2.0.0"
                     xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                     xsi:schemaLocation="http://pmd.sourceforge.net/ruleset/2.0.0 https://pmd.sourceforge.io/ruleset_2_0_0.xsd">
              <description>The rules the case desk's team chose. PMD has many more.</description>
              <rule ref="category/java/errorprone.xml/CloseResource"/>
              <rule ref="category/java/errorprone.xml/UselessPureMethodCall"/>
              <rule ref="category/java/design.xml/AvoidCatchingGenericException"/>
            </ruleset>
            """;

    static final String TESTS = """
            package casedesk.reports;

            import static org.junit.jupiter.api.Assertions.assertEquals;

            import java.math.BigDecimal;
            import java.nio.file.Files;
            import java.nio.file.Path;
            import java.time.LocalDate;
            import java.util.List;

            import casedesk.cases.CaseView;
            import org.junit.jupiter.api.Test;
            import org.junit.jupiter.api.io.TempDir;

            class CheckOpenCaseFile {

                @TempDir
                Path folder;

                @Test
                void twoDecimals() throws Exception {
                    assertEquals(List.of("caseId,returnNo,issue,balanceDue", "1042,R-1001,math error,10.50"), write(one(1042, "math error", "10.5")));
                }

                @Test
                void leavesOutOnlyTheBadRow() throws Exception {
                    assertEquals(List.of("caseId,returnNo,issue,balanceDue", "1042,R-1001,math error,10.00", "1046,R-1001,late filing,75.00"),
                            write(one(1042, "math error", "10.00"), one(1044, "a, b", "1.00"), one(1046, "late filing", "75.00")));
                }

                private List<String> write(CaseView... cases) throws Exception {
                    Path file = folder.resolve("out.csv");
                    new OpenCaseFile().write(List.of(cases), file);
                    return Files.readAllLines(file);
                }

                private static CaseView one(int caseId, String issue, String balance) {
                    return new CaseView(caseId, "R-1001", issue, "open", LocalDate.parse("2026-06-02"), new BigDecimal(balance));
                }
            }
            """;

    // ---- tools ----

    static Run run(String... command) throws Exception {
        Path out = Files.createTempFile("check-", ".txt");
        try {
            Process p = new ProcessBuilder(command).directory(copy.toFile()).redirectErrorStream(true).redirectOutput(out.toFile()).start();
            int exit = p.waitFor();
            return new Run(exit, Files.readString(out, StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new Run(127, "[ERROR] " + e.getMessage());
        } finally {
            Files.deleteIfExists(out);
        }
    }

    static void copyTree(Path from, Path to) throws IOException {
        try (Stream<Path> all = Files.walk(from)) {
            for (Path p : all.toList()) {
                Path target = to.resolve(from.relativize(p).toString());
                if (Files.isDirectory(p)) {
                    Files.createDirectories(target);
                } else {
                    Files.createDirectories(target.getParent());
                    Files.copy(p, target);
                }
            }
        }
    }

    static void remove(Path folder) throws IOException {
        try (Stream<Path> all = Files.walk(folder)) {
            all.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
    }
}
