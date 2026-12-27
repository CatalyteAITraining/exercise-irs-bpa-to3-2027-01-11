# Practice: today's demos and "Your turn" slides

Not an exercise, and nothing checks it. The slides tell you what to run, and when. The data is made up.

`case-desk` is a small copy of the desk's service, with one more request: it closes a case. The tests start the service, so you never start it yourself.

In a terminal in the course folder:

```sh
cd week-03/day-04/practice/case-desk
```

If your trainer said that containers do not run on your workstation, type this next, in each new terminal:

```sh
source ../../ordinary-database.sh
```

## Which PostgreSQL did the tests use?

```sh
./mvnw test -Dtest=CloseCaseTests
```

You should see `Tests run: 2, Failures: 0`. Scroll up. With containers, look for `Container postgres:15-alpine started`. Without them, look for `Database JDBC URL`, with `casedesk_test` in the address.

## The answer, or the table?

File: `src/test/java/casedesk/cases/CloseCaseTests.java`. Two tests send the same request. Which one still passes when nothing is saved?

File: `src/main/java/casedesk/cases/JpaCaseStore.java`. In `close`, put `//` in front of `cases.save(taxCase);`, and save the file. Run the same command. You should see `Tests run: 2, Failures: 1`. The line under `[ERROR] Failures:` says which test, and what it found. Take the `//` away again.

## A request that adds a row

File: `src/test/java/casedesk/cases/OpenCaseTests.java`. Two tests open the same case.

```sh
./mvnw test -Dtest=OpenCaseTests
```

You should see `Tests run: 2, Failures: 1`, with `Status expected:<201> but was:<409>`. A return may have only one case for each issue, and the first test has opened it already.

1. Write the line under `@BeforeEach`, so that the case is gone before each test. Run again. You should see `Failures: 0`.
2. At the end of the second test, compare `saved` with the list you expect. Run again. You should see `Failures: 0`.
3. At the end of the first test, check the answer too: its field `issue` holds the text you sent. Take the `;` away after `.andExpect(status().isCreated())`, and write under it:

   ```java
               .andExpect(jsonPath("$.issue").value("wrong year"));
   ```

   `$` is the whole answer, and `.issue` is its field. Run again. You should see `Failures: 0`.

Have your second and third lines looked at anything yet? Write a wrong amount in one, run, and read the message. Then put the right one back.

## A calendar that does not answer

File: `src/test/java/casedesk/calendar/LastDayServiceTests.java`. The second test has no `when` line yet. Write it, so that the calendar throws `new CalendarTimeoutException()` for that date.

```sh
./mvnw test -Dtest=LastDayServiceTests
```

You should see `Tests run: 2, Failures: 0`, in a moment and with no database.

## What the analyser says

```sh
./mvnw compile pmd:check
```

You should see `BUILD FAILURE`, on purpose, and above it two lines with `PMD Failure`. Both are about `src/main/java/casedesk/reports/StatusCount.java`. To see what the tool prints:

```sh
java -cp target/classes casedesk.reports.StatusCount open closed open
```

One finding is a fault, and you fix it. The other you keep, with a reason in a comment and `@SuppressWarnings("PMD.<rule>")` above the method. After each, run the first command again. At the end you should see `BUILD SUCCESS`.

## A change to review

`tidy-the-rule/` is beside `case-desk`. It holds what an assistant was asked for and said (`description.md`) and what it changed (`change.diff`). You only read it.

## If you are stuck

- **`Could not find a valid Docker environment`**: containers do not run here. Type the `source` line above in this terminal, and run again.
- **The Run button (▶) beside a test cannot find a database**: without containers, only the terminal has the setting. Run the tests there.
- **This folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-03/day-04/practice` there.
- **You want to start again.** In the course folder, run `python3 reset.py week-03/day-04/practice`. It removes your changes.
