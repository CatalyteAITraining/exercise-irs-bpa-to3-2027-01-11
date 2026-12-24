import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The exercise's check. In the folder work, run: java ../Check.java
 *
 * It reads your files and your repository, and changes neither. It builds your schema.sql in a database of
 * its own, adds the good rows, tries changes of its own that break the requirement, and removes that database.
 * Your database casework is not touched. It prints "Not yet: N left." and one line for each thing left, or a
 * "Done:" line. You do not need to read this code.
 */
public class Check {

    static final String FOLDER = "exercise-02-tables-that-refuse-a-bad-row";
    static final String DATABASE = "casework_check_" + ProcessHandle.current().pid();
    static final List<String> TABLES = List.of("tax_case", "payment", "case_worker", "case_assignment",
            "examination_selection");
    static final List<String> left = new ArrayList<>();
    static Path work;

    record Run(int exit, String out) {}

    /** A change, what it should meet, and the words that tell the learner which sentence it breaks. */
    record Probe(String table, String state, String sql, String says) {}

    public static void main(String[] args) throws Exception {
        Path here = Path.of("").toAbsolutePath();
        Path exercise = Files.exists(here.resolve("Check.java")) ? here : here.getParent();
        if (exercise == null || !Files.exists(exercise.resolve("Check.java")) || !Files.isDirectory(exercise.resolve("start"))) {
            System.out.println("Not yet: run this check in the folder work of the exercise, week-02/day-02/" + FOLDER
                    + "/work, as: java ../Check.java");
            System.exit(1);
        }
        work = exercise.resolve("work");
        if (!Files.exists(work.resolve("schema.sql"))) {
            System.out.println("Not yet: 6 left.");
            System.out.println("- Step 1: there is no folder work with a schema.sql in it. Run python3 start.py in the exercise folder.");
            System.out.println("- Step 2: relationships.md.");
            System.out.println("- Steps 3 and 4: the tables in schema.sql.");
            System.out.println("- Step 5: the good rows.");
            System.out.println("- Step 6: refusals.md.");
            System.out.println("- Step 7: your commit on a branch.");
            System.exit(1);
        }
        relationships();
        connected();
        boolean built;
        try {
            built = schema();
        } finally {
            run("dropdb", "--if-exists", DATABASE);
        }
        committed();
        if (!left.isEmpty()) {
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            System.exit(1);
        }
        System.out.println("Done: your tables accept the good rows, refuse every bad change this check knows, and are "
                + "committed on your branch.");
        if (!stretch.isEmpty()) {
            stretch.forEach(line -> System.out.println("Finished early: " + line));
        } else {
            System.out.println(early ? "Finished early: tax_case also keeps referred_from, and refuses a case that does not exist."
                    : "The \"Finished early?\" column, referred_from, is not there. It is optional.");
        }
    }

    /** The "Finished early?" column: whether it is there, and what is left in it. It never counts against Done. */
    static boolean early;
    static final List<String> stretch = new ArrayList<>();

    static void connected() throws Exception {
        if (System.getenv("PGHOST") == null) {
            stop("this terminal does not know where the database is. In work, run: source ../../../connect.sh   Then "
                    + "run this check again.");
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

    static void stop(String message) {
        System.out.println("Not yet: " + message);
        System.exit(1);
    }

    // ---- step 2 ----

    static void relationships() throws IOException {
        Path file = work.resolve("relationships.md");
        if (!Files.exists(file)) {
            left.add("Step 2: relationships.md is gone. Get it back in work: git restore relationships.md");
            return;
        }
        record Row(String a, String b, String kind, String sentence) {}
        List<Row> rows = new ArrayList<>();
        for (String line : Files.readString(file, StandardCharsets.UTF_8).split("\\R")) {
            if (!line.strip().startsWith("|")) {
                continue;
            }
            String[] cells = Arrays.stream(line.strip().replaceAll("^\\||\\|$", "").split("\\|", -1))
                    .map(c -> c.replaceAll("[`*]", "").strip().toLowerCase(Locale.ROOT)).toArray(String[]::new);
            if (cells.length < 4 || cells[0].startsWith("first table") || cells[0].matches(":?-+:?") || cells[0].isEmpty()) {
                continue;
            }
            rows.add(new Row(cells[0], cells[1], cells[2].replaceAll("\\s+", "-"), cells[3].replaceAll("\\D+", " ").strip()));
        }
        String[][] wanted = {
                {"tax_return", "tax_case", "one-to-many", "2"}, {"tax_case", "payment", "one-to-many", "6"},
                {"tax_case", "case_worker", "many-to-many", "8"}, {"tax_return", "examination_selection", "one-to-one", "9"}};
        List<String> problems = new ArrayList<>();
        Set<Row> used = new LinkedHashSet<>();
        int missing = 0;
        for (String[] w : wanted) {
            Row found = null;
            for (Row r : rows) {
                if (Set.of(w[0], w[1]).equals(new LinkedHashSet<>(List.of(r.a, r.b)))) {
                    found = r;
                }
            }
            if (found == null) {
                missing++;
                continue;
            }
            used.add(found);
            String pair = found.a + " and " + found.b;
            if (!found.kind.equals(w[2])) {
                problems.add(pair + ": the kind is \"" + found.kind + "\". Read its sentence from both ends.");
            } else if (w[2].equals("one-to-many") && !found.a.equals(w[0])) {
                problems.add(pair + ": put the \"one\" table first.");
            } else if (!found.sentence.equals(w[3])) {
                problems.add(pair + ": sentence " + (found.sentence.isEmpty() ? "is blank" : found.sentence
                        + " does not state this relationship") + ".");
            }
        }
        boolean refers = Files.readString(work.resolve("schema.sql"), StandardCharsets.UTF_8).contains("referred_from");
        for (Row r : rows) {
            if (refers && r.a.equals("tax_case") && r.b.equals("tax_case")) {
                // From "Finished early?": the requirement has no sentence for it, so its sentence is not read.
                if (!r.kind.equals("one-to-many")) {
                    stretch.add("in relationships.md, tax_case and tax_case: the kind is \"" + r.kind + "\". Read it from both ends: "
                            + "the case referred from, and the cases that came from it.");
                }
                continue;
            }
            boolean given = r.a.equals("taxpayer") && r.b.equals("tax_return");
            if (!given && !used.contains(r)) {
                String problem = r.a.equals("case_assignment") || r.b.equals("case_assignment")
                        ? "a row names case_assignment. Name the two things it links."
                        : "no sentence states a relationship between " + r.a + " and " + r.b + ".";
                if (!problems.contains(problem)) {
                    problems.add(problem);
                }
            }
        }
        if (missing > 0) {
            problems.add(0, missing + " of the 4 relationships " + (missing == 1 ? "is" : "are") + " not there yet.");
        }
        if (!problems.isEmpty()) {
            left.add("Step 2, relationships.md: " + String.join(" Also, ", problems));
        }
    }

    // ---- steps 3 to 6 ----

    static boolean schema() throws Exception {
        Run built = psql("-v", "ON_ERROR_STOP=1", "-f", "schema.sql");
        if (built.exit != 0) {
            left.add("Steps 3 and 4: schema.sql stops with an error: " + first(built.out));
            left.add("Step 5: the good rows wait for the tables.");
            left.add("Step 6: refusals.md waits for the tables.");
            return false;
        }
        List<String> missing = new ArrayList<>();
        for (String table : TABLES) {
            if (value("select count(*) from pg_class where relname='" + table + "' and relkind='r'").equals("0")) {
                missing.add(table);
            }
        }
        if (!missing.isEmpty()) {
            left.add("Steps 3 and 4: schema.sql does not make these tables yet: " + String.join(", ", missing) + ".");
            left.add("Step 5: the good rows wait for the tables.");
            left.add("Step 6: refusals.md waits for the tables.");
            return false;
        }
        referredFrom();
        names();
        keys();
        types();
        Run good = psql("-v", "ON_ERROR_STOP=1", "-f", "good-rows.sql");
        if (good.exit != 0) {
            left.add("Step 5: a good row is refused, so a rule is too strict, or a column has another name. " + first(good.out));
            left.add("Step 6: refusals.md waits for the good rows.");
            return false;
        }
        probes();
        refusals();
        return true;
    }

    /** Reads the "Finished early?" column, then takes it out of the check's own database, so that it cannot undo Done. */
    static void referredFrom() throws Exception {
        String column = "attrelid = 'tax_case'::regclass and attname = 'referred_from' and not attisdropped";
        if (value("select count(*) from pg_attribute where " + column).equals("0")) {
            return;
        }
        early = true;
        String rule = value("select coalesce(min(conname), '') from pg_constraint where contype = 'f' and conrelid = "
                + "'tax_case'::regclass and confrelid = 'tax_case'::regclass and conkey = array(select attnum from "
                + "pg_attribute where " + column + ") and confkey = array(select attnum from pg_attribute where "
                + "attrelid = 'tax_case'::regclass and attname = 'case_id')");
        if (rule.isEmpty()) {
            stretch.add("referred_from should accept case 1042 and refuse case 9042, which does not exist.");
        } else if (rule.matches(".*_fkey[0-9]*")) {
            stretch.add("referred_from works, but its rule has the name PostgreSQL gives, " + rule + ". Write CONSTRAINT "
                    + "and a name that says the rule.");
        }
        if (value("select attnotnull from pg_attribute where " + column).equals("t")) {
            stretch.add("referred_from must have a value on every row, and the good rows have none. Which case would a "
                    + "case that came from no other case name?");
        }
        psql("-c", "ALTER TABLE tax_case DROP COLUMN referred_from CASCADE");
    }

    static void names() throws Exception {
        String made = value("select coalesce(string_agg(conname, ', ' order by conname), '') from pg_constraint c join "
                + "pg_class t on t.oid = c.conrelid where contype in ('p','u','f','c') and t.relname in ('"
                + String.join("','", TABLES) + "') and conname ~ '_(pkey|key|fkey|check)[0-9]*$'");
        if (!made.isEmpty()) {
            left.add("Steps 3 and 4: these rules have the names PostgreSQL gives when you give none, or names like them: "
                    + made + ". Write CONSTRAINT and a name that says the rule.");
        }
    }

    /** Every table has a primary key; a case's and a payment's is its generated number. */
    static void keys() throws Exception {
        List<String> wrong = new ArrayList<>();
        for (String table : TABLES) {
            String key = value("select coalesce(string_agg(a.attname, ', ' order by a.attnum), '') from pg_constraint c "
                    + "join pg_attribute a on a.attrelid = c.conrelid and a.attnum = any(c.conkey) where c.contype = 'p' "
                    + "and c.conrelid = '" + table + "'::regclass");
            String wanted = table.equals("tax_case") ? "case_id" : table.equals("payment") ? "payment_id" : key;
            if (key.isEmpty()) {
                wrong.add(table + " has no primary key");
            } else if (!key.equals(wanted)) {
                wrong.add("the primary key of " + table + " is " + key + ", not its generated key, " + wanted);
            }
        }
        if (!wrong.isEmpty()) {
            left.add("Steps 3 and 4, keys: " + String.join("; ", wrong) + ".");
        }
    }

    static void types() throws Exception {
        String[][] wanted = {{"tax_case", "balance_due", "numeric(12,2)"}, {"payment", "amount", "numeric(12,2)"},
                {"tax_case", "opened_on", "date"}, {"tax_case", "closed_on", "date"}, {"payment", "paid_on", "date"},
                {"payment", "posted_on", "date"}, {"case_assignment", "assigned_on", "date"},
                {"examination_selection", "selected_on", "date"}};
        List<String> wrong = new ArrayList<>();
        for (String[] w : wanted) {
            String type = value("select format_type(atttypid, atttypmod) from pg_attribute where attrelid = '" + w[0]
                    + "'::regclass and attname = '" + w[1] + "' and not attisdropped");
            if (type.isEmpty()) {
                wrong.add(w[0] + " has no column " + w[1]);
            } else if (!type.equals(w[2])) {
                wrong.add(w[0] + "." + w[1] + " is " + type + ", not " + w[2]);
            }
        }
        if (!wrong.isEmpty()) {
            left.add("Steps 3 and 4, types: " + String.join("; ", wrong) + ".");
        }
    }

    static String tc(String values) {
        return "INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due) VALUES (" + values + ")";
    }

    static String pay(String values) {
        return "INSERT INTO payment (case_id, paid_on, posted_on, amount) VALUES (" + values + ")";
    }

    static String assign(String values) {
        return "INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) VALUES (" + values + ")";
    }

    static String select(String values) {
        return "INSERT INTO examination_selection (return_id, selected_on, reason) VALUES (" + values + ")";
    }

    static String worker(String values) {
        return "INSERT INTO case_worker (worker_no, worker_name, office) VALUES (" + values + ")";
    }

    static void probes() throws Exception {
        String unique = "23505";
        String blank = "23502";
        String check = "23514";
        String link = "23503";
        List<Probe> probes = List.of(
                new Probe("tax_case", unique, tc("1,'income mismatch','open','2026-10-01',NULL,5.00"), "sentence 3: a second case for the same return and issue"),
                new Probe("tax_case", "", tc("3,'income mismatch','open','2026-10-01',NULL,5.00"), "sentence 3: the same issue on another return"),
                new Probe("tax_case", "", tc("3,'late filing','closed','2026-10-01','2026-10-02',0.00"), "sentence 5: a closed case with its closing date"),
                new Probe("tax_case", check, tc("3,'late filing','closed','2026-10-01',NULL,0.00"), "sentence 5: a closed case with an empty closing date"),
                new Probe("tax_case", check, tc("3,'late filing','open','2026-10-01','2026-10-02',0.00"), "sentence 5: an open case with a closing date"),
                new Probe("tax_case", check, tc("3,'late filing','on hold','2026-10-01','2026-10-02',0.00"), "sentence 5: a case on hold with a closing date"),
                new Probe("tax_case", check, tc("3,'late filing','waiting','2026-10-01',NULL,0.00"), "sentence 4: a status that is not one of the three"),
                new Probe("tax_case", blank, tc("3,'late filing',NULL,'2026-10-01',NULL,0.00"), "sentence 11: a case with no status"),
                new Probe("tax_case", blank, tc("3,'late filing',NULL,'2026-10-01','2026-10-02',0.00"), "sentence 11: a case with a closing date and no status"),
                new Probe("tax_case", blank, tc("NULL,'late filing','open','2026-10-01',NULL,0.00"), "sentence 2: a case about no return"),
                new Probe("tax_case", blank, tc("3,NULL,'open','2026-10-01',NULL,0.00"), "sentence 11: a case with no issue"),
                new Probe("tax_case", blank, tc("3,'late filing','open',NULL,NULL,0.00"), "sentence 11: a case with no opening date"),
                new Probe("tax_case", blank, tc("3,'late filing','open','2026-10-01',NULL,NULL"), "sentence 11: a case with no balance due"),
                new Probe("tax_case", link, tc("99,'late filing','open','2026-10-01',NULL,0.00"), "sentence 2: a case about a return that does not exist"),
                new Probe("tax_case", link, "DELETE FROM tax_return WHERE return_id = 2", "sentence 10: the removal of a return that has cases"),
                new Probe("tax_return", "", "DELETE FROM tax_return WHERE return_id = 3", "sentence 10: the removal of a return that has no case"),
                new Probe("payment", "", pay("1042,'2026-07-01','2026-07-03',400.00"), "sentence 6: a second payment of the same amount on the same day"),
                new Probe("payment", link, pay("9042,'2026-10-01',NULL,5.00"), "sentence 6: a payment on a case that does not exist"),
                new Probe("payment", blank, pay("NULL,'2026-10-01',NULL,5.00"), "sentence 6: a payment on no case"),
                new Probe("payment", check, pay("1042,'2026-10-01',NULL,0.00"), "sentence 7: a payment of 0.00"),
                new Probe("payment", check, pay("1042,'2026-10-01',NULL,-5.00"), "sentence 7: a payment below zero"),
                new Probe("payment", blank, pay("1042,'2026-10-01',NULL,NULL"), "sentence 11: a payment with no amount"),
                new Probe("payment", blank, pay("1042,NULL,NULL,5.00"), "sentence 11: a payment with no date"),
                new Probe("case_worker", unique, worker("'W07','Another Name','Akron'"), "requirement.md, The names to use: two workers with one number"),
                new Probe("case_worker", blank, worker("'W30',NULL,'Akron'"), "sentence 11: a worker with no name"),
                new Probe("case_worker", blank, worker("'W30','Another Name',NULL"), "sentence 11: a worker with no office"),
                new Probe("case_assignment", "", assign("1041,'W07','2026-10-01','lead'"), "sentence 8: a worker on one more case"),
                new Probe("case_assignment", unique, assign("1042,'W12','2026-10-01','lead'"), "sentence 8: a worker assigned to the same case twice"),
                new Probe("case_assignment", link, assign("9042,'W07','2026-10-01','lead'"), "sentence 8: an assignment to a case that does not exist"),
                new Probe("case_assignment", link, assign("1041,'W99','2026-10-01','lead'"), "sentence 8: an assignment of a worker who does not exist"),
                new Probe("case_assignment", blank, assign("1041,'W07',NULL,'lead'"), "sentence 11: an assignment with no date"),
                new Probe("case_assignment", blank, assign("1041,'W07','2026-10-01',NULL"), "sentence 11: an assignment with no role"),
                new Probe("examination_selection", "", select("2,'2026-10-01','random sample'"), "sentence 9: a selection of another return"),
                new Probe("examination_selection", unique, select("1,'2026-10-01','random sample'"), "sentence 9: a return selected twice"),
                new Probe("examination_selection", link, select("99,'2026-10-01','random sample'"), "sentence 9: a selection of a return that does not exist"),
                new Probe("examination_selection", blank, select("2,NULL,'random sample'"), "sentence 11: a selection with no date"),
                new Probe("examination_selection", blank, select("2,'2026-10-01',NULL"), "sentence 11: a selection with no reason"));
        for (String table : TABLES) {
            List<String> wrong = new ArrayList<>();
            for (Probe p : probes) {
                if (!p.table.equals(table) && !(table.equals("tax_case") && p.table.equals("tax_return"))) {
                    continue;
                }
                Run r = psql("-v", "VERBOSITY=verbose", "-c", "BEGIN", "-c", p.sql, "-c", "ROLLBACK");
                Matcher m = Pattern.compile("ERROR:\\s+(\\w{5}):").matcher(r.out);
                String got = m.find() ? m.group(1) : "";
                if (got.equals(p.state) || (p.state.equals(link) && got.equals("23001"))) {
                    continue;
                }
                // An empty column in a primary key, or a check that asks IS NOT NULL, refuses an empty value too.
                if (p.state.equals(blank) && got.equals(check)) {
                    continue;
                }
                wrong.add(p.state.isEmpty() ? p.says + " should be accepted, and is refused"
                        : got.isEmpty() ? p.says + " is accepted" : p.says + " is refused, but not by the rule for it");
            }
            if (!wrong.isEmpty()) {
                left.add("Steps 3 and 4, " + table + ": " + String.join("; ", wrong) + ".");
            }
        }
    }

    static void refusals() throws Exception {
        Path file = work.resolve("refusals.md");
        if (!Files.exists(file)) {
            left.add("Step 6: refusals.md is gone. Get it back in work: git restore refusals.md");
            return;
        }
        String text = Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n");
        String[] sentences = {"3", "5", "6", "10"};
        List<String> problems = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            Matcher part = Pattern.compile("(?ms)^## Change " + i + "\\s*$(.*?)(?=^## |\\z)").matcher(text);
            String body = part.find() ? part.group(1) : "";
            Matcher s = Pattern.compile("(?m)^\\W*Sentence:\\W*(\\d*)").matcher(body);
            String sentence = s.find() ? s.group(1) : "";
            Matcher e = Pattern.compile("(?s)Rule:(.*)").matcher(body);
            String rule = e.find() ? flat(e.group(1)) : "";
            if (sentence.isEmpty() && rule.isEmpty()) {
                problems.add("change " + i + " is not filled in");
                continue;
            }
            if (!sentence.equals(sentences[i - 1])) {
                problems.add("change " + i + ": " + (sentence.isEmpty() ? "the sentence is blank" : "it does not break sentence " + sentence));
            }
            Run r = psql("-c", "BEGIN", "-f", "changes/change-" + i + ".sql", "-c", "ROLLBACK");
            Matcher m = Pattern.compile("ERROR:[^\\n]* constraint \"([^\"]+)\"").matcher(r.out);
            boolean refused = r.out.contains("ERROR:");
            if (!refused) {
                problems.add("change " + i + " is accepted by your tables, so no rule refuses it yet");
            } else if (!m.find()) {
                problems.add("change " + i + " is refused, but not by a rule with a name: " + first(r.out));
            } else if (rule.isEmpty()) {
                problems.add("change " + i + ": the rule is blank");
            } else if (!Pattern.compile("(?<!\\w)" + Pattern.quote(m.group(1)) + "(?!\\w)").matcher(rule).find()) {
                problems.add("change " + i + ": your tables name another rule now. Run it again, and read the name in the line that holds ERROR:");
            }
        }
        if (!problems.isEmpty()) {
            left.add("Step 6, refusals.md: " + String.join("; ", problems) + ".");
        }
    }

    // ---- step 7 ----

    static void committed() throws Exception {
        Run top = run("git", "rev-parse", "--show-toplevel");
        if (top.exit != 0 || !Path.of(top.out.strip()).toRealPath().equals(work.toRealPath())) {
            left.add("Step 7: work is not a Git repository any more. Run the reset in \"If you are stuck\".");
            return;
        }
        String branch = run("git", "branch", "--show-current").out.strip();
        if (branch.isEmpty() || branch.equals("main")) {
            left.add("Step 7: you are on " + (branch.isEmpty() ? "no branch" : "main") + ". Make your branch: git switch -c case-tables");
            return;
        }
        if (run("git", "diff", "--quiet", "main", "HEAD", "--", "schema.sql").exit == 0) {
            left.add("Step 7: no commit on " + branch + " holds your schema.sql yet.");
            return;
        }
        String dirty = run("git", "status", "--porcelain").out.strip();
        if (!dirty.isEmpty()) {
            left.add("Step 7: not everything is committed: " + dirty.replaceAll("\\R", ", ") + ". Use git add and git commit.");
            return;
        }
        if (run("git", "diff", "--quiet", "main", "HEAD", "--", "requirement.md", "good-rows.sql", "changes", "more-changes").exit != 0) {
            left.add("Step 7: a supplied file was changed. Get it back: git restore --source=main requirement.md good-rows.sql changes more-changes   Then commit.");
        }
    }

    // ---- running things ----

    static Run psql(String... args) throws Exception {
        List<String> command = new ArrayList<>(List.of("psql", "-X", "-q", "-d", DATABASE));
        command.addAll(List.of(args));
        return run(command.toArray(String[]::new));
    }

    static String value(String sql) throws Exception {
        return psql("-A", "-t", "-c", sql).out.strip();
    }

    static Run run(String... command) throws Exception {
        ProcessBuilder builder = new ProcessBuilder(command).directory(work.toFile()).redirectErrorStream(true);
        builder.environment().put("PGCONNECT_TIMEOUT", "10");
        builder.environment().put("LC_ALL", "C.UTF-8");
        builder.redirectInput(ProcessBuilder.Redirect.from(Path.of("/dev/null").toFile()));
        Process process = builder.start();
        String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        return new Run(process.waitFor(), out);
    }

    static String first(String out) {
        for (String line : out.split("\\R")) {
            if (line.contains("ERROR") || line.contains("error") || line.contains("FATAL")) {
                return line.strip();
            }
        }
        return out.strip().split("\\R")[0];
    }

    static String flat(String text) {
        return text.replaceAll("[`>]", "").replaceAll("\\s+", " ").strip();
    }
}
