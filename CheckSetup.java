import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * The course's setup check. Run it in a terminal in the course folder: java CheckSetup.java
 *
 * It checks each tool the exercises use: Java 21 or later with its compiler, Git with your name and
 * email, Python 3 for reset.py, and that the workstation reaches Maven Central, where each exercise's
 * Maven wrapper downloads Maven and its plugins. It prints "Setup OK", or "Missing:" and one line for
 * each thing to fix. It builds no project and does not look at VS Code. You do not need to read this code.
 */
public class CheckSetup {

    static final List<String> missing = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        int feature = Runtime.version().feature();
        if (feature < 21) {
            missing.add("Java 21 or later: java -version names " + feature + ". Ask the trainer for JDK 21 on the workstation.");
        }
        need("the Java compiler", "javac", "-version");
        if (need("Git", "git", "--version")) {
            String name = run("git", "config", "--global", "user.name");
            String email = run("git", "config", "--global", "user.email");
            if (name.isBlank() || name.equals("Your Name")) {
                missing.add((name.isBlank() ? "Git has no name" : "Git has the example's name, not yours")
                    + ": run git config --global user.name \"Your Name\", with your own name between the quotation marks");
            }
            if (email.isBlank() || email.equals("you@example.com")) {
                missing.add((email.isBlank() ? "Git has no email" : "Git has the example's email, not yours")
                    + ": run git config --global user.email \"you@example.com\", with your own email between the quotation marks");
            }
        }
        need("Python 3, which reset.py runs on", "python3", "--version");
        try {
            HttpResponse<Void> answer = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build().send(
                HttpRequest.newBuilder(URI.create("https://repo.maven.apache.org/maven2/")).timeout(Duration.ofSeconds(20))
                    .method("HEAD",
                    HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.discarding());
            if (answer.statusCode() >= 400) {
                missing.add("Maven Central answered " + answer.statusCode() + ". Tell the trainer: the Maven wrapper cannot download.");
            }
        } catch (Exception e) {
            missing.add("Maven Central cannot be reached (" + e.getClass().getSimpleName()
                + "). Tell the trainer: the Maven wrapper cannot download.");
        }
        if (missing.isEmpty()) {
            System.out.println("Setup OK: Java " + feature + ", javac, Git with a name and email, and Python 3 are here, "
                + "and Maven Central answers. No project has been built yet: the first exercise does that.");
            return;
        }
        System.out.println("Missing:");
        missing.forEach(line -> System.out.println("- " + line));
        System.exit(1);
    }

    /** True when the command runs; else adds a Missing line. */
    static boolean need(String what, String... command) {
        try {
            Process p = new ProcessBuilder(command).redirectErrorStream(true).start();
            p.getInputStream().readAllBytes();
            if (p.waitFor() == 0) {
                return true;
            }
        } catch (Exception e) {
            // not on PATH
        }
        missing.add(what + ": " + command[0] + " does not run. Tell the trainer.");
        return false;
    }

    /** What a command prints, or "" when it fails. */
    static String run(String... command) {
        try {
            Process p = new ProcessBuilder(command).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes()).strip();
            return p.waitFor() == 0 ? out : "";
        } catch (Exception e) {
            return "";
        }
    }
}
