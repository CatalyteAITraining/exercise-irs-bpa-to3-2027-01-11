import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.net.ServerSocket;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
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
 * It copies your project to a temporary folder and works there, so your files and your running service are not
 * touched. It calls your rule, runs your tests, runs them again on three wrong versions of the rule, and starts
 * the service on a free port to send it requests. It prints "Not yet: N left." and one line for each thing left,
 * or a "Done:" line. You do not need to read this code.
 */
public class Check {

    static final String FOLDER = "week-03/day-02/exercise-01-one-penalty-end-to-end";
    static final String RULE = "src/main/java/casedesk/penalties/LatePaymentRule.java";
    static final String WORD = "zanzibar";
    static final List<String> left = new ArrayList<>();
    static Path copy;

    record Run(int exit, String out) {}

    record Answer(int status, String type, String body) {}

    /** A wrong version of the rule: what is wrong with it, and its two methods' bodies. */
    record Wrong(String what, String months, String amount) {}

    static final String RIGHT_MONTHS = "int n = 0; while (dueOn.plusMonths(n).isBefore(paidOn)) { n++; } return n;";
    static final String RIGHT_AMOUNT = "return unpaidTax.multiply(settings.monthlyRate().multiply(BigDecimal.valueOf(months))"
            + ".min(settings.maxRate())).setScale(2, java.math.RoundingMode.HALF_UP);";
    static final List<Wrong> WRONG = List.of(
            new Wrong("counts only full months",
                    "return (int) java.time.temporal.ChronoUnit.MONTHS.between(dueOn, paidOn);", RIGHT_AMOUNT),
            new Wrong("counts a month too many when the tax is paid on the very day a month ends",
                    "int n = 0; while (!dueOn.plusMonths(n).isAfter(paidOn)) { n++; } return n;", RIGHT_AMOUNT),
            new Wrong("has no limit of 25 percent", RIGHT_MONTHS,
                    "return unpaidTax.multiply(settings.monthlyRate().multiply(BigDecimal.valueOf(months)))"
                            + ".setScale(2, java.math.RoundingMode.HALF_UP);"));

    public static void main(String[] args) throws Exception {
        Path here = Path.of("").toAbsolutePath();
        if (!Files.exists(here.resolve("desk-page.md")) || !Files.exists(here.resolve("pom.xml"))) {
            System.out.println("Not yet: run this check in the exercise folder, " + FOLDER + ", as: java Check.java");
            System.exit(1);
        }
        copy = Files.createTempDirectory("penalty-check-");
        try {
            for (String name : List.of("src", "pom.xml", "mvnw", ".mvn")) {
                copyTree(here.resolve(name), copy.resolve(name));
            }
            Run build = maven("-q", "-Dmaven.test.skip=true", "package");
            if (build.exit != 0) {
                System.out.println("Not yet: the project does not build.");
                errors(build.out);
                System.exit(1);
            }
            boolean right = rule();
            service();
            tests(right);
        } finally {
            remove(copy);
        }
        if (!left.isEmpty()) {
            left.sort(Comparator.naturalOrder());
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            System.exit(1);
        }
        System.out.println("Done: the rule, your tests, the refusals and the log line all do what the desk's page says.");
    }

    static void errors(String out) {
        out.lines().filter(l -> l.startsWith("[ERROR]")).limit(4)
                .forEach(l -> System.out.println(l.replace(copy + File.separator, "")));
        System.out.println("A line above names a file, then [line,column]. Correct the first one, then run java Check.java again.");
    }

    // ---- step 2 ----

    static boolean rule() throws Exception {
        if (!Files.exists(copy.resolve(RULE))) {
            left.add("Step 2: there is no LatePaymentRule.java in src/main/java/casedesk/penalties.");
            return false;
        }
        try (URLClassLoader loader = new URLClassLoader(new URL[] {copy.resolve("target/classes").toUri().toURL()})) {
            Class<?> settings = loader.loadClass("casedesk.penalties.LatePaymentSettings");
            Class<?> rule = loader.loadClass("casedesk.penalties.LatePaymentRule");
            Method months = rule.getMethod("months", LocalDate.class, LocalDate.class);
            Method amount = rule.getMethod("amount", BigDecimal.class, int.class);
            var make = settings.getConstructor(BigDecimal.class, BigDecimal.class);
            Object law = rule.getConstructor(settings).newInstance(make.newInstance(new BigDecimal("0.005"), new BigDecimal("0.25")));
            Object other = rule.getConstructor(settings).newInstance(make.newInstance(new BigDecimal("0.01"), new BigDecimal("0.10")));
            String[][] dates = {{"2026-04-15", "2026-07-02", "3"}, {"2026-04-15", "2026-04-16", "1"},
                {"2026-04-15", "2026-05-15", "1"}, {"2026-04-15", "2026-05-16", "2"}, {"2025-09-15", "2026-02-15", "5"},
                {"2022-04-15", "2026-06-15", "50"}, {"2022-04-15", "2026-07-20", "52"}, {"2026-01-30", "2026-03-29", "2"}};
            for (String[] d : dates) {
                Object got = months.invoke(law, LocalDate.parse(d[0]), LocalDate.parse(d[1]));
                if (!d[2].equals("" + got)) {
                    left.add("Step 2, months: due " + d[0] + " and paid " + d[1] + ", your rule counts " + got
                            + ". Part of a month counts, and each month ends on the due date's day.");
                    return false;
                }
            }
            String[][] sums = {{"1480.00", "3", "Take 0.5 percent for each month.", "22.20"},
                {"840.00", "50", "The limit is 25 percent of the unpaid tax.", "210.00"},
                {"840.00", "52", "The limit is 25 percent of the unpaid tax.", "210.00"},
                {"101.00", "1", "Half a cent goes up.", "0.51"},
                {"101.00", "3", "Round once, at the end, and not each month.", "1.52"}};
            for (String[] s : sums) {
                BigDecimal got = (BigDecimal) amount.invoke(law, new BigDecimal(s[0]), Integer.valueOf(s[1]));
                String said = "Step 2, amount: for an unpaid tax of " + s[0] + " and " + s[1] + " month(s), your rule gives " + got;
                if (got == null || got.compareTo(new BigDecimal(s[3])) != 0) {
                    left.add(said + ". " + s[2]);
                    return false;
                }
                if (got.scale() != 2) {
                    left.add(said + ", which is not rounded to the cent.");
                    return false;
                }
            }
            BigDecimal changed = (BigDecimal) amount.invoke(other, new BigDecimal("1000.00"), 12);
            BigDecimal below = (BigDecimal) amount.invoke(other, new BigDecimal("1000.00"), 3);
            if (changed.compareTo(new BigDecimal("100.00")) != 0 || below.compareTo(new BigDecimal("30.00")) != 0) {
                left.add("Step 2, amount: with other rates in the settings, the answer does not follow. Use settings.monthlyRate() and settings.maxRate().");
                return false;
            }
            return true;
        } catch (NoSuchMethodException e) {
            left.add("Step 2: LatePaymentRule does not have the names in step 2's table. Look at its constructor, months and amount.");
        } catch (InvocationTargetException e) {
            left.add(e.getCause() instanceof UnsupportedOperationException
                    ? "Step 2: a method of LatePaymentRule still says \"Not written yet.\""
                    : "Step 2: your rule stopped with " + e.getCause() + ".");
        }
        return false;
    }

    // ---- step 3 ----

    static void tests(boolean right) throws Exception {
        Run own = maven("test");
        if (own.exit != 0) {
            left.add("Step 3: ./mvnw test does not end in BUILD SUCCESS. Run it, and read the first [ERROR] line.");
            return;
        }
        if (count(own.out) == 0) {
            left.add("Step 3: LatePaymentRuleTests has no test that runs yet.");
            return;
        }
        if (!right) {
            left.add("Step 3: your tests wait for a right rule.");
            return;
        }
        for (Wrong wrong : WRONG) {
            Files.writeString(copy.resolve(RULE), "package casedesk.penalties;\nimport java.math.BigDecimal;\nimport java.time.LocalDate;\n"
                    + "@org.springframework.stereotype.Component\npublic class LatePaymentRule {\n"
                    + "    private final LatePaymentSettings settings;\n"
                    + "    public LatePaymentRule(LatePaymentSettings settings) { this.settings = settings; }\n"
                    + "    public int months(LocalDate dueOn, LocalDate paidOn) { " + wrong.months + " }\n"
                    + "    public BigDecimal amount(BigDecimal unpaidTax, int months) { " + wrong.amount + " }\n}\n");
            Run run = maven("test");
            if (run.exit == 0) {
                left.add("Step 3: your tests also pass on a rule that " + wrong.what + ". Add a row that fails on it.");
                return;
            }
            if (run.out.contains("COMPILATION ERROR")) {
                left.add("Step 3: your code uses something of LatePaymentRule that is not in step 2's table, so the check cannot try its wrong versions.");
                return;
            }
        }
    }

    static int count(String out) {
        Matcher m = Pattern.compile("Tests run: (\\d+), Failures").matcher(out);
        int last = 0;
        while (m.find()) {
            last = Integer.parseInt(m.group(1));
        }
        return last;
    }

    // ---- steps 1, 4, 5 and 6 ----

    static String body(String tax, String due, String paid, String worker, String note) {
        return "{\"unpaidTax\": " + tax + ", \"dueOn\": " + due + ", \"paidOn\": " + paid + ", \"workerNo\": " + worker
                + ", \"note\": " + note + "}";
    }

    static final String DUE = "\"2026-04-15\"";
    static final String PAID = "\"2026-07-02\"";
    static final String BY = "\"W15\"";
    static final String NOTE = "\"Paid by check, " + WORD + "\"";
    static final String GOOD = body("1480.00", DUE, PAID, BY, NOTE);
    static final String ON_TIME = body("1480.00", DUE, DUE, BY, NOTE);

    static HttpClient client;
    static String at;

    static void service() throws Exception {
        int port;
        try (ServerSocket free = new ServerSocket(0)) {
            port = free.getLocalPort();
        }
        Path log = copy.resolve("service.log");
        Path jar;
        try (Stream<Path> files = Files.list(copy.resolve("target"))) {
            jar = files.filter(f -> f.toString().endsWith(".jar")).findFirst().orElseThrow();
        }
        Process service = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-jar",
                jar.toString(), "--spring.profiles.active=dev", "--server.port=" + port).directory(copy.toFile())
                .redirectErrorStream(true).redirectOutput(log.toFile()).start();
        try {
            client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
            at = "http://localhost:" + port + "/api/cases/";
            if (!answers(service)) {
                left.add("Steps 2 and 5: the service does not start. Start it with step 1's command, and read the lines under APPLICATION FAILED TO START.");
                return;
            }
            Answer unknown = ask("9999", null);
            if (unknown.status != 404 || !"CASE_NOT_FOUND".equals(code(unknown))) {
                left.add("Step 1: GET /api/cases/9999 got " + unknown.status + " " + code(unknown) + ". The page says 404 CASE_NOT_FOUND.");
            }
            fields();
            penalties(log);
        } finally {
            service.destroy();
            if (!service.waitFor(10, TimeUnit.SECONDS)) {
                service.destroyForcibly().waitFor();
            }
        }
    }

    static boolean answers(Process service) throws Exception {
        for (int i = 0; i < 120 && service.isAlive(); i++) {
            try {
                ask("1050", null);
                return true;
            } catch (IOException e) {
                Thread.sleep(500);
            }
        }
        return false;
    }

    /** Requests with one broken field. Case 9999 does not exist, so a 404 means that the field was not checked first. */
    static void fields() throws Exception {
        String future = "\"" + LocalDate.now().plusDays(3) + "\"";
        String[][] bad = {
            {"unpaidTax", "is missing", body("null", DUE, PAID, BY, NOTE)},
            {"unpaidTax", "is 0.99", body("0.99", DUE, PAID, BY, NOTE)},
            {"unpaidTax", "is 10.005", body("10.005", DUE, PAID, BY, NOTE)},
            {"unpaidTax", "has 11 digits before the point", body("12345678901.00", DUE, PAID, BY, NOTE)},
            {"dueOn", "is missing", body("1480.00", "null", PAID, BY, NOTE)},
            {"paidOn", "is missing", body("1480.00", DUE, "null", BY, NOTE)},
            {"paidOn", "is in the future", body("1480.00", DUE, future, BY, NOTE)},
            {"workerNo", "is missing", body("1480.00", DUE, PAID, "null", NOTE)},
            {"workerNo", "is 15", body("1480.00", DUE, PAID, "\"15\"", NOTE)},
            {"workerNo", "is W155", body("1480.00", DUE, PAID, "\"W155\"", NOTE)},
            {"note", "is missing", body("1480.00", DUE, PAID, BY, "null")},
            {"note", "is only spaces", body("1480.00", DUE, PAID, BY, "\"   \"")},
            {"note", "has 201 characters", body("1480.00", DUE, PAID, BY, "\"" + "a".repeat(201) + "\"")}};
        for (String[] b : bad) {
            Answer a = ask("9999/penalties", b[2]);
            if (a.status != 400 || !"CHECK_THE_FIELDS".equals(code(a)) || !a.body.contains("\"" + b[0] + "\"")) {
                left.add("Step 4: a request whose " + b[0] + " " + b[1] + " got " + a.status + " " + code(a)
                        + ". The page says 400 CHECK_THE_FIELDS. Look at " + b[0] + " in PenaltyRequest, and for @Valid in PenaltyController.");
                return;
            }
        }
    }

    static void penalties(Path log) throws Exception {
        Answer ok = ask("1050/penalties", GOOD);
        Matcher number = Pattern.compile("\"penaltyId\":(\\d+)").matcher(ok.body);
        boolean saved = ok.status == 201;
        if (!saved || !number.find() || !ok.body.contains("\"caseId\":1050") || !ok.body.contains("\"months\":3")
                || !ok.body.contains("\"amount\":22.20")) {
            left.add("Step 5: the good request on case 1050 got " + ok.status + " " + (saved ? ok.body : code(ok))
                    + ". The page's answer is 201, with the penalty's number, the case, 3 months and 22.20.");
        }
        Answer edge = ask("1042/penalties", body("9999999999.99", DUE, "\"2026-04-16\"", "\"W07\"", "\"" + "a".repeat(200) + "\""));
        if (saved && edge.status != 201) {
            left.add("Step 4: a request that keeps every rule, with 10 digits before the point and a note of 200 characters, got "
                    + edge.status + " " + code(edge) + ". A check is too strict.");
        }
        refusal("9999", GOOD, 404, "CASE_NOT_FOUND", "a case the desk does not have");
        refusal("9999", ON_TIME, 404, "CASE_NOT_FOUND", "an unknown case with a payment on time");
        refusal("1052", GOOD, 409, "CASE_CLOSED", "a closed case");
        refusal("1052", ON_TIME, 409, "CASE_CLOSED", "a closed case with a payment on time");
        refusal("1051", ON_TIME, 422, "NOT_LATE", "a payment on the due date");
        refusal("1051", body("1480.00", DUE, "\"2026-04-01\"", BY, NOTE), 422, "NOT_LATE", "a payment before the due date");
        if (saved) {
            refusal("1050", GOOD, 409, "PENALTY_EXISTS", "a second penalty");
            refusal("1050", ON_TIME, 409, "PENALTY_EXISTS", "a second penalty with a payment on time");
        }
        Thread.sleep(300);
        String written = Files.readString(log, StandardCharsets.UTF_8);
        if (written.contains(WORD)) {
            left.add("Step 6: the note is in the log. Log the two numbers, and never the request or the note.");
        } else if (!saved) {
            left.add("Step 6: the log line waits for a penalty that is recorded.");
        } else {
            String id = ok.body.replaceAll(".*\"penaltyId\":(\\d+).*", "$1");
            long lines = written.lines().filter(l -> l.matches(".*\\bINFO\\b.*") && l.matches(".*\\bcaseId=1050\\b.*")
                    && l.matches(".*\\bpenaltyId=" + id + "\\b.*")).count();
            if (lines != 1) {
                left.add("Step 6: for the penalty just recorded, the log has " + lines + " INFO lines with caseId=1050 and penaltyId="
                        + id + ". The page asks for one.");
            }
        }
    }

    static boolean refused;

    /** Reports the first refusal that is not the page's, so that one missing method is one line. */
    static void refusal(String caseId, String body, int status, String code, String what) throws Exception {
        if (refused) {
            return;
        }
        Answer a = ask(caseId + "/penalties", body);
        if (a.status != status || !code.equals(code(a)) || !a.type.startsWith("application/problem+json")) {
            refused = true;
            left.add("Steps 5 and 6: " + what + " got " + a.status + " " + code(a) + ". The page says " + status + " " + code + ".");
        }
    }

    static String code(Answer a) {
        Matcher m = Pattern.compile("\"code\":\"([A-Z_]+)\"").matcher(a.body);
        return m.find() ? m.group(1) : "with no code";
    }

    static Answer ask(String path, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(at + path)).timeout(Duration.ofSeconds(10));
        if (body != null) {
            request.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body));
        }
        HttpResponse<String> answer = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        return new Answer(answer.statusCode(), answer.headers().firstValue("Content-Type").orElse(""), answer.body());
    }

    // ---- tools ----

    static Run maven(String... what) throws Exception {
        List<String> command = new ArrayList<>(List.of("sh", "mvnw", "-B"));
        command.addAll(List.of(what));
        Path out = copy.resolve("maven.log");
        Process p = new ProcessBuilder(command).directory(copy.toFile()).redirectErrorStream(true).redirectOutput(out.toFile()).start();
        return new Run(p.waitFor(), Files.readString(out, StandardCharsets.UTF_8));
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
