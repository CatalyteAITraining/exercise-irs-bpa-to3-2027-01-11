# Exercise 1: The second routine, alone

**Goal:** After this exercise, you can move a small rule from COBOL into Java on your own, held by tests that you wrote first.

**Scenario:** The case desk works its open cases in an order. A routine from 1989 gives each case its points, and the case with the most points is worked first. The desk wants this rule in Java. It must do what the routine does today, even where that looks strange. The desk, the routine and its rule are made up.

**Where you work:** the folder `week-05/day-05/exercise-01-the-second-routine-alone` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. AI tools: none.

**On your own:** you may look at this week's slides and at your own code from this week. Don't ask a neighbor. If a tool doesn't work, ask your trainer. If the routine is hard to read, stay with it for a while: finding out is the exercise.

**Start from:** the supplied files. You need nothing from another day. You don't have to start the service, the screen or the sign-in server.

**What you have:**

- `CDPRI200.cbl`: the routine, 44 lines. `about-the-routine.md` says what the desk uses it for.
- `points/`: a small Maven project. `samples/b-trusted.csv` holds 14 cases, with the points that the routine really gave. The test class is empty, and the rule is not written yet.
- `open-questions.md`: a page for your question to the owner of the rule.
- `check.mjs`: the check.

**What you need to know first:**

- `CasePriorityRule` has one method, `points(balance, daysOpen)`. Your tests call it, and later you write its body. Keep its name.
- Expected values come from the samples only. Don't work them out yourself.
- An odd result is one that surprises you when you read the case. Test it as it is, and don't repair it. Give its test a name that says what is odd.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- Your tests use every trusted sample, and expect what the routine gave.
- The odd result, the one that your other rules don't explain, has a test of its own, besides the test over all the cases.
- Your rule passes your tests. It is also right for 40 other cases, which are not in the samples.
- `open-questions.md` has at least one question.
- The samples are as they were supplied.

It can't see whether your tests came before the rule, or whether a test's name says what is odd. Your trainer may ask.

You need two terminals. Open a second one with **+**. Terminal 1 is for the tests, and terminal 2 stays in the exercise's folder.

### Step 1. Read the routine, and write its rules

Why: a rule that you miss here is missing in your tests, and then in your Java.

1. File: `CDPRI200.cbl`. Open it, and beside it `points/samples/b-trusted.csv`.
2. On paper, write each rule in a few words, with its lines. Look at the data as well as at the statements.
3. Beside each rule, write the number of a case that shows it.
4. Go through the 14 cases. Can you say for each one why it has its points?

You should see that your rules explain most of the cases. If a case doesn't fit, follow it through the routine by hand, one statement at a time, with the picture of each field.

### Step 2. Write the tests

Why: the tests hold what the routine does. Written later, they would only hold what your Java does.

1. Open `points/src/test/java/casedesk/plans/CasePriorityRuleTests.java`.
2. Write one test that reads every row of `samples/b-trusted.csv`. `@CsvFileSource` reads the file. The five imports that you need are in the class already.
3. Write a test of its own for the odd result.
4. In terminal 1:

```sh
cd points
./mvnw test
```

You should see that all your tests fail, with `The rule is not written yet`. That is right: there is no rule.

5. Are your expected values right? The check can tell you before there is a rule. In terminal 2:

```sh
node check.mjs
```

You should see a line that starts `Not yet:`. The lines under it say that there is no question and no rule yet, and that your tests fail with your rule. That is right for now. If another line says that your tests expect something else than the trusted samples say, correct that test first.

### Step 3. Commit the tests

Why: the commit shows that the tests came before the rule.

In terminal 2:

```sh
git add points/src/test
git commit -m "Tests of what CDPRI200 does today"
git log --oneline -1
```

You should see one line, with a short code and your message. The rule is not in this commit: `git add` named the folder of the tests only.

### Step 4. Write the rule

Why: now each step tells you at once whether you are still right.

1. Open `points/src/main/java/casedesk/plans/CasePriorityRule.java`.
2. Write one rule from your paper. Return a number at the end, so that it compiles.
3. In terminal 1, run `./mvnw test`. Fewer tests should fail. Then write the next rule.

You should see `BUILD SUCCESS` when the last rule is right. While a case fails, read its line: `expected` is what the routine gave, and `but was` is what your Java gives. Higher up, the same failure has a number in square brackets, such as `[3]`: the third case of the file.

### Step 5. Ask the owner, and check

Why: your Java now does what the routine does. Whether the desk still wants that is not for you to decide.

1. In `open-questions.md`, write one question for the owner of the rule. Say what the routine does today, with a line or a case, and what you want to know.
2. In terminal 2:

```sh
node check.mjs
```

You should see a line that starts `Done:`. After `Not yet:`, each line says what is missing.

3. Commit your work:

```sh
git add .
git commit -m "The points rule in Java, and a question for its owner"
```

You should see your message, and how many files changed.

### If you are stuck

- **`cannot find symbol`**: the five imports at the top of the class must still be there. This morning's class has the same ones. In terminal 2:

```sh
head -9 ../practice/plans/src/test/java/casedesk/plans/PaymentPlanRuleTests.java
```

- **`incompatible types: java.math.BigDecimal cannot be converted to int`**: a whole number of points needs `.intValue()` at the end, as on Thursday afternoon.
- **The file of the samples is not found**: the path in the test starts in the folder `points`: `samples/b-trusted.csv`.
- **A failure speaks of converting `caseNo` or `points`**: the test read the heading of the file as a case. Skip one line.
- **A trusted sample fails, and you don't see why**: do that case on paper, statement by statement. After each statement, write down what each field holds.
- **The check says that every trusted sample is right, and another case is not**: it gives the balance and the days. Do that case on paper too.
- **`node: cannot find module`, or `Cannot find module`**: terminal 2 is not in the exercise's folder. Type `pwd` to see where it is.
- **You pressed a Run button (▶), and it fails**: it can start in another folder. Use the commands above.
- **You want to start again.** In terminal 2, run `python3 ../../../reset.py week-05/day-05/exercise-01-the-second-routine-alone`. It removes what you have not committed.
- **You want to start again, and you have committed already.** In terminal 2, ask Git for the commit that brought the exercise, and put its files back. Type the code that the first command prints in place of `CODE`:

```sh
git log --oneline -1 --diff-filter=A -- check.mjs
git restore --source=CODE .
```

### Finished early?

1. Write a second open question, with the case that raises it.
2. Is there a limit in the routine that no trusted sample tries on both sides? Write down the balance and the days that you would ask the old routine to run. Don't write down the points.
3. Give a colleague from the desk the rule in four sentences, without a word of COBOL or Java. Write them in `open-questions.md`.

### Afterwards, together

1. Which case showed you a rule that you had missed?
2. What does your test of the odd result protect, and from whom?
3. What would an assistant have done with that result, and which of your tests would have noticed?
