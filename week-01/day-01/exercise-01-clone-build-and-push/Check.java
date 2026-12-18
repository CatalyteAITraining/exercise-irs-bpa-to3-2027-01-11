import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

/**
 * The exercise's check. In the folder practice, run: java ../Check.java
 *
 * It reads your repository with Git and changes nothing in it. It looks at what main holds on the repository
 * you cloned from, copies the files of that commit into a temporary folder, and builds, tests and runs them there
 * with the commit's own ./mvnw. It looks for your lines in notes.txt, and for no other file changed. It prints "Not yet: N left." and one line for
 * each thing left, or a "Done:" line. When all it could look at is right and it could not see whether the commit is
 * pushed, it prints an "Almost:" line and how to check again. You do not need to read this code.
 */
public class Check {

    /** The supplied commit, as start.py makes it. */
    static final String START_ID = "f0931200506efaaa1d57f1025c368a1a0594107c";
    static final String START = START_ID.substring(0, 7);
    static final String FOLDER = "exercise-01-clone-build-and-push";
    static final String RESET = "To start the exercise again, run this in the course folder: python3 reset.py week-01/day-01/" + FOLDER;
    static final String NOTES = "notes.txt";
    static final String PROGRAM = "src/main/java/ShowReturn.java";
    static final String LINE = "Return SYN-0042: tax 6584.25, payments 5350.00";
    static final String AGAIN = " Then commit (step 3) and push (step 4).";

    static final List<String> left = new ArrayList<>();
    static final List<String> details = new ArrayList<>();
    static final List<String> notes = new ArrayList<>();

    static Path folder;
    static Path work;

    public static void main(String[] args) throws Exception {
        folder = Path.of("").toAbsolutePath();
        while (folder != null && !isExercise(folder)) {
            folder = folder.getParent();
        }
        if (folder == null) {
            System.out.println("Not yet: run this check in the folder practice of the exercise, week-01/day-01/" + FOLDER
                    + "/practice, as: java ../Check.java");
            System.exit(1);
        }
        work = folder.resolve("practice");
        if (haveClone()) {
            checkRepository();
        } else {
            left.add("notes.txt has none of your lines yet (step 2).");
            left.add("There is no commit of yours yet (step 3).");
            left.add("Nothing of yours is pushed yet (step 4).");
        }
        boolean done = left.isEmpty() && unseen == null;
        if (done) {
            System.out.println("Done: your commit of notes.txt is on main at the repository you cloned from, and a fresh copy of it "
                    + "builds, passes its test and runs.");
        } else if (left.isEmpty()) {
            System.out.println("Almost: a fresh copy of your commit builds, passes its tests and runs. The check could not see "
                    + "whether the commit is pushed.");
            System.out.println("- " + unseen);
        } else {
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            details.forEach(System.out::println);
            if (unseen != null) {
                System.out.println("Note: " + unseen);
            }
        }
        if (left.isEmpty() && !untracked.isEmpty()) {
            System.out.println("Note: git status also lists " + some(untracked) + " as untracked, which means in no commit. The check "
                    + "does not count that. If it belongs to your work, add and commit it (step 3), and push (step 4).");
        }
        notes.forEach(System.out::println);
        System.exit(done ? 0 : 1);
    }

    static boolean isExercise(Path p) {
        return Files.isRegularFile(p.resolve("start.py")) && Files.isRegularFile(p.resolve("Check.java"))
                && Files.isDirectory(p.resolve("history/start"));
    }

    // ---- Step 1: the clone ----------------------------------------------------------------------------

    static boolean haveClone() throws Exception {
        if (Files.exists(work.resolve(".git"))) {
            if (git("cat-file", "-e", START_ID + "^{commit}").ok()) {
                return true;
            }
            left.add("The folder practice is not a clone of this exercise's repository. If it holds work you want, move it out of "
                    + "the exercise folder first. " + RESET + " (step 1).");
            return false;
        }
        String other = null;
        try (Stream<Path> all = Files.list(folder)) {
            for (Path p : all.filter(q -> Files.exists(q.resolve(".git"))).toList()) {
                other = p.getFileName().toString();
            }
        }
        if (other != null) {
            left.add("Your clone is in the folder " + other + ", and the steps use the name practice. In the exercise folder, "
                    + "run: mv " + other + " practice (step 1).");
        } else if (Files.isDirectory(folder.resolve("practice.git"))) {
            left.add("There is no clone in the folder practice yet. In the exercise folder, run: git clone practice.git (step 1).");
        } else {
            left.add("There is no practice repository yet. In the exercise folder, run: python3 start.py (step 1).");
        }
        return false;
    }

    // ---- Steps 3 and 4: what is committed, and what is pushed -------------------------------------------

    /** Why the check could not see whether the commit is pushed, and how to check again; null when it could. */
    static String unseen;
    /** New files that git status lists and no commit holds. They are named, and not counted against the work. */
    static List<String> untracked = List.of();

    static void checkRepository() throws Exception {
        String head = git("rev-parse", "--quiet", "--verify", "HEAD").text();
        String symbolic = git("symbolic-ref", "--quiet", "HEAD").text();
        String branch = symbolic.startsWith("refs/heads/") ? symbolic.substring("refs/heads/".length()) : null;
        List<String> status = git("status", "--porcelain", "--untracked-files=normal").output().lines().toList();
        List<String> changed = status.stream().filter(s -> !s.startsWith("??")).map(s -> s.substring(3)).toList();
        untracked = status.stream().filter(s -> s.startsWith("??")).map(s -> s.substring(3)).toList();
        String pushed = remoteMain();
        boolean local = pushed != null && git("cat-file", "-e", pushed + "^{commit}").ok();

        if (own(head) == 0 && (!local || own(pushed) == 0) && (pushed == null || local)) {
            nothingCommitted(head, changed);
            return;
        }
        if (!changed.isEmpty()) {
            left.add("git status lists " + some(changed) + ", whose changes are in no commit. Run git add and git commit for a "
                    + "change you want (step 3), and git restore for one you do not.");
        }
        String shared = Files.isDirectory(folder.resolve("practice.git")) ? "../practice.git" : "<your repository's address>";
        if (remote == null) {
            left.add("Your clone no longer knows the repository it came from. Run: git remote add origin " + shared
                    + ". Then run: git push -u origin main (step 4).");
        } else if (itself) {
            left.add("In your clone, " + remote + " is the clone itself, so git push sends your commit nowhere. Run: git remote set-url "
                    + remote + " " + shared + ". Then run: git push (step 4).");
        } else if (pushed == null && unseen == null) {
            left.add("The repository you cloned from, " + remote + ", has no branch main. Your own commit is safe in your clone. Run: "
                    + "git push " + remote + " main (step 4).");
        } else if (pushed != null && !local) {
            movedOn(head);
        } else if (pushed != null && !isAncestor(START_ID, pushed)) {
            left.add("main on " + remote + " no longer holds the supplied commit " + START + ", so its history was rewritten. "
                    + (isAncestor(START_ID, head) ? "Your clone still holds it. Run: " : "Run git reset --soft " + START
                            + ": your files stay as they are. Then run git commit (step 3), and then: ")
                    + "git push --force " + remote + " main (step 4). Use --force only in a repository that is yours alone.");
        } else if (!isAncestor(START_ID, head)) {
            left.add("The supplied commit " + START + " is no longer under yours, as after git commit --amend. Run git reset --soft "
                    + START + ": your files stay as they are. Then run git commit (step 3) and git push (step 4).");
        } else if (pushed != null && !isAncestor(head, pushed)) {
            left.add("main".equals(branch)
                    ? "Your last commit, " + head.substring(0, 7) + ", is not pushed. Run: git push (step 4)."
                    : "Your last commit, " + head.substring(0, 7) + ", is " + (branch == null ? "on no branch" : "on the branch "
                            + branch) + ", and main on " + remote + " does not have it. Run git switch main, then git merge "
                            + (branch == null ? head.substring(0, 7) : branch) + ", then git push (step 4).");
        }
        if (own(head) == 0 && !local) {
            return;
        }
        boolean all = local && isAncestor(head, pushed);
        checkCommit(all ? pushed : head);
    }

    /** main on the remote is at a commit the clone does not have: someone pushed after the learner, or the learner from elsewhere. */
    static void movedOn(String head) throws Exception {
        String newer = "main on " + remote + " holds a newer commit that your clone does not have";
        if (own(head) == 0) {
            left.add(newer + ", and your clone holds no commit of yours. Run git pull, then this check again (step 4).");
        } else if (!isAncestor(START_ID, head)) {
            left.add("The supplied commit " + START + " is no longer under yours, as after git commit --amend, and " + newer
                    + ". Tell your trainer (step 4).");
        } else if (isAncestor(head, "refs/remotes/" + remote + "/main")) {
            unseen = "Your clone's own record says that you pushed it. But " + newer + ", so the check cannot see whether yours is still "
                    + "under it. Run git pull, then this check again.";
        } else {
            left.add("Your last commit, " + head.substring(0, 7) + ", is not pushed, and " + newer + ". Run: git pull --no-rebase "
                    + "--no-edit. Then run: git push (step 4).");
        }
    }

    static void nothingCommitted(String head, List<String> changed) throws Exception {
        for (String name : git("for-each-ref", "--format=%(refname)", "refs/heads").text().lines().toList()) {
            if (own(name) > 0) {
                String other = name.substring("refs/heads/".length());
                left.add("Your commit is on the branch " + other + ", and main does not have it. Run git switch main, then git "
                        + "merge " + other + ", then git push (step 4).");
                return;
            }
        }
        if (changed.contains(NOTES)) {
            left.add("notes.txt is changed, and the change is in no commit. Run git add notes.txt and git commit (step 3).");
        } else {
            left.add("notes.txt has none of your lines yet. If you wrote them, save the file (step 2).");
            left.add("There is no commit of yours yet (step 3).");
        }
        List<String> rest = changed.stream().filter(s -> !s.equals(NOTES)).toList();
        if (!rest.isEmpty()) {
            left.add("git status lists " + some(rest) + " as changed too. This exercise changes only notes.txt. Run: git restore "
                    + rest.get(0) + " (step 3).");
        }
        left.add("Nothing of yours is pushed yet (step 4).");
    }

    /** How many commits a commit or branch holds beyond the supplied one. */
    static int own(String commit) throws Exception {
        String n = git("rev-list", "--count", commit, "^" + START_ID).text();
        return n.isEmpty() ? 0 : Integer.parseInt(n);
    }

    static boolean isAncestor(String a, String b) throws Exception {
        return git("merge-base", "--is-ancestor", a, b).ok();
    }

    /** The name of the repository that main is pushed to, most often origin; null when the clone has none. */
    static String remote;

    static void findRemote() throws Exception {
        List<String> all = git("remote").text().lines().toList();
        String mains = git("config", "branch.main.remote").text();
        remote = all.contains(mains) ? mains : all.isEmpty() ? null : all.size() == 1 || !all.contains("origin") ? all.get(0) : "origin";
    }

    /** True when the clone's remote is the clone. */
    static boolean itself;

    /** The commit that main is at on the repository the clone came from, or null when it has no main or is the clone itself. */
    static String remoteMain() throws Exception {
        findRemote();
        if (remote == null) {
            return null;
        }
        String url = git("ls-remote", "--get-url", remote).text();
        Path place = placeOf(url);
        itself = place != null && Files.exists(place) && Stream.of(work, work.resolve(".git")).anyMatch(p -> same(p, place));
        if (itself) {
            return null;
        }
        Run r = git(20, "ls-remote", "--heads", remote);
        if (r.ok()) {
            return r.output().lines().filter(l -> l.endsWith("\trefs/heads/main")).map(l -> l.substring(0, l.indexOf('\t')))
                    .findFirst().orElse(null);
        }
        unseen = "The repository you cloned from, " + remote + ", could not be reached. "
                + (place == null || Files.exists(place) ? "Run this check again in a minute. If it says the same, tell your trainer."
                : Files.isDirectory(folder.resolve("practice.git")) ? "Your clone looks for it in another place. Run: git remote set-url "
                        + remote + " ../practice.git. Then run git push, and this check again."
                : "Its folder is gone. To make it again, run: git init --bare -b main " + (place.equals(folder.resolve("practice.git"))
                        ? "../practice.git" : "\"" + place + "\"") + ". Then run git push, and this check again.");
        String known = git("rev-parse", "--quiet", "--verify", "refs/remotes/" + remote + "/main").text();
        return known.isEmpty() ? null : known;
    }

    /** The folder that a remote's address names, or null when the address is on a network. */
    static Path placeOf(String url) {
        String path = url.startsWith("file://") ? url.substring("file://".length()) : url;
        if (path.isEmpty() || path.contains("://") || path.matches("[^/]+:.*")) {
            return null;
        }
        return work.resolve(path).normalize();
    }

    static boolean same(Path a, Path b) {
        try {
            return Files.isSameFile(a, b);
        } catch (IOException missing) {
            return false;
        }
    }

    static String some(List<String> names) {
        return String.join(", ", names.subList(0, Math.min(3, names.size()))) + (names.size() > 3 ? ", ..." : "");
    }

    // ---- The files of the commit, built in a temporary folder ---------------------------------------------

    static void checkCommit(String commit) throws Exception {
        List<String> files = new ArrayList<>();
        boolean runnable = false;
        for (String s : git("ls-tree", "-r", commit).output().lines().toList()) {
            String name = s.substring(s.indexOf('\t') + 1);
            files.add(name);
            runnable |= name.equals("mvnw") && s.startsWith("100755");
        }
        List<String> made = files.stream().filter(f -> f.endsWith(".class") || ("/" + f).contains("/target/")).toList();
        if (!made.isEmpty()) {
            left.add("Your commit holds compiled files: " + some(made) + ". Others make these again from the source. Run: git rm -r "
                    + "--cached " + String.join(" ", compiledPlaces(made)) + "." + AGAIN);
        }
        checkNotes(commit, files);
        List<String> others = git("diff", "--name-only", START_ID, commit).output().lines()
                .filter(f -> !f.equals(NOTES) && !made.contains(f)).toList();
        if (!others.isEmpty()) {
            left.add("Your commit changes " + some(others) + ". This exercise changes only notes.txt. Run: git restore --source="
                    + START + " " + others.get(0) + ". Then run git add " + others.get(0) + "." + AGAIN);
        }
        if (!files.contains("mvnw")) {
            return;
        }
        if (!runnable) {
            left.add("mvnw is not executable in your commit, so ./mvnw stops with Permission denied in a fresh clone. Run: chmod +x "
                    + "mvnw. Then run: git update-index --chmod=+x mvnw." + AGAIN);
        }
        Path copy = Files.createTempDirectory("check-practice").toRealPath();
        try {
            unpack(commit, copy);
            copy.resolve("mvnw").toFile().setExecutable(true);
            for (String f : made) {
                Files.deleteIfExists(copy.resolve(f));
            }
            build(copy);
        } finally {
            delete(copy);
        }
    }

    /** Step 2: notes.txt holds the learner's own lines, and is committed. */
    static void checkNotes(String commit, List<String> files) throws Exception {
        if (!files.contains(NOTES)) {
            left.add("notes.txt is not in your commit. Run: git restore --source=" + START + " notes.txt. Then add your lines to it "
                    + "(step 2)." + AGAIN);
            return;
        }
        String supplied = git("show", START_ID + ":" + NOTES).output();
        String yours = git("show", commit + ":" + NOTES).output();
        if (yours.replaceAll("\\s", "").equals(supplied.replaceAll("\\s", ""))) {
            left.add("notes.txt in your commit is as it was supplied. Write your name and one thing you want to build after the "
                    + "two lines that ask for them, and save the file (step 2)." + AGAIN);
            return;
        }
        for (String ask : List.of("My name:", "One thing I want to build:")) {
            boolean filled = yours.lines().anyMatch(l -> l.startsWith(ask) && !l.substring(ask.length()).isBlank());
            if (yours.contains(ask) && !filled) {
                notes.add("notes.txt is changed, but nothing follows \"" + ask + "\" on its line. The check counts your change; "
                        + "you may want to finish that line too.");
            }
        }
    }

    /** What git rm is given to take every compiled file out: each target folder, and "*.class" for the rest. */
    static Collection<String> compiledPlaces(List<String> made) {
        TreeSet<String> places = new TreeSet<>();
        for (String f : made) {
            int at = ("/" + f).indexOf("/target/");
            String place = at < 0 ? "\"*.class\"" : f.substring(0, at + "target".length());
            places.add(place.contains(" ") ? "\"" + place + "\"" : place);
        }
        return places;
    }

    /** The commit's files, written out through an index of the check's own. */
    static void unpack(String commit, Path copy) throws Exception {
        Path index = copy.resolveSibling(copy.getFileName() + ".index");
        try {
            for (List<String> c : List.of(List.of("read-tree", commit), List.of("checkout-index", "--all", "--prefix=" + copy + "/"))) {
                List<String> command = new ArrayList<>(List.of("env", "GIT_INDEX_FILE=" + index, "git", "-C", work.toString(),
                        "-c", "core.autocrlf=false", "-c", "core.eol=lf", "-c", "core.hooksPath=/dev/null"));
                command.addAll(c);
                run(folder, 60, command.toArray(String[]::new));
            }
        } finally {
            Files.deleteIfExists(index);
        }
    }

    /** Step 5: a fresh copy builds, its supplied test runs and passes, and the program prints its line. */
    static void build(Path copy) throws Exception {
        Run tested = maven(copy, "test");
        if (noDownload(tested)) {
            return;
        }
        if (tested.output().equals(NO_START)) {
            left.add("mvnw in your commit cannot start as a command, so ./mvnw fails in a fresh clone. Run: git restore --source="
                    + START + " mvnw. Then run git add mvnw." + AGAIN);
            return;
        }
        List<Path> compiled = find(copy.resolve("target/test-classes"), "PenaltyRuleTest.class");
        if (!tested.ok() || compiled.isEmpty() || !Files.isRegularFile(reportOf(copy, compiled.get(0)))
                || !none(report(reportOf(copy, compiled.get(0))), "failures", "errors", "skipped")) {
            left.add("./mvnw test does not end in BUILD SUCCESS, with the supplied test passing, on the files of your commit. This "
                    + "exercise changes no code: put back each file the lines below name with git restore --source=" + START
                    + " <file>, then run ./mvnw test (step 5)." + AGAIN);
            errors(tested, copy);
            return;
        }
        runProgram(copy, copy.resolve("target/classes"));
    }

    static Element report(Path xml) throws Exception {
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.toFile()).getDocumentElement();
    }

    static Path reportOf(Path copy, Path testClass) {
        return copy.resolve("target/surefire-reports/TEST-" + className(copy.resolve("target/test-classes"), testClass) + ".xml");
    }

    static boolean none(Element suite, String... counts) {
        return Stream.of(counts).allMatch(c -> suite.getAttribute(c).equals("0"));
    }

    static void runProgram(Path copy, Path classes) throws Exception {
        List<Path> found = find(classes, "ShowReturn.class");
        if (found.isEmpty()) {
            left.add("The program ShowReturn is not in your commit. Run: git restore --source=" + START + " " + PROGRAM
                    + ". Then run git add " + PROGRAM + "." + AGAIN);
            return;
        }
        // Only what the program prints itself: Java writes its own notices to the other stream.
        Run r = run(copy, 30, false, Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-cp", classes.toString(),
                className(classes, found.get(0)));
        if (!r.ok() || !r.output().strip().equals(LINE)) {
            left.add("The program ShowReturn in your commit does not print its line, \"" + LINE + "\". Run: git restore --source="
                    + START + " " + PROGRAM + ". Then run git add " + PROGRAM + "." + AGAIN);
        }
    }

    // ---- Tools ------------------------------------------------------------------------------------------

    /** The compiled classes under a folder, or only those of one file name. */
    static List<Path> find(Path classes, String name) throws IOException {
        if (!Files.isDirectory(classes)) {
            return List.of();
        }
        try (Stream<Path> all = Files.walk(classes)) {
            return all.filter(p -> name == null ? p.toString().endsWith(".class") : p.getFileName().toString().equals(name)).sorted()
                    .toList();
        }
    }

    static String className(Path classes, Path compiled) {
        return classes.relativize(compiled).toString().replace(".class", "").replace('/', '.');
    }

    /** Adds the first [ERROR] lines that help, with no path of the temporary folder. */
    static void errors(Run r, Path copy) {
        List<String> all = r.output().lines().filter(l -> l.startsWith("[ERROR]") && l.length() > 9)
                .map(l -> l.replace(copy + "/", "")).distinct().toList();
        List<String> useful = all.stream().filter(l -> l.contains(".java:") || l.contains("Test.") || l.contains("pom.xml")
                || l.contains("Could not find")).toList();
        (useful.isEmpty() ? all : useful).stream().limit(3).forEach(details::add);
    }

    /** True, with a line, when Maven or a library could not be downloaded. */
    static boolean noDownload(Run r) {
        if (!r.timedOut() && !Pattern.compile("Failed to fetch|failed to fetch|Could not transfer|Unknown host|cannot access central")
                .matcher(r.output()).find()) {
            return false;
        }
        left.add("The check could not download Maven or a library, so your commit is not judged yet. This is the network, not your "
                + "work. Run the check again, and if it happens twice, tell your trainer.");
        return true;
    }

    record Run(int exit, String output, boolean timedOut) {
        boolean ok() {
            return exit == 0 && !timedOut;
        }

        String text() {
            return ok() ? output.stripTrailing() : "";
        }
    }

    static final String NO_START = "mvnw cannot start";

    /** The commit's own ./mvnw, run as a command, with no setting that changes which tests run. */
    static Run maven(Path copy, String... args) throws Exception {
        List<String> c = new ArrayList<>(List.of(copy.resolve("mvnw").toString(), "-B", "-Dstyle.color=never"));
        c.addAll(List.of(args));
        try {
            return run(copy, 300, c.toArray(String[]::new));
        } catch (IOException notRunnableHere) {
            if (commandsRun(copy)) {
                return new Run(-1, NO_START, false);
            }
            // A temporary folder where no file may be run as a command: mvnw's mode was read from the commit.
            c.add(0, "sh");
            return run(copy, 300, c.toArray(String[]::new));
        }
    }

    /** True when a small script can be run as a command in this folder, so that a failure to start is mvnw's own. */
    static boolean commandsRun(Path copy) throws Exception {
        Path script = copy.resolve("check-probe.sh");
        Files.writeString(script, "#!/bin/sh\nexit 0\n");
        script.toFile().setExecutable(true);
        try {
            return run(copy, 20, script.toString()).ok();
        } catch (IOException notRunnableHere) {
            return false;
        }
    }

    /** Git on the learner's repository, told to write nothing there, not even its index, and to run no hook. */
    static Run git(String... args) throws Exception {
        return git(60, args);
    }

    static Run git(int seconds, String... args) throws Exception {
        List<String> c = new ArrayList<>(List.of("git", "-C", work.toString(), "--no-pager", "-c", "core.fsmonitor=false",
                "-c", "core.quotePath=false", "-c", "color.ui=false", "-c", "core.hooksPath=/dev/null"));
        c.addAll(List.of(args));
        return run(folder, seconds, c.toArray(String[]::new));
    }

    static Run run(Path where, int seconds, String... command) throws Exception {
        return run(where, seconds, true, command);
    }

    /** Runs a command; its errors are read with its output when both is true, and left out when it is false. */
    static Run run(Path where, int seconds, boolean both, String... command) throws Exception {
        Path out = Files.createTempFile("check-practice", ".out");
        try {
            ProcessBuilder b = new ProcessBuilder(command).directory(where.toFile()).redirectOutput(out.toFile());
            b.environment().keySet().removeIf(k -> k.startsWith("GIT_") && !k.startsWith("GIT_CONFIG") && !k.startsWith("GIT_SSH")
                    && !k.equals("GIT_ASKPASS"));
            if (command[0].equals("git") || command[0].equals("env")) {
                b.redirectError(ProcessBuilder.Redirect.DISCARD);
                b.environment().put("GIT_TERMINAL_PROMPT", "0");
                b.environment().put("GIT_OPTIONAL_LOCKS", "0");
                b.environment().put("LC_ALL", "C");
            } else {
                if (both) {
                    b.redirectErrorStream(true);
                } else {
                    b.redirectError(ProcessBuilder.Redirect.DISCARD);
                }
                b.environment().put("JAVA_HOME", System.getProperty("java.home"));
            }
            Process p = b.start();
            p.getOutputStream().close();
            boolean ended = p.waitFor(seconds, TimeUnit.SECONDS);
            if (!ended) {
                p.descendants().forEach(ProcessHandle::destroyForcibly);
                p.destroyForcibly().waitFor();
            }
            return new Run(ended ? p.exitValue() : -1, new String(Files.readAllBytes(out), StandardCharsets.UTF_8), !ended);
        } finally {
            Files.deleteIfExists(out);
        }
    }

    static void delete(Path folder) throws IOException {
        try (Stream<Path> all = Files.walk(folder)) {
            for (Path p : all.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(p);
            }
        }
    }
}
