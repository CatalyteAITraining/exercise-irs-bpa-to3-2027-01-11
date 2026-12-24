# Exercise 1: A test that looks in the database

**Goal:** After this exercise, you can write a test that sends a request to the whole service, looks in a real database, and fails when a save is lost.

**Scenario:** The desk's service records a penalty and its note together. Yesterday you looked in the tables by hand to see that both were there. Nobody will do that before each release, so today a test does it. Then you break the service on purpose, to see that your test notices. The desk and its data are made up.

**Where you work:** the folder `week-03/day-04/exercise-01-a-test-that-looks` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project. It is yesterday's service, finished, so you need nothing of your own. You do not start the service today: the tests start it.

Red tests are part of this exercise. You make your tests fail in steps 3, 4 and 5.

**What you have:**

- `src/test/java/casedesk/penalties/PenaltyApiTests.java`: your file. The imports, the first request, the line that deletes old notes, and a small method that reads the notes are ready. Three comments mark what is yours.
- `src/test/java/casedesk/TestDatabase.java`: ready. It gives the tests their PostgreSQL.
- `src/main/java/casedesk/penalties`: the penalty's code. The saves are in `PenaltyService`.
- `src/main/resources/db/migration`: the tables. `V1` and `V3` have the column names you need.
- `what-i-saw.md`, with lines for you to finish. `Check.java`: the check. It works on a copy.

**What you need to know first:**

- `.andExpect(status().isCreated())` after the request says that you expect `201`. `isBadRequest()` is `400`. `.andExpect(jsonPath("$.code").value("..."))` reads one field of the answer.
- `jdbc.sql("SELECT ...").query(BigDecimal.class).list()` gives one column of the rows found, as a list. For text, write `String.class`. No rows gives an empty list, which equals `List.of()`.
- `jdbc.sql("DELETE FROM ...").update()` runs a statement that changes rows. A method under `@BeforeEach` runs before every test.
- `assertEquals(expected, actual, "what this is")` compares two lists as well. The words at the end are printed when it fails.
- `new BigDecimal("3.5")` and `new BigDecimal("3.50")` are not equal. Write the amount with two decimals, as the table holds it.
- Do not put `@Transactional` on a test. The test would then share one transaction with the service, and undo it at the end.

**Done when:** `java Check.java` prints a line that starts `Done:`.

It runs your tests on the service as supplied, where they must pass. Then it changes one thing at a time, and at least one of your tests must fail each time:

- A good request has the wrong status, or its penalty or its note is missing or different in the database.
- A refused request has the wrong status or code, or leaves a penalty or a note behind.

It also reads your numbers and your two sentences in `what-i-saw.md`. It cannot judge the sentences.

### Step 1. Run the tests you were given

Why: first see that the tests can get a database here, before you add to them.

If your trainer said that containers do not run on your workstation, type this first. Type it again in each new terminal:

```sh
source ../ordinary-database.sh
```

Everybody:

```sh
./mvnw test
```

You should see `Tests run: 22, Failures: 0` and `BUILD SUCCESS`. The first run takes longer than the others.

### Step 2. Say what the first request must leave behind

Why: `201` is what the service says. The rows are what it did.

File: `src/test/java/casedesk/penalties/PenaltyApiTests.java`. In `savesThePenaltyAndItsNote`, the request is ready. `.andExpect(...)` goes between the last `)` and the `;`.

1. Go up to `startWithNoPenalties`. Its first line deletes the notes. Write the second line, which deletes the rows of `late_payment_penalty`. Without it, a penalty that one test leaves is still there when the next test starts.
2. Work out the penalty by hand: half of one percent of the unpaid tax for each month or part of a month. Do not copy it from the service's answer.
3. Say which status you expect.
4. Under the request, look in `case_note` for case 1050. The method `savedNotes()` at the end of the class does it. Expect one note, with the text you sent.
5. Look in `late_payment_penalty` for case 1050. Write this look yourself. Expect one amount, the one you worked out.

You need both looks again in step 5, so you may put yours in a small method too.

```sh
./mvnw test -Dtest=PenaltyApiTests
```

You should see `Tests run: 1, Failures: 0`. A new test that is green has not proved anything yet. That is the next step.

### Step 3. Take the note's save out

Why: a test that you have never seen fail may not be able to.

File: `src/main/java/casedesk/penalties/PenaltyService.java`. In `record`, put `//` in front of the line that adds the note. Before you run it, guess: will the line with the status fail, or one of your looks? Then run the same command.

You should see `Tests run: 1, Failures: 1`. The line under `[ERROR] Failures:` names your test, a line number, what you expected, and what was there. Open that line. Everything above it in your test passed. Then scroll up to `MockHttpServletResponse:`. That is the answer the caller got: read its `Status` and its `Body`.

File: `what-i-saw.md`. Write the status that the answer had, and how many rows your look found. Then **take the `//` away again**.

If the test is still green, it does not look in `case_note` yet. Go back to step 2.

### Step 4. Take the penalty's save out

Why: two saves, so two things to lose.

The same file, the other save: the line `penalties.save(penalty);`. Guess and run. You should see `Tests run: 1, Failures: 1` again, this time at your other look. Write the two numbers in `what-i-saw.md`. **Take the `//` away again**, run once more, and see green.

### Step 5. Test a request that must be refused

Why: a refusal can also lie. It says no, and may still leave something in a table.

File: `PenaltyApiTests.java`, at the last comment that starts `Yours:`. Write a new test, with a name that says what it shows. Type the request yourself this time, because tomorrow nobody gives it to you. Send the same values, with a note of three spaces. The desk's service promises to refuse a blank note with `400` and the code `CHECK_THE_FIELDS`. Expect both, and then expect that nothing is in either table for case 1050.

Run the same command. You should see `Tests run: 2, Failures: 0`.

A refusal has no save to take out. It has a check. File: `src/main/java/casedesk/penalties/PenaltyRequest.java`. In the line of the note, take `@NotBlank` out, and run. You should see `Tests run: 2, Failures: 1`, with `Status expected:<400> but was:<409>`: the service let the blank note through, and the table's own rule stopped it. **Put `@NotBlank` back**, run once more, and see green. The two looks under the status have not failed yet. The check does that for you, in step 6.

Now look at `startWithNoPenalties` once more. It deletes the rows that your tests make, and you wrote one of its lines. A test of another request makes or changes other rows, and there you write the whole clean-up. File: `what-i-saw.md`. Finish the line about a request that opens a case and adds a note to it: what must be deleted, and in which order?

### Step 6. Say what you learned, and run the check

Why: tomorrow you decide by yourself what a test must look at.

File: `what-i-saw.md`. Finish the last sentence. Keep the words that are there, because the check looks for them. Then:

```sh
java Check.java
```

You should see a line that starts `Done:` in less than a minute. After `Not yet:`, each line names the step to go back to.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet: run this check in the exercise folder`.** The button can run it from another folder. In this folder's terminal, type `java Check.java`.
- **This folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-03/day-04/exercise-01-a-test-that-looks` there. If only a file in it is gone, such as `PenaltyApiTests.java`, run `git restore .` in this folder: it puts back every supplied file, and removes what you wrote in them.
- **`Could not find a valid Docker environment`**: containers do not run here. Type step 1's `source` line in this terminal, and run again.
- **`but was: <[]>` with both saves in place**: look at the case number in your `SELECT`.
- **Two amounts that look the same, and are not equal**: write yours with two decimals.
- **`Errors: 1` and `Incorrect result size: expected 1, actual 0`**: `.single()` needs one row, and there is none. Use `.list()`.
- **`expected: <[]> but was: <[22.20]>`**: the penalty of your first test is still there. Look at your `DELETE`.
- **`Status expected:<201> but was:<409>`**: the case has a penalty already, from another test. Look at your `DELETE`.
- **`Status expected:<201> but was:<400>`**: the request changed. Compare it with the one in the course folder, or put the file back.
- **`COMPILATION ERROR`**: the first line with `[ERROR]` names the file, the line and the column. A missing `)` or `;` at the end of the request is common.
- **`variable ... is already defined`**: you made the same variable twice. Give the second one another name.
- **`bad SQL grammar`**: a table or a column has another name. Read `V1` and `V3`.
- **The Run button (▶) beside a test cannot find a database**: on a workstation without containers, only the terminal has the setting. Run the tests there.
- **You want to start again.** In the exercise folder, run `python3 ../../../reset.py week-03/day-04/exercise-01-a-test-that-looks`. It removes your changes.

### Finished early?

Pick either, after the check prints `Done:`.

1. Test a request that fails in the middle, at the second save. Worker number `W99` has the right form, but nobody at the desk has it. Expect `409` and `DATABASE_RULE`, and no penalty. Then take `@Transactional` out of `PenaltyService`, run, and read what is left. Put it back.
2. Put `@Transactional` on the test from part 1, and run. Find out from Spring's documentation why the look now fails in another way. Undo this before you run the check again.

### Afterwards, together

1. Your first test was green before step 3. What did you know then, and what did you know after step 4?
2. In step 4, the answer's status showed nothing wrong. Look at its body: what in it would have told a careful caller?
3. Where in your own work does a job report success, and who looks at what it wrote?
