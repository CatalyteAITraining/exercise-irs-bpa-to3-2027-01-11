import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * The exercise's check. Run it in the exercise folder: java Check.java
 *
 * It copies your project to a temporary folder, and lets your service build a database of its own, casedesk_check, so
 * your files, your running service and the database casedesk are not touched. It offers your table good and bad rows,
 * sends requests to your service on a free port, and looks in the tables. It prints "Not yet: N left." and one line
 * for each thing left, or a "Done:" line. You do not need to read this code.
 */
public class Check {

    static final String FOLDER = "week-03/day-03/exercise-02-both-saves-or-neither";
    static final String DB = "casedesk_check";
    static final String TABLE = "late_payment_penalty";
    static final List<String> left = new ArrayList<>();
    static Path copy;

    record Run(int exit, String out) {}

    record Answer(int status, String body) {}

    public static void main(String[] args) throws Exception {
        Path here = Path.of("").toAbsolutePath();
        if (!Files.exists(here.resolve("desk-page.md")) || !Files.exists(here.resolve("pom.xml"))) {
            System.out.println("Not yet: run this check in the exercise folder, " + FOLDER + ", as: java Check.java");
            System.exit(1);
        }
        copy = Files.createTempDirectory("penalties-check-");
        try {
            for (String name : List.of("src", "pom.xml", "mvnw", ".mvn", "decisions.md")) {
                if (Files.exists(here.resolve(name))) {
                    copyTree(here.resolve(name), copy.resolve(name));
                }
            }
            database();
            released();
            build();
            if (!start()) {
                left.add("Steps 2 and 3: from an empty database, the service does not start: " + why());
            } else if (table()) {
                saves();
            } else {
                left.add("Steps 3 to 5: not checked yet. They need the table of step 2 first.");
            }
            decisions();
        } catch (Stop stop) {
            System.exit(1);
        } finally {
            stop();
            run("psql", "-d", "postgres", "-X", "-q", "-c", "DROP DATABASE IF EXISTS " + DB);
            remove(copy);
        }
        if (!left.isEmpty()) {
            left.sort(Comparator.naturalOrder());
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            System.exit(1);
        }
        System.out.println("Done: the service builds its tables, and a penalty and its note are both kept, or neither.");
    }

    // ---- step 1 ----

    static void released() throws Exception {
        String[][] files = {{"V1__case_desk_tables.sql", "933c0ec9764eee7d30e0c32878f56468012bb162b7ea13c05947858ced750c6f"}, {"V2__case_desk_rows.sql", "56fe9ad92573086367ac3d509cb609d7e56155c735ea217b5de61d1475d76852"}};
        for (String[] f : files) {
            Path file = copy.resolve("src/main/resources/db/migration/" + f[0]);
            String text = Files.exists(file) ? Files.readString(file).replace("\r", "") : "";
            byte[] sum = java.security.MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            if (!java.util.HexFormat.of().formatHex(sum).equals(f[1])) {
                left.add("Step 1: " + f[0] + " is not as supplied. It is released, so put it back with git restore, and write the next number.");
            }
        }
    }

    // ---- step 2 ----

    static final String COLUMNS = "case_id, unpaid_tax, due_on, paid_on, months, amount";

    static Run offer(String... rows) throws Exception {
        StringBuilder text = new StringBuilder("BEGIN;");
        for (String row : rows) {
            text.append(" INSERT INTO " + TABLE + " (" + COLUMNS + ") VALUES (" + row + ");");
        }
        return sql(text + " ROLLBACK;");
    }

    static String error(Run run) {
        Matcher m = Pattern.compile("ERROR: +([^\\n]*)").matcher(run.out);
        return m.find() ? m.group(1) : run.out.strip();
    }

    static boolean table() throws Exception {
        if (!value("SELECT COUNT(*) FROM information_schema.tables WHERE table_name = '" + TABLE + "'").equals("1")) {
            left.add("Step 2: there is no table " + TABLE + " after the service has started. Look at the name of your V3 file, and at the table's name.");
            return false;
        }
        String good = "1042, 500.00, '2026-04-15', '2026-05-01', 1, 2.50";
        Run ok = offer(good, "1050, 1480.00, '2026-04-15', '2026-07-02', 3, 22.20");
        if (ok.exit != 0) {
            left.add("Step 2: the table refuses a good row: " + error(ok));
            return false;
        }
        String[][] bad = {
            {"a second penalty on one case", good, "1042, 900.00, '2026-04-15', '2026-06-01', 2, 9.00"},
            {"a penalty on case 9999, which the desk does not have", "9999, 500.00, '2026-04-15', '2026-05-01', 1, 2.50"},
            {"a penalty for tax paid on the due date", "1042, 500.00, '2026-04-15', '2026-04-15', 1, 2.50"},
            {"a penalty for tax paid before the due date", "1042, 500.00, '2026-04-15', '2026-04-01', 1, 2.50"},
            {"a penalty of 0.00", "1042, 500.00, '2026-04-15', '2026-05-01', 1, 0.00"},
            {"a penalty of less than zero", "1042, 500.00, '2026-04-15', '2026-05-01', 1, -2.50"},
            {"a penalty with no case", "NULL, 500.00, '2026-04-15', '2026-05-01', 1, 2.50"},
            {"a penalty with no unpaid tax", "1042, NULL, '2026-04-15', '2026-05-01', 1, 2.50"},
            {"a penalty with no due date", "1042, 500.00, NULL, '2026-05-01', 1, 2.50"},
            {"a penalty with no paid date", "1042, 500.00, '2026-04-15', NULL, 1, 2.50"},
            {"a penalty with no months", "1042, 500.00, '2026-04-15', '2026-05-01', NULL, 2.50"},
            {"a penalty with no amount", "1042, 500.00, '2026-04-15', '2026-05-01', 1, NULL"}};
        for (String[] b : bad) {
            if (offer(java.util.Arrays.copyOfRange(b, 1, b.length)).exit == 0) {
                left.add("Step 2: the table accepts " + b[0] + ". Read the rules on the desk's page again.");
                return false;
            }
        }
        String key = value("SELECT string_agg(a.attname, ',') FROM pg_constraint c JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = ANY (c.conkey)"
                + " WHERE c.conrelid = '" + TABLE + "'::regclass AND c.contype = 'p'");
        if (!key.equals("penalty_id")) {
            left.add("Step 2: the table's primary key is " + (key.isEmpty() ? "missing" : key) + ". Each penalty has a number of its own, penalty_id.");
            return false;
        }
        Run typed = sql("BEGIN; INSERT INTO " + TABLE + " (penalty_id, " + COLUMNS + ") VALUES (500, " + good + "); ROLLBACK;");
        if (typed.exit == 0) {
            left.add("Step 2: somebody can type a penalty's number. Let the database always make it, as V1 does for the case's number.");
            return false;
        }
        String cents = value("BEGIN; INSERT INTO " + TABLE + " (" + COLUMNS + ") VALUES (1042, 9999999999.99, '2026-04-15', '2026-05-01', 1, 2499999999.99)"
                + " RETURNING unpaid_tax, amount; ROLLBACK;");
        if (!cents.equals("9999999999.99|2499999999.99")) {
            left.add("Step 2: the table does not keep an unpaid tax of 9999999999.99 to the cent. Look at the types of the two amounts.");
            return false;
        }
        String unnamed = value("SELECT conname FROM pg_constraint WHERE conrelid = '" + TABLE + "'::regclass AND contype IN ('p','u','f','c')"
                + " AND conname ~ '^" + TABLE + "_(pkey|.*key[0-9]*|.*fkey[0-9]*|.*check[0-9]*)$' ORDER BY 1 LIMIT 1");
        if (!unnamed.isEmpty()) {
            left.add("Step 2: a rule has the name that PostgreSQL made up, " + unnamed + ". Give it a name that says what it protects.");
            return false;
        }
        return true;
    }

    // ---- steps 3 to 6 ----

    static String request(String worker) {
        return "{\"unpaidTax\": 1480.00, \"dueOn\": \"2026-04-15\", \"paidOn\": \"2026-07-02\", \"workerNo\": \"" + worker + "\", \"note\": \"Paid in full by check.\"}";
    }

    static void saves() throws Exception {
        Answer ok = ask("/api/cases/1050/penalties", request("W15"));
        String row = value("SELECT " + COLUMNS + " FROM " + TABLE + " WHERE case_id = 1050");
        if (ok.status != 201) {
            left.add("Step 3: a good request on case 1050 got " + ok.status + " " + code(ok) + ". Send requests/good.json, and read the first terminal.");
            return;
        }
        if (row.isEmpty()) {
            left.add("Step 3: a good request got 201, but late_payment_penalty has no row for it. The penalties are not saved in the table.");
            return;
        }
        if (!row.equals("1050|1480.00|2026-04-15|2026-07-02|3|22.20")) {
            left.add("Step 3: the good request's row is " + row + ". It should be 1050|1480.00|2026-04-15|2026-07-02|3|22.20.");
            return;
        }
        String id = value("SELECT penalty_id FROM " + TABLE + " WHERE case_id = 1050");
        if (!ok.body.contains("\"penaltyId\":" + id + ",")) {
            left.add("Step 3: the penalty in the table has number " + id + ", and the answer says " + ok.body + ".");
        }
        if (!value("SELECT COUNT(*) FROM case_note WHERE case_id = 1050").equals("1")) {
            left.add("Step 3: a good request should leave one note in case_note.");
        }
        Answer second = ask("/api/cases/1050/penalties", request("W15"));
        if (second.status != 409 || !"PENALTY_EXISTS".equals(code(second))) {
            left.add("Step 3: a second penalty on case 1050 got " + second.status + " " + code(second) + ". It should still be 409 PENALTY_EXISTS.");
        }
        Answer refused = ask("/api/cases/1051/penalties", request("W99"));
        String penalties = value("SELECT COUNT(*) FROM " + TABLE + " WHERE case_id = 1051");
        String notes = value("SELECT COUNT(*) FROM case_note WHERE case_id = 1051");
        if (refused.status != 409 || !"DATABASE_RULE".equals(code(refused))) {
            left.add("Step 5: the request with W99 got " + refused.status + " " + code(refused) + ". It should be 409 DATABASE_RULE.");
        } else if (!penalties.equals("0") || !notes.equals("0")) {
            left.add("Step 5: a request whose note was refused left " + penalties + " penalty and " + notes
                    + " notes. Both saves belong in one transaction.");
        } else if (source("src/main/java/casedesk/penalties/PenaltyController.java").contains("@Transactional")) {
            left.add("Step 5: the transaction is on the controller. The service layer decides what belongs together.");
        }
    }

    // ---- steps 4, 5 and 7 ----

    static void decisions() throws IOException {
        Path file = copy.resolve("decisions.md");
        String text = Files.exists(file) ? Files.readString(file) : "";
        for (String[] t : new String[][] {{"first", "1", "4"}, {"second", "0", "5"}}) {
            Matcher m = Pattern.compile("after the " + t[0] + " try: *penalties *= *(\\d*) *, *notes *= *(\\d*)").matcher(text);
            if (!m.find() || m.group(1).isEmpty() || m.group(2).isEmpty()) {
                left.add("Step " + t[2] + ": in decisions.md, write the two numbers of rows after the " + t[0] + " try.");
                return;
            }
            if (!m.group(1).equals(t[1]) || !m.group(2).equals("0")) {
                left.add("Step " + t[2] + ": decisions.md says penalties = " + m.group(1) + " and notes = " + m.group(2) + " after the " + t[0]
                        + " try. That is not what this step leaves behind. "
                        + (t[0].equals("first") ? "Was the transaction there already, or the table not yet used?" : "Was the old penalty deleted, and the service started again?"));
                return;
            }
        }
        if (!Pattern.compile("before I send it: *penalties *= *\\d+ *, *notes *= *\\d+").matcher(text).find()) {
            left.add("Step 4: in decisions.md, write the two numbers you expected before the first try. They may be wrong.");
            return;
        }
        if (!Pattern.compile("penalty_id of the good penalty in step 6 *= *\\d+").matcher(text).find()) {
            left.add("Step 6: in decisions.md, write the good penalty's number, its penalty_id.");
            return;
        }
        for (String begin : List.of("My two looks in the tables show that",
                "On the store's save alone it would not help, because")) {
            Matcher m = Pattern.compile(Pattern.quote(begin) + "[ \\t]*([^\\n]*)").matcher(text);
            if (!m.find() || m.group(1).split("\\s+").length < 4) {
                left.add("Step 7: in decisions.md, finish the sentence that starts: " + begin);
                return;
            }
        }
    }

    // ---- the service, on a free port ----

    static HttpClient client;
    static int port;
    static Process service;
    static Path log;

    /** Starts the copy's service on the check's own database, and says whether it answers. */
    static boolean start(String... more) throws Exception {
        try (ServerSocket free = new ServerSocket(0)) {
            port = free.getLocalPort();
        }
        log = copy.resolve("service-" + port + ".log");
        Path jar;
        try (Stream<Path> files = Files.list(copy.resolve("target"))) {
            jar = files.filter(f -> f.toString().endsWith(".jar")).findFirst().orElseThrow();
        }
        List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-jar", jar.toString(), "--server.port=" + port));
        command.addAll(List.of(more));
        ProcessBuilder run = new ProcessBuilder(command).directory(copy.toFile()).redirectErrorStream(true).redirectOutput(log.toFile());
        run.environment().put("CASEDESK_DB_URL", "jdbc:postgresql://" + env("PGHOST", "localhost") + ":" + env("PGPORT", "5432") + "/" + DB);
        run.environment().put("CASEDESK_DB_USER", env("PGUSER", "postgres"));
        if (System.getenv("PGPASSWORD") != null) {
            run.environment().put("CASEDESK_DB_PASSWORD", System.getenv("PGPASSWORD"));
        }
        service = run.start();
        client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        for (int i = 0; i < 180 && service.isAlive(); i++) {
            try {
                ask("/api/cases/1041", null);
                return true;
            } catch (IOException e) {
                Thread.sleep(500);
            }
        }
        return false;
    }

    static void stop() throws Exception {
        if (service != null && service.isAlive()) {
            service.destroy();
            if (!service.waitFor(10, TimeUnit.SECONDS)) {
                service.destroyForcibly().waitFor();
            }
        }
    }

    /** The line of the log that says why the service did not start. */
    static String why() throws IOException {
        String text = Files.readString(log, StandardCharsets.UTF_8);
        for (String sign : List.of("Schema validation: [^\\n]*", "Migration checksum mismatch[^\\n]*", "Found more than one migration[^\\n]*",
                "ERROR: [^\\n]*", "required a (?:single )?bean[^\\n]*", "No property [^\\n]*", "FATAL: [^\\n]*", "Caused by: [^\\n]*")) {
            Matcher m = Pattern.compile(sign).matcher(text);
            if (m.find()) {
                String line = m.group().strip();
                return line.length() > 220 ? line.substring(0, 220) + "..." : line;
            }
        }
        return "start it, and read the last lines";
    }

    static String code(Answer a) {
        Matcher m = Pattern.compile("\"code\":\"([A-Z_]+)\"").matcher(a.body);
        return m.find() ? m.group(1) : "with no code";
    }

    static Answer ask(String path, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).timeout(Duration.ofSeconds(20));
        if (body != null) {
            request.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body));
        }
        HttpResponse<String> answer = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        return new Answer(answer.statusCode(), answer.body());
    }

    // ---- the database ----

    static void database() throws Exception {
        Run made = run("psql", "-d", "postgres", "-X", "-q", "-v", "ON_ERROR_STOP=1", "-c", "DROP DATABASE IF EXISTS " + DB, "-c", "CREATE DATABASE " + DB);
        if (made.exit != 0) {
            System.out.println("Not yet: the check cannot reach the database server. In this terminal, run: source ../../../week-02/connect.sh");
            System.out.println(made.out.strip());
            throw new Stop();
        }
    }

    /** Runs one or more statements in the check's database. The rows come back with | between the columns. */
    static Run sql(String text) throws Exception {
        return run("psql", "-d", DB, "-X", "-q", "-A", "-t", "-v", "ON_ERROR_STOP=1", "-c", text);
    }

    static String value(String text) throws Exception {
        return sql(text).out.strip();
    }

    // ---- tools ----

    static class Stop extends Exception {}

    static String env(String name, String other) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? other : value;
    }

    static String source(String name) throws IOException {
        Path file = copy.resolve(name);
        if (!Files.exists(file)) {
            return "";
        }
        return Files.readString(file).replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)//.*$", "");
    }

    static void build() throws Exception {
        Run build = run("sh", "mvnw", "-B", "-q", "-Dmaven.test.skip=true", "package");
        if (build.exit != 0) {
            System.out.println("Not yet: the project does not build.");
            build.out.lines().filter(l -> l.startsWith("[ERROR]")).limit(4)
                    .forEach(l -> System.out.println(l.replace(copy + File.separator, "")));
            System.out.println("A line above names a file, then [line,column]. Correct the first one, then run java Check.java again.");
            throw new Stop();
        }
    }

    static Run run(String... command) throws Exception {
        Path out = Files.createTempFile("check-", ".txt");
        try {
            Process p = new ProcessBuilder(command).directory(copy.toFile()).redirectErrorStream(true).redirectOutput(out.toFile()).start();
            int exit = p.waitFor();
            return new Run(exit, Files.readString(out, StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new Run(127, "" + e.getMessage());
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
