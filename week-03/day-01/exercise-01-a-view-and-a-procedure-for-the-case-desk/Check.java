import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The exercise's check. In the exercise folder, run: java Check.java
 *
 * It reads your files and changes none of them. It runs case-money.sql and close-case.sql in a database of its own,
 * tries them on more cases than you did, and removes that database. It only reads your database closing. It prints
 * "Not yet: N left." and one line for each thing left, or a "Done:" line. You do not need to read this code.
 */
public class Check {

    static final String FOLDER = "week-03/day-01/exercise-01-a-view-and-a-procedure-for-the-case-desk";
    static final String DATABASE = "closing_check_" + ProcessHandle.current().pid();
    static final List<String> left = new ArrayList<>();

    static final String COLUMNS = "case_id,status,balance_due,payments,paid";

    static final List<String> LINES = List.of("1041,closed,0,0,0", "1042,open,1250,3,900", "1043,on hold,310.4,0,0",
            "1044,open,90,0,0", "1045,open,2400,1,300", "1046,open,75,1,25", "1047,closed,120,1,60",
            "1048,on hold,560,0,0", "1049,open,180,0,0", "1050,open,0,0,0", "1051,open,0,0,0", "1052,closed,0,0,0");

    static final List<String> LABELS = List.of("Case 1050, after the call", "Case 1042, after the call",
            "Case 1052, after the call", "Case 1099, after the call",
            "Where I would keep the closing rule, `database` or `service`, and why, in one line");

    record Run(int exit, String out) {}

    public static void main(String[] args) throws Exception {
        if (!Files.exists(Path.of("Check.java")) || !Files.exists(Path.of("rows.sql"))) {
            stop("run this check in the exercise folder, " + FOLDER + ", as: java Check.java");
        }
        connected();
        try {
            Run built = psql("-f", "schema.sql", "-f", "rows.sql");
            if (built.exit != 0) {
                left.add("Step 1: the supplied files do not run any more: " + first(built.out) + "."
                        + " Put the folder back with the reset in \"If you are stuck\".");
            } else {
                view();
                procedure();
            }
        } finally {
            run("dropdb", "--if-exists", DATABASE);
        }
        calls();
        place();
        if (!left.isEmpty()) {
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            System.exit(1);
        }
        System.out.println("Done: your view is right, and your procedure closes the right case and refuses the others.");
        System.out.println("This check cannot judge your reason. Bring it to \"Afterwards, together\".");
    }

    static void connected() throws Exception {
        if (System.getenv("PGHOST") == null) {
            stop("this terminal does not know where the database is. In the exercise folder, run: "
                    + "source ../../../week-02/connect.sh   Then run this check again.");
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

    // ---- part 1, the view ----

    static void view() throws Exception {
        String step = "Step 2: ";
        String text = read("case-money.sql");
        if (!has(code(text), "CREATE")) {
            left.add(step + "case-money.sql makes no view yet.");
            return;
        }
        if (!Pattern.compile("(?m)^\\s*--\\s*Rows I expect[^:\\n]*:[^\\d\\n]*\\d").matcher(text).find()) {
            left.add(step + "case-money.sql does not say how many rows you expect. Write the number after \"Rows I expect\".");
        }
        Run r = psql("-f", "case-money.sql");
        if (r.exit != 0) {
            left.add(step + "case-money.sql stops with an error: " + first(r.out));
            return;
        }
        String kind = psql("-A", "-t", "-c", "SELECT relkind FROM pg_class WHERE relname = 'case_money'").out.strip();
        if (!kind.equals("v")) {
            left.add(step + (kind.isEmpty() ? "case-money.sql makes no view called case_money."
                    : "case_money is not a view. It stores its rows, so it does not see the next payment."));
            return;
        }
        String problem = compare(LINES);
        if (problem != null) {
            left.add(step + "case_money " + problem);
            return;
        }
        Run more = psql(
                "-c", "INSERT INTO payment (case_id, paid_on, posted_on, amount) VALUES (1041, '2026-06-01', NULL, 40.00), "
                        + "(1041, '2026-06-02', '2026-06-04', 40.00), (1042, '2026-10-01', NULL, 0.50)",
                "-c", "INSERT INTO tax_case (return_id, issue, status, opened_on, balance_due) "
                        + "VALUES (5, 'math error', 'on hold', '2026-10-01', 12.00)");
        if (more.exit != 0) {
            left.add("The check could not add its own rows. Tell your trainer. It said: " + first(more.out));
            return;
        }
        List<String> wanted = new ArrayList<>(LINES);
        wanted.set(0, "1041,closed,0,2,80");
        wanted.set(1, "1042,open,1250,4,900.5");
        wanted.add("1053,on hold,12,0,0");
        problem = compare(wanted);
        if (problem != null) {
            left.add(step + "case_money is right on the supplied rows. After the check added payments and a case, it " + problem);
        }
    }

    /** What is wrong with the view's lines, or null when they are the wanted ones. */
    static String compare(List<String> wanted) throws Exception {
        Run r = psql("--csv", "-c", "SELECT * FROM case_money");
        if (r.exit != 0) {
            return "cannot be read: " + first(r.out);
        }
        List<String> got = new ArrayList<>(Arrays.asList(r.out.strip().split("\\R")));
        String header = got.remove(0);
        if (!header.equals(COLUMNS)) {
            return "has other columns than the desk asked for. It has: " + header + ". The desk's page has: " + COLUMNS + ".";
        }
        got.replaceAll(Check::plain);
        for (String line : wanted) {
            String id = line.split(",")[0];
            List<String> mine = got.stream().filter(l -> l.startsWith(id + ",")).toList();
            if (mine.isEmpty()) {
                return "has no line for case " + id + ". Which cases does the desk want to see?";
            }
            if (mine.size() > 1) {
                return "has " + mine.size() + " lines for case " + id + ". The desk wants one.";
            }
            String[] a = line.split(",", -1);
            String[] b = mine.get(0).split(",", -1);
            for (int i = 0; i < a.length; i++) {
                if (!a[i].equals(b[i])) {
                    return "is not right for case " + id + ", in the column " + COLUMNS.split(",")[i]
                            + (b[i].isEmpty() ? ": it is empty." : ".") + " Read the desk's words for that column again.";
                }
            }
        }
        return got.size() == wanted.size() ? null : "has more lines than the desk has cases.";
    }

    static String plain(String line) {
        String[] parts = line.split(",", -1);
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].matches("-?\\d+(\\.\\d+)?")) {
                parts[i] = new BigDecimal(parts[i]).stripTrailingZeros().toPlainString();
            }
        }
        return String.join(",", parts);
    }

    // ---- part 2, the procedure ----

    static final String TABLE = "SELECT case_id, return_id, issue, status, opened_on, closed_on, balance_due, referred_from "
            + "FROM tax_case ORDER BY case_id";

    static void procedure() throws Exception {
        String step = "Step 3: ";
        if (!has(code(read("close-case.sql")), "CREATE")) {
            left.add(step + "close-case.sql makes no procedure yet.");
            return;
        }
        Run r = psql("-f", "close-case.sql");
        if (r.exit != 0) {
            left.add(step + "close-case.sql stops with an error: " + first(r.out));
            return;
        }
        String kind = psql("-A", "-t", "-c", "SELECT prokind FROM pg_proc WHERE proname = 'close_case'").out.strip();
        if (!kind.equals("p")) {
            left.add(step + (kind.isEmpty() ? "close-case.sql makes no procedure called close_case."
                    : "close_case is not one procedure. Make it with CREATE PROCEDURE, once."));
            return;
        }
        Run ready = psql("-c", "UPDATE tax_case SET balance_due = 0 WHERE case_id = 1043",
                "-c", "UPDATE tax_case SET balance_due = 0.01 WHERE case_id = 1044",
                "-c", "UPDATE tax_case SET balance_due = 0 WHERE case_id = 1049");
        if (ready.exit != 0) {
            left.add("The check could not change its own rows. Tell your trainer. It said: " + first(ready.out));
            return;
        }
        String problem = closes(1050, "2026-12-01");
        if (problem == null) problem = refuses(1042, "is open and owes money. ");
        if (problem == null) problem = refuses(1044, "is open and owes one cent, in the check's own rows. ");
        if (problem == null) problem = refuses(1052, "was closed before. ");
        if (problem == null) problem = refuses(1043, "is on hold and owes nothing, in the check's own rows. ");
        if (problem == null) problem = refuses(1099, "does not exist. ");
        if (problem == null) problem = closes(1051, "2027-02-03");
        if (problem == null) problem = closes(1049, "2027-02-04");
        if (problem != null) {
            left.add(step + problem);
        }
    }

    static String closes(int id, String day) throws Exception {
        String what = "case " + id + " is open and owes nothing, so it can be closed. ";
        List<String> before = table();
        Run r = call(id, day);
        if (r.exit != 0) {
            return what + "The call stopped with: " + first(r.out);
        }
        List<String> after = table();
        List<String> wanted = new ArrayList<>(before);
        wanted.replaceAll(l -> l.startsWith(id + ",") ? closed(l, day) : l);
        if (after.equals(wanted)) {
            return null;
        }
        if (after.equals(before)) {
            return what + "The call ended with no error, and the case is not closed.";
        }
        for (int i = 0; i < before.size() && before.size() == after.size(); i++) {
            if (!before.get(i).startsWith(id + ",") && !before.get(i).equals(after.get(i))) {
                return "closing case " + id + " also changed case " + before.get(i).split(",")[0] + ".";
            }
        }
        return what + "After the call, its row is not what the desk asked for. "
                + "Look at its status, its closing date and what it owes.";
    }

    static String closed(String line, String day) {
        String[] p = line.split(",", -1);
        p[3] = "closed";
        p[5] = day;
        return String.join(",", p);
    }

    static String refuses(int id, String why) throws Exception {
        String what = "case " + id + " " + why;
        List<String> before = table();
        Run r = call(id, "2027-01-25");
        if (!table().equals(before)) {
            return what + "The call changed the table, and the desk's page says it must not.";
        }
        if (r.exit == 0) {
            return what + "The call changed nothing, and it ended with no error. Who would know that the case is not closed?";
        }
        String error = first(r.out);
        if (error.contains("violates")) {
            return what + "A rule of the table stopped the call, and not your procedure: " + error;
        }
        if (!error.contains(String.valueOf(id))) {
            return what + "The call was refused, and the message does not name the case number: " + error;
        }
        if (id != 1099 && Pattern.compile("(?i)(case " + id + " (does not exist|(was |is )?not found)|(there is )?no( such)? case:? " + id + ")\\.?$").matcher(error).find()) {
            return what + "The call was refused, and the message is not true. The desk has this case: " + error;
        }
        return null;
    }

    static Run call(int id, String day) throws Exception {
        return psql("-c", "CALL close_case(" + id + ", '" + day + "')");
    }

    static List<String> table() throws Exception {
        return Arrays.asList(psql("--csv", "-t", "-c", TABLE).out.strip().split("\\R"));
    }

    // ---- notes.md ----

    static void calls() throws Exception {
        String none = ".*\\b(none|null|empty|blank|no (closing )?date)\\b.*";
        String[][] wanted = {
            {LABELS.get(0), ".*\\bclosed\\b.*", ".*2027-01-25.*"},
            {LABELS.get(1), ".*\\bopen\\b.*", none},
            {LABELS.get(2), ".*\\bclosed\\b.*", ".*2026-09-30.*"},
            {LABELS.get(3), ".*\\b(no|0|zero) rows?\\b.*", ".*"},
        };
        List<String> blank = new ArrayList<>();
        List<String> other = new ArrayList<>();
        for (String[] w : wanted) {
            String id = w[0].substring(5, 9);
            String text = note(w[0]).toLowerCase(Locale.ROOT).replaceAll("[\\s`*]+", " ").strip();
            if (text.isEmpty()) {
                blank.add(id);
            } else if (!text.matches(w[1]) || !text.matches(w[2])) {
                other.add(id);
            }
        }
        if (!blank.isEmpty()) {
            left.add("Step 4, notes.md: write what you saw after the call for case " + String.join(", ", blank) + ".");
        }
        if (!other.isEmpty()) {
            left.add("Step 4, notes.md: for case " + String.join(", ", other) + ", the status or the date is missing, wrong, or not "
                    + "written as the table shows it after a right call (closed and 2027-01-25, open and none, or no row). If that is what you saw, correct "
                    + "close-case.sql if it is wrong, build the database again as step 4 says, and make the calls again.");
        }
        if (blank.isEmpty() && other.isEmpty() && left.stream().noneMatch(l -> l.startsWith("Step 3"))) {
            Run mine = run("psql", "-X", "-q", "-A", "-t", "-d", "closing", "-c", "SELECT case_id || ' ' || status || ' ' || "
                    + "COALESCE(closed_on::text, 'none') FROM tax_case WHERE case_id IN (1042, 1050, 1052) ORDER BY case_id");
            if (mine.exit != 0) {
                left.add("Step 4: the check cannot read your database closing. Build it again as step 4 says, and make the four calls.");
            } else if (!mine.out.strip().replaceAll("\\s*\\R\\s*", "; ").equals("1042 open none; 1050 closed 2027-01-25; 1052 closed 2026-09-30")) {
                left.add("Step 4: in your database closing, the cases 1042, 1050 and 1052 are not as a right procedure leaves "
                        + "them. Build the database again as step 4 says, and make the four calls.");
            }
        }
    }

    static void place() throws IOException {
        String text = note(LABELS.get(4)).toLowerCase(Locale.ROOT);
        String step = "Step 5, notes.md: ";
        if (text.isBlank()) {
            left.add(step + "say where you would keep the closing rule, and why.");
        } else if (!Pattern.compile("\\b(database|service)\\b").matcher(text).find()) {
            left.add(step + "write one of the two words, database or service, and your reason.");
        } else if (text.replaceAll("[^a-z ]", " ").strip().split("\\s+").length < 6) {
            left.add(step + "you named the place. Give your reason too, in one line.");
        }
    }

    /** The text after a label of notes.md, on its line or under it, up to the next label. */
    static String note(String label) throws IOException {
        String text = read("notes.md");
        int from = text.indexOf(label);
        if (from < 0) {
            return "";
        }
        int to = text.length();
        for (String next : LABELS) {
            int at = text.indexOf(next);
            if (at > from && at < to) {
                to = at;
            }
        }
        return text.substring(from + label.length(), to).replaceFirst("^\\s*:", "").strip();
    }

    // ---- helpers ----

    static String read(String file) throws IOException {
        Path p = Path.of(file);
        return Files.exists(p) ? new String(Files.readAllBytes(p), StandardCharsets.UTF_8).replace("\r\n", "\n") : "";
    }

    static String code(String sql) {
        return sql.replaceAll("(?s)/\\*.*?\\*/", " ").replaceAll("--[^\\n]*", "");
    }

    static boolean has(String sql, String word) {
        return Pattern.compile("(?i)\\b" + word + "\\b").matcher(sql).find();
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

    static Run psql(String... args) throws Exception {
        List<String> all = new ArrayList<>(List.of("psql", "-X", "-q", "-v", "ON_ERROR_STOP=1", "-d", DATABASE));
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
