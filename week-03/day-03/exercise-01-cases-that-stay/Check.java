import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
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
 * It copies your project to a temporary folder, and builds a database of its own, casedesk_check, so your files, your
 * running service and the database casedesk are not touched. It starts your service on a free port, sends requests,
 * and looks in the tables. It prints "Not yet: N left." and one line for each thing left, or a "Done:" line. You do
 * not need to read this code.
 */
public class Check {

    static final String FOLDER = "week-03/day-03/exercise-01-cases-that-stay";
    static final String DB = "casedesk_check";
    static final String REPORT = "/api/reports/open-cases-by-office";
    static final List<String> left = new ArrayList<>();
    static Path copy;

    record Run(int exit, String out) {}

    record Answer(int status, String body) {}

    record Office(String office, int openCases, BigDecimal balanceDue, int place) {}

    public static void main(String[] args) throws Exception {
        Path here = Path.of("").toAbsolutePath();
        if (!Files.exists(here.resolve("expected/report.csv")) || !Files.exists(here.resolve("pom.xml"))) {
            System.out.println("Not yet: run this check in the exercise folder, " + FOLDER + ", as: java Check.java");
            System.exit(1);
        }
        copy = Files.createTempDirectory("cases-check-");
        try {
            for (String name : List.of("src", "db", "pom.xml", "mvnw", ".mvn", "decisions.md")) {
                if (Files.exists(here.resolve(name))) {
                    copyTree(here.resolve(name), copy.resolve(name));
                }
            }
            database();
            build();
            Run rows = run("psql", "-d", DB, "-X", "-q", "-v", "ON_ERROR_STOP=1", "-f", "db/tables.sql", "-f", "db/rows.sql");
            if (rows.exit != 0) {
                System.out.println("Not yet: db/tables.sql or db/rows.sql does not run. They are supplied: put them back with reset.py.");
                throw new Stop();
            }
            if (start("--spring.profiles.active=dev")) {
                if (cases()) {
                    restart();
                }
                report();
            } else {
                left.add("Steps 2 to 4: the service does not start: " + why());
            }
            mapping();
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
        System.out.println("Done: the cases stay, and the report is right for every office.");
    }

    // ---- step 2 ----

    static void mapping() throws IOException {
        String taxCase = source("src/main/java/casedesk/cases/TaxCase.java");
        if (taxCase.isEmpty()) {
            left.add("Step 2: there is no TaxCase.java in src/main/java/casedesk/cases. It is supplied: put it back with git restore.");
        } else if (!taxCase.contains("@Entity")) {
            left.add("Step 2: TaxCase is not connected to its table yet. TaxReturn.java shows the annotations.");
        } else if (!taxCase.contains("@ManyToOne")) {
            left.add("Step 2: TaxCase does not point at its return yet. Use @ManyToOne and @JoinColumn on a field of type TaxReturn.");
        } else if (!Pattern.compile("@ManyToOne\\s*\\([^)]*LAZY").matcher(taxCase).find()) {
            left.add("Step 2: every read of a case would read its return too. Ask for the link to be lazy, in @ManyToOne.");
        }
    }

    // ---- steps 4 and 5 ----

    static int opened;

    /** The service reads the table and writes to it. */
    static boolean cases() throws Exception {
        sql("UPDATE tax_case SET balance_due = 77.10 WHERE case_id = 1051");
        Answer found = ask("/api/cases/1051", null);
        if (found.status == 500) {
            left.add("Step 4: GET /api/cases/1051 got 500. The log says: " + failure());
            return false;
        }
        if (found.status != 200 || !found.body.contains("77.10") && !found.body.contains("77.1,")) {
            left.add("Step 4: the check changed a row of tax_case, and the service still gives the old one. It does not read its cases from the table.");
            return false;
        }
        if (!found.body.contains("\"returnNo\":\"R-1006\"") || !found.body.contains("\"issue\":\"late payment\"")
                || !found.body.contains("\"status\":\"open\"") || !found.body.contains("\"openedOn\":\"2026-08-03\"")) {
            left.add("Step 4: case 1051 comes back as " + found.body + ". Compare it with its row in the table.");
            return false;
        }
        Answer none = ask("/api/cases/9999", null);
        if (none.status != 404 || !"CASE_NOT_FOUND".equals(code(none))) {
            left.add("Step 4: GET /api/cases/9999 got " + none.status + " " + code(none) + ". It should still be 404 CASE_NOT_FOUND: give back an empty Optional.");
        }
        Answer made = ask("/api/cases", "{\"returnNo\": \"R-1003\", \"issue\": \"late filing\", \"balanceDue\": 45.10}");
        Matcher number = Pattern.compile("\"caseId\":(\\d+)").matcher(made.body);
        if (made.status != 201 || !number.find()) {
            left.add("Step 4: opening a case for R-1003 got " + made.status + " " + (made.status == 201 ? made.body : code(made))
                    + (made.status == 500 ? ". The log says: " + failure() : "."));
            return false;
        }
        opened = Integer.parseInt(number.group(1));
        String row = value("SELECT return_id, issue, status, opened_on = CURRENT_DATE, closed_on IS NULL, balance_due FROM tax_case WHERE case_id = " + opened);
        if (!row.equals("3|late filing|open|t|t|45.10")) {
            left.add("Step 4: a new case for R-1003 should be in tax_case with return_id 3, late filing, open, today's date, no closed_on and 45.10. "
                    + (row.isEmpty() ? "Its row is not there." : "Its row is: " + row));
            return false;
        }
        Answer noReturn = ask("/api/cases", "{\"returnNo\": \"R-7777\", \"issue\": \"late filing\", \"balanceDue\": 45.10}");
        if (noReturn.status != 404 || !"RETURN_NOT_FOUND".equals(code(noReturn))) {
            left.add("Step 4: opening a case for R-7777, a return the desk does not have, got " + noReturn.status + " " + code(noReturn)
                    + ". It should be 404 RETURN_NOT_FOUND.");
        }
        return true;
    }

    static void restart() throws Exception {
        stop();
        if (!start("--spring.profiles.active=dev") || ask("/api/cases/" + opened, null).status != 200) {
            left.add("Step 5: after a restart, the service does not find the case it opened.");
        }
    }

    static String failure() throws IOException {
        String text = Files.readString(log, StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("(?m)^[\\w.$]*(?:Exception|Error): ([^\\n]*)").matcher(text);
        String last = "look in the first terminal for Unexpected failure.";
        while (m.find()) {
            last = m.group(1).strip();
        }
        return last;
    }

    // ---- step 6 ----

    static void report() throws Exception {
        if (Pattern.compile("\"\"\"\\s*\"\"\"").matcher(source("src/main/java/casedesk/reports/OfficeReport.java")).find()) {
            left.add("Step 6: the SQL in OfficeReport is still blank.");
            return;
        }
        sql("DELETE FROM tax_case WHERE case_id > 1052; UPDATE tax_case SET balance_due = 0 WHERE case_id = 1051");
        if (!same("on the supplied rows", "Toledo 2 2475.00 1, Dayton 2 1250.00 2, Akron 1 0.00 3")) {
            return;
        }
        if (!source("src/main/java/casedesk/reports/OfficeReport.java").contains("JdbcClient")) {
            left.add("Step 6: OfficeReport does not use JdbcClient.");
            return;
        }
        sql("UPDATE tax_case SET status = 'closed', closed_on = '2027-01-27' WHERE case_id = 1050");
        if (!same("after the check closed case 1050, Akron's only open case,", "Toledo 2 2475.00 1, Dayton 2 1250.00 2, Akron 0 0 3")) {
            return;
        }
        sql("INSERT INTO case_worker (worker_no, worker_name, office) VALUES ('W30', 'Ash Reed', 'Canton')");
        if (!same("after the check added an office, Canton, whose worker has no case,", "Toledo 2 2475.00 1, Dayton 2 1250.00 2, Akron 0 0 3, Canton 0 0 3")) {
            return;
        }
        sql("UPDATE tax_case SET balance_due = 2475.00 WHERE case_id = 1042");
        same("after the check made two offices owe the same,", "Dayton 2 2475.00 1, Toledo 2 2475.00 1, Akron 0 0 3, Canton 0 0 3");
    }

    static boolean same(String when, String expected) throws Exception {
        Answer a = ask(REPORT, null);
        if (a.status != 200) {
            left.add("Step 6: the report got " + a.status + " " + code(a) + ". The log says: " + failure());
            return false;
        }
        List<Office> got = new ArrayList<>();
        Matcher m = Pattern.compile("\\{\"office\":\"([^\"]*)\",\"openCases\":(\\d+),\"balanceDue\":([^,]*),\"place\":(\\d+)\\}").matcher(a.body);
        while (m.find()) {
            got.add(new Office(m.group(1), Integer.parseInt(m.group(2)),
                    m.group(3).equals("null") ? null : new BigDecimal(m.group(3)), Integer.parseInt(m.group(4))));
        }
        List<Office> right = new ArrayList<>();
        for (String line : expected.split(", ")) {
            String[] p = line.split(" ");
            right.add(new Office(p[0], Integer.parseInt(p[1]), new BigDecimal(p[2]), Integer.parseInt(p[3])));
        }
        String fault = null;
        for (Office r : right) {
            Office g = got.stream().filter(o -> o.office.equals(r.office)).findFirst().orElse(null);
            if (g == null) {
                fault = "the office " + r.office + " is missing. Every office with a case worker belongs in the report.";
            } else if (g.openCases != r.openCases) {
                fault = r.office + " has " + g.openCases + " open cases. Count each open case once, for its lead's office, and an office with none as 0.";
            } else if (g.balanceDue == null || g.balanceDue.compareTo(r.balanceDue) != 0) {
                fault = r.office + " owes " + g.balanceDue + ". Add up the open cases' balances, and give 0 when there are none.";
            } else if (g.place != r.place && !(expected.contains("Dayton 2 2475") && g.place == 2 && r.place == 3)) {
                fault = r.office + " has place " + g.place + ". The largest amount comes first, and offices that owe the same share a place.";
            }
            if (fault != null) {
                break;
            }
        }
        if (fault == null && got.size() != right.size()) {
            fault = "it has " + got.size() + " rows, and there are " + right.size() + " offices.";
        }
        if (fault == null && !got.stream().map(Office::office).toList().equals(right.stream().map(Office::office).toList())) {
            fault = "the rows are right, but in another order. Sort by place, then by office.";
        }
        if (fault != null) {
            left.add("Step 6: " + when + " the report is not right: " + fault);
        }
        return fault == null;
    }

    // ---- step 7 ----

    static void decisions() throws IOException {
        Path file = copy.resolve("decisions.md");
        String text = Files.exists(file) ? Files.readString(file) : "";
        for (String begin : List.of("The cases use JPA because", "The report uses JDBC because",
                "To list the ten oldest open cases with their return numbers, we would use")) {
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
