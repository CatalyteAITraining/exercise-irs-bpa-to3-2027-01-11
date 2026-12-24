# Exercise 1: The plan that went missing

**Goal:** After this exercise, you can find a fault in the saving from the SQL that ran, write a test that shows it, and mend it.

**Scenario:** The case desk has a new part: for each case, a worker can plan one phone call. On Wednesday morning Robin planned a call. The service said yes, and now the plan is gone. All 43 tests of the service pass. The desk, its people and its data are made up.

**Where you work:** the folder `week-05/day-03/exercise-01-the-plan-that-went-missing` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. AI tools: none.

**Start from:** the supplied service, with the fault in it. There is no screen.

**What you have:**

- `complaint.md`: what Robin says, and the two rules for these calls.
- `findings.md`: the form for your evidence. You fill it in.
- `send-plan.sh`: it sends Robin's plan once more. You need it twice.
- `service/src/main/java/casedesk/callbacks/`: the code that keeps the plans.
- `service/src/test/java/casedesk/callbacks/CallbackApiTests.java`: its tests. They send requests, with a real database behind them. You add one.
- `check.mjs`: the check. It tests copies, so your files and your database stay as they are.

**What you need to know first:**

- In the trace, each `?` is a place for a value, and `column index 1` is the first one.
- `SQL update affected 1 rows` says how many rows changed. It doesn't say which one.
- `.update()` gives that number back to the program: `int changed = jdbc.sql(...).update();`
- `affected 0 rows` and then an `INSERT` is how a new row should look here. It is no fault.
- A test's name says what the person did.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- `findings.md` has two ideas and all six lines.
- One of your tests sends requests, and fails on the saving as it was.
- Many cases can have a plan, and each case has one row.
- A new plan for the same case takes the place of the old one, also when another worker makes it.
- The class `CallbackStore` keeps its methods, and no migration file has changed.

### Step 1. Start the two programs, with the trace on (about 7 minutes)

Why: the trace shows the statement that really ran, and not the one that you expect.

First read `complaint.md`. If the practice's service still runs, stop it with **Ctrl+C**. Then start the sign-in server, in a terminal of its own:

```sh
cd ../../sign-in
./mvnw spring-boot:run
```

You should see `Started SignInApplication`. Second terminal, opened with **+**. Make a new, empty database, and start the service:

```sh
cd service
source ../../../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run -Dspring-boot.run.arguments=--logging.level.org.springframework.jdbc.core=TRACE
```

You should see `Successfully applied 5 migrations` and, near the end, `Started CaseDeskApplication`. Leave both running.

### Step 2. Send Robin's plan again, and read what ran (about 15 minutes)

Why: the answer, the log, the statement and the row can say four different things.

Third terminal. Look at the table before you change anything:

```sh
source ../../../week-02/connect.sh
psql -d casedesk -c "SELECT * FROM callback ORDER BY case_id"
```

You should see one row, for case 1042. Now write two ideas in the table of `findings.md`: what it could be, and where you will look. Then look at the request for case 1043, and send it:

```sh
cat send-plan.sh
sh send-plan.sh
```

You should see `200`, and the plan as you sent it. Read the end of the second terminal: the statement, its values, the count, and the service's own line. Then type the `psql` line again, and compare its rows with what you sent.

### Step 3. Write down the evidence and the cause (about 8 minutes)

Why: another person must be able to check your cause without asking you.

In `findings.md`, finish the table: does each idea stand or fall? Then fill in the first four lines. The fourth one names the cause, the file and the number of the line.

Don't mend it yet.

### Step 4. Write a test that shows the fault (about 13 minutes)

Why: a test that you have seen fail can prove the fix. It also stops the fault from coming back.

File: `service/src/test/java/casedesk/callbacks/CallbackApiTests.java`. Read the two tests that pass. What did Robin do that neither of them does?

Add one test that does it. The method `plan` sends a plan, and each test starts with an empty table. After the plans, ask for the case whose plan was lost, as `plansACall` does.

In the third terminal:

```sh
cd service
./mvnw test -Dtest=CallbackApiTests
```

You should see `Tests run: 3` and one failure, and a line that says what came instead. A `404` there means that the case has no plan. Copy that line into the fifth line of `findings.md`. If all three pass, your test doesn't do yet what Robin did.

### Step 5. Mend the saving (about 8 minutes)

Why: the program must change the right row, and all of it.

File: `service/src/main/java/casedesk/callbacks/CallbackStore.java`, the method `save`. Read the two rules in `complaint.md` again before you type. Look at two things in the `UPDATE`:

1. Which row does it change?
2. Another worker plans the call for the same case. Which columns have to change?

Each `:name` in the statement needs its own `.param` line.

### Step 6. Test it, and look at the rows again (about 6 minutes)

Why: the complaint was about a row, so the last look is at the row.

In the third terminal, run `./mvnw test -Dtest=CallbackApiTests` again. You should see `Tests run: 3, Failures: 0`.

The rows in your database are still wrong, so start with a new one. In the second terminal, stop the service with **Ctrl+C**, then type `dropdb casedesk`, `createdb casedesk` and the long `./mvnw` line of step 1. When it has started, send Robin's plan again, in the third terminal: `sh ../send-plan.sh`.

In the trace you should see `affected 0 rows` and then an `INSERT`. Type the `psql` line again. You should see two rows, each with its own day. Fill in the last line of `findings.md`.

### Step 7. Run the check (about 3 minutes)

In the third terminal. Your programs may keep running:

```sh
cd ..
node check.mjs
```

You should see `Done: the fault is mended, a test proves it, and the evidence is written down.` in less than a minute. After `Not yet:`, each line says what is missing. At the end, stop both programs with **Ctrl+C**.

### If you are stuck

- **`Port 8080 was already in use` or `Port 9000 was already in use`**: a program still runs in another terminal. Stop it there with **Ctrl+C**.
- **`send-plan.sh` can't connect, or there is no `200`**: both programs must run, each in a terminal of its own. Start the one that doesn't run, wait for its `Started` line, and send the plan again.
- **There is no `Executing prepared SQL statement`**: the service was started without the long argument. Stop it, and copy the whole last line of step 1.
- **The trace is long**: look for `callback`. The statement with `UPDATE` saves the plan.
- **`dropdb` says the database is being accessed by other users**: the service or a `psql` still uses it. Stop it first.
- **`No value supplied for the SQL parameter`**: a `:name` in the statement has no `.param` line with the same name.
- **The check or the tests have no database, or speak of Docker**: containers do not run on your workstation. In the exercise folder, type `source ../../../week-03/day-04/ordinary-database.sh`, and run it again in the same terminal.
- **A released migration is not as it was, or a supplied file is missing**: in the exercise folder, type `git restore` and the path, such as `git restore service/src/main/resources/db/migration/V5__callback.sql`. The file comes back without your changes.
- **You want to start again.** Stop both programs. In the exercise folder, type `python3 ../../../reset.py week-05/day-03/exercise-01-the-plan-that-went-missing`. It removes your changes.

### Finished early?

1. Write `save` as one statement, with `ON CONFLICT (case_id) DO UPDATE`. Run your tests and the check again. What does the trace show now for a new case, and what for a case that has a plan?
2. A colleague says: "The two old tests were useless." Write one sentence for each: what does it still protect?

### Afterwards, together

1. The answer was `200`, the log said `saved`, and one row changed. Which of the three misled you most, and what did you look at next?
2. Which of the desk's two rules does your test hold, and which one does it not?
3. The code is mended. On the live desk, rows were already wrong. What is still to do, and who can say what they should hold?
