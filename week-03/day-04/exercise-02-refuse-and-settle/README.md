# Exercise 2: Refuse a change, and settle three findings

**Goal:** After this exercise, you can refuse a change so that somebody can act on it, and settle a tool's findings with a fix or with a reason.

**Scenario:** Support staff can't follow a penalty in the log, so the desk asked an AI assistant for a more useful log line. The assistant changed four files, and says that all tests pass. You decide whether the desk takes it. After that, the build's analyser reports three things about a file that a colleague wrote, and you settle each one. The desk and its data are made up.

**Where you work:** the folder `week-03/day-04/exercise-02-refuse-and-settle` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none. The assistant's change is saved here.

**Start from:** the supplied project. It is this morning's service with its tests, finished, so you need nothing of your own.

**What you have:**

- `ai-change/description.md`: what was asked, and what the assistant says it did. `ai-change/change.diff`: what it changed.
- `desk-rules.md`: eight numbered rules. Your review names them by number.
- `review.md`: where you write. `requests/good.json`: a good request, for the recap and for "Finished early?".
- `src/main/java/casedesk/reports/OpenCaseFile.java`: writes the open cases to a file for the supervisor. It has tests, and they pass.
- `pmd-rules.xml`: the team's list of rules for the analyser. `analyser-report.txt`: a kept report, in case the analyser cannot run.
- `Check.java`: the check. It works on a copy, and needs no database.

**What you need to know first:**

- `git apply` puts the changes of a diff into your files. With `-R`, for reverse, it takes the same changes out again, and leaves your other work as it is.
- In a diff, `-` marks a line that was taken out, and `+` a line that was put in.
- `try (BufferedWriter writer = ...) {` opens a file for one block. Java closes it at the end of the block, also when a line in it fails.
- `@SuppressWarnings("PMD.<rule>")` above a method silences that one rule there. The reason goes in a comment beside it.

**Done when:** `java Check.java` prints a line that starts `Done:`.

It looks for these:

- `review.md` refuses the change. Each fault has its file, its line from the change, the rule it breaks, and evidence that would settle it. No fault in the change is left out. The check does not tell you how many there are.
- The change is out of your files again.
- The analyser finds nothing more, with the team's list unchanged. What you kept has a reason beside it, and the file for the supervisor is right.

The check can't judge your sentences. You compare them in the recap.

### Step 1. Put the change in, and run the tests

Why: the assistant says that all tests pass. Begin with what you can check.

In a terminal, in the exercise folder. The first line makes a branch, so that your own work stays apart:

```sh
git switch -c review-log-line
git apply --directory=week-03/day-04/exercise-02-refuse-and-settle ai-change/change.diff
git status --short src
```

You should see four files, each with an `M`. If containers do not run on your workstation, type `source ../ordinary-database.sh` now. Then:

```sh
./mvnw test
```

You should see `Tests run: 25, Failures: 0`. The assistant is right about that.

### Step 2. Read the change

Why: the description tells you what the assistant wants you to see.

1. File: `ai-change/description.md`. Read what was asked, the first lines. Leave the rest for later.
2. File: `desk-rules.md`. Read the eight rules.
3. File: `ai-change/change.diff`. Read the tests first, and then each other file. Mark every line that breaks a rule, or that nobody asked for.
4. Now read the rest of the description. You should see at least one sentence that is not true. Copy it into the last part of `review.md`.

A fault can be spread over two files. One fault does not mean that you have finished: go through all four files.

### Step 3. Write the refusal

Why: *this looks wrong* starts an argument. A line, a rule and a test that would settle it end one.

File: `review.md`. Write your decision, then one block for each fault, the worst one first. Copy the line from the diff, without its `+` or `-`. Not sure whether something is one fault or two? Either is fine. Name every file and every test that a fault touches. If it breaks two rules, name the one that matters more. The evidence must be something that can be seen, such as a test that passes, or a request and its answer.

You should see, at the end, a file, a line, a rule and evidence in every block. Aim for short sentences. The person who repairs the change needs to find the place and know when it is done.

### Step 4. Take the change out

Why: a refused change does not stay in your files.

In the terminal, in the exercise folder:

```sh
git apply -R --directory=week-03/day-04/exercise-02-refuse-and-settle ai-change/change.diff
git switch -
git status --short src
```

You should see nothing after the last command. `git switch` may list `review.md`, and other files that you changed, with an `M`: your work came along, and it is still there.

### Step 5. Settle the analyser's findings

Why: a tool knows its rules. It does not know what the code is for.

In the terminal:

```sh
./mvnw compile pmd:check
```

You should see `BUILD FAILURE`, and above it three lines with `PMD Failure`. They are about `OpenCaseFile.java`. Read its comment first: who reads the file, and when? The balances come from more than one place, and not every one has two decimals. Then settle the findings one at a time, and run the command after each:

1. Think of a morning on which the line does harm, to the supervisor's file or to the service that writes it.
2. If there is such a case, fix the code.
3. If the code is right as it is, silence that one rule on that one method, with a comment that says why.

Leave `pmd-rules.xml` as it is. At the end you should see `BUILD SUCCESS`.

### Step 6. Run the check

Why: it reads your review beside the change, and goes through your file once more.

In a terminal, in the exercise folder:

```sh
java Check.java
```

You should see a line that starts `Done:` in less than a minute. After `Not yet:`, each line names the step to go back to.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet: run this check in the exercise folder`.** The button can run it from another folder. In this folder's terminal, type `java Check.java`.
- **This folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-03/day-04/exercise-02-refuse-and-settle` there. If only a file in it is gone, such as `review.md`, run `git restore <the file>` in this folder.
- **Nothing after `git status --short src` in step 1**: `git apply` leaves out files that it does not find, and says nothing. Copy the command again, with the whole `--directory=` part.
- **`patch does not apply` in step 1**: the change is in already, or one of the four files was edited. Take it out with the first line of step 4, or undo your edit, and try again.
- **`patch does not apply` in step 4**: the change is out already, or one of the four files was edited after step 1. `git status --short src` shows which files differ.
- **`a branch named 'review-log-line' already exists`**: type `git switch review-log-line`.
- **`The analyser could not run`, or Maven cannot download the plugin**: read `analyser-report.txt` instead, and settle the findings from it. Tell your trainer, because the check runs the analyser too.
- **`variable ... is already defined`**: you made the same variable twice. Take one of the two out.
- **`90.0` and `90.00` are the same balance, and `equals` says no**: with `BigDecimal`, `equals` compares the number of decimals as well. `a.compareTo(b) == 0` asks only whether the amounts are the same.
- **You want to start again.** In the exercise folder, run `git switch -` if you are still on the branch, and then `python3 ../../../reset.py week-03/day-04/exercise-02-refuse-and-settle`. It removes your changes.

### Finished early?

Pick any, after the check prints `Done:`. Your trainer shows one fault with a request in the recap. Part 1 is for you if you want to do that yourself.

1. Choose a fault that a request can show. Put the change in again with the `git apply` line of step 1, make the database empty, and start the service:

   ```sh
   source ../../../week-02/connect.sh
   dropdb --if-exists casedesk
   createdb casedesk
   ./mvnw spring-boot:run
   ```

   In a second terminal, in the exercise folder, send `requests/good.json`, or a copy that you changed:

   ```sh
   curl -i -H 'Content-Type: application/json' -d @requests/good.json http://localhost:8080/api/cases/1050/penalties
   ```

   You should see your fault in the answer, or in what the service printed. Case 1050 takes one penalty, so use case 1051 for a second try. At the end, stop the service with **Ctrl+C**, and take the change out with the first line of step 4. Your work in `OpenCaseFile.java` stays.
2. Write the test that would have caught the change's worst fault, in a new test class. Put the change in again, see your test fail, take the change out, and see it pass. If your test must read the log, look up `OutputCaptureExtension` in Spring Boot's documentation: the course has not shown it.
3. The support staff still can't follow a penalty. Today's line is written only when a penalty is recorded. Which line would help them with one that was refused? Write it, and keep the desk's rules.

### Afterwards, together

1. Read two refusals aloud. Could somebody repair the change from each, without asking you?
2. The description says "No behavior has changed". Which request would prove that wrong?
3. For which finding, if any, did you keep the code as it was? Would a colleague accept your reason?
