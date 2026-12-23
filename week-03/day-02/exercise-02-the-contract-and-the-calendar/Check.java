import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * The exercise's check. Run it in the exercise folder: java Check.java
 *
 * It copies your project to a temporary folder and works there, so your files, your running service and your
 * calendar are not touched. It runs ./mvnw test, reads your contract's request with a test of its own, and starts
 * the service on a free port against a calendar of its own. It prints "Not yet: N left." and one line for each
 * thing left, or a "Done:" line. You do not need to read this code.
 */
public class Check {

    static final String FOLDER = "week-03/day-02/exercise-02-the-contract-and-the-calendar";
    static final String GIVEN_TESTS = "src/test/java/casedesk/ContractTests.java";
    static final String GIVEN_TESTS_SHA = "f503c6e2b7a7844cb596ad16e796aa681ec1cca966c75f0c8b85e98a5a0e0dde";
    static final List<String> left = new ArrayList<>();
    static Path copy;

    record Run(int exit, String out) {}

    record Answer(int status, String body, long millis) {}

    public static void main(String[] args) throws Exception {
        Path here = Path.of("").toAbsolutePath();
        if (!Files.exists(here.resolve("openapi.yaml")) || !Files.exists(here.resolve("pom.xml"))) {
            System.out.println("Not yet: run this check in the exercise folder, " + FOLDER + ", as: java Check.java");
            System.exit(1);
        }
        String given = Files.readString(here.resolve(GIVEN_TESTS), StandardCharsets.UTF_8).replace("\r\n", "\n");
        if (!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(given.getBytes(StandardCharsets.UTF_8))).equals(GIVEN_TESTS_SHA)) {
            System.out.println("Not yet: ContractTests.java is not the supplied one any more. To get it back, run this in this folder: git restore "
                    + GIVEN_TESTS);
            System.exit(1);
        }
        copy = Files.createTempDirectory("contract-check-");
        try {
            for (String name : List.of("src", "pom.xml", "mvnw", ".mvn", "openapi.yaml")) {
                copyTree(here.resolve(name), copy.resolve(name));
            }
            Run build = maven("-q", "-Dmaven.test.skip=true", "package");
            if (build.exit != 0) {
                System.out.println("Not yet: the project does not build.");
                errors(build.out);
                System.exit(1);
            }
            calendar();
            contract();
        } finally {
            remove(copy);
        }
        if (!left.isEmpty()) {
            left.sort(Comparator.naturalOrder());
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            System.exit(1);
        }
        System.out.println("Done: the contract says what the service does, and a silent calendar no longer keeps a worker waiting.");
    }

    static void errors(String out) {
        out.lines().filter(l -> l.startsWith("[ERROR]")).limit(4)
                .forEach(l -> System.out.println(l.replace(copy + File.separator, "")));
        System.out.println("A line above names a file, then [line,column]. Correct the first one, then run java Check.java again.");
    }

    // ---- steps 2, 3 and 4: the contract ----

    static void contract() throws Exception {
        Files.writeString(copy.resolve("src/test/java/casedesk/RequestHalfTests.java"), REQUEST_HALF);
        Run run = maven("test");
        // The check's own test prints one line for each thing it misses.
        run.out.lines().filter(l -> l.startsWith("LEFT ")).map(l -> l.substring(5)).findFirst().ifPresent(left::add);
        if (run.out.contains("COMPILATION ERROR")) {
            left.add("Step 4: the project's tests do not build. Run ./mvnw test, and read the first [ERROR] line.");
            return;
        }
        Matcher failed = Pattern.compile("\\[ERROR\\]\\s+(\\w+Tests)\\.(\\w+)").matcher(run.out);
        List<String> names = new ArrayList<>();
        while (failed.find()) {
            if (!names.contains(failed.group(2))) {
                names.add(failed.group(2));
            }
        }
        if (run.exit != 0) {
            left.add("Step 3: ./mvnw test has " + (names.isEmpty() ? "failures" : names.size() + " failing test(s), the first "
                    + names.get(0)) + ". Run it, and read the first line under that test.");
        }
    }

    static final String REQUEST_HALF = """
            package casedesk;

            import java.nio.file.Files;
            import java.nio.file.Path;
            import java.util.List;

            import com.networknt.schema.SchemaRegistry;
            import com.networknt.schema.dialect.Dialects;
            import org.junit.jupiter.api.Test;
            import tools.jackson.databind.JsonNode;
            import tools.jackson.databind.node.ObjectNode;
            import tools.jackson.dataformat.yaml.YAMLMapper;

            /** The check's own test. It never fails: it prints the first thing the contract lacks. */
            class RequestHalfTests {

                static final String GOOD = "{'unpaidTax': 1480.00, 'dueOn': '2026-04-15', 'paidOn': '2026-07-02', 'workerNo': 'W15', 'note': 'Paid by check.'}";
                static final List<String> FIELDS = List.of("unpaidTax", "dueOn", "paidOn", "workerNo", "note");

                JsonNode contract;

                @Test
                void theRequestIsDescribed() throws Exception {
                    String missed;
                    try {
                        String text = Files.readString(Path.of("openapi.yaml"));
                        contract = new YAMLMapper().readTree(text);
                        missed = first(text);
                    } catch (RuntimeException e) {
                        missed = "Step 2: openapi.yaml can't be read yet. Run ./mvnw test, and read what it says of openapi.yaml.";
                    }
                    if (missed != null) {
                        System.out.println("\\nLEFT " + missed);
                    }
                }

                String first(String text) {
                    JsonNode post = contract.path("paths").path("/api/cases/{caseId}/penalties").path("post");
                    if (post.isMissingNode()) {
                        return "Step 2: openapi.yaml does not describe the penalty request yet.";
                    }
                    if (!contract.path("paths").path("/api/cases/{caseId}").has("get")) {
                        return "Step 2: the look-up, GET /api/cases/{caseId}, is no longer in openapi.yaml. Put it back.";
                    }
                    boolean caseId = false;
                    for (JsonNode p : post.path("parameters")) {
                        JsonNode named = follow(p);
                        caseId |= named.path("name").asString("").equals("caseId") && named.path("in").asString("").equals("path")
                                && named.path("required").asBoolean(false);
                    }
                    for (JsonNode p : contract.path("paths").path("/api/cases/{caseId}/penalties").path("parameters")) {
                        caseId |= follow(p).path("name").asString("").equals("caseId");
                    }
                    if (!caseId) {
                        return "Step 2: the request does not say what {caseId} is. Give it the same parameters as the look-up.";
                    }
                    JsonNode body = follow(post.path("requestBody"));
                    if (body.isMissingNode()) {
                        return "Step 2: the request has no requestBody, so a caller can't tell what to send.";
                    }
                    if (!body.path("required").asBoolean(false)) {
                        return "Step 2: requestBody does not say required: true, so a caller may send no body at all.";
                    }
                    JsonNode schema = body.path("content").path("application/json").path("schema");
                    if (schema.isMissingNode()) {
                        return "Step 2: requestBody has no schema for application/json.";
                    }
                    JsonNode shape = follow(schema);
                    if (shape.isMissingNode()) {
                        return "Step 2: the $ref in requestBody points at a block that is not there.";
                    }
                    for (String field : FIELDS) {
                        if (!shape.path("properties").has(field)) {
                            return "Step 2: the request's schema does not name the field " + field + ".";
                        }
                    }
                    if (!fits(schema, GOOD)) {
                        return "Step 2: a good request does not fit your schema. Look at each field's type and rule.";
                    }
                    for (String[] edge : new String[][] {{"unpaidTax", "1.00", "1"}, {"note", "'x'", "1 character"},
                            {"note", "'" + "a".repeat(200) + "'", "200 characters"}, {"workerNo", "'W07'", "W07"}}) {
                        if (!fits(schema, with(edge[0], edge[1]))) {
                            return "Step 2: the schema refuses a value of " + edge[0] + " that the page allows: " + edge[2] + ".";
                        }
                    }
                    for (String field : FIELDS) {
                        if (fits(schema, GOOD.replaceFirst("'" + field + "': ('[^']*'|[0-9.]+)(, )?", "").replace(", }", "}"))) {
                            return "Step 2: the schema lets a request leave out " + field + ". The page says every field must be there.";
                        }
                    }
                    for (String[] bad : new String[][] {{"unpaidTax", "0.99", "below the page's smallest amount"}, {"unpaidTax", "'1480.00'", "that is a string"},
                            {"dueOn", "20260415", "that is a number"}, {"paidOn", "20260702", "that is a number"},
                            {"workerNo", "'15'", "without its W"}, {"workerNo", "'W155'", "with too many digits"}, {"workerNo", "'XW15'", "with a letter too many in front"},
                            {"note", "''", "that is empty"}, {"note", "'" + "a".repeat(201) + "'", "longer than the page allows"}}) {
                        if (fits(schema, with(bad[0], bad[1]))) {
                            return "Step 2: the schema accepts a value of " + bad[0] + " " + bad[2] + ".";
                        }
                    }
                    for (String date : List.of("dueOn", "paidOn")) {
                        if (!follow(shape.path("properties").path(date)).path("format").asString("").equals("date")) {
                            return "Step 2: the schema does not say that " + date + " is a date. A string needs a format for that.";
                        }
                    }
                    for (String field : List.of("unpaidTax", "paidOn", "note")) {
                        if (follow(shape.path("properties").path(field)).path("description").asString("").isBlank()) {
                            return "Step 2: " + field + " has a rule that the page says in words. Give it a description.";
                        }
                    }
                    JsonNode answers = post.path("responses");
                    for (String status : List.of("400", "404", "409", "422")) {
                        if (answers.has(status) && !answers.path(status).path("$ref").asString("").equals("#/components/responses/Error")) {
                            return "Step 3: the answer " + status + " does not point at the shared error block, #/components/responses/Error.";
                        }
                    }
                    JsonNode penalty = follow(answers.path("201").path("content").path("application/json").path("schema"));
                    for (String field : List.of("penaltyId", "caseId", "months", "amount")) {
                        boolean listed = false;
                        for (JsonNode r : penalty.path("required")) {
                            listed |= r.asString("").equals(field);
                        }
                        if (answers.has("201") && !listed) {
                            return "Step 3: the schema of the answer 201 lets " + field + " be missing. The page says it is always there.";
                        }
                    }
                    if (text.lines().anyMatch(l -> l.matches("\\\\s+[2-5][0-9][0-9]:.*"))) {
                        return "Step 3: a status in openapi.yaml stands without its quotation marks. OpenAPI wants \\"201\\", in quotes.";
                    }
                    return null;
                }

                static String with(String field, String value) {
                    return GOOD.replaceFirst("'" + field + "': ('[^']*'|[0-9.]+)", "'" + field + "': " + value);
                }

                boolean fits(JsonNode schema, String body) {
                    ObjectNode whole = schema.deepCopy().asObject();
                    whole.set("components", contract.path("components"));
                    JsonNode sent = new YAMLMapper().readTree(body.replace('\\'', '"'));
                    return SchemaRegistry.withDialect(Dialects.getOpenApi30()).getSchema(whole).validate(sent).isEmpty();
                }

                JsonNode follow(JsonNode node) {
                    String reference = node.path("$ref").asString("");
                    if (reference.isEmpty()) {
                        return node;
                    }
                    return follow(reference.startsWith("#/") ? contract.at(reference.substring(1)) : contract.at("/none"));
                }
            }
            """;

    // ---- steps 5 and 6: the calendar ----

    static void calendar() throws Exception {
        Path jar;
        try (Stream<Path> files = Files.list(copy.resolve("target"))) {
            jar = files.filter(f -> f.toString().endsWith(".jar")).findFirst().orElseThrow();
        }
        HttpServer stub = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        stub.setExecutor(Executors.newCachedThreadPool(task -> {
            Thread thread = new Thread(task);
            thread.setDaemon(true);
            return thread;
        }));
        stub.createContext("/days/", Check::answer);
        stub.start();
        String url = "http://localhost:" + stub.getAddress().getPort();
        try {
            Service service = Service.start(jar, "--casedesk.calendar.url=" + url);
            if (service == null) {
                left.add("Step 5: the service does not start. Start it with step 5's command, and read the lines under APPLICATION FAILED TO START.");
                return;
            }
            try {
                Answer ok = service.ask("2023-04-15");
                Answer error = service.ask("2031-04-15");
                Answer silent = service.ask("2020-04-15");
                if (ok.status != 200 || !ok.body.contains("\"lastDay\":\"2023-04-18\"") || !ok.body.contains("\"moved\":true")) {
                    left.add("Step 6: a date that the calendar answers got " + ok.status + " " + code(ok) + ". It must still be 200, with the last day to pay.");
                }
                if (error.status != 502 || !"CALENDAR_ERROR".equals(code(error))) {
                    left.add("Step 6: a date that the calendar answers with an error got " + error.status + " " + code(error) + ". The page says 502 CALENDAR_ERROR.");
                }
                boolean waits = silent.millis > 4000;
                if (waits) {
                    left.add("Step 5: with a calendar that says nothing, the service waited " + Math.round(silent.millis / 1000.0)
                            + " seconds. The page allows two. Look at read-timeout and setReadTimeout.");
                } else if (silent.millis < 1500) {
                    left.add("Step 5: with a calendar that says nothing, the service gave up after " + silent.millis + " ms. The page allows two seconds.");
                } else {
                    timeout("a calendar that says nothing", silent);
                }
                stub.stop(0);
                Answer missing = service.ask("2023-04-15");
                if (left.stream().noneMatch(l -> l.contains("says nothing got"))) {
                    timeout("a calendar that is not running", missing);
                }
                if (!waits) {
                    limits(jar);
                }
            } finally {
                service.stop();
            }
        } finally {
            stub.stop(0);
        }
    }

    static void timeout(String what, Answer a) {
        if (a.status != 504 || !"CALENDAR_TIMEOUT".equals(code(a))) {
            left.add("Step 5: " + what + " got " + a.status + " " + code(a) + ". The page says 504 CALENDAR_TIMEOUT.");
        } else if (!a.body.contains("The calendar service did not answer in time.")) {
            left.add("Step 5: " + what + " got the right code, and the detail is not the page's.");
        }
    }

    /** The limits come from the settings, and both are given to the connections. */
    static void limits(Path jar) throws Exception {
        String client = Files.readString(copy.resolve("src/main/java/casedesk/calendar/RestCalendarClient.java"));
        String settings = Files.readString(copy.resolve("src/main/resources/application.yml"));
        if (!client.replaceAll("//.*", "").contains("setConnectTimeout(") || !settings.matches("(?s).*\\n\\s+connect-timeout:\\s*\"?(1s|1000ms|1000)\"?\\s.*")) {
            left.add("Step 5: the limit of one second to connect is not in application.yml, or RestCalendarClient does not use it.");
        }
        HttpServer stub = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        stub.setExecutor(Executors.newCachedThreadPool(task -> {
            Thread thread = new Thread(task);
            thread.setDaemon(true);
            return thread;
        }));
        stub.createContext("/days/", Check::answer);
        stub.start();
        try {
            Service service = Service.start(jar, "--casedesk.calendar.url=http://localhost:" + stub.getAddress().getPort(),
                    "--casedesk.calendar.read-timeout=4s");
            if (service == null) {
                return;
            }
            try {
                if (service.ask("2020-04-15").millis < 3500) {
                    left.add("Step 5: with another read-timeout in the settings, the wait does not change. Take the limit from CalendarSettings.");
                }
            } finally {
                service.stop();
            }
        } finally {
            stub.stop(0);
        }
    }

    /** The check's own calendar. It says nothing for 10 seconds about one date, as the supplied one does. */
    static void answer(HttpExchange exchange) throws IOException {
        String asked = exchange.getRequestURI().getPath().substring("/days/".length());
        int status = 200;
        String json = "{\"date\": \"" + asked + "\", \"businessDay\": false, \"nextBusinessDay\": \"2023-04-18\"}";
        if (asked.startsWith("2020")) {
            try {
                Thread.sleep(10_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } else if (asked.startsWith("2031")) {
            status = 404;
            json = "{\"title\": \"Not Found\", \"status\": 404, \"detail\": \"The calendar does not hold 2031.\", \"code\": \"YEAR_NOT_HELD\"}";
        }
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", status == 200 ? "application/json" : "application/problem+json");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }

    record Service(Process process, String at, HttpClient client) {

        static Service start(Path jar, String... settings) throws Exception {
            int port;
            try (ServerSocket free = new ServerSocket(0)) {
                port = free.getLocalPort();
            }
            List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-jar",
                    jar.toString(), "--spring.profiles.active=dev", "--server.port=" + port));
            command.addAll(List.of(settings));
            Process process = new ProcessBuilder(command).directory(copy.toFile()).redirectErrorStream(true)
                    .redirectOutput(copy.resolve("service.log").toFile()).start();
            Service service = new Service(process, "http://localhost:" + port,
                    HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build());
            for (int i = 0; i < 120 && process.isAlive(); i++) {
                try {
                    service.get("/api/cases/1050");
                    return service;
                } catch (IOException e) {
                    Thread.sleep(500);
                }
            }
            service.stop();
            return null;
        }

        Answer ask(String date) throws Exception {
            return get("/api/last-days/" + date);
        }

        Answer get(String path) throws Exception {
            long begin = System.nanoTime();
            HttpResponse<String> answer = client.send(HttpRequest.newBuilder(URI.create(at + path)).timeout(Duration.ofSeconds(30)).build(),
                    HttpResponse.BodyHandlers.ofString());
            return new Answer(answer.statusCode(), answer.body(), (System.nanoTime() - begin) / 1_000_000);
        }

        void stop() throws Exception {
            process.destroy();
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly().waitFor();
            }
        }
    }

    static String code(Answer a) {
        Matcher m = Pattern.compile("\"code\":\"([A-Z_]+)\"").matcher(a.body);
        return m.find() ? m.group(1) : "with no code";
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
