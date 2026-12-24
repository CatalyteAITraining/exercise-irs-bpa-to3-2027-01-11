import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * The exercise's check. Run it in the exercise folder: java Check.java
 *
 * It copies your project to a temporary folder and runs your PenaltyApiTests there several times, on the same kind of
 * database as your own runs. The first time nothing is changed, and your tests must pass. After that it changes one
 * thing each time, such as taking the saved note away after the answer is sent, and at least one of your tests must
 * fail. It prints "Not yet: N left." and one line for each thing left, or a "Done:" line. You do not need to read
 * this code.
 */
public class Check {

    static final String FOLDER = "week-03/day-04/exercise-01-a-test-that-looks";
    static final String TESTS = "src/test/java/casedesk/penalties/PenaltyApiTests.java";
    static final List<String> left = new ArrayList<>();
    static Path copy;

    record Run(int exit, String out) {}

    public static void main(String[] args) throws Exception {
        Path here = Path.of("").toAbsolutePath();
        if (!Files.exists(here.resolve("what-i-saw.md")) || !Files.exists(here.resolve("pom.xml"))) {
            System.out.println("Not yet: run this check in the exercise folder, " + FOLDER + ", as: java Check.java");
            System.exit(1);
        }
        if (!Files.exists(here.resolve(TESTS))) {
            System.out.println("Not yet: there is no file " + TESTS + ". Put it back with git restore, and write your tests in it.");
            System.exit(1);
        }
        if (Files.readString(here.resolve(TESTS)).replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)//.*$", "").contains("Transactional")) {
            left.add("Step 2: take @Transactional off your tests. With it, they cannot see whether the service saves both rows for good.");
        }
        copy = Files.createTempDirectory("tests-check-");
        try {
            for (String name : List.of("src", "pom.xml", "mvnw", ".mvn", "openapi.yaml", "what-i-saw.md")) {
                copyTree(here.resolve(name), copy.resolve(name));
            }
            if (saves()) {
                tests();
            }
            sawIt();
        } catch (Stop stop) {
            System.exit(1);
        } finally {
            remove(copy);
        }
        if (!left.isEmpty()) {
            left.sort(Comparator.naturalOrder());
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            System.exit(1);
        }
        System.out.println("Done: your tests fail when a save is lost, and when a refused request leaves something behind.");
    }

    /** Both saves are back in the service. */
    static boolean saves() throws IOException {
        String service = Files.readString(copy.resolve("src/main/java/casedesk/penalties/PenaltyService.java"))
                .replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)//.*$", "");
        boolean both = true;
        if (!service.contains("notes.add(")) {
            left.add("Step 3: the note's save is still taken out of PenaltyService. Put it back.");
            both = false;
        }
        if (!service.contains("penalties.save(")) {
            left.add("Step 4: the penalty's save is still taken out of PenaltyService. Put it back.");
            both = false;
        }
        if (!both) {
            left.add("Steps 2 and 5: your tests are not checked yet. They need both saves.");
        }
        return both;
    }

    static void tests() throws Exception {
        Path main = copy.resolve("src/main/java/casedesk/AfterTheAnswer.java");
        Files.writeString(main, FILTER);
        Files.writeString(copy.resolve("src/test/java/casedesk/CheckRuns.java"), RUNS);
        Path pom = copy.resolve("pom.xml");
        Files.writeString(pom, Files.readString(pom).replace("  </dependencies>\n\n  <build>",
                "    <dependency><groupId>org.junit.platform</groupId><artifactId>junit-platform-launcher</artifactId><scope>test</scope></dependency>\n"
                + "  </dependencies>\n\n  <build>").replace("  </dependencies>\r\n\r\n  <build>",
                "    <dependency><groupId>org.junit.platform</groupId><artifactId>junit-platform-launcher</artifactId><scope>test</scope></dependency>\n"
                + "  </dependencies>\n\n  <build>"));
        Run run = run("sh", "mvnw", "-B", "-Dtest=CheckRuns", "test");
        Path result = copy.resolve("runs.txt");
        if (!Files.exists(result)) {
            stopped(run);
        }
        List<String> lines = Files.readAllLines(result, StandardCharsets.UTF_8);
        List<String> before = of(lines, "NOTHING");
        boolean cleansUp = Pattern.compile("(?is)(DELETE\\s+FROM|TRUNCATE)\\s[^\";]*late_payment_penalty")
                .matcher(Files.readString(copy.resolve(TESTS)).replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)//.*$", "")).find();
        String cleanUp = "Step 2: nothing deletes the penalties before each test yet. Write that line in startWithNoPenalties.";
        if (!cleansUp) {
            left.add(cleanUp);
        }
        for (String line : before) {
            if (line.startsWith("FAILED")) {
                if (line.contains("Could not find a valid Docker environment") || line.contains("ApplicationContext")) {
                    noDatabase(run);
                }
                if (!cleansUp) {
                    left.add("Steps 2 and 5: your tests are not checked further. They need that line first.");
                    return;
                }
                String[] part = line.split("\t", 3);
                left.add("Step 2: on the service as supplied, your test " + part[1] + " fails: " + part[2]);
                return;
            }
        }
        if (before.stream().noneMatch(l -> l.equals("ANSWER\t201"))) {
            left.add("Step 2: no test sends a request that is answered with 201.");
            return;
        }
        if (of(lines, "NOTHING_AGAIN").stream().anyMatch(l -> l.startsWith("FAILED"))) {
            if (!cleansUp) {
                left.add("Steps 2 and 5: your tests are not checked further. They need that line first.");
            } else {
                left.add("Step 5: your tests pass once, and fail when old rows are in the tables. Both DELETE lines belong in the method under @BeforeEach, and each ends with .update().");
            }
            return;
        }
        must(lines, "OTHER_201", "Step 2: when a good request is answered with 200 in place of 201, your tests still pass. Say which status you expect.");
        if (must(lines, "PENALTY_GONE", "Step 2: the penalty's row is taken away after the answer is sent, and your tests still pass. Look in late_payment_penalty.")) {
            must(lines, "PENALTY_OTHER", "Step 2: another amount is saved than the answer shows, and your tests still pass. Compare the saved amount with the one you worked out.");
        }
        if (must(lines, "NOTE_GONE", "Step 2: the note's row is taken away after the answer is sent, and your tests still pass. Look in case_note.")) {
            must(lines, "NOTE_OTHER", "Step 2: another text is saved than the one you sent, and your tests still pass. Compare the saved note with it.");
        }
        if (before.stream().noneMatch(l -> l.equals("ANSWER\t400"))) {
            left.add("Step 5: no test sends a request that is answered with 400 yet.");
            return;
        }
        must(lines, "OTHER_400", "Step 5: when the refusal has the status 409 in place of 400, your tests still pass. Say which status you expect.");
        must(lines, "OTHER_CODE", "Step 5: when the refusal has another code, your tests still pass. Say which code you expect.");
        must(lines, "REFUSED_BUT_PENALTY", "Step 5: a refused request leaves a penalty behind, and your tests still pass. Look in late_payment_penalty.");
        must(lines, "REFUSED_BUT_NOTE", "Step 5: a refused request leaves a note behind, and your tests still pass. Look in case_note.");
    }

    static List<String> of(List<String> lines, String change) {
        return lines.stream().filter(l -> l.startsWith(change + "\t")).map(l -> l.substring(change.length() + 1)).toList();
    }

    static boolean must(List<String> lines, String change, String message) {
        boolean fails = of(lines, change).stream().anyMatch(l -> l.startsWith("FAILED"));
        if (!fails) {
            left.add(message);
        }
        return fails;
    }

    // ---- what-i-saw.md ----

    static void sawIt() throws IOException {
        String text = Files.readString(copy.resolve("what-i-saw.md"));
        String[] half = text.split("With the penalty's save taken out", 2);
        String[][] asked = {{"Step 3", half[0], "case_note"}, {"Step 4", half.length > 1 ? half[1] : "", "late_payment_penalty"}};
        for (String[] a : asked) {
            Matcher status = Pattern.compile("the status in the answer *= *(\\d+)").matcher(a[1]);
            Matcher rows = Pattern.compile("rows the look found in " + a[2] + " *= *(\\d+)").matcher(a[1]);
            if (!status.find() || !rows.find()) {
                left.add(a[0] + ": in what-i-saw.md, write the status and the number of rows as numbers.");
            } else if (!status.group(1).equals("201") || !rows.group(1).equals("0")) {
                left.add(a[0] + ": what-i-saw.md says status " + status.group(1) + " and " + rows.group(1) + " rows. Take the save out once more:"
                        + " which line of your test failed, and which lines above it passed?");
            }
        }
        Matcher cleanUp = Pattern.compile("the clean-up must[ \\t]*([^\\n]*)").matcher(text);
        if (!cleanUp.find() || cleanUp.group(1).strip().split("\\s+").length < 4) {
            left.add("Step 5: in what-i-saw.md, finish the sentence about the clean-up. Keep the words that are there.");
        }
        Matcher end = Pattern.compile("So a test that reads only the answer[ \\t]*([^\\n]*)").matcher(text);
        if (!end.find() || end.group(1).strip().split("\\s+").length < 4) {
            left.add("Step 6: in what-i-saw.md, finish the last sentence.");
        }
    }

    // ---- when nothing ran ----

    static class Stop extends Exception {}

    static void stopped(Run run) throws Stop {
        System.out.println("Not yet: the project does not build.");
        run.out.lines().filter(l -> l.startsWith("[ERROR]")).limit(4)
                .forEach(l -> System.out.println(l.replace(copy + "/", "")));
        System.out.println("A line above names a file, then [line,column]. Correct the first one, then run java Check.java again.");
        throw new Stop();
    }

    static void noDatabase(Run run) throws Stop {
        System.out.println("Not yet: the service did not start for the tests, so nothing is checked.");
        for (String sign : List.of("Could not find a valid Docker environment", "The tests empty this database[^\\n]*", "FATAL: [^\\n]*",
                "Connection to [^\\n]* refused", "Schema validation: [^\\n]*", "ERROR: [^\\n]*", "Caused by: [^\\n]*")) {
            Matcher m = Pattern.compile(sign).matcher(run.out);
            if (m.find()) {
                System.out.println(m.group().strip());
                break;
            }
        }
        System.out.println("If containers do not run on your workstation, type this in this terminal, then try again: source ../ordinary-database.sh");
        throw new Stop();
    }

    // ---- what the copy gets ----

    /** Changes one thing after the service has answered. The service itself is not touched. */
    static final String FILTER = """
            package casedesk;

            import java.io.IOException;
            import java.nio.charset.StandardCharsets;
            import java.util.ArrayList;
            import java.util.List;

            import jakarta.servlet.FilterChain;
            import jakarta.servlet.ServletException;
            import jakarta.servlet.http.HttpServletRequest;
            import jakarta.servlet.http.HttpServletResponse;
            import org.springframework.jdbc.core.simple.JdbcClient;
            import org.springframework.stereotype.Component;
            import org.springframework.web.filter.OncePerRequestFilter;
            import org.springframework.web.util.ContentCachingResponseWrapper;

            @Component
            public class AfterTheAnswer extends OncePerRequestFilter {

                public static volatile String change = "NOTHING";
                public static final List<Integer> answers = new ArrayList<>();
                private final JdbcClient jdbc;

                public AfterTheAnswer(JdbcClient jdbc) {
                    this.jdbc = jdbc;
                }

                @Override
                protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                        throws ServletException, IOException {
                    ContentCachingResponseWrapper answer = new ContentCachingResponseWrapper(response);
                    chain.doFilter(request, answer);
                    if (!request.getRequestURI().endsWith("/penalties")) {
                        answer.copyBodyToResponse();
                        return;
                    }
                    answers.add(answer.getStatus());
                    String body = new String(answer.getContentAsByteArray(), StandardCharsets.UTF_8);
                    if (answer.getStatus() == 201) {
                        switch (change) {
                            case "PENALTY_GONE" -> jdbc.sql("DELETE FROM late_payment_penalty").update();
                            case "PENALTY_OTHER" -> jdbc.sql("UPDATE late_payment_penalty SET amount = amount + 1").update();
                            case "NOTE_GONE" -> jdbc.sql("DELETE FROM case_note").update();
                            case "NOTE_OTHER" -> jdbc.sql("UPDATE case_note SET note = 'Another note.'").update();
                            case "OTHER_201" -> answer.setStatus(200);
                            default -> { }
                        }
                    } else if (answer.getStatus() == 400) {
                        switch (change) {
                            case "REFUSED_BUT_PENALTY" -> jdbc.sql("INSERT INTO late_payment_penalty (case_id, unpaid_tax, due_on, paid_on, months, amount)"
                                    + " SELECT CAST(:id AS integer), 1480.00, DATE '2026-04-15', DATE '2026-07-02', 3, 22.20").param("id", caseId(request)).update();
                            case "REFUSED_BUT_NOTE" -> jdbc.sql("INSERT INTO case_note (case_id, worker_no, note) VALUES (CAST(:id AS integer), 'W15', 'Left behind.')")
                                    .param("id", caseId(request)).update();
                            case "OTHER_400" -> answer.setStatus(409);
                            case "OTHER_CODE" -> body = body.replace("CHECK_THE_FIELDS", "ANOTHER_CODE");
                            default -> { }
                        }
                    }
                    answer.resetBuffer();
                    answer.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
                    answer.copyBodyToResponse();
                }

                private static String caseId(HttpServletRequest request) {
                    return request.getRequestURI().split("/")[3];
                }
            }
            """;

    /** Runs the learner's tests once for each change, in one start of the service. */
    static final String RUNS = """
            package casedesk;

            import java.nio.file.Files;
            import java.nio.file.Path;
            import java.util.ArrayList;
            import java.util.List;

            import org.junit.jupiter.api.Test;
            import org.junit.platform.engine.TestExecutionResult;
            import org.junit.platform.engine.discovery.DiscoverySelectors;
            import org.junit.platform.launcher.TestExecutionListener;
            import org.junit.platform.launcher.TestIdentifier;
            import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
            import org.junit.platform.launcher.core.LauncherFactory;

            class CheckRuns {

                @Test
                void runsThemAll() throws Exception {
                    List<String> lines = new ArrayList<>();
                    for (String change : List.of("NOTHING", "OTHER_201", "PENALTY_GONE", "PENALTY_OTHER", "NOTE_GONE", "NOTE_OTHER",
                            "OTHER_400", "OTHER_CODE", "REFUSED_BUT_PENALTY", "REFUSED_BUT_NOTE", "NOTHING_AGAIN")) {
                        AfterTheAnswer.change = change;
                        AfterTheAnswer.answers.clear();
                        LauncherFactory.create().execute(LauncherDiscoveryRequestBuilder.request()
                                .selectors(DiscoverySelectors.selectClass("casedesk.penalties.PenaltyApiTests")).build(),
                                new TestExecutionListener() {
                                    @Override
                                    public void executionFinished(TestIdentifier test, TestExecutionResult result) {
                                        String why = result.getThrowable().map(Throwable::toString).orElse("").replaceAll("\\\\s+", " ");
                                        why = why.replaceFirst("^[\\\\w.]+(Error|Exception): ", "");
                                        if (!test.isTest() && why.isEmpty()) {
                                            return;
                                        }
                                        lines.add(change + "\\t" + (result.getStatus() == TestExecutionResult.Status.SUCCESSFUL ? "PASSED" : "FAILED")
                                                + "\\t" + test.getDisplayName() + "\\t" + (why.length() > 260 ? why.substring(0, 260) + "..." : why));
                                    }
                                });
                        AfterTheAnswer.answers.forEach(a -> lines.add(change + "\\tANSWER\\t" + a));
                    }
                    Files.write(Path.of("runs.txt"), lines);
                }
            }
            """;

    // ---- tools ----

    static Run run(String... command) throws Exception {
        Path out = Files.createTempFile("check-", ".txt");
        try {
            Process p = new ProcessBuilder(command).directory(copy.toFile()).redirectErrorStream(true).redirectOutput(out.toFile()).start();
            int exit = p.waitFor();
            return new Run(exit, Files.readString(out, StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new Run(127, "[ERROR] " + e.getMessage());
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
