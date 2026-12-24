import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The exercise's check. In the folder work, run: java ../Check.java
 *
 * It reads your four forms in the folder notes, and your repository with Git. It changes nothing. It can see
 * that a form is filled in and that your evidence is what Noor's change really prints. It cannot judge how good
 * your sentences are: the debrief does that. You do not need to read this code.
 */
public class Check {

    static final String FOLDER = "week-02/day-01/exercise-01-review-it-before-it-merges";
    /** Noor's commit, as start.py makes it. */
    static final String NOOR_ID = "7e1a7c6";
    static final List<String> left = new ArrayList<>();
    static Path notes;

    record Line(String label, String text) { }

    public static void main(String[] args) throws Exception {
        Path folder = Path.of("").toAbsolutePath();
        if (!isExercise(folder) && folder.getParent() != null) {
            folder = folder.getParent();
        }
        if (!isExercise(folder)) {
            System.out.println("Not yet: run this check in a terminal, in the folder work of the exercise, " + FOLDER
                    + "/work, as: java ../Check.java");
            System.exit(1);
        }
        notes = folder.resolve("notes");
        if (!Files.isDirectory(notes)) {
            System.out.println("Not yet: 5 left.");
            System.out.println("- Steps 1 to 7. Start with step 1: python3 start.py");
            System.exit(1);
        }
        repository(folder.resolve("work"));
        problem();
        workItems();
        review();
        description();
        if (left.isEmpty()) {
            System.out.println("Done: the problem, three work items, a review with its evidence, and a description.");
            return;
        }
        System.out.println("Not yet: " + left.size() + " left.");
        // Only the first: a line about a later step would tell the learner what that step asks them to find.
        left.sort(java.util.Comparator.comparing(line -> line.replaceFirst("\\D+", "")));
        System.out.println("- " + left.get(0));
        System.exit(1);
    }

    static boolean isExercise(Path path) {
        return Files.isRegularFile(path.resolve("Check.java")) && Files.isDirectory(path.resolve("forms"));
    }

    static void repository(Path work) throws Exception {
        if (!Files.isDirectory(work.resolve(".git"))) {
            left.add("Step 1: there is no clone in the folder work. Run: git clone shared.git work");
            return;
        }
        String branch = git(work, "rev-parse", "--verify", "--quiet", "refs/heads/small-balance-rule");
        if (branch.isEmpty()) {
            left.add("Step 4: the clone has no branch small-balance-rule yet. In work, run: git switch small-balance-rule");
        } else if (!branch.startsWith(NOOR_ID)) {
            left.add("Step 5: your branch small-balance-rule holds a commit that is not Noor's. A reviewer reports, and "
                    + "the author changes the code. See \"If you are stuck\".");
        } else if (git(work, "branch", "--show-current").equals("small-balance-rule")
                && !git(work, "status", "--porcelain").isEmpty()) {
            left.add("Step 5: you have changed a file on Noor's branch. A reviewer reports, and the author changes the "
                    + "code. See \"If you are stuck\".");
        }
    }

    static void problem() throws IOException {
        List<Line> form = read("1-problem.txt");
        int facts = 0;
        for (int i = 0; i < form.size(); i++) {
            if (form.get(i).label().equals("fact") && words(form.get(i)) >= 3 && i + 1 < form.size()
                    && form.get(i + 1).label().equals("from") && words(form.get(i + 1)) >= 1) {
                facts++;
            }
        }
        long assumptions = form.stream().filter(l -> l.label().equals("assumption") && words(l) >= 3).count();
        long questions = form.stream().filter(l -> l.label().equals("question") && l.text().contains("?")).count();
        if (facts < 2 || assumptions < 1 || questions < 2) {
            left.add("Step 2, 1-problem.txt: " + facts + " of 2 facts with where each came from, " + assumptions
                    + " of 1 assumption, " + questions + " of 2 questions (each ends with a question mark).");
        }
    }

    static void workItems() throws IOException {
        List<Line> form = read("2-work-items.txt");
        Set<String> items = new HashSet<>();
        int complete = 0;
        for (int i = 0; i + 2 < form.size(); i++) {
            if (form.get(i).label().startsWith("item") && words(form.get(i)) >= 2
                    && form.get(i + 1).label().equals("file") && form.get(i + 1).text().matches("(?s).*\\w+\\.\\w+.*")
                    && form.get(i + 2).label().equals("check") && words(form.get(i + 2)) >= 4) {
                complete++;
                items.add(form.get(i).text().toLowerCase(Locale.ROOT));
            }
        }
        if (complete < 3 || items.size() < 3) {
            left.add("Step 3, 2-work-items.txt: " + Math.min(complete, items.size())
                    + " of 3 different work items with a file name and a check of at least four words.");
        }
    }

    static void review() throws IOException {
        List<Line> form = read("3-review.txt");
        List<String> wrong = new ArrayList<>();
        String output = text(form, "output").replaceAll("\\s+", " ").strip();
        if (!output.matches("(?s).*Case 1042, balance 25(\\.00)?:.*")) {
            wrong.add("run the change at the one balance its description names with \"exactly\", and copy the line it prints");
        } else if (!output.contains("stays open")) {
            wrong.add("the output is not what Noor's change prints for that balance. Copy the line from the terminal");
        }
        String decision = text(form, "decision").toLowerCase(Locale.ROOT).strip();
        if (!decision.matches("(approve|comment|request changes)\\.?")) {
            wrong.add("the decision is one of: approve, comment, request changes");
        } else if (wrong.isEmpty() && !decision.startsWith("request changes")) {
            wrong.add("set the decision beside your output and Noor's description again");
        }
        if (!text(form, "test").toLowerCase(Locale.ROOT).matches("(?s)(none|no|not|there is no)\\b.*|there is none.*")) {
            wrong.add("open SmallBalanceRuleTest, look for the balance you ran, and write after test: the test's name, or none");
        }
        if (words(line(form, "comment")) < 12) {
            wrong.add("the comment needs what you ran, what you saw, and what would settle it");
        }
        if (!wrong.isEmpty()) {
            left.add("Steps 5 and 6, 3-review.txt: " + String.join("; ", wrong) + ".");
        }
    }

    static void description() throws IOException {
        List<Line> form = read("4-description.txt");
        List<String> wrong = new ArrayList<>();
        String title = text(form, "title").strip();
        if (words(line(form, "title")) < 3 || title.length() > 72) {
            wrong.add("a title of three words or more, 72 characters at most (yours has " + title.length() + ")");
        }
        for (String label : List.of("what", "why", "tested", "look first")) {
            if (words(line(form, label)) < (label.equals("what") || label.equals("why") ? 4 : 1)) {
                wrong.add((label.equals("what") || label.equals("why") ? "a full sentence after " : "your text after ") + label + ":");
            }
        }
        if (!text(form, "tested").matches("(?s).*(?<![\\d.])25(\\.00)?(?!\\.?\\d).*")) {
            wrong.add("the balance the description calls exact, after tested:");
        }
        if (!text(form, "work item").matches("(?is)\\s*(close[sd]?|fix(e[sd])?|resolve[sd]?):?\\s+#7\\b.*")) {
            wrong.add("the work item line that closes item 7 when the change is merged");
        }
        if (!wrong.isEmpty()) {
            left.add("Step 7, 4-description.txt needs: " + String.join("; ", wrong) + ".");
        }
    }

    /** A form's labels and texts. A line without a known label belongs to the label above it. */
    static List<Line> read(String name) throws IOException {
        List<Line> lines = new ArrayList<>();
        Path file = notes.resolve(name);
        if (!Files.isRegularFile(file)) {
            return lines;
        }
        String all = new String(Files.readAllBytes(file), StandardCharsets.UTF_8).replace("\r", "");
        for (String row : all.split("\n")) {
            if (row.matches("(?i)\\s*(fact|from|assumption|question|item \\d|file|check|decision|balance|command|output|test"
                    + "|comment|title|what|why|tested|look first|work item)\\s*:.*")) {
                int colon = row.indexOf(':');
                lines.add(new Line(row.substring(0, colon).strip().toLowerCase(Locale.ROOT), row.substring(colon + 1).strip()));
            } else if (!row.isBlank() && !lines.isEmpty()) {
                Line last = lines.remove(lines.size() - 1);
                lines.add(new Line(last.label(), (last.text() + " " + row.strip()).strip()));
            }
        }
        return lines;
    }

    static Line line(List<Line> form, String label) {
        return form.stream().filter(l -> l.label().equals(label)).findFirst().orElse(new Line(label, ""));
    }

    static String text(List<Line> form, String label) {
        return line(form, label).text();
    }

    static int words(Line line) {
        return line.text().isBlank() ? 0 : line.text().strip().split("\\s+").length;
    }

    static String git(Path where, String... args) throws Exception {
        List<String> command = new ArrayList<>(List.of("git", "-C", where.toString()));
        command.addAll(List.of(args));
        Process run = new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD).start();
        String out = new String(run.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
        run.waitFor();
        return out;
    }
}
