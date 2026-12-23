import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The exercise's check. In the exercise folder, run: java Check.java
 *
 * It reads your files and changes none of them. For part 1 it runs ranked.sql in a database of its own, on the
 * supplied rows and then on changed rows, and removes that database. For part 2 it tries fix.sql on your database
 * archive and takes it back, so your own index stays as it is. It prints "Not yet: N left." and one line for each
 * thing left, or a "Done:" line. You do not need to read this code.
 */
public class Check {

    static final String FOLDER = "week-02/day-04/exercise-01-rank-with-ties-then-a-slow-report";
    static final String DATABASE = "ranking_check_" + ProcessHandle.current().pid();
    static final List<String> left = new ArrayList<>();

    static final String CHANGES = "INSERT INTO payment (case_id, paid_on, amount) VALUES (1205, '2026-06-25', 250.00), "
            + "(1209, '2026-06-01', 0.01), (1206, '2026-08-20', 20.00), (1210, '2026-08-30', 10.00); "
            + "INSERT INTO case_worker VALUES ('W25', 'Ada Penn', 'Akron'); "
            + "INSERT INTO case_assignment VALUES (1207, 'W14', '2026-05-06', 'support'), (1207, 'W25', '2026-05-06', 'support')";

    static final List<String> CHANGED = List.of("worker_no,worker_name,case_id,collected", "W03,Ada Penn,1201,450.00",
            "W03,Ada Penn,1203,450.00", "W03,Ada Penn,1205,450.00", "W08,Ben Ito,1204,320.00", "W08,Ben Ito,1206,320.00",
            "W11,Cleo Marsh,1205,450.00", "W14,Dov Reese,1207,300.00", "W19,Elsa Grant,1209,0.01",
            "W22,Finn Ortega,1210,135.50", "W25,Ada Penn,1207,300.00");

    static final String REPORT = "SELECT count(*) AS payments, sum(p.amount) AS collected FROM tax_case c "
            + "JOIN payment p ON p.case_id = c.case_id WHERE c.opened_on = '2026-03-02'";

    /** Takes off every index that no constraint needs, inside the check's own transaction. */
    static final String CLEAR = "DO $$ DECLARE i regclass; BEGIN FOR i IN SELECT x.indexrelid::regclass FROM pg_index x "
            + "JOIN pg_class t ON t.oid = x.indrelid WHERE t.relname IN ('payment', 'tax_case', 'tax_return', 'taxpayer') "
            + "AND NOT EXISTS (SELECT 1 FROM pg_constraint c WHERE c.conindid = x.indexrelid) "
            + "LOOP EXECUTE 'DROP INDEX ' || i; END LOOP; END $$";

    record Run(int exit, String out) {}

    public static void main(String[] args) throws Exception {
        if (!Files.exists(Path.of("Check.java")) || !Files.exists(Path.of("rows.sql"))) {
            stop("run this check in the exercise folder, " + FOLDER + ", as: java Check.java");
        }
        connected();
        try {
            ranked();
        } finally {
            run("dropdb", "--if-exists", DATABASE);
        }
        boolean before = plan("before.txt", "Step 4", true);
        costliest(before);
        fix();
        plan("after.txt", "Step 6", false);
        reason();
        if (!left.isEmpty()) {
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            System.exit(1);
        }
        System.out.println("Done: your ranking is right on these rows and on others, and your index changes the plan of the report.");
        System.out.println("This check cannot judge your reason. Bring it to \"Afterwards, together\".");
    }

    static void connected() throws Exception {
        if (System.getenv("PGHOST") == null) {
            stop("this terminal does not know where the database is. In the exercise folder, run: "
                    + "source ../../connect.sh   Then run this check again.");
        }
        Run made;
        try {
            made = run("createdb", DATABASE);
        } catch (IOException e) {
            stop("the command createdb is not found on this workstation. Tell your trainer.");
            return;
        }
        if (made.exit != 0) {
            stop("the database server did not answer as it should. Tell your trainer. It said: " + first(made.out));
        }
    }

    // ---- part 1 ----

    static final Pattern PLACE = Pattern.compile("\\b(ROW_NUMBER|RANK|DENSE_RANK)\\s*\\(\\s*\\)\\s*OVER\\b");

    static void ranked() throws Exception {
        String text = read("ranked.sql");
        String sql = code(text);
        if (sql.isBlank()) {
            left.add("Steps 2 and 3: ranked.sql has no query yet.");
            return;
        }
        String upper = sql.toUpperCase(Locale.ROOT);
        if (!Pattern.compile("\\bWITH\\b").matcher(upper).find() || !PLACE.matcher(upper).find()) {
            left.add("Step 2: ranked.sql does not give each case its place yet. Do it in a named step, with a ranking function and OVER.");
            return;
        }
        if (!Pattern.compile("(?m)^\\s*--\\s*Rows I expect[^:\\n]*:[^\\d\\n]*\\d").matcher(text).find()) {
            left.add("Step 3: ranked.sql does not say how many rows you expect. Write the number after \"Rows I expect\".");
        }
        Run built = psql(DATABASE, "-q", "-v", "ON_ERROR_STOP=1", "-f", "schema.sql", "-f", "rows.sql");
        if (built.exit != 0) {
            left.add("Step 1: the supplied files do not run any more: " + first(built.out) + " Put the folder back with "
                    + "the reset in \"If you are stuck\".");
            return;
        }
        List<String> wanted = Files.readAllLines(Path.of("expected", "ranked.csv"), StandardCharsets.UTF_8);
        String problem = compare(wanted);
        if (problem != null) {
            left.add("Step 3: ranked.sql " + problem);
            return;
        }
        Run changed = psql(DATABASE, "-q", "-v", "ON_ERROR_STOP=1", "-c", CHANGES);
        if (changed.exit != 0) {
            left.add("The check could not change its own rows. Tell your trainer. It said: " + first(changed.out));
            return;
        }
        problem = compare(CHANGED);
        if (problem != null) {
            left.add("Step 3: ranked.sql is right on the supplied rows. On other rows it " + problem
                    + " Read the question again, and look for what holds only for these rows.");
        } else if (!Pattern.compile("RANK\\s*\\(\\s*\\)\\s*OVER").matcher(upper).find() || !Pattern.compile("PARTITION\\s+BY").matcher(upper).find()) {
            left.add("Step 2: the rows are right, but ranked.sql has no ranking function that gives equal amounts an equal place within each worker.");
        }
    }

    /** What is wrong with the rows ranked.sql gives, or null when they are the wanted ones. */
    static String compare(List<String> wanted) throws Exception {
        Run r = psql(DATABASE, "--csv", "-q", "-v", "ON_ERROR_STOP=1", "-f", "ranked.sql");
        if (r.exit != 0) {
            return "stops with an error: " + first(r.out);
        }
        List<String> got = r.out.isBlank() ? List.of() : Arrays.asList(r.out.strip().split("\\R"));
        if (got.equals(wanted)) {
            return null;
        }
        if (got.isEmpty() || !got.get(0).equals(wanted.get(0))) {
            return "gives other columns. They are: " + wanted.get(0) + ".";
        }
        List<String> missing = new ArrayList<>(wanted);
        got.forEach(missing::remove);
        List<String> extra = new ArrayList<>(got);
        wanted.forEach(extra::remove);
        if (missing.isEmpty() && extra.isEmpty()) {
            return "gives the right rows in another order. Sort by worker_no, then case_id.";
        }
        String misses = missing.isEmpty() ? "" : "misses " + rows(missing.size());
        String gives = extra.isEmpty() ? "" : "gives " + rows(extra.size()) + " that should not be there";
        return misses + (misses.isEmpty() || gives.isEmpty() ? "" : ", and ") + gives + ".";
    }

    static String rows(int n) {
        return n == 1 ? "1 row" : n + " rows";
    }

    // ---- part 2 ----

    static final Pattern WHOLE = Pattern.compile("Seq Scan on (?:public\\.)?payment\\b");
    static final Pattern THROUGH = Pattern.compile("(?:Index Scan|Index Only Scan|Bitmap Heap Scan)(?: Backward)?(?: using \\S+)? on (?:public\\.)?payment\\b");

    static boolean plan(String file, String step, boolean before) throws IOException {
        if (!Files.exists(Path.of(file))) {
            left.add(step + ": there is no " + file + " yet.");
            return false;
        }
        String text = read(file);
        if (!text.contains("(cost=")) {
            left.add(step + ": " + file + " holds no plan. Is EXPLAIN ANALYZE in front of SELECT in report.sql? Its first line is: " + first(text));
            return false;
        }
        if (!text.contains("Execution Time") || !text.contains("actual ")) {
            left.add(step + ": " + file + " holds estimates only. Write EXPLAIN ANALYZE, not EXPLAIN alone, and run it again.");
            return false;
        }
        if (!text.contains("payment") || !text.contains("opened_on") || !text.contains("2026-03-02")) {
            left.add(step + ": " + file + " is not the plan of report.sql. Run that step's command again.");
            return false;
        }
        boolean whole = WHOLE.matcher(text).find();
        if (before && !whole) {
            left.add(step + ": before.txt was made after an index was added. Build the archive again with step 4's commands, then make before.txt.");
            return false;
        }
        if (!before && (whole || !THROUGH.matcher(text).find())) {
            left.add(step + ": in after.txt the report still reads the whole payment table. Go back to step 5's line in notes.md: which table is it about, and which of that table's columns does the report use?");
            return false;
        }
        Matcher used = Pattern.compile("(?:using|Bitmap Index Scan on) (\\w+)").matcher(text);
        List<String> indexes = new ArrayList<>();
        while (!before && used.find()) {
            if (!used.group(1).matches("\\w+_pk|tax_case_one_per_issue") && !indexes.contains(used.group(1))) {
                indexes.add(used.group(1));
            }
        }
        Matcher named = Pattern.compile("(?i)\\bindex\\s+(?:if\\s+not\\s+exists\\s+)?\"?(\\w+)\"?\\s+on\\b").matcher(code(read("fix.sql")));
        if (indexes.size() == 1 && named.find() && !named.group(1).equalsIgnoreCase(indexes.get(0))) {
            left.add(step + ": after.txt uses the index " + indexes.get(0) + ", and fix.sql makes " + named.group(1) + ". Build the archive again with step 4's first three commands, run fix.sql, then make after.txt.");
            return false;
        }
        if (indexes.size() > 1) {
            left.add(step + ": after.txt uses more than one index: " + String.join(", ", indexes) + ". Build the archive again with step 4's first three commands, run fix.sql, then make after.txt.");
            return false;
        }
        return true;
    }

    /** The reason's form only: the payments read before, and a smaller number for after. */
    static void reason() throws IOException {
        String text = note("Why the second plan does less work");
        if (text.isEmpty()) {
            left.add("Step 7, notes.md: say in one line why the second plan does less work.");
            return;
        }
        String plain = text.toLowerCase(Locale.ROOT).replaceAll("(?<=\\d)[,.' ](?=\\d{3}\\b)", "")
                .replaceAll("\\b(1|one|a)[ -]?(million|m)\\b", "1000000");
        boolean before = false;
        boolean after = false;
        Matcher number = Pattern.compile("\\d+").matcher(plain);
        while (number.find()) {
            long n = number.group().length() > 9 ? 0 : Long.parseLong(number.group());
            before |= n >= 990000 && n <= 1010000;
            after |= n >= 1600 && n <= 1800;
        }
        after |= plain.matches("(?s).*\\b1[67]\\b.*") && plain.matches("(?s).*\\b100\\b.*");
        if (!before || !after) {
            left.add("Step 7, notes.md: give the number of rows that each plan reads from the costliest table. In a plan, that is a step's actual rows times its loops. "
                    + "The number for the " + (before ? "second" : "first") + " plan is not there, or is not what the plan shows.");
            return;
        }
        if (plain.replaceAll("[^a-z ]", " ").strip().split("\\s+").length < 3) {
            left.add("Step 7, notes.md: the numbers alone are no reason. Say what the second plan does in place of the first plan's scan.");
        }
    }

    static void costliest(boolean planned) throws IOException {
        String line = note("Costliest step before, its line from before.txt").replaceAll("[`*]", "").strip();
        String step = "Step 5, notes.md: ";
        if (line.isEmpty()) {
            left.add(step + "copy the line of the costliest step from before.txt.");
            return;
        }
        String low = line.toLowerCase(Locale.ROOT);
        if (Pattern.compile("->").matcher(line).results().count() > 1 || Pattern.compile("cost=").matcher(line).results().count() > 1) {
            left.add(step + "name one step only.");
            return;
        }
        if (!low.contains("cost=")) {
            left.add(step + "copy the whole line, with its cost.");
            return;
        }
        if (!low.matches(".*seq scan on (public\\.)?(payment|tax_case)\\b.*")) {
            left.add(step + "that step's cost holds the cost of the steps under it. Take those away, and compare again.");
            return;
        }
        if (low.contains("tax_case")) {
            left.add(step + "another step costs more. Compare the last number of each step's cost, after you take away the steps under it.");
            return;
        }
        if (planned) {
            String name = line.replaceFirst("^\\W*", "").replaceFirst("\\s*\\(cost=.*", "").replaceAll("\\s+", " ");
            Matcher cost = Pattern.compile("cost=([\\d.]+)").matcher(line);
            String wanted = cost.find() ? cost.group() : "cost=";
            boolean there = read("before.txt").lines().map(l -> l.replaceAll("\\s+", " "))
                    .anyMatch(l -> l.contains(name) && l.contains(wanted));
            if (!there) {
                left.add(step + "the line is not in before.txt as it is now. Copy it again.");
            }
        }
    }

    static void fix() throws Exception {
        String sql = code(read("fix.sql")).strip();
        String step = "Step 6, fix.sql: ";
        if (sql.isEmpty()) {
            left.add(step + "there is no index in it yet.");
            return;
        }
        String one = sql.replaceFirst(";\\s*$", "").strip();
        if (one.contains(";") || !one.toLowerCase(Locale.ROOT).matches("(?s)create\\s+(unique\\s+)?index\\b.*")) {
            left.add(step + "it holds something other than one CREATE INDEX statement. Make one change.");
            return;
        }
        one = one.replaceFirst("(?i)\\bindex\\s+concurrently\\b", "index");
        if (!run("psql", "-X", "-d", "archive", "-A", "-t", "-c", "SELECT count(*) = 1000000 FROM payment").out.strip().equals("t")) {
            left.add(step + "it waits for the database archive. Build it with step 4's commands.");
            return;
        }
        Run r = psql("archive", "-q", "-A", "-t", "-v", "ON_ERROR_STOP=1", "-c", "SET lock_timeout = '20s'", "-c", "BEGIN",
                "-c", CLEAR, "-c", one, "-c", "EXPLAIN " + REPORT, "-c", "ROLLBACK");
        if (r.exit != 0) {
            left.add(step + "it stops with an error: " + first(r.out));
        } else if (WHOLE.matcher(r.out).find() || !THROUGH.matcher(r.out).find()) {
            left.add(step + (Pattern.compile("(?i)\\bon\\s+(only\\s+)?(public\\.)?payment\\b").matcher(one).find()
                    ? "with this index alone, the report still reads the whole payment table. Which column of payment does the report look for?"
                    : "this index is on another table than your costliest step. With it alone, the report still reads the whole payment table."));
        }
    }

    static final List<String> LABELS = List.of("Costliest step before, its line from before.txt", "Why the second plan does less work");

    /** The text after a label of notes.md, on its line or under it, up to the next label. */
    static String note(String label) throws IOException {
        String text = read("notes.md");
        int from = text.indexOf(label);
        if (from < 0 || text.indexOf(':', from) < 0) {
            return "";
        }
        int to = text.length();
        for (String other : LABELS) {
            int at = text.indexOf(other);
            if (at > from && at < to) {
                to = at;
            }
        }
        int start = text.indexOf(':', from + label.length());
        return start < 0 || start >= to ? "" : text.substring(start + 1, to).replaceAll("```\\w*", "").strip();
    }

    // ---- helpers ----

    static String read(String file) throws IOException {
        Path p = Path.of(file);
        return Files.exists(p) ? new String(Files.readAllBytes(p), StandardCharsets.UTF_8).replace("\r\n", "\n") : "";
    }

    static String code(String sql) {
        return sql.replaceAll("(?s)/\\*.*?\\*/", " ").replaceAll("--[^\\n]*", "");
    }

    static String first(String out) {
        List<String> lines = out.lines().map(String::strip).filter(l -> !l.isEmpty()).toList();
        return lines.stream().filter(l -> l.contains("ERROR") || l.contains("error:")).findFirst()
                .orElse(lines.isEmpty() ? "(nothing)" : lines.get(0));
    }

    static void stop(String message) {
        System.out.println("Not yet: " + message);
        System.exit(1);
    }

    static Run psql(String database, String... args) throws Exception {
        List<String> all = new ArrayList<>(List.of("psql", "-X", "-d", database));
        all.addAll(Arrays.asList(args));
        return run(all.toArray(String[]::new));
    }

    static Run run(String... command) throws Exception {
        Process p = new ProcessBuilder(command).redirectErrorStream(true).start();
        p.getOutputStream().close();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        return new Run(p.waitFor(), out);
    }
}
