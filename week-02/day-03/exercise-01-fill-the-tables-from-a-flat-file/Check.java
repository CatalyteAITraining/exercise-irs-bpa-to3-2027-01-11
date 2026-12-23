import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The exercise's check. In the exercise folder, run: java Check.java
 *
 * It reads your files and changes none of them. It runs your load.sql, changes.sql and question.sql in a
 * database of its own, on the two sheets and on four more bad lines, and removes that database. Your database
 * loads is not touched. It prints "Not yet: N left." and one line for each step left, or a "Done:" line.
 * You do not need to read this code.
 */
public class Check {

    static final String FOLDER = "week-02/day-03/exercise-01-fill-the-tables-from-a-flat-file";
    static final String DATABASE = "loads_check_" + ProcessHandle.current().pid();
    static final List<String> left = new ArrayList<>();
    static final String ASSIGNMENTS = "SELECT case_id, worker_no, assigned_on, role FROM case_assignment "
            + "EXCEPT SELECT case_id, worker_no, assigned_on, role FROM case_sheet";

    record Run(int exit, String out) {}

    public static void main(String[] args) throws Exception {
        for (String name : List.of("load.sql", "changes.sql", "question.sql", "notes.md", "setup.sql", "sheet-1.sql")) {
            if (!Files.exists(Path.of(name))) {
                stop("there is no " + name + " here. Run this check in the folder " + FOLDER + ", as: java Check.java. "
                        + "If you deleted the file, run this in the course folder: python3 reset.py " + FOLDER
                        + "   It puts every file of this exercise back as supplied.");
            }
        }
        connected();
        try {
            boolean loaded = false;
            if (isBlank("load.sql")) {
                left.add("Steps 2 and 3: load.sql has no statement in it yet.");
                left.add("Step 4: the second sheet waits for load.sql.");
            } else {
                loaded = firstSheet();
                if (loaded) {
                    secondSheet();
                } else {
                    left.add("Step 4: the second sheet waits for steps 2 and 3.");
                }
            }
            if (isBlank("changes.sql")) {
                left.add("Step 5: changes.sql has no statement in it yet.");
            } else if (!loaded) {
                left.add("Step 5: changes.sql waits for load.sql.");
            } else {
                changes();
            }
            question(loaded);
        } finally {
            run("dropdb", "--if-exists", DATABASE);
        }
        if (!left.isEmpty()) {
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            System.exit(1);
        }
        System.out.println("Done: your load fills the tables from the first sheet, stops on a bad line, and your changes "
                + "and your answer are right.");
    }

    // ---- steps 2 and 3 ----

    static boolean firstSheet() throws Exception {
        if (!fresh("sheet-1.sql")) {
            left.add("Steps 2 and 3: the supplied files no longer build. Put them back: in the course folder, python3 "
                    + "reset.py " + FOLDER);
            return false;
        }
        Run load = file("load.sql");
        if (load.exit != 0) {
            left.add("Steps 2 and 3: load.sql stops on the first sheet: " + error(load.out));
            return false;
        }
        List<String> wrong = new ArrayList<>();
        int workers = number("SELECT count(*) FROM case_worker");
        if (workers != 5) {
            wrong.add("Step 2: case_worker holds " + workers + " rows. Count the different workers "
                    + "in the sheet again, as in step 1.");
        } else if (number("SELECT count(*) FROM (SELECT worker_no, worker_name, office FROM case_worker EXCEPT SELECT "
                + "worker_no, worker_name, office FROM case_sheet) x") > 0) {
            wrong.add("Step 2: a worker's name or office is not the one in the sheet.");
        }
        int assignments = number("SELECT count(*) FROM case_assignment");
        if (assignments != 13) {
            wrong.add("Step 3: case_assignment holds " + assignments + " rows. Count the assignments "
                    + "in the sheet again, as in step 1.");
        } else if (number("SELECT count(*) FROM (" + ASSIGNMENTS + ") x") > 0) {
            wrong.add("Step 3: a row in case_assignment is not the same as its line in the sheet.");
        }
        left.addAll(wrong);
        return wrong.isEmpty();
    }

    // ---- step 4 ----

    static void secondSheet() throws Exception {
        fresh("sheet-2.sql");
        Run load = file("load.sql");
        if (load.exit == 0) {
            if (number("SELECT count(*) FROM case_assignment WHERE case_id = 1304") == 0) {
                left.add("Step 4: your load left out a line that has something to store, and said nothing. "
                        + "The line is wrong, so it must reach the table and be refused.");
            } else {
                left.add("Step 4: your load stored a date that is not in the sheet. Load what the line says.");
            }
        } else if (!load.out.contains("null value in column \"assigned_on\"")) {
            left.add("Step 4: the second sheet is refused, but not for its missing date: " + error(load.out));
        } else {
            hidden();
        }
        notes();
    }

    /** Four more bad lines that a load can hide: by its condition, with ON CONFLICT, or by keeping one of two values. */
    static void hidden() throws Exception {
        fresh("sheet-1.sql");
        sql("INSERT INTO case_sheet VALUES (1303, 'late filing', 'W07', 'Robin Vale', 'Akron', '2026-06-12', 'support')");
        if (file("load.sql").exit == 0) {
            left.add("Step 2: the check added a line that puts W07 in a second office, and your load kept one office and "
                    + "said nothing. Let the table refuse it. Do not use ON CONFLICT, and take the name and the office "
                    + "from the line as they are.");
        }
        fresh("sheet-1.sql");
        sql("INSERT INTO case_sheet VALUES (1302, 'income mismatch', 'W07', 'Robin Vale', 'Dayton', '2026-06-05', 'support')");
        if (file("load.sql").exit == 0) {
            left.add("Step 3: the check added a second, different line for W07 on case 1302, and your load kept one and said "
                    + "nothing. Let the table refuse it. Do not use ON CONFLICT.");
        }
        fresh("sheet-1.sql");
        sql("INSERT INTO case_sheet VALUES (1311, 'missing form', 'W07', 'Robin Vale', 'Dayton', NULL, NULL)");
        if (file("load.sql").exit == 0) {
            left.add("Step 3: the check added a line for case 1311 with a worker, no date and no role, and your load left "
                    + "it out and said nothing. It has something to store, so it must reach the table and be refused.");
        }
        fresh("sheet-1.sql");
        sql("INSERT INTO case_sheet VALUES (1311, 'missing form', NULL, NULL, NULL, '2026-06-20', 'support')");
        if (file("load.sql").exit == 0) {
            left.add("Step 3: the check added a line for case 1311 with a date and a role, and no worker. Your load left it "
                    + "out and said nothing. Leave out a line only when its worker, its date and its role are all empty.");
        }
    }

    static void notes() throws IOException {
        String text = Files.readString(Path.of("notes.md"), StandardCharsets.UTF_8);
        List<String> wrong = new ArrayList<>();
        String line = answer(text, "The case whose line was refused");
        if (!line.contains("1304")) {
            wrong.add(line.isBlank() ? "the case is blank" : "the case is not the one in the DETAIL: line");
        }
        String rule = answer(text, "The kind of rule that refused it, and its column").toLowerCase(Locale.ROOT);
        if (rule.isBlank()) {
            wrong.add("the rule is blank");
        } else if (!rule.contains("assigned_on") || !saysNotNull(rule)) {
            wrong.add("the rule needs the kind of rule and the column, both in the line that holds ERROR:");
        }
        String rows = answer(text, "Rows in case_assignment after the refusal").strip();
        if (!saysNoRows(rows)) {
            wrong.add(rows.isBlank() ? "the number of rows is blank" : "the number of rows is not what the table holds");
        }
        if (!wrong.isEmpty()) {
            left.add("Step 4, notes.md: " + String.join("; ", wrong) + ".");
        }
    }

    /** "NOT NULL", or the same in other words: "required", "may not be null", "cannot be empty". */
    static boolean saysNotNull(String rule) {
        if (rule.matches(".*\\b(not|isn['\u2019]?t|never)( \\w+)? (required|mandatory)\\b.*")) {
            return false;
        }
        return rule.matches(".*(\\bnot[- ]?null|\\b(required|mandatory)\\b).*")
                || rule.matches(".*(not|n['\u2019]t|never) (be |have |allow |accept |hold )?(an? |any )?(null|empty|blank|nulls)\\b.*");
    }

    /** "0", "no rows", "there are 0", "it is empty"; not "10 rows", "not 0" or "not empty". */
    static boolean saysNoRows(String rows) {
        String text = rows.toLowerCase(Locale.ROOT).replaceAll("[`*_()\"']", " ").replaceAll("\\s+", " ").strip();
        String table = "(the )?(table|case_assignment|case assignment|count|number|answer|result)";
        return text.matches("(there |it |that |" + table + " )?(is |are |was |were |has |had |holds |shows |= ?)?(now |still |only )?"
                + "(((0|zero)(?![.,:/-]?\\d)|none|nothing|empty)\\b|no (rows?|lines?|assignments?|records?)\\b).*");
    }

    static String answer(String text, String label) {
        Matcher m = Pattern.compile("(?m)^[ \\t]*[-*]?[ \\t]*" + Pattern.quote(label) + "[ \\t]*:[ \\t]*(.*)$").matcher(text);
        return m.find() ? m.group(1).strip() : "";
    }

    // ---- step 5 ----

    static void changes() throws Exception {
        fresh("sheet-1.sql");
        file("load.sql");
        sql("CREATE TABLE before_case AS SELECT * FROM tax_case");
        sql("CREATE TABLE before_assignment AS SELECT * FROM case_assignment");
        Run changes = file("changes.sql");
        if (changes.exit != 0) {
            left.add("Step 5: changes.sql stops: " + error(changes.out));
            return;
        }
        List<String> wrong = new ArrayList<>();
        if (number("SELECT count(*) FROM case_assignment WHERE case_id = 1304 AND worker_no = 'W18' "
                + "AND assigned_on = '2026-12-01' AND role = 'lead'") != 1) {
            wrong.add("case 1304 is not assigned to W18 as lead on 2026-12-01");
        }
        if (number("SELECT count(*) FROM tax_case WHERE case_id = 1306 AND status = 'closed' "
                + "AND closed_on = '2026-12-02'") != 1) {
            wrong.add("case 1306 is not closed on 2026-12-02");
        }
        int cases = number("SELECT count(*) FROM (SELECT * FROM tax_case EXCEPT SELECT * FROM before_case) x "
                + "WHERE case_id <> 1306")
                + number("SELECT count(*) FROM tax_case t JOIN before_case b USING (case_id) WHERE case_id = 1306 "
                + "AND (t.balance_due <> b.balance_due OR t.issue <> b.issue OR t.opened_on <> b.opened_on)");
        if (cases > 0) {
            wrong.add("the UPDATE changed more than the status and the closing date of one case");
        }
        if (number("SELECT count(*) FROM case_assignment WHERE case_id = 1307 AND worker_no = 'W21'") != 0) {
            wrong.add("W21 is still on case 1307");
        }
        int gone = number("SELECT count(*) FROM (SELECT * FROM before_assignment EXCEPT SELECT * FROM case_assignment) x "
                + "WHERE NOT (case_id = 1307 AND worker_no = 'W21')");
        if (gone > 0) {
            wrong.add("the DELETE removed " + gone + " more than the one mistaken assignment");
        }
        if (number("SELECT count(*) FROM (SELECT * FROM case_assignment EXCEPT SELECT * FROM before_assignment) x") > 1) {
            wrong.add("an assignment was added or changed that nobody asked for");
        }
        if (!wrong.isEmpty()) {
            left.add("Step 5: " + String.join("; ", wrong) + ".");
        }
    }

    // ---- step 6 ----

    static void question(boolean loaded) throws Exception {
        if (isBlank("question.sql")) {
            left.add("Step 6: question.sql has no query in it yet.");
            return;
        }
        // The answer is checked on the right rows, so a mistake in an earlier step is not counted twice here.
        fresh("sheet-1.sql");
        sql("UPDATE tax_case SET status = 'closed', closed_on = '2026-12-02' WHERE case_id = 1306");
        Run got = run("psql", "-X", "-q", "-d", DATABASE, "-v", "ON_ERROR_STOP=1", "--csv", "-f", "question.sql");
        if (got.exit != 0) {
            left.add("Step 6: question.sql stops: " + error(got.out));
            return;
        }
        String want = Files.readString(Path.of("expected", "question.csv"), StandardCharsets.UTF_8);
        if (!clean(got.out).equals(clean(want))) {
            left.add("Step 6: the rows of question.sql are not those of expected/question.csv. Run the diff, and compare "
                    + "the lines that start with < (yours) and > (expected).");
        }
    }

    // ---- the database ----

    static void connected() throws Exception {
        if (System.getenv("PGHOST") == null) {
            stop("this terminal does not know where the database is. In the exercise folder, run: source ../../connect.sh   "
                    + "Then run this check again.");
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

    /** An empty database again, then one supplied sheet in it. */
    static boolean fresh(String sheet) throws Exception {
        run("psql", "-X", "-q", "-d", DATABASE, "-c", "DROP SCHEMA public CASCADE", "-c", "CREATE SCHEMA public");
        return file(sheet).exit == 0;
    }

    static Run file(String name) throws Exception {
        return run("psql", "-X", "-q", "-d", DATABASE, "-v", "ON_ERROR_STOP=1", "-f", name);
    }

    static String sql(String sql) throws Exception {
        return run("psql", "-X", "-q", "-A", "-t", "-d", DATABASE, "-c", sql).out.strip();
    }

    static int number(String sql) throws Exception {
        String out = sql(sql);
        return out.matches("\\d+") ? Integer.parseInt(out) : -1;
    }

    static Run run(String... command) throws Exception {
        ProcessBuilder builder = new ProcessBuilder(command).redirectErrorStream(true);
        builder.environment().put("LC_ALL", "C.UTF-8");
        builder.environment().put("PGOPTIONS", "-c client_min_messages=warning -c lc_messages=C");
        builder.redirectInput(ProcessBuilder.Redirect.from(Path.of("/dev/null").toFile()));
        Process process = builder.start();
        String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        return new Run(process.waitFor(), out);
    }

    // ---- words ----

    static boolean isBlank(String name) throws IOException {
        String text = Files.readString(Path.of(name), StandardCharsets.UTF_8);
        return text.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("--[^\\n]*", "").isBlank();
    }

    static String clean(String text) {
        return text.replace("\r\n", "\n").strip();
    }

    static String error(String out) {
        for (String line : out.split("\\R")) {
            if (line.contains("ERROR:") || line.contains("error:")) {
                return line.strip();
            }
        }
        return first(out);
    }

    static String first(String out) {
        String text = out.strip();
        return text.isEmpty() ? "nothing" : text.split("\\R")[0];
    }

    static void stop(String message) {
        System.out.println("Not yet: " + message);
        System.exit(1);
    }
}
