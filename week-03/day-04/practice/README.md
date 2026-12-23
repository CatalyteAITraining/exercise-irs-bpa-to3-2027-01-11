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

File: `src/main/java/casedesk/cases/JpaCaseStore.java`. In `close`, put `//` in front of `cases.save(taxCase);`. Run the same command. You should see one test fail. Take the `//` away again.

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

You should see two lines with `PMD Failure`, both about `src/main/java/casedesk/reports/StatusCount.java`. One is fixed and one is kept with its reason. After each, run the command again.

To see what the tool does before and after:

```sh
java -cp target/classes casedesk.reports.StatusCount open closed open
```

## A change to review

`tidy-the-rule/` is beside `case-desk`. It holds what an assistant was asked for and said (`description.md`) and what it changed (`change.diff`). You only read it.

## To start again

In the course folder, run `python3 reset.py week-03/day-04/practice`. It removes your changes.
