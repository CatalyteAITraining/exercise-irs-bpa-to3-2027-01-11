# Exercise 1: Hold what it does today

**Goal:** After this exercise, you can turn trusted samples of an old routine into tests, and use them to find where a new version differs.

**Scenario:** The payment plan routine moves to Java this afternoon. Nobody may notice a difference, in any payment, by one cent. Someone has already asked an assistant for the Java, and it looks good. Before anybody believes it, you write down what the routine does today. The case desk, its routine and its rule are made up.

**Where you work:** the folder `week-05/day-04/exercise-01-hold-what-it-does-today` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. AI tools: a saved answer is supplied, in `assistant/`. You may use an approved assistant too, but the expected values come only from the samples.

**Start from:** the supplied project. You need nothing of your own. In a new terminal, type:

```sh
cd plans
./mvnw test
```

You should see `Tests run: 1, Failures: 0, Errors: 1` and `The rule is not written yet`. **Until step 4, every test fails, and that is right:** there is no rule yet. The check tells you whether your tests are right.

**What you have:**

- `CDPLN100.cbl` and `CDPLNREC.cpy`: yesterday's routine and its copybook.
- `plans/`: a small Java project. You change one file, `src/test/java/casedesk/plans/PaymentPlanRuleTests.java`. It has one example test. The class `PaymentPlanRule` is empty, and it stays empty.
- `plans/samples/a-trusted.csv`: 26 cases, and what the routine answered when it ran.
- `assistant/`: the assistant's answer and its Java.
- `what-failed.md`: a form that you fill in.
- `check.mjs`: the check. It tests copies, so your files stay as they are.

**What you need to know first:**

- The amounts in the file have two decimals, and `assertEquals` looks at the decimals too: `12.5` is not `12.50`. Keep it so. The routine always writes two.
- In the file, `status` is a code, such as `00`. The Java answer gives it with `answer.status().code()`.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It asks for four things. Every trusted sample is used. At least three odd results have a test of their own, and its name says what is odd. Every expected value comes from the samples. And `what-failed.md` has your two numbers and three rows.

### Step 1. Read the example and the samples (about 7 minutes)

Why: the file is the only proof here of what the routine does.

File: `plans/samples/a-trusted.csv`. Open also the test class and `PaymentPlan.java`. Find case 500101 in the file and in the example test. Which columns go into `planFor`, and which come out?

You should see nine columns: the case's number, three that go in, and five that come out.

### Step 2. Test every sample in the file (about 15 minutes)

Why: one test with 26 rows is quicker to write than 26 tests, and it forgets none.

File: `PaymentPlanRuleTests.java`. Write one test that reads `samples/a-trusted.csv`, past its heading. Its parameters stand in the order of the columns:

```java
void givesWhatTheRoutineGives(String caseNo, String office, BigDecimal balance, int monthsAsked,
        String status, int months, BigDecimal charge, BigDecimal payment, BigDecimal lastPayment) {
```

The two annotations above it and the five comparisons in it are yours. A test of the same form, for a smaller file, is in `../practice/README.md` under "Read a file of samples, one row for each test". Open it with **File** > **Open File**. The imports are there already.

Run `./mvnw test` in the folder `plans`. You should see `Tests run: 27, Failures: 0, Errors: 27`, each with `The rule is not written yet`.

### Step 3. Give three odd results a test of their own, and commit (about 20 minutes)

Why: a row in a file says what comes out. A name says that the team has seen it, and keeps it on purpose.

An odd result is one that a careful reader would take for a mistake. Take three from yesterday's rule list. It is in the course folder, at `week-05/day-03/exercise-02-the-rules-in-an-old-routine/rules.md`. Look among its edge cases and open questions for a result that surprised you. No list? Compare samples that are nearly the same, such as 500109 and 500110: one column goes in differently, and what comes out may surprise you.

File: `PaymentPlanRuleTests.java`. For each, write a small test with values from the samples. Its name says what is odd. Start it with `odd_`, as in `odd_oneCentMoreNeedsAnotherCoupon`, so that the team finds these tests. The comment above it names the case.

Run the tests. You should see `Tests run: 30` or more, all with the same message. If any other message stands there, repair that test first. Then commit the tests, before any Java rule exists. Still in the folder `plans`:

```sh
git add src/test
git commit -m "Hold what the payment plan routine does today"
```

You should see `1 file changed`.

### Step 4. Run the assistant's Java against your tests (about 12 minutes)

Why: the assistant says that it kept the behavior. Now you can see whether it did.

Read `assistant/answer.md` first. Do you believe it? Then, in the terminal, still in `plans`, put its Java in place of the empty rule, and run your tests:

```sh
cp ../assistant/PaymentPlanRule.java src/main/java/casedesk/plans/
./mvnw test -DtrimStackTrace=true
```

You should see `BUILD FAILURE`, and some failures this time in place of errors. Scroll up to `Results:`. Each line names a test, its line in the file, and both values. To find the case of a file row, scroll further up. The number in square brackets counts the rows of the file: `[2]` is the second row, case 500102. The two values stand below it.

### Step 5. Write down what failed, and put the empty rule back (about 4 minutes)

Why: the afternoon starts from these rows.

File: `what-failed.md`. Fill in how many tests ran, how many failed, and three cases with both values. The quickest rows are your own odd tests: the name tells you the case, and the line gives both values. Don't repair the Java, and don't change a test so that it passes. Then, in the terminal:

```sh
git restore src/main/java/casedesk/plans/PaymentPlanRule.java
git status --short
```

You should see `what-failed.md` in the list, and no `PaymentPlanRule.java`.

### Step 6. Run the check (about 2 minutes)

Why: it tells you whether your expected values are right, with no Java rule needed.

In the terminal:

```sh
cd ..
node check.mjs
```

You should see `Done: your tests hold what the routine does today, and you know where the assistant's Java differs.` After `Not yet:`, each line says what is missing.

### If you are stuck

- **`File [samples/...] could not be read`**: look at the name of the file. The path starts in `plans`.
- **`Failed to convert String "balance"`**: the test read the heading. `numLinesToSkip = 1` is missing.
- **`cannot find symbol`**: look at the spelling of the name that stands below it, capital letters too. If it is `CsvFileSource` or `ParameterizedTest`, its import at the top of the class is gone.
- **You find no odd result**: compare 500109 with 500110, 500116 with 500120, and 500121 with 500122. Then work out the charge of 500103 by hand.
- **The check counts fewer odd results than you have**: it counts tests about what surprises a reader in the months, the charge or the last payment, with values that show it. That nobody gets more than 24 months for a small balance is a rule, and no surprise.
- **The check says `Not a trusted case`**: a test uses numbers that are not in the file. Nobody ran that case, so nobody knows the answer. Take a case from the file.
- **The check says that some of your tests expect something else**: it names the first one. Compare it with its row, and mind the two decimals.
- **`Author identity unknown` after `git commit`**: type the two `git config` lines that Git shows, with your own name and address. Then commit again.
- **A supplied file is missing or changed.** In this folder's terminal, type `git restore` and its path, such as `git restore plans/samples/a-trusted.csv`.
- **You want to start again.** Type `python3 ../../../reset.py week-05/day-04/exercise-01-hold-what-it-does-today`. It removes your changes. Tests that you have committed may stay.

### Finished early?

1. Give a fourth odd result a test of its own, and commit again.
2. Go through your rule list with the samples beside it. Which rule or which limit has no trusted case? Write it as a question for the person who can still run the routine: which case, and why. Don't write the answer yourself.
3. Ask the same of the record in `CDPLNREC.cpy`: which values can its field `PL-MONTHS-REQ` hold that no sample tries?

### Afterwards, together

1. One of your tests holds a result that looks wrong. Who may decide to change it, and what do they need from you?
2. The assistant's answer says that it kept the behavior. Which sentence in it should have made you doubt it?
3. What did a test's name tell you that a row of the file did not?
