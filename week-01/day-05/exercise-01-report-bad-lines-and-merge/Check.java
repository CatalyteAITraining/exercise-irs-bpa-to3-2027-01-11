import java.io.IOException;
import java.io.LineNumberReader;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * The exercise's check. In the folder work, run: java ../Check.java
 *
 * It reads your repository with Git and changes nothing in it. It looks at your branch, its commits, the
 * merge, what was pushed, and pull-request.txt. It copies the files of your last commit into a temporary
 * folder, puts the supplied tests and build files back there, builds them, runs BatchReport on batches you
 * are not shown, runs Main on the supplied returns.txt, and runs all the tests. Where the shared repository
 * is on GitHub, it asks GitHub which commits your branch and main are at. It prints "Not yet: N left." and one line for each thing left, or a "Done:" line.
 * You do not need to read this code.
 */
public class Check {

    /** The shared repository's two commits, as start.py and teammate.py make them. */
    static final String START_ID = "2d2ef51a8d37a177438fc063b6bd4e0b15ea20b0";
    static final String NOOR_ID = "5a98ad0eab294eca0bfc7458a07bda944940819f";
    /** SHA-256 of given/BadAmountTest.java as it was supplied, its lines ended with LF. */
    static final String GIVEN_SHA = "b5b79c614262faa9008f9c34237a8f07149dc624bfe8f458e79ea13ec2531a41";
    static final String FOLDER = "exercise-01-report-bad-lines-and-merge";
    static final String RESET = "To start the exercise again, run this in the course folder: python3 reset.py " + FOLDER;
    static final String TESTS = "src/test/java/returns/";
    static final String REPORT = "src/main/java/returns/BatchReport.java";
    static final String MAIN = "src/main/java/returns/Main.java";
    static final String AT_START = "git restore --source=" + START_ID.substring(0, 7) + " ";
    static final String AT_NOOR = "git restore --source=" + NOOR_ID.substring(0, 7) + " ";

    static final List<String> left = new ArrayList<>();
    static final List<String> details = new ArrayList<>();
    static final List<String> early = new ArrayList<>();
    static final List<String> notes = new ArrayList<>();
    static int testsPassed = 0;

    static Path folder;
    static Path work;

    public static void main(String[] args) throws Exception {
        if (args.length == 3 && args[0].equals("--probe")) {
            probe(Path.of(args[1]), args[2].equals("merged"));
            return;
        }
        folder = Path.of("").toAbsolutePath();
        if (!isExercise(folder) && folder.getParent() != null) {
            folder = folder.getParent();
        }
        if (!isExercise(folder)) {
            System.out.println("Not yet: run this check in the folder work of the exercise, week-01/day-05/" + FOLDER
                    + "/work, as: java ../Check.java");
            System.exit(1);
        }
        work = folder.resolve("work");
        if (haveClone()) {
            checkRepository();
        } else {
            left.add("No branch of yours holds the change to BatchReport yet (steps 2 and 3).");
            left.add("Noor's change is not merged into your branch yet (steps 4 and 5).");
            left.add("Your branch is not pushed yet (step 6).");
        }
        checkPullRequest();
        if (left.isEmpty()) {
            System.out.println("Done: your branch reports each line whose amount cannot be read and finishes its run, on "
                    + "batches you were not shown; its merge commit keeps Noor's total; " + testsPassed
                    + " tests pass; the branch is pushed" + (asked && there == null ? ", by your clone's own record alone" : "")
                    + "; and the pull request is written.");
            early.forEach(System.out::println);
            notes.forEach(System.out::println);
            return;
        }
        System.out.println("Not yet: " + left.size() + " left.");
        left.forEach(line -> System.out.println("- " + line));
        details.forEach(System.out::println);
        notes.forEach(System.out::println);
        System.exit(1);
    }

    static boolean isExercise(Path p) {
        return Files.isRegularFile(p.resolve("start.py")) && Files.isRegularFile(p.resolve("teammate.py"));
    }

    // ---- Step 1: the shared repository and the clone --------------------------------------------------

    static boolean onGitHub() {
        return Files.isRegularFile(folder.resolve("shared-url.txt"));
    }

    static boolean haveClone() throws Exception {
        if (!onGitHub() && !Files.isDirectory(folder.resolve("shared.git"))) {
            left.add("There is no shared repository yet. In the exercise folder, run: python3 start.py (step 1).");
            return false;
        }
        if (!Files.exists(work.resolve(".git"))) {
            String other = null;
            try (Stream<Path> all = Files.list(folder)) {
                for (Path p : all.filter(q -> Files.exists(q.resolve(".git"))).toList()) {
                    other = p.getFileName().toString();
                }
            }
            left.add(other == null
                    ? "There is no clone in the folder work. In the exercise folder, run: git clone "
                            + (onGitHub() ? "<your repository's address>" : "shared.git") + " work (step 1)."
                    : "Your clone is in the folder " + other + ", and the steps use the name work. In the exercise "
                            + "folder, run: mv " + other + " work (step 1).");
            return false;
        }
        if (!git("cat-file", "-e", START_ID + "^{commit}").ok()) {
            left.add("The folder work is not a clone of this exercise's shared repository. " + RESET + " (step 1).");
            return false;
        }
        return true;
    }

    // ---- Steps 2 to 6: what the repository holds ------------------------------------------------------

    static void checkRepository() throws Exception {
        String head = git("rev-parse", "HEAD").text();
        String branch = branch();
        boolean haveNoor = git("cat-file", "-e", NOOR_ID + "^{commit}").ok();
        boolean merging = git("rev-parse", "--quiet", "--verify", "MERGE_HEAD").ok();
        int own = count(haveNoor, head);
        if (branch == null && rebasing()) {
            left.add("A rebase is not finished. This exercise asks for a merge: run git rebase --abort, then git merge "
                    + "origin/main (step 4).");
            left.add("Your branch is not pushed yet (step 6).");
            return;
        }
        if (own == 0 && (branch == null || branch.equals("main"))) {
            left.add("You are on " + (branch == null ? "no branch" : "main") + ", and it has no commit of yours. Make a branch "
                    + "with git switch -c report-bad-lines (step 2), then commit your change to BatchReport on it (step 3).");
        } else if (own == 0) {
            left.add("The branch " + branch + " has no commit of yours yet. Make the change to BatchReport and commit it "
                    + "(step 3).");
        } else if (branch == null) {
            left.add("Your repository is on no branch. Run git switch and your branch's name (step 2).");
        } else if (branch.equals("main")) {
            left.add("Your commit is on main. This exercise asks for a branch of your own: git switch -c "
                    + "report-bad-lines makes one that holds your commit. If you have made your branch already, git "
                    + "switch and its name takes you to it (step 2).");
        }
        if (!merging) {
            checkUncommitted();
        }
        boolean merged = haveNoor && isAncestor(NOOR_ID, head);
        checkMerge(head, merging, merged, own);
        if (own > 0) {
            checkCommittedFiles(head, merged);
        }
        checkPush(head, branch, own, merged);
    }

    /** The name of the branch checked out, or null; a tag of the same name changes nothing. */
    static String branch() throws Exception {
        Run r = git("symbolic-ref", "--quiet", "HEAD");
        return r.ok() && r.text().startsWith("refs/heads/") ? r.text().substring("refs/heads/".length()) : null;
    }

    static void checkUncommitted() throws Exception {
        List<String> changed = new ArrayList<>();
        List<String> untracked = new ArrayList<>();
        for (String s : git("status", "--porcelain", "--untracked-files=all").output().lines().toList()) {
            (s.startsWith("??") ? untracked : changed).add(s.substring(3));
        }
        if (!changed.isEmpty()) {
            left.add("git status lists " + some(changed) + ", whose changes are in no commit. Run git add and git commit for a "
                    + "change you want, git restore for one you do not (step 3).");
        }
        if (!untracked.isEmpty()) {
            left.add("git status lists " + some(untracked) + " as untracked: in no commit. Run git add and git commit for a "
                    + "file you want, and delete one you do not want, such as an editor's backup copy (step 3).");
        }
        // A file that Git was told not to look at: git status does not list its changes.
        List<String> hidden = new ArrayList<>();
        for (String s : git("ls-files", "-v").output().lines().toList()) {
            String name = s.substring(2);
            if ((Character.isLowerCase(s.charAt(0)) || s.charAt(0) == 'S') && Files.isRegularFile(work.resolve(name))
                    && !git("hash-object", "--", name).text().equals(git("rev-parse", "HEAD:" + name).text())) {
                hidden.add(name);
            }
        }
        if (!hidden.isEmpty()) {
            left.add("Git was told to ignore changes in " + some(hidden) + ", and the file on your disk is not the one in your "
                    + "last commit. Run git update-index --no-assume-unchanged --no-skip-worktree " + hidden.get(0)
                    + ", then git status, and commit the change or restore the file (step 3).");
        }
    }

    static String some(List<String> names) {
        return String.join(", ", names.subList(0, Math.min(3, names.size()))) + (names.size() > 3 ? ", ..." : "");
    }

    static boolean rebasing() throws Exception {
        return Files.exists(work.resolve(git("rev-parse", "--git-path", "rebase-merge").text()))
                || Files.exists(work.resolve(git("rev-parse", "--git-path", "rebase-apply").text()));
    }

    /** How many commits that are not merges a commit holds beyond the shared repository's own. */
    static int count(boolean haveNoor, String commit) throws Exception {
        List<String> c = new ArrayList<>(List.of("rev-list", "--count", "--no-merges", commit, "^" + START_ID));
        if (haveNoor) {
            c.add("^" + NOOR_ID);
        }
        return Integer.parseInt(git(c.toArray(String[]::new)).text());
    }

    static boolean isAncestor(String a, String b) throws Exception {
        return git("merge-base", "--is-ancestor", a, b).ok();
    }

    /** On GitHub: each branch there with its commit, or null when GitHub cannot be asked. */
    static Map<String, String> there;
    static boolean asked;

    static void ask() throws Exception {
        asked = true;
        String url = Files.readString(folder.resolve("shared-url.txt")).strip();
        Run r = run(folder, 20, "git", "-C", work.toString(), "ls-remote", "--heads", url);
        if (r.ok()) {
            there = new HashMap<>();
            r.output().lines().filter(l -> l.contains("\trefs/heads/")).forEach(l -> there.put(
                    l.substring(l.indexOf("\trefs/heads/") + 12), l.substring(0, l.indexOf('\t'))));
        } else {
            notes.add("Note: the shared repository on GitHub could not be asked, so this result is judged from local data only: "
                    + "what your clone recorded at its last push and fetch. Run the check again when GitHub can be reached.");
        }
    }

    /** The commit a branch of the shared repository is at, or null when it has no such branch. */
    static String shared(String branch) throws Exception {
        if (onGitHub() && !asked) {
            ask();
        }
        if (there != null) {
            return there.get(branch);
        }
        Run r = onGitHub() ? git("rev-parse", "--quiet", "--verify", "refs/remotes/origin/" + branch)
                : run(folder, 60, "git", "--git-dir", folder.resolve("shared.git").toString(), "rev-parse", "--quiet",
                        "--verify", "refs/heads/" + branch);
        return r.ok() ? r.text() : null;
    }

    static void checkMerge(String head, boolean merging, boolean merged, int own) throws Exception {
        if (merging) {
            List<String> open = git("diff", "--name-only", "--diff-filter=U").text().lines().toList();
            left.add(open.isEmpty()
                    ? "The merge is not concluded: the conflict is marked as resolved, but there is no merge commit. Run "
                            + "./mvnw test, then git commit --no-edit (step 5)."
                    : "The merge has stopped on a conflict in " + String.join(", ", open) + ". Write the lines that keep "
                            + "both changes, run ./mvnw test, then git add and git commit --no-edit (step 5).");
            return;
        }
        if (!merged) {
            left.add(START_ID.equals(shared("main")) && !onGitHub()
                    ? "Noor's change is not on the shared main yet. After your commit, run python3 ../teammate.py, then "
                            + "git fetch and git merge origin/main (step 4)."
                    : "Noor's change is not merged into your branch. After python3 ../teammate.py, run git fetch, then "
                            + "git merge origin/main (step 4).");
            return;
        }
        if (own == 0) {
            return;
        }
        boolean joined = false;
        for (String line : git("rev-list", "--merges", "--parents", head, "^" + NOOR_ID).text().lines().toList()) {
            String[] ids = line.split(" ");
            boolean noors = false;
            boolean yours = false;
            boolean met = false;
            for (int i = 1; i < ids.length; i++) {
                if (isAncestor(NOOR_ID, ids[i])) {
                    noors = true;
                } else if (count(true, ids[i]) > 0) {
                    yours = true;
                    met |= meetsNoors(ids[i]);
                }
            }
            if (noors && yours && met) {
                return;
            }
            joined |= noors && yours;
        }
        if (joined) {
            left.add("Your commits from before the merge do not change the loop in BatchReport, so the merge had no conflict to "
                    + "resolve, and resolving it is this exercise. Commit the change to BatchReport first (step 3), then "
                    + "merge (step 4). " + RESET);
            return;
        }
        left.add("Your branch holds Noor's commit, but no merge commit joins it to yours: your commits come after hers, as "
                + "after a rebase or a late start. This exercise asks for a merge (step 4). " + RESET);
    }

    /** True when a commit's BatchReport and Noor's change the same lines, so that merging them conflicts. */
    static boolean meetsNoors(String commit) throws Exception {
        Path three = Files.createTempDirectory("check-returns");
        try {
            List<String> names = List.of("yours", "before", "noors");
            List<String> commits = List.of(commit, START_ID, NOOR_ID);
            for (int i = 0; i < 3; i++) {
                Files.writeString(three.resolve(names.get(i)), lf(git("show", commits.get(i) + ":" + REPORT).output()));
            }
            int conflicts = run(three, 60, "git", "merge-file", "-p", "yours", "before", "noors").exit();
            return conflicts > 0 && conflicts < 128;
        } finally {
            delete(three);
        }
    }

    static void checkPush(String head, String branch, int own, boolean merged) throws Exception {
        String main = shared("main");
        String back = "In work, run: git push origin " + NOOR_ID.substring(0, 7) + ":refs/heads/main (step 6).";
        if (main == null) {
            left.add("The shared repository has no branch main any more. " + (merged ? "Put it back at Noor's commit. " + back
                    : RESET + " (step 6)."));
        } else if (merged && main.equals(START_ID)) {
            left.add("The shared main was moved back to the commit before Noor's, so her change is lost there. " + back);
        } else if (!main.equals(START_ID) && !main.equals(NOOR_ID)) {
            left.add("The shared main holds more than Noor's change: " + (onGitHub() ? "your pull request was merged, or " : "")
                    + "a commit was pushed to main. Here main stays at Noor's commit, and your change waits in its pull "
                    + "request. " + RESET + " (step 6).");
        }
        if (own == 0 || branch == null || branch.equals("main")) {
            left.add("No branch of yours is pushed yet (step 6).");
            return;
        }
        String there = shared(branch);
        if (there == null) {
            left.add("The branch " + branch + " is not on the shared repository. Run git push -u origin " + branch
                    + " (step 6).");
        } else if (!there.equals(head)) {
            left.add("The shared repository does not have the last commit of " + branch + ": it has " + there.substring(0, 7)
                    + ", and you have " + head.substring(0, 7) + ". Push the branch again, after your last commit: git push "
                    + "-u origin " + branch + " (step 6).");
        } else if (git("remote").text().lines().noneMatch("origin"::equals)) {
            left.add("Your clone's link to the shared repository is not named origin. Run git remote, then git remote rename and the "
                    + "name it shows and origin (step 6).");
        } else if (!git("rev-parse", "--symbolic-full-name", "@{upstream}").text()
                .equals("refs/remotes/origin/" + branch)) {
            left.add("The branch " + branch + " is pushed, but its upstream is not origin/" + branch + ". Run git push -u "
                    + "origin " + branch + ": -u sets it (step 6).");
        }
    }

    // ---- Steps 3 and 5: the files of the last commit --------------------------------------------------

    static void checkCommittedFiles(String head, boolean merged) throws Exception {
        String step = merged ? "step 5" : "step 3";
        List<String> marked = marked(head);
        if (!marked.isEmpty()) {
            left.add("Your last commit still holds conflict markers (<<<<<<<, =======, >>>>>>>), in " + some(marked) + ". Delete the marker lines, run "
                    + "./mvnw test, then git add and git commit (step 5).");
            return;
        }
        Path given = folder.resolve("given/BadAmountTest.java");
        String badAmount = Files.isRegularFile(given) ? lf(Files.readString(given)) : "";
        if (!sha(badAmount).equals(GIVEN_SHA)) {
            left.add("given/BadAmountTest.java is not as it was supplied. In the exercise folder, run: git restore given "
                    + "(step 2).");
            return;
        }
        Path copy = Files.createTempDirectory("check-returns");
        try {
            unpack(head, copy);
            putBack(head, copy, "GoodFileTest.java", lf(git("show", START_ID + ":" + TESTS + "GoodFileTest.java").output()),
                    AT_START);
            putBack(head, copy, "BadAmountTest.java", badAmount, "cp ../given/BadAmountTest.java ");
            if (merged) {
                putBack(head, copy, "TotalDueTest.java", lf(git("show", NOOR_ID + ":" + TESTS + "TotalDueTest.java")
                        .output()), AT_NOOR);
            }
            buildFiles(copy);
            sampleFile(copy);
            Run build = run(copy, 300, "sh", "mvnw", "-q", "-B", "compile");
            if (!build.ok()) {
                errors(build, copy);
                left.add("The files of your last commit do not build. The [ERROR] lines below name the file, the line and "
                        + "the place in it. Fix the first one, run ./mvnw test, then commit (" + step + ").");
                return;
            }
            boolean behaves = runProbe(copy, merged, step);
            if (behaves && merged) {
                runMain(copy);
            }
            if (behaves) {
                runTests(copy, merged, step);
            }
        } finally {
            delete(copy);
        }
    }

    /** The files of a commit, with no conflict marker left in them, or the names of those that hold one. */
    static List<String> marked(String head) throws Exception {
        List<String> found = new ArrayList<>();
        String sides = "(<<<<<<<|>>>>>>>|[|]{7})([[:space:]]|$)";
        for (String[] look : new String[][] {{"^" + sides, "."}, {"^[[:space:]]*" + sides, ":(exclude)*.md"},
                {"^[[:space:]]*=======[[:space:]]*$", "*.java"}}) {
            git("grep", "-l", "-E", look[0], head, "--", look[1]).text().lines().map(l -> l.replace(head + ":", ""))
                    .filter(l -> !found.contains(l)).forEach(found::add);
        }
        return found;
    }

    /** The commit's files, written out through an index of the check's own. */
    static void unpack(String head, Path copy) throws Exception {
        Path index = copy.resolveSibling(copy.getFileName() + ".index");
        try {
            for (List<String> c : List.of(List.of("read-tree", head), List.of("checkout-index", "--all", "--prefix=" + copy + "/"))) {
                List<String> command = new ArrayList<>(List.of("env", "GIT_INDEX_FILE=" + index, "git", "-C", work.toString()));
                command.addAll(c);
                run(folder, 60, command.toArray(String[]::new));
            }
        } finally {
            Files.deleteIfExists(index);
        }
    }

    /** The build files as they were supplied; a line where the commit holds others. */
    static void buildFiles(Path copy) throws Exception {
        for (String name : List.of("pom.xml", "mvnw", ".mvn/wrapper/maven-wrapper.properties")) {
            Path p = copy.resolve(name);
            String supplied = git("show", START_ID + ":" + name).output();
            if (!Files.isRegularFile(p) || !lf(Files.readString(p)).strip().equals(lf(supplied).strip())) {
                left.add(name + " is " + (Files.isRegularFile(p) ? "not as it was supplied" : "not") + " in your last commit, so "
                        + "./mvnw test may not work for the next person. In work, run: " + AT_START + name + " and then git add "
                        + "and git commit (step 5).");
            }
            Files.createDirectories(p.getParent());
            Files.writeString(p, supplied);
        }
        try (Stream<Path> all = Files.walk(copy.resolve(".mvn"))) {
            for (Path p : all.filter(Files::isRegularFile).toList()) {
                String name = copy.relativize(p).toString();
                if (!name.startsWith(".mvn/wrapper/")) {
                    left.add("Your last commit holds " + name + ", which was not supplied and can change which tests ./mvnw test "
                            + "runs. In work, run: git rm " + name + " and then git commit (step 5).");
                    Files.delete(p);
                }
            }
        }
    }

    /** returns.txt still holds its supplied lines, in order; lines of the learner's own may be added. */
    static void sampleFile(Path copy) throws Exception {
        String supplied = lf(git("show", START_ID + ":returns.txt").output());
        Path p = copy.resolve("returns.txt");
        List<String> want = new ArrayList<>(supplied.lines().toList());
        if (Files.isRegularFile(p)) {
            for (String line : decode(Files.readAllBytes(p)).lines().toList()) {
                if (!want.isEmpty() && line.strip().equals(want.get(0))) {
                    want.remove(0);
                }
            }
        }
        if (!want.isEmpty()) {
            left.add("returns.txt in your last commit does not hold the supplied line " + want.get(0) + ". Keep the bad lines: the "
                    + "batch must report them, not lose them. In work, run: " + AT_START + "returns.txt and then git add and "
                    + "git commit (step 3).");
        }
        Files.writeString(p, supplied);
    }

    /** Main on the supplied returns.txt still prints each line that Noor's Main prints for it. */
    static void runMain(Path copy) throws Exception {
        String fix = " In work, run: " + AT_NOOR + MAIN + " and then git add and git commit (step 5).";
        if (!Files.isRegularFile(copy.resolve(MAIN))) {
            left.add("Main.java is not in your last commit, so the batch cannot be run." + fix);
            return;
        }
        Run r = run(copy, 40, Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-cp",
                copy.resolve("target/classes").toString(), "returns.Main");
        List<String> printed = r.output().lines().map(String::strip).toList();
        String total = "Balance due, accepted returns:";
        for (String line : List.of("Accepted: 6", total + " 3955.75", "Rejected: 2",
                "line 3: income is not an amount: '61,200.00'", "line 6: balanceDue is not an amount: '12O.00'")) {
            boolean there = line.startsWith(total) ? printed.stream().anyMatch(p -> p.matches(total + " 3955[.]750*"))
                    : printed.contains(line);
            if (!r.ok() || !there) {
                left.add("Main, run on the supplied returns.txt, does not print \"" + line + "\""
                        + (line.startsWith(total) ? ": Noor's change to Main was lost in the merge." : ".") + fix);
                return;
            }
        }
    }

    /** Put a given test back as it was supplied; a line where the commit holds another, or none. */
    static void putBack(String head, Path copy, String name, String supplied, String how) throws Exception {
        Path p = copy.resolve(TESTS + name);
        String fix = " In the folder work, run: " + how + TESTS + (how.startsWith("cp") ? "" : name)
                + " and then git add and git commit (step " + (name.startsWith("Total") ? "5" : "3") + ").";
        if (!Files.isRegularFile(p)) {
            left.add("The given test " + name + " is not in your last commit." + fix);
        } else if (!lf(Files.readString(p)).equals(supplied)) {
            left.add("The given test " + name + " is not as it was supplied in your last commit. Keep it as it was." + fix);
        }
        Files.createDirectories(p.getParent());
        Files.writeString(p, supplied);
    }

    /** Runs BatchReport in a program of its own, so a loop that never ends cannot hang the check. */
    static boolean runProbe(Path copy, boolean merged, String step) throws Exception {
        Path out = copy.resolve("probe.txt");
        Run r = run(copy, 40, Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-Xmx256m", "-cp",
                copy.resolve("target/classes").toString(), folder.resolve("Check.java").toString(), "--probe",
                out.toString(), merged ? "merged" : "alone");
        List<String> said = Files.exists(out) ? Files.readAllLines(out) : List.of();
        if (!said.contains("end")) {
            left.add("BatchReport.run did not finish on a short batch you were not shown: "
                    + (r.timedOut() ? "it still ran after 40 seconds" : "the program stopped") + ". Does your loop read the "
                    + "next line each time round, and stop when readLine gives null? (" + step + ")");
            return false;
        }
        boolean good = true;
        for (String line : said) {
            if (line.startsWith("left ")) {
                left.add(line.substring(5) + " (" + step + ").");
                good = false;
            } else if (line.startsWith("fault ")) {
                left.add("The check itself stopped, with " + line.substring(6) + ". This is a fault of the check, not of your "
                        + "work, and your batch is not judged: show this line to your trainer.");
                good = false;
            } else if (line.startsWith("early ")) {
                early.add("Finished early: " + line.substring(6));
            }
        }
        return good;
    }

    static void runTests(Path copy, boolean merged, String step) throws Exception {
        // The two settings win over a skip that the computer's own Maven settings ask for.
        Run r = run(copy, 300, "sh", "mvnw", "-B", "-DskipTests=false", "-Dmaven.test.skip=false", "test");
        List<String> given = new ArrayList<>(List.of("GoodFileTest", "BadAmountTest"));
        if (merged) {
            given.add("TotalDueTest");
        }
        List<String> failed = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        List<String> passed = new ArrayList<>();
        Path reports = copy.resolve("target/surefire-reports");
        if (Files.isDirectory(reports)) {
            try (Stream<Path> all = Files.list(reports)) {
                for (Path p : all.filter(q -> q.getFileName().toString().endsWith(".xml")).sorted().toList()) {
                    read(Files.readString(p), passed, failed, skipped);
                }
            }
        }
        if (r.timedOut()) {
            left.add("./mvnw test did not finish on the files of your last commit (" + step + ").");
        } else if (passed.isEmpty() && failed.isEmpty() && skipped.isEmpty() && r.ok()) {
            left.add("./mvnw test ran no test on the files of your last commit (" + step + ").");
        } else if (passed.isEmpty() && failed.isEmpty() && skipped.isEmpty() && !r.output().contains("COMPILATION ERROR")) {
            errors(r, copy);
            left.add("./mvnw test ends in BUILD FAILURE on the files of your last commit, and no test finished. The [ERROR] lines "
                    + "below this list say why (" + step + ").");
        } else if (passed.isEmpty() && failed.isEmpty() && skipped.isEmpty()) {
            errors(r, copy);
            left.add("The tests of your last commit do not build. The [ERROR] lines below name the file, the line and the "
                    + "place in it (" + step + ").");
        } else {
            int before = left.size();
            for (String g : given) {
                if (passed.stream().noneMatch(t -> t.startsWith(g + ".")) && failed.stream().noneMatch(
                        t -> t.startsWith(g + "."))) {
                    left.add("The given test " + g + " did not run on the files of your last commit (" + step + ").");
                }
            }
            if (!failed.isEmpty()) {
                r.output().lines().filter(l -> l.startsWith("[ERROR]   ")).forEach(details::add);
                left.add("./mvnw test fails on the files of your last commit: " + String.join(", ", failed) + ". The lines "
                        + "below this list say why (" + step + ").");
            }
            if (!skipped.isEmpty()) {
                left.add("./mvnw test skips " + String.join(", ", skipped) + ". Take away what stops it, such as @Disabled ("
                        + step + ").");
            }
            if (!r.ok() && left.size() == before) {
                errors(r, copy);
                left.add("./mvnw test ends in BUILD FAILURE on the files of your last commit, though no test that finished failed. "
                        + "The [ERROR] lines below this list say why (" + step + ").");
            }
            testsPassed = passed.size();
        }
    }

    static final Pattern CASE = Pattern.compile("<testcase name=\"([^\"]*)\" classname=\"([^\"]*)\"[^>]*?(/>|>(.*?)</testcase>)",
            Pattern.DOTALL);

    static void read(String xml, List<String> passed, List<String> failed, List<String> skipped) {
        Matcher m = CASE.matcher(xml);
        while (m.find()) {
            String name = m.group(2).substring(m.group(2).lastIndexOf('.') + 1) + "." + m.group(1);
            String body = m.group(4) == null ? "" : m.group(4);
            (body.contains("<failure") || body.contains("<error") ? failed : body.contains("<skipped") ? skipped : passed)
                    .add(name);
        }
    }

    /** Maven's [ERROR] lines that name a Java file and its line; where there are none, its first ones. */
    static void errors(Run r, Path copy) {
        List<String> all = r.output().lines().filter(l -> l.startsWith("[ERROR] ") && !l.startsWith("[ERROR] \tat "))
                .map(l -> l.replace(copy.toString() + "/", "").replace("/private" + copy + "/", "").stripTrailing())
                .filter(l -> !l.equals("[ERROR]")).distinct().toList();
        List<String> named = all.stream().filter(l -> l.contains(".java:")).toList();
        (named.isEmpty() ? all : named).stream().limit(5).forEach(details::add);
    }

    // ---- Step 7: pull-request.txt ---------------------------------------------------------------------

    static void checkPullRequest() throws Exception {
        Path file = folder.resolve("pull-request.txt");
        if (!Files.isRegularFile(file)) {
            left.add(Files.exists(work.resolve(".git"))
                    ? "pull-request.txt is missing. In the exercise folder, make a file of that name with the lines base:, "
                            + "compare:, title:, description: and why:, and write after each colon (step 7)."
                    : "The pull request is not written yet (step 7).");
            return;
        }
        List<String> labels = onGitHub() ? List.of("base", "compare", "title", "description", "why", "link")
                : List.of("base", "compare", "title", "description", "why");
        List<String> text = decode(Files.readAllBytes(file)).lines().toList();
        List<String> blank = labels.stream().filter(l -> value(text, l).isEmpty()).toList();
        if (!blank.isEmpty()) {
            left.add("pull-request.txt: nothing is written after " + String.join(", ", blank.stream().map(l -> l + ":")
                    .toList()) + " (step 7).");
        }
        String base = value(text, "base");
        if (!base.isEmpty() && !base.equals("main")) {
            left.add("pull-request.txt: the base is \"" + base + "\", not main. The base is the branch that should receive "
                    + "your change (step 7).");
        }
        String compare = value(text, "compare");
        if (!compare.isEmpty() && Files.exists(work.resolve(".git"))) {
            String branch = branch() == null ? "" : branch();
            if (compare.equals("main") || !compare.equals(branch) && !branch.isEmpty() && !branch.equals("main")) {
                left.add("pull-request.txt: compare is \"" + compare + "\", not your branch"
                        + (branch.equals("main") || branch.isEmpty() ? "" : ", " + branch) + ". The compare branch is the one "
                        + "that holds your change (step 7).");
            }
        }
        String title = value(text, "title");
        if (!title.isEmpty() && (plain(title).equals("what the change does in a few words") || plain(title).split(" ").length < 2)) {
            left.add("pull-request.txt: the title is \"" + title + "\". Say in a few words what your change does (step 7).");
        }
        String description = value(text, "description");
        if (!description.isEmpty() && !description.toLowerCase().contains("badamounttest")) {
            left.add("pull-request.txt: the description does not name the test that covers your change, BadAmountTest. Say what "
                    + "changed, and name that test (step 7).");
        }
        String why = value(text, "why");
        if (!why.isEmpty() && plain(why).split(" ").length < 4) {
            left.add("pull-request.txt: the why is \"" + why + "\". Say in one sentence why Noor's total sits where you "
                    + "put it (step 7).");
        }
        String link = value(text, "link");
        if (onGitHub() && !link.isEmpty() && !link.startsWith("https://")) {
            left.add("pull-request.txt: the link is \"" + link + "\". Copy the pull request's address from the browser; it "
                    + "starts https:// (step 7).");
        }
    }

    /** The file's text, as whichever encoding an editor may have saved it in. */
    static String decode(byte[] b) {
        if (b.length >= 2 && ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xFE || (b[0] & 0xFF) == 0xFE && (b[1] & 0xFF) == 0xFF)) {
            return new String(b, StandardCharsets.UTF_16);
        }
        String text = new String(b, StandardCharsets.UTF_8);
        if (text.indexOf('\uFFFD') >= 0) {
            text = new String(b, Charset.forName("windows-1252"));
        }
        return text.startsWith("\uFEFF") ? text.substring(1) : text;
    }

    /** Words in lower case with one space between them, and no punctuation. */
    static String plain(String s) {
        return s.toLowerCase().replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
    }

    static final Pattern LABEL = Pattern.compile("^\\s*(base|compare|title|description|why|link)\\s*:", Pattern.CASE_INSENSITIVE);

    /** What is written after "label:", on its line or the lines below it, up to the next label. */
    static String value(List<String> text, String label) {
        StringBuilder found = new StringBuilder();
        boolean in = false;
        for (String line : text) {
            Matcher m = LABEL.matcher(line);
            String rest = line;
            if (m.find()) {
                in = m.group(1).equalsIgnoreCase(label);
                rest = line.substring(m.end());
            }
            if (in) {
                found.append(rest.strip()).append(' ');
            }
        }
        return found.toString().strip();
    }

    // ---- The batches you are not shown: run in a program of its own -------------------------------------

    /** One line of a batch: its text, and the field and value that cannot be read, or null. */
    record Line(String text, String field, String value) {
        static Line good(String id, String status, String income, String due) {
            return new Line(id + "|Sky Example|" + status + "|" + income + "|" + due + "|2027-03-01", null, null);
        }

        static Line badIncome(String id, String income, String due) {
            return new Line(good(id, "S", income, due).text(), "income", income);
        }

        static Line badDue(String id, String income, String due) {
            return new Line(good(id, "J", income, due).text(), "balanceDue", due);
        }

        String reason() {
            return field + " is not an amount: '" + value + "'";
        }
    }

    static Method run;

    static void probe(Path out, boolean merged) throws Exception {
        List<String> say = new ArrayList<>();
        try {
            judgeAll(say, merged);
        } catch (Throwable t) {
            // call() and refused() give back what the learner's code throws, so this came from the check.
            say.add("fault " + t.toString().replaceAll("\\R", " "));
        }
        say.add("end");
        Files.write(out, say);
    }

    /** Stops with a ReflectiveOperationException when a part that the check calls is missing or has another type. */
    static void parts() throws ReflectiveOperationException {
        run = Class.forName("returns.BatchReport").getMethod("run", LineNumberReader.class);
        if (!java.lang.reflect.Modifier.isStatic(run.getModifiers())) {
            throw new NoSuchMethodException("run");
        }
        Object[][] parts = {{"BatchResult", "accepted", List.class}, {"BatchResult", "rejects", List.class},
                {"Reject", "lineNumber", int.class}, {"Reject", "reason", String.class},
                {"TaxReturn", "id", Object.class}, {"TaxReturn", "name", Object.class}, {"TaxReturn", "status", Object.class},
                {"TaxReturn", "income", BigDecimal.class}, {"TaxReturn", "balanceDue", BigDecimal.class},
                {"TaxReturn", "received", Object.class}};
        for (Object[] p : parts) {
            if (!((Class<?>) p[2]).isAssignableFrom(Class.forName("returns." + p[0]).getMethod((String) p[1]).getReturnType())) {
                throw new NoSuchMethodException((String) p[1]);
            }
        }
    }

    static void judgeAll(List<String> say, boolean merged) throws Exception {
        try {
            parts();
        } catch (ReflectiveOperationException e) {
            say.add("left Keep public static BatchResult run(LineNumberReader in) in BatchReport, and the records "
                    + "BatchResult, Reject and TaxReturn, as they were supplied: the check and the tests call them");
            return;
        }
        List<List<Line>> batches = List.of(
                List.of(Line.good("R-9301", "S", "41000.00", "75.00"), Line.good("R-9302", "J", "0.00", "0.00"),
                        Line.good("R-9303", "H", "52000.10", "1200.35")),
                List.of(Line.badIncome("R-9311", "4l000.00", "500.00"), Line.good("R-9312", "J", "88000.00", "10.00"),
                        Line.good("R-9313", "H", "52000.00", "20.00"), Line.badDue("R-9314", "36000.00", "1,200.00")),
                List.of(Line.good("R-9321", "S", "41000.00", "75.00"), Line.badDue("R-9322", "88000.00", ""),
                        Line.badIncome("R-9323", "n/a", "900.00"), Line.good("R-9324", "J", "36000.00", "20.00"),
                        Line.good("R-9325", "S", "27000.00", "5.25")),
                List.of(Line.good("R-9341", "S", "41000", "0.1"), Line.good("R-9342", "J", "27000.5", "0.2"),
                        new Line("R-9343|Sky Example|H|x|y|2027-03-01", "income", "x")),
                List.of(Line.badIncome("R-9331", "12.000.00", "40.00"), Line.badDue("R-9332", "100.00", "$60.00")),
                List.of());
        String problem = null;
        for (List<Line> batch : batches) {
            problem = judge(batch, merged);
            if (problem != null) {
                say.add("left " + problem);
                break;
            }
        }
        if (problem == null && narrow(say)) {
            problem = broken();
            if (problem != null) {
                say.add("left " + problem);
            }
        }
    }

    /** Runs the batch on these lines, each ended with a newline; no line gives a file with nothing in it. */
    static Object call(List<String> lines) throws Throwable {
        return call(new StringReader(lines.isEmpty() ? "" : String.join("\n", lines) + "\n"));
    }

    /** Runs the batch, and throws what the batch throws. */
    static Object call(Reader in) throws Throwable {
        try {
            return run.invoke(null, new LineNumberReader(in));
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    static Object get(Object o, String name) throws Exception {
        return o.getClass().getMethod(name).invoke(o);
    }

    /** What is wrong with one batch's result, with what to do, or null. */
    static String judge(List<Line> batch, boolean merged) throws Exception {
        List<Integer> bad = new ArrayList<>();
        for (int i = 0; i < batch.size(); i++) {
            if (batch.get(i).field() != null) {
                bad.add(i + 1);
            }
        }
        String at = batch.isEmpty() ? "On a file with no lines, " : "On a batch of " + batch.size() + " lines you were not shown, "
                + (bad.isEmpty() ? "all of them good" : "with an amount that cannot be read on " + numbers(bad)) + ", ";
        Object result;
        try {
            result = call(batch.stream().map(Line::text).toList());
        } catch (Throwable t) {
            if (t instanceof OutOfMemoryError) {
                return at + "BatchReport.run never finished: it filled the memory. Read the next line each time round the loop";
            }
            boolean ours = t.getClass().getName().equals("returns.BadLineException");
            return at + "BatchReport.run stopped with " + (ours ? "BadLineException: " + t.getMessage() : t.toString()) + ". "
                    + (ours ? "Catch BadLineException around the reading of one line, inside the loop"
                            + (merged ? ": that was your side of the merge" : "")
                            : batch.isEmpty() ? "Such a file is no fault: give back a BatchResult with nothing in its lists"
                            : "Every other line must still be read");
        }
        if (result == null) {
            return at + "BatchReport.run gives null, not a BatchResult";
        }
        List<?> accepted = (List<?>) get(result, "accepted");
        List<?> rejects = (List<?>) get(result, "rejects");
        if (accepted == null || rejects == null) {
            return at + "the result holds null in place of a list";
        }
        List<Line> good = batch.stream().filter(l -> l.field() == null).toList();
        if (accepted.stream().anyMatch(Objects::isNull)) {
            return at + "accepted holds a null. Add to accepted only a return that was read";
        }
        if (accepted.size() != good.size()) {
            return at + "accepted holds " + accepted.size() + " return(s), not " + good.size() + ". Add each return that can "
                    + "be read, once, and go on to the next line after a bad one";
        }
        for (int i = 0; i < good.size(); i++) {
            if (!same(accepted.get(i), good.get(i).text())) {
                return at + "return " + (i + 1) + " of accepted is " + accepted.get(i) + ", not the line "
                        + good.get(i).text() + ". Keep the returns as fromLine gives them, in the file's order";
            }
        }
        if (rejects.isEmpty() && !bad.isEmpty()) {
            return at + "rejects is empty: the bad lines are skipped in silence. In the catch block, add a Reject with the "
                    + "line number and the reason";
        }
        if (rejects.size() != bad.size()) {
            return at + "rejects holds " + rejects.size() + " Reject(s), not " + bad.size() + ". Add one Reject for each line "
                    + "that cannot be read, also when both its amounts are bad, and none for a good line";
        }
        for (int i = 0; i < bad.size(); i++) {
            Line line = batch.get(bad.get(i) - 1);
            if (rejects.get(i) == null) {
                return at + "rejects holds a null in place of a Reject";
            }
            int number = (Integer) get(rejects.get(i), "lineNumber");
            String reason = (String) get(rejects.get(i), "reason");
            if (number != bad.get(i)) {
                return at + "the reject for line " + bad.get(i) + " has the line number " + number + ". Count from 1 in the "
                        + "file, every line counted, as in.getLineNumber() does after readLine";
            }
            if (reason == null || !reason.contains(line.field()) || !reason.contains(line.value())) {
                return at + "the reason for line " + bad.get(i) + " is \"" + reason + "\". It must name the field, "
                        + line.field() + ", and the value, '" + line.value() + "': use the exception's message, "
                        + "e.getMessage()";
            }
            if (!reason.equals(line.reason())) {
                return at + "the reason for line " + bad.get(i) + " is \"" + reason + "\", not \"" + line.reason()
                        + "\". Use the exception's message as it is, e.getMessage()";
            }
        }
        if (merged) {
            BigDecimal total;
            try {
                if (result.getClass().getMethod("totalDue").getReturnType() != BigDecimal.class) {
                    return "BatchResult's totalDue is not a BigDecimal, as Noor made it. Keep her BatchResult as the shared main "
                            + "has it";
                }
                total = (BigDecimal) get(result, "totalDue");
            } catch (NoSuchMethodException e) {
                return "BatchResult has no totalDue, so Noor's change was lost in the merge. Keep her BatchResult as the shared "
                        + "main has it";
            }
            BigDecimal sum = good.stream().map(l -> new BigDecimal(l.text().split("\\|")[4])).reduce(BigDecimal.ZERO,
                    BigDecimal::add);
            if (total == null || total.compareTo(sum) != 0) {
                return at + "totalDue is " + total + ", not " + sum + ", the sum of the accepted returns' balance due. Keep "
                        + "Noor's side of the merge too: she adds each accepted return to the total";
            }
        }
        return null;
    }

    static boolean same(Object r, String line) throws Exception {
        String[] f = line.split("\\|");
        return f[0].equals(get(r, "id")) && f[1].equals(get(r, "name")) && f[2].equals(String.valueOf(get(r, "status")))
                && new BigDecimal(f[3]).compareTo((BigDecimal) get(r, "income")) == 0
                && new BigDecimal(f[4]).compareTo((BigDecimal) get(r, "balanceDue")) == 0
                && LocalDate.parse(f[5]).equals(get(r, "received"));
    }

    static String numbers(List<Integer> n) {
        String text = String.join(", ", n.stream().map(String::valueOf).toList());
        int last = text.lastIndexOf(", ");
        return (n.size() > 1 ? "lines " : "line ") + (last < 0 ? text : text.substring(0, last) + " and "
                + text.substring(last + 2));
    }

    /** A file that cannot be read to its end: the IOException must leave run. What is wrong, or null. */
    static String broken() throws Exception {
        Reader in = new Reader() {
            final StringReader first = new StringReader("R-9501|Sky Example|S|41000.00|75.00|2027-03-01\n");
            int failed = 0;

            @Override
            public int read(char[] to, int from, int count) throws IOException {
                int n = first.read(to, from, count);
                // It fails three times and then ends, so a loop that goes on after the exception ends too.
                if (n < 0 && failed++ < 3) {
                    throw new IOException("the disk stopped");
                }
                return n;
            }

            @Override
            public void close() {
            }
        };
        String at = "On a file whose reading fails after line 1 with an IOException, BatchReport.run ";
        Object result;
        try {
            result = call(in);
        } catch (Throwable t) {
            for (Throwable c = t; c != null; c = c.getCause()) {
                if (c instanceof IOException) {
                    return null;
                }
            }
            return at + "stopped with " + t + " in its place. Let the IOException leave run";
        }
        List<?> rejects = result == null ? null : (List<?>) get(result, "rejects");
        return at + (rejects == null || rejects.isEmpty() ? "ended as if the file were complete" : "made a Reject of it")
                + ". That is no bad line, and the rest of the file is not read: let the IOException leave run, and catch only "
                + "BadLineException";
    }

    /**
     * A fault the exercise does not ask for still stops the run; fromLine may refuse a wrong number of fields.
     * False when one does not stop it.
     */
    static boolean narrow(List<String> say) throws Exception {
        String good = "R-9401|Sky Example|S|41000.00|75.00|2027-03-01";
        String four = "R-9403|Sky Example|S|41000.00";
        String[][] odd = {
                {"with the filing status Q", "R-9402|Sky Example|Q|41000.00|75.00|2027-03-01"},
                {"with the date 2027-13-01", "R-9404|Sky Example|S|41000.00|75.00|2027-13-01"},
                {"with the balance due -5.00", "R-9405|Sky Example|S|41000.00|-5.00|2027-03-01"},
                {"with the income -5.00", "R-9406|Sky Example|S|-5.00|75.00|2027-03-01"},
                {"with 4 fields", four},
                {"with nothing in it", ""}};
        for (String[] o : odd) {
            boolean fields = o[1].split("\\|", -1).length != 6;
            boolean refused = refused(o[1]) != null;
            Object result;
            try {
                result = call(List.of(good, o[1], good));
            } catch (Throwable expected) {
                continue;
            }
            List<?> rejects = (List<?>) get(result, "rejects");
            if (fields && refused && rejects.size() == 1) {
                continue;
            }
            say.add("left A line " + o[0] + " no longer stops the run" + (((List<?>) get(result, "accepted")).size() > 2
                    ? ": it is accepted as a good return. Only BatchReport changes in this exercise, so put the other classes back "
                            + "as they were"
                    : rejects.isEmpty()
                    ? ": it is skipped in silence, and nobody learns of it. Skip no line"
                    : refused ? ": fromLine in ReturnFile now throws BadLineException for it. Only an amount that cannot be read is "
                            + "a bad line here, so put fromLine back as it was for this one"
                    : ", so your catch takes more than a bad amount, and it would hide a fault of the program too. Catch "
                            + "BadLineException and no other type"));
            return false;
        }
        if (reported(four, good, "expected 6 fields, found 4") && reported(good + "|X", good, "expected 6 fields, found 7")) {
            say.add("early a line with 4 fields and a line with 7 are each reported, and the good line after each is accepted.");
        }
        return true;
    }

    /** True when a batch of an odd line and a good one gives one Reject, for line 1 with this reason, and one return. */
    static boolean reported(String odd, String good, String reason) throws Exception {
        Object result;
        try {
            result = call(List.of(odd, good));
        } catch (Throwable t) {
            return false;
        }
        List<?> accepted = (List<?>) get(result, "accepted");
        List<?> rejects = (List<?>) get(result, "rejects");
        return accepted.size() == 1 && same(accepted.get(0), good) && rejects.size() == 1
                && get(rejects.get(0), "lineNumber").equals(1) && reason.equals(get(rejects.get(0), "reason"));
    }

    /** The message of the BadLineException that fromLine throws for a line, or null. */
    static String refused(String line) throws Exception {
        try {
            Class.forName("returns.ReturnFile").getMethod("fromLine", String.class).invoke(null, line);
            return null;
        } catch (InvocationTargetException e) {
            return e.getCause().getClass().getName().equals("returns.BadLineException")
                    ? String.valueOf(e.getCause().getMessage()) : null;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    // ---- Tools ------------------------------------------------------------------------------------------

    record Run(int exit, String output, boolean timedOut) {
        boolean ok() {
            return exit == 0 && !timedOut;
        }

        String text() {
            return ok() ? output.stripTrailing() : "";
        }
    }

    /** Git on the learner's repository, told to write nothing there, not even its index. */
    static Run git(String... args) throws Exception {
        List<String> c = new ArrayList<>(List.of("git", "-C", work.toString(), "--no-pager", "-c", "core.fsmonitor=false",
                "-c", "core.quotePath=false", "-c", "color.ui=false"));
        c.addAll(List.of(args));
        return run(folder, 60, c.toArray(String[]::new));
    }

    static Run run(Path where, int seconds, String... command) throws Exception {
        Path out = Files.createTempFile("check-returns", ".out");
        try {
            ProcessBuilder b = new ProcessBuilder(command).directory(where.toFile()).redirectOutput(out.toFile());
            if (command[0].equals("git") || command[0].equals("env")) {
                b.redirectError(ProcessBuilder.Redirect.DISCARD);
                b.environment().keySet().removeIf(k -> k.startsWith("GIT_") && !k.startsWith("GIT_CONFIG")
                        && !k.startsWith("GIT_SSH") && !k.equals("GIT_ASKPASS"));
                b.environment().put("GIT_TERMINAL_PROMPT", "0");
                b.environment().put("GIT_OPTIONAL_LOCKS", "0");
                b.environment().put("LC_ALL", "C");
            } else {
                b.redirectErrorStream(true);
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

    static String lf(String s) {
        return s.replace("\r\n", "\n");
    }

    static String sha(String s) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
    }

    static void delete(Path folder) throws IOException {
        try (Stream<Path> all = Files.walk(folder)) {
            for (Path p : all.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(p);
            }
        }
    }
}
