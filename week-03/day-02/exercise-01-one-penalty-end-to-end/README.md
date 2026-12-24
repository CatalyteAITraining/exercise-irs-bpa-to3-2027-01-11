# Exercise 1: One penalty, from the request to the log

**Goal:** After this exercise, you can put a tax rule in a service, and refuse the requests that break its conditions.

**Scenario:** The case desk records late-payment penalties by hand. Its page now states the rule and every answer the service must give. The service already looks up a case, but its penalty request is not written yet. You write it. The desk and its data are made up; the penalty rule is real.

**Where you work:** the folder `week-03/day-02/exercise-01-one-penalty-end-to-end` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project. It is yesterday's service, finished, with this exercise's files added, so you need nothing of your own. In the terminal, type:

```sh
java Check.java
```

Don't use VS Code's run button for it. You should see `Not yet: 7 left.` after about half a minute. If you already typed the slides' "Your turn" steps in this folder, leave them in. The first run on a machine takes longer.

Errors are part of this exercise. Reading them is the skill.

**What you have:**

- `desk-page.md`: the desk's page, with the rule, the request, the answers and the log line. Keep it open.
- In `src/main/java/casedesk/penalties`: the records, the stores, three exceptions with their messages, and `PenaltyController`, which works but does not switch the checks on. `LatePaymentRule`, `PenaltyRequest` and `PenaltyService` are begun.
- `src/main/java/casedesk/web/ErrorHandler.java`: turns exceptions into answers. It handles a request that breaks a field's rule or cannot be read, the two 409 refusals, and everything nobody planned for.
- `requests/`: three requests to send. `Check.java`: the check. It works on a copy, so it never touches your running service.

**What you need to know first:**

- The service layer holds the rule, and knows nothing about statuses. The class at the edge turns each exception into a status and a code.
- `dueOn.plusMonths(2)` gives the date two months later. `a.isBefore(b)` and `a.isAfter(b)` compare two dates. A date is neither before nor after itself.
- `@Valid` in front of a parameter switches on the checks written on its record.
- `cases.find(caseId)` gives an `Optional`. Monday's `orElseThrow` takes the case out of it, or throws the exception you name: `.orElseThrow(() -> new CaseNotFoundException(caseId))`.
- `BigDecimal` has `min`: `a.min(b)` is the smaller of two amounts. `BigDecimal.valueOf(3)` makes one from a whole number.
- A logger's `{}` is a gap, filled in order by the values after the text.

**Done when:** `java Check.java` prints a line that starts `Done:`.

It looks for these:

- `LatePaymentRule` gives the page's answer on dates and amounts of the check's own, with the rates taken from the settings it is given.
- Your tests pass on your rule, and at least one fails on each of three wrong versions. The first counts only full months. The second counts a month too many when the tax is paid on the very day a month ends. The third has no limit.
- The service gives each answer on the page, in the page's order when a request breaks two rules.
- The log has its line, and never the note.

### Step 1. Meet the first wrong answer

Why: you learn how to start the service and send a request, and you see what a missing refusal looks like.

First terminal, in the exercise folder. Leave it running:

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

You should see `Started CaseDeskApplication` near the end. Open a second terminal with **+**. In it, ask for a case the desk does not have:

```sh
curl -i http://localhost:8080/api/cases/9999
```

You should see `500` and `"code":"UNEXPECTED"`. The page says 404. Nobody planned for this exception, so the handler's last method took it. The exception still carries Monday's 404 annotation, but `ErrorHandler` now comes first. Leave the annotation where it is.

File: `src/main/java/casedesk/web/ErrorHandler.java`. Add this method after `unreadable`:

```java
    @ExceptionHandler
    ProblemDetail caseNotFound(CaseNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "CASE_NOT_FOUND", e.getMessage());
    }
```

Add its import at the top: `import casedesk.cases.CaseNotFoundException;`. You try it in step 5.

### Step 2. Write the rule

Why: a plain class is the easiest place to get the law right, because you can test it without the web.

File: `src/main/java/casedesk/penalties/LatePaymentRule.java`. The class is begun. Its settings hold `monthlyRate()` and `maxRate()`. Replace the line in each method. Keep the names, because the check calls them:

| Method | What it does |
|---|---|
| `months(LocalDate dueOn, LocalDate paidOn)` | counts the months. Count up from 0, always from `dueOn` |
| `amount(BigDecimal unpaidTax, int months)` | works out the penalty, and rounds once |

You should see no red marks in the file, and no `Not written yet.` left in it. `RoundingMode` comes from `java.math`.

### Step 3. Test the rule with dates you choose

Why: the page's two answers can come out right from a rule that is wrong on other dates.

File: `src/test/java/casedesk/penalties/LatePaymentRuleTests.java`. Put this under the `package` line, in place of what is there:

```java
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LatePaymentRuleTests {

    private final LatePaymentRule rule = new LatePaymentRule(
            new LatePaymentSettings(new BigDecimal("0.005"), new BigDecimal("0.25")));

    @ParameterizedTest
    @CsvSource({
            "2026-04-15, 2026-07-02, 3"
    })
    void countsTheMonths(LocalDate dueOn, LocalDate paidOn, int months) {
        assertEquals(months, rule.months(dueOn, paidOn));
    }

    // your rows, and a second test for amount
}
```

This is week 1's kind of test: it runs once for each row. The row is from the desk's page, and JUnit turns its dates into `LocalDate`. Add rows of your own to it, with a comma between two rows. Then write a second test in the same form for `amount`, and start with the page's answer there too. Choose dates and amounts so that a wrong count of months fails, and a missing limit fails. Work each expected answer out by hand, and write amounts with two decimals: `370.00`, not `370`. To `assertEquals` those two are different.

Second terminal:

```sh
./mvnw test
```

You should see `BUILD SUCCESS`, and a `Tests run:` line that counts your rows. If a test fails, decide which is wrong, the rule or the row.

### Step 4. Check the fields

Why: a bad field should be refused before the rule sees it.

File: `src/main/java/casedesk/penalties/PenaltyRequest.java`. Write the page's rules on the five fields. The annotations come from `jakarta.validation.constraints`: `@NotNull`, `@NotBlank`, `@Size`, `@Pattern`, `@Digits`, `@DecimalMin` and `@PastOrPresent`.

File: `src/main/java/casedesk/penalties/PenaltyController.java`. Put `@Valid` in front of `@RequestBody`. Its import is `jakarta.validation.Valid`.

You should see no red marks in either file. You try them in step 7.

### Step 5. Write the service

Why: this is where the desk's conditions are decided, in one order.

File: `src/main/java/casedesk/penalties/PenaltyService.java`. Its constructor takes in all it needs. Replace the line in `record`. `CaseView` and `CaseNotFoundException` come from `casedesk.cases`, and `BigDecimal` from `java.math`:

1. Find the case, a `CaseView`, or refuse. Call it `taxCase`, because `case` is a word of Java's own.
2. Refuse a closed case. `status()` is `closed`.
3. Refuse a second penalty.
4. Refuse a payment that was not late.
5. Work out the months and the amount. Make a `LatePaymentPenalty` from these, the case number and the request.
6. Save the penalty. Add the note to the case notes.
7. Give back a `PenaltyView`. After the save, the penalty knows its number: `getPenaltyId()`.

The three exceptions in this package are for refusals 2, 3 and 4.

First terminal: stop the service with **Ctrl+C**. Start it again with step 1's command. Second terminal:

```sh
curl -i http://localhost:8080/api/cases/9999
curl -i -H 'Content-Type: application/json' -d @requests/good.json http://localhost:8080/api/cases/1050/penalties
```

You should see `404` with `CASE_NOT_FOUND`, then `201` and `{"penaltyId":1,"caseId":1050,"months":3,"amount":22.20}`.

### Step 6. Name the last refusal, and write the log line

Why: a refusal that answers 500 tells the caller that the service broke.

File: `src/main/java/casedesk/web/ErrorHandler.java`. The two 409 refusals have their methods. Add one for `NotLateException`, from `casedesk.penalties`. `HttpStatus` calls 422 `UNPROCESSABLE_CONTENT`.

File: `src/main/java/casedesk/penalties/PenaltyService.java`. Make a logger, as `ErrorHandler` does, with this class's name in it. Copy its two `org.slf4j` imports too. Write the page's log line after both saves.

You should see no red marks in either file.

### Step 7. Send one good request and five bad ones

Why: you see each answer as a caller gets it.

First terminal: stop the service. Start it again. Its memory is empty, so case 1050 has no penalty. Second terminal, one line at a time. Before each, say which status you expect:

```sh
curl -i -H 'Content-Type: application/json' -d @requests/good.json http://localhost:8080/api/cases/1050/penalties
curl -i -H 'Content-Type: application/json' -d @requests/blank-note.json http://localhost:8080/api/cases/1051/penalties
curl -i -H 'Content-Type: application/json' -d @requests/good.json http://localhost:8080/api/cases/9999/penalties
curl -i -H 'Content-Type: application/json' -d @requests/good.json http://localhost:8080/api/cases/1052/penalties
curl -i -H 'Content-Type: application/json' -d @requests/good.json http://localhost:8080/api/cases/1050/penalties
curl -i -H 'Content-Type: application/json' -d @requests/on-time.json http://localhost:8080/api/cases/1051/penalties
```

You should see `201` once, then five refusals, each with a status and a code from the page. The first terminal has one new line for the penalty, with `caseId=1050` and `penaltyId=1` in it.

Then run the check, in the second terminal:

```sh
java Check.java
```

You should see a line that starts `Done:`. After `Not yet:`, each line names the step to go back to.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet: run this check in the exercise folder`.** The button can run the check from another folder. In this folder's terminal, type `java Check.java`.
- **A supplied file or folder is missing**, such as `requests`. Copy your own files to another place, then use the `git restore` command below. It puts every file back as it was last committed, yours too.
- **This exercise's whole folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-03/day-02/exercise-01-one-penalty-end-to-end` there.
- **`Web server failed to start. Port 8080 was already in use.`**: a service still runs in another terminal. Stop it there with **Ctrl+C**.
- **The answer has not changed**: the running service holds your old code. Stop it and start it again.
- **`curl` says `Failed to connect`**: the service is not running. Look at the first terminal.
- **`500` where you expected a refusal**: look in the first terminal for `Unexpected failure`. The next lines name the exception that has no method yet.
- **`404` with the code `NOT_FOUND`**: the path is mistyped. An unknown case has the code `CASE_NOT_FOUND`.
- **The check still says it must run in the exercise folder**: `pwd` prints where the terminal is. Close that terminal. Open this exercise's folder with **File** > **Open Folder**. Then open a new terminal.
- **You want to start again.** Stop the service. In the exercise folder, run `python3 ../../../reset.py week-03/day-02/exercise-01-one-penalty-end-to-end`. It removes your changes.

### Finished early?

1. Keep the case's number on every line that one request writes. Research the MDC, a small store of facts that the logger can add to every line. A filter, a `OncePerRequestFilter`, puts `caseId` in it before the request is handled, and takes it out at the end. In `application.yml`, `logging.pattern.level: "%5p [caseId=%X{caseId:-}]"` prints it. Why does taking it out matter?
2. The page leaves out a due date that is the last day of a month. For tax due on April 30 and paid on May 31, 26 CFR 301.6651-1(b)(1) counts one month. Write a test that says so, and see your rule fail it. Take the test out again before you run the check, which goes by the page. What would you change in the rule, and what in the desk's page?

### Afterwards, together

1. Which of your rows catches a month too many, and which wrong rule would still get past all your rows?
2. A second penalty and a closed case are both 409. What would a caller do differently for each?
3. The note may not be in the log. Where else could it get out without anyone choosing it?
