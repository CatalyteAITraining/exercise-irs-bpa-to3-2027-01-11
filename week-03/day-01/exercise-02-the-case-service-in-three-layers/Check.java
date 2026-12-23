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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The exercise's check. In the exercise folder, run: java Check.java
 *
 * It reads your files and changes none of them. It builds your service into the folder target, starts it twice on a port
 * of its own, sends it requests, and stops it. A service of yours on port 8080 can stay on. It prints
 * "Not yet: N left." and one line for each thing left, or a "Done:" line. You do not need to read this code.
 */
public class Check {

    static final String FOLDER = "week-03/day-01/exercise-02-the-case-service-in-three-layers";
    static final Path CLASSES = Path.of("src/main/java/casedesk/cases");
    static final Path OUTPUT = Path.of("target/check-output.txt");
    static final List<String> left = new ArrayList<>();
    static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    static final List<String> LABELS = List.of("Start 1, the supplied service", "Start 2, with CaseService and no store",
            "The type that Spring could not find, from its error", "Start 3, with the store", "Start 4, with the controller",
            "The status for case 1042 in start 4",
            "The class that gives a new case its number, and what would make that line change",
            "The class that answers 201, and what would make that line change",
            "The class that says there is no such case, and what would make that line change",
            "Start 5, with the profile dev", "The status for case 1042 in start 5",
            "What changed between start 4 and start 5, and in which file");

    record Answer(int status, String body) {}

    static Process service;
    static boolean dev;
    static int port;

    public static void main(String[] args) throws Exception {
        if (!Files.exists(Path.of("Check.java")) || !Files.exists(Path.of("contract.md"))) {
            System.out.println("Not yet: run this check in the exercise folder, " + FOLDER + ", as: java Check.java");
            System.exit(1);
        }
        Runtime.getRuntime().addShutdownHook(new Thread(Check::end));
        boolean all = classes();
        boolean file = Files.exists(Path.of("src/main/resources/application-dev.yml"));
        if (!file) {
            left.add("Step 6: there is no src/main/resources/application-dev.yml yet.");
        }
        if (all && build()) {
            if (start("")) {
                withoutProfile();
            }
            end();
            dev = true;
            if (file && left.stream().noneMatch(l -> l.contains("stops at its start")) && start("dev")) {
                withDev();
            }
            end();
        }
        notes();
        if (!left.isEmpty()) {
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            System.exit(1);
        }
        System.out.println("Done: your three classes answer as the contract says, and Spring connects them.");
    }

    // ---- the three classes ----

    static boolean classes() throws IOException {
        String service = code("CaseService");
        String store = code("InMemoryCaseStore");
        String controller = code("CaseController");
        missing(service, "Step 2", "CaseService");
        missing(store, "Step 3", "InMemoryCaseStore");
        missing(controller, "Step 4", "CaseController");
        if (!service.isEmpty()) {
            if (!asks(service, "CaseService", "CaseStore")) {
                left.add("Step 2: the constructor of CaseService does not ask for a CaseStore, the interface.");
            }
            noNew(service, "Step 2", "CaseService");
        }
        if (!store.isEmpty() && !Pattern.compile("implements\\s+[\\w,\\s]*\\bCaseStore\\b").matcher(store).find()) {
            left.add("Step 3: InMemoryCaseStore does not say that it implements CaseStore.");
        }
        boolean safeParts = store.contains("ConcurrentHashMap") && Pattern.compile("\\bAtomic(Integer|Long)\\b").matcher(store).find();
        if (!store.isEmpty() && !safeParts && Pattern.compile("\\bsynchronized\\b").matcher(store).results().count() < 2) {
            left.add("Step 3: two requests can be in the store at the same moment. Write synchronized after public on each of its methods.");
        }
        if (!controller.isEmpty()) {
            if (Pattern.compile("\\b(\\w*Map\\s*<|new\\s+(java\\.util\\.)?(ArrayList|LinkedList)|SampleCases|LocalDate|new\\s+CaseView|CaseNotFoundException)").matcher(controller).find()) {
                left.add("Step 4: CaseController does work of its own on cases. Which class should keep them, and which should say that there is no such case?");
            }
            if (!asks(controller, "CaseController", "CaseService")) {
                left.add("Step 4: the constructor of CaseController does not ask for a CaseService.");
            }
            if (Pattern.compile("\\b(InMemory)?CaseStore\\b").matcher(controller).find()) {
                left.add("Step 4: CaseController uses the store. Which class should it call?");
            }
            noNew(controller, "Step 4", "CaseController");
        }
        return !service.isEmpty() && !store.isEmpty() && !controller.isEmpty();
    }

    static void missing(String code, String step, String name) {
        if (code.isEmpty()) {
            left.add(step + ": there is no " + CLASSES + "/" + name + ".java yet.");
        }
    }

    static boolean asks(String code, String name, String type) {
        Matcher m = Pattern.compile("\\b" + name + "\\s*\\(((?:[^()]|\\([^()]*\\))*)\\)\\s*\\{").matcher(code);
        return m.find() && Pattern.compile("\\b" + type + "\\b").matcher(m.group(1)).find();
    }

    static void noNew(String code, String step, String name) {
        Matcher m = Pattern.compile("\\bnew\\s+(InMemoryCaseStore|CaseService|CaseController|CaseDeskSettings)\\b").matcher(code);
        if (m.find()) {
            left.add(step + ": " + name + " says new " + m.group(1) + ". Let Spring make it and pass it in.");
        }
    }

    // ---- build and start ----

    static boolean build() throws Exception {
        System.out.println("Building your service. This takes a few seconds, and longer the first time.");
        boolean windows = System.getProperty("os.name").startsWith("Windows");
        List<String> command = new ArrayList<>(windows ? List.of("cmd", "/c", "mvnw.cmd") : List.of("sh", "./mvnw"));
        command.addAll(List.of("-q", "-DskipTests", "package"));
        Process p = new ProcessBuilder(command).redirectErrorStream(true).start();
        p.getOutputStream().close();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (p.waitFor() == 0) {
            return true;
        }
        String error = out.lines().filter(l -> l.contains(".java:")).findFirst()
                .orElse(out.lines().filter(l -> l.contains("ERROR")).findFirst().orElse(""));
        String symbol = error.contains("cannot find symbol")
                ? out.lines().filter(l -> l.contains("symbol:")).findFirst().map(l -> " (" + l.replaceFirst(".*symbol:\\s*", "").strip() + ")").orElse("")
                : "";
        left.add("Your service does not build yet. The first error: "
                + error.replaceFirst("^\\[ERROR]\\s*", "").replaceFirst("^.*/src/main/java/", "") + symbol);
        return false;
    }

    static boolean start(String profile) throws Exception {
        String step = profile.isEmpty() ? "" : "Step 6: with the profile dev, ";
        try (ServerSocket free = new ServerSocket(0)) {
            port = free.getLocalPort();
        }
        List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-jar", "target/case-desk-0.0.1-SNAPSHOT.jar", "--server.port=" + port));
        if (!profile.isEmpty()) {
            command.add("--spring.profiles.active=" + profile);
        }
        ProcessBuilder b = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(OUTPUT.toFile());
        b.environment().keySet().removeIf(k -> k.startsWith("SPRING_") || k.startsWith("CASEDESK_") || k.startsWith("SERVER_"));
        service = b.start();
        for (int i = 0; i < 300; i++) {
            boolean alive = service.isAlive();
            String out = Files.readString(OUTPUT);
            if (out.contains("Started CaseDeskApplication")) {
                return true;
            }
            if (!alive) {
                Matcher m = Pattern.compile("Description:\\s+(.+)").matcher(out);
                left.add((step + "the service stops at its start. ").replaceFirst("^the", "The")
                        + (m.find() ? "Spring says: " + m.group(1).strip() : "Start it yourself, and read its last lines."));
                return false;
            }
            Thread.sleep(200);
        }
        left.add(step + "the service was not ready after a minute. Start it yourself, and look at what it prints.");
        return false;
    }

    static void end() {
        if (service != null && service.isAlive()) {
            service.destroy();
            try {
                if (!service.waitFor(10, TimeUnit.SECONDS)) {
                    service.destroyForcibly();
                }
            } catch (InterruptedException e) {
                service.destroyForcibly();
            }
        }
    }

    // ---- the answers ----

    static void withoutProfile() throws Exception {
        Answer none = get("1042");
        if (none.status == 200 && none.body.isBlank()) {
            left.add("Step 2: GET /api/cases/1042 without a profile answers 200 with nothing in it. "
                    + "What does CaseService do when the store finds no case?");
        } else if (none.status == 200) {
            left.add("Step 3: without a profile, the service already holds case 1042. When does the store take the sample cases?");
        } else if (none.status != 404) {
            left.add("Step 4: GET /api/cases/1042 without a profile answers " + none.status + ", and the contract says 404.");
        }
        if (opens("1053", "R-1006", "math error", "45.00") && opens("1054", "R-1003", "late filing", "0.10")
                && opens("1055", "R-1002", "missing form", "310.40")) {
            Answer first = get("1053");
            if (first.status != 200 || !field(first.body, "issue").equals("math error")) {
                left.add("Step 5: after more cases are opened, GET /api/cases/1053 does not give the first one any more.");
            }
        }
    }

    static void withDev() throws Exception {
        String[][] samples = {{"1042", "R-1001", "income mismatch", "open", "2026-06-02", "1250.00"},
            {"1052", "R-1004", "late payment", "closed", "2026-08-10", "0.00"}};
        for (String[] s : samples) {
            Answer a = get(s[0]);
            if (a.status != 200) {
                left.add("Step 6: with the profile dev, GET /api/cases/" + s[0] + " answers " + a.status + ", and the contract says 200. "
                        + "Look at the annotations and the path in CaseController, at application-dev.yml, and at when the store takes the sample cases.");
                return;
            }
            String wrong = wrong(a.body, s);
            if (wrong != null) {
                left.add("Step 6: with the profile dev, case " + s[0] + " is not the sample case: " + wrong);
                return;
            }
        }
        if (left.stream().noneMatch(l -> l.startsWith("Step 5"))) {
            opens("1053", "R-1005", "late payment", "18.25");
        }
        int unknown = get("9999").status;
        if (unknown != 404) {
            left.add("Step 4: with the profile dev, GET /api/cases/9999 answers " + unknown + ", and the contract says 404.");
        }
    }

    static boolean opens(String number, String returnNo, String issue, String balance) throws Exception {
        String step = "Step 5: " + (dev ? "with the profile dev, " : "");
        Answer a = send(HttpRequest.newBuilder(uri("/api/cases")).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"returnNo\": \"" + returnNo + "\", \"issue\": \"" + issue
                        + "\", \"balanceDue\": " + balance + "}")));
        if (a.status != 201) {
            left.add(step + "POST /api/cases answers " + a.status + ", and the contract says 201.");
            return false;
        }
        String[] wanted = {number, returnNo, issue, "open", LocalDate.now().toString(), balance};
        String wrong = wrong(a.body, wanted);
        if (wrong != null) {
            left.add(step + "a new case is not as the contract says: " + wrong);
            return false;
        }
        Answer again = get(number);
        if (again.status != 200 || wrong(again.body, wanted) != null) {
            left.add(step + "case " + number + " was opened, and then GET /api/cases/" + number + " answers " + again.status
                    + (again.status == 200 ? " with another case." : "."));
            return false;
        }
        return true;
    }

    /** What is wrong with a case in JSON, or null. */
    static String wrong(String body, String[] wanted) {
        String[] names = {"caseId", "returnNo", "issue", "status", "openedOn", "balanceDue"};
        for (int i = 0; i < names.length; i++) {
            String got = field(body, names[i]);
            boolean same = names[i].equals("balanceDue")
                    ? got.matches("-?\\d+(\\.\\d+)?") && new BigDecimal(got).compareTo(new BigDecimal(wanted[i])) == 0
                    : got.equals(wanted[i]);
            if (!same) {
                return names[i] + " is " + (got.isEmpty() ? "missing" : got) + ", and should be " + wanted[i] + ".";
            }
        }
        return null;
    }

    static String field(String body, String name) {
        Matcher m = Pattern.compile("\"" + name + "\"\\s*:\\s*(\"[^\"]*\"|[^,}\\s]+)").matcher(body);
        if (!m.find()) {
            return "";
        }
        return name.equals("balanceDue") ? m.group(1) : m.group(1).replace("\"", "");
    }

    static Answer get(String id) throws Exception {
        return send(HttpRequest.newBuilder(uri("/api/cases/" + id)).GET());
    }

    static URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    static Answer send(HttpRequest.Builder request) throws Exception {
        HttpResponse<String> r = HTTP.send(request.timeout(Duration.ofSeconds(20)).build(), HttpResponse.BodyHandlers.ofString());
        return new Answer(r.statusCode(), r.body());
    }

    // ---- notes.md ----

    static void notes() throws IOException {
        List<String> blank = new ArrayList<>();
        for (String label : LABELS) {
            if (note(label).isBlank()) {
                blank.add("\"" + label + "\"");
            }
        }
        if (!blank.isEmpty()) {
            left.add("notes.md: nothing is written yet after " + String.join(", ", blank) + ".");
        }
        String type = note(LABELS.get(2));
        if (!type.isBlank() && !Pattern.compile("\\bCaseStore\\b").matcher(type).find()) {
            left.add("Step 2, notes.md: this is not the type that Spring could not find. In the line under Description:, "
                    + "it stands after \"a bean of type\".");
        }
        String four = note(LABELS.get(5));
        if (!four.isBlank() && !four.contains("404")) {
            left.add("Step 4, notes.md: for case 1042 in start 4, a right service answers another status. Ask it again.");
        }
        holds(LABELS.get(6), "store");
        holds(LABELS.get(7), "controller");
        holds(LABELS.get(8), "service");
        String five = note(LABELS.get(10));
        if (!five.isBlank() && !five.contains("200")) {
            left.add("Step 6, notes.md: for case 1042 in start 5, a right service answers another status. Ask it again.");
        }
        String file = note(LABELS.get(11)).toLowerCase(Locale.ROOT);
        if (!file.isBlank() && !file.contains("application-dev")) {
            left.add("Step 6, notes.md: the last line does not name the file that made the difference.");
        }
    }

    static void holds(String label, String layer) throws IOException {
        String text = note(label).toLowerCase(Locale.ROOT);
        if (text.isBlank()) {
            return;
        }
        if (!text.contains(layer)) {
            left.add("Step 5, notes.md: one of your three classes holds this line, and it is not the one you wrote: \"" + label + "\". Find it in your code.");
        } else if (text.replaceAll("[^a-z0-9 ]", " ").strip().split("\\s+").length < 4) {
            left.add("Step 5, notes.md: you named the class. Say too what would make the line change: \"" + label + "\".");
        }
    }

    /** The text after a label of notes.md, on its line or under it, up to the next label. */
    static String note(String label) throws IOException {
        String text = read(Path.of("notes.md"));
        int from = text.indexOf(label);
        if (from < 0) {
            return "";
        }
        int to = text.length();
        for (String next : LABELS) {
            int at = text.indexOf("\n" + next);
            if (at > from && at < to) {
                to = at;
            }
        }
        return text.substring(from + label.length(), to).replaceFirst("^\\s*:", "").strip();
    }

    // ---- helpers ----

    static String read(Path p) throws IOException {
        return Files.exists(p) ? new String(Files.readAllBytes(p), StandardCharsets.UTF_8).replace("\r\n", "\n") : "";
    }

    static String code(String name) throws IOException {
        return read(CLASSES.resolve(name + ".java")).replaceAll("(?s)/\\*.*?\\*/", " ").replaceAll("//[^\\n]*", "").strip();
    }
}
