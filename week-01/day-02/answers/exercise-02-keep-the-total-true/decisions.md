# Exercise 2, Keep the total true, then split: the answer's decisions

For the trainer, and for a learner after trying. The quotes are from the day's reading (day 2), by section.
Every name, amount and rule is made up for the course.

## Run it

In a terminal in the exercise folder, `week-01/day-02/exercise-02-keep-the-total-true`:

```sh
sh ../answers/exercise-02-keep-the-total-true/commands.sh
```

It works in any clone. It copies the supplied start into a temporary folder, puts this answer over it, runs
the commands the steps give (`./mvnw -q compile`, `java -cp target/classes Main`, `./mvnw test`), and ends
with the check's `Done:` line. Your own folder is not touched.

Last passed: 2026-12-14, on the course team's Linux machine (OpenJDK 21.0.13, Maven 3.9.12 through the
wrapper), and on 2026-12-18 on the Google Cloud Workstation where the learners work (Temurin 25.0.5, Maven
3.9.12 through the wrapper), from a fresh clone of the branch. There a learner's path through every step,
using the README's "Stuck?" code and writing the balance and refund itself, gave the README's counts in
order: `Not yet: 10 left.` at the start, 7 after step 1, 13 compiler errors at step 2, 5 after it, `Main`
stopping with `unknown filing status: X` at step 3, 4 after it, `Tests run: 1` and `BUILD SUCCESS` after
each move in step 4, 1 after step 5, `Tests run: 2` after step 6, and `Done:` at step 7. `reset.py` put
the folder back (`Not yet: 10 left.`), `commands.sh` ended with `Done:`, and two wrong answers gave the
lines in the table below (half-up rounding; `lineCount` left package-private). Run `java Check.java` once
on a workstation before the day anyway, so Maven is downloaded.

## What the starting files do

- `TaxReturn`'s five fields have no access modifier, so any class in the project can write them.
- `SampleReturns.syn0042()` adds the wages with `addIncomeLine`, then writes the interest line straight into
  the array (lines 11 and 12). The stored total stays at 52400.00; the lines add up to 52718.75.
- `ReturnReport.report` (61 lines) adds up the lines itself, so the report prints the true total, 52718.75,
  while `Main` prints the stored one, 52400.00. It also holds the deduction, balance, refund and penalty rules.

Step 1's answers: stored total 52400.00; income total in the report 52718.75; the line left out: `interest`
(52718.75 minus 52400.00 is 318.75, the interest line).

## The compiler errors when the fields are private (step 2)

With all five fields `private` and nothing else changed, `./mvnw -q compile` gives 13 errors:

| File | Line, column | Field |
|---|---|---|
| `Main.java` | 9,61 and 15,62 | `filerId` |
| `Main.java` | 9,84 and 15,86 | `incomeTotal` |
| `ReturnReport.java` | 18,48 | `filerId` |
| `ReturnReport.java` | 19,57; 29,49; 33,96 | `filingStatus` |
| `ReturnReport.java` | 23,38 | `lineCount` |
| `ReturnReport.java` | 24,42 | `incomeLines` |
| `SampleReturns.java` | 11,18 | `incomeLines` |
| `SampleReturns.java` | 11,40 and 12,18 | `lineCount` |

## Each change, its reason, and the line it rests on

| Change | Reason | Reading |
|---|---|---|
| `TaxReturn`'s fields `private`; `filerId` and `filingStatus` also `final` | Only `TaxReturn` can then change the lines and the total, so it can keep them equal | "Keep fields private so the total stays true": "The return's total must always equal the sum of its lines, and if any code can set the total, nothing can promise that." |
| `Main` and `report` call `getFilerId()`, `getFilingStatus()`, `getIncomeTotal()` | The fields are private; the methods were already there | Same section: "allowing access only through operations with well-defined contracts" |
| `SampleReturns.syn0042()` adds the interest with `addIncomeLine` | It is the one method that changes the line and the total together (the trainer's hint) | Same section: "`addIncomeLine` changes it together with the line" |
| `report` prints `getIncomeTotal()` instead of adding up the lines | The stored total is now true, and one class keeps it | Same section |
| `addIncomeLine` checks the amount and the room left before it changes anything | A refused line leaves the return as it was | Same section: "it checks its argument and the room left before changing anything, so a refused line leaves the return as it was" |
| `getIncomeLines()` returns a copy | Returning the array would let a caller change a line behind the total's back. The check does not call it | Same section: "So the method hands out a copy." |
| New `Payments`: `record`, `total` (the start has none; `report` builds one from the `BigDecimal[]`) | The payments are data with their own total | "Split a long routine into collaborating classes": "find the nouns that hold data (a return, its income lines, its payments)" |
| New `BalanceCalculator`: `difference` (signed), `amountOwed` (zero or more), `refund` (zero or more), `penalty`, `fullPeriods` | The three rules move out of `report`; the signed difference has its own name, so no negative amount reaches `penalty` | Same section: "the signed difference gets its own name so that nobody passes a negative amount to `penalty`" |
| `penalty` multiplies the whole amount by the rate and the periods, then rounds once, `HALF_EVEN` | The rule says where to round | "The anchor": "worked out on the whole amount and rounded once, at the end, to the cent by the half-even rule" |
| The outcome line uses `compareTo` on the difference | `0.00` is not `equals` to `BigDecimal.ZERO` | "Hold money in BigDecimal": "The test for zero is `balance.compareTo(BigDecimal.ZERO) == 0`." |
| The deduction stays in `report` | The plan's scope: three rules move; the deduction stays where it is given | The outline's plan |
| `money()` keeps `setScale(2)` with no rounding mode | It turns `0` (from `max(BigDecimal.ZERO)`) into `0.00`, and fails loudly on an amount that is not yet rounded | "Hold money in BigDecimal" |

Step 6, the learner's own test: `src/test/java/BalanceCalculatorTest.java` tests the penalty on 1,234.25 owed
at 45 days late, 24.68, in arrange, act, assert form, compared with `compareTo` ("Lay out each test as arrange,
act, assert"; the fact "the penalty is 24.68 at 45 days late" is from "Pin one behavior with a unit test"). It
was a stretch step until the program owner's ruling at review: "Move two steps back into the core: writing one
JUnit test of your own (afternoon exercise) and String equals (morning exercise). The other stretch steps stay
as they are." The given test pins only the refund case, so the step asks for the penalty on an amount owed.

Finished early, also in the answer (the check never requires it): the constructor refuses a blank filer
id and a status other than `S`, `J` or `H` ("Refuse an invalid object in the constructor").

`placement.txt`: `balance: BalanceCalculator.amountOwed`, `refund: BalanceCalculator.refund`,
`penalty: BalanceCalculator.penalty`. The starting project has no `Payments` class and `report` gets a
`BigDecimal[]`: adding `Payments` is this answer's decision, not the reading's sketch pasted in.

## The later payment, now a debrief question (2026-12-18)

Step 5 used to ask, as a checked `yes` or `no` in `placement.txt`, whether a payment that arrives after the
balance rule's object is made is counted. That asks about an object's state over time, which the day has not
taught, so it is now question 4 of "Afterwards, together", and the check no longer reads it. The answer, to
show with the two splits side by side: `BalanceCalculator` reads the `Payments` total on each call, so a payment
recorded later is counted; `other-split/`'s `Balance` works out its difference when it is made, so it is not.
Neither is wrong; the point is that the choice decides it. The deck's notes for exercise 2 still mention the
yes or no answer and need the same change.

## What else the check accepts

- Any number of classes, any names, and any placement outside `ReturnReport`, `SampleReturns` and `Main`:
  `TaxReturn` may hold a rule. `other-split/` here is a second right answer: a `Balance` object made from the
  tax and the payments (`owed`, `refund`, `sign`) and a static `LatePenalty.of`, with a `switch` in its
  `periods` method, and its own test, `other-split/src/test/java/LatePenaltyTest.java`, which calls
  `LatePenalty.of`. It passed.
- Any imports, including an unused `java.math.RoundingMode`, and a `switch` anywhere: the check reads the source
  text only to find a call from `ReturnReport` to each placed method, leaving comments and strings out.
- Numbers in `numbers.txt` with commas (`52,400.00`), and `Interest` in any capitals.
- `Class.method()` with the brackets in `placement.txt`; a method with any parameters and return type,
  `static` or called on an object (the check looks for a declared method of that name, called from `ReturnReport`). All-static
  `BalanceCalculator` methods passed, as did `other-split/`'s object `Balance` with a static `LatePenalty.of`.
- The learner's own test in any class and file under `src/test/java`, the given `ReturnReportTest` included,
  with any name; more than one; any assertion whose name starts `assert`; a test that passes beside
  one that is skipped. The penalty method called as `calculator.penalty(...)` or `LatePenalty.of(...)`.

## Each requirement and the clause that checks it

| What the README asks | Clause in `Check.java` |
|---|---|
| Step 1: the stored total, the report's total, the line left out (`wages` or `interest`) | `checkNumbers`: blank, not a number or a word off the list, and wrong each get their own line; compared by value |
| Step 2: the fields of `TaxReturn` private | `checkTaxReturn`: reflection; a `static final` constant is allowed |
| Step 2: the stored total equals the lines | `checkTaxReturn`: `SampleReturns.syn0042().getIncomeTotal()` is 52718.75; a new return's total is the sum of its lines |
| Step 3: the constructor refuses an invalid return | `checkRefusals`: `TaxReturn(null, "S")`, `("", "S")`, `("   ", "J")`, `("SYN-0042", "X")`, `("SYN-0042", null)` and `("SYN-0042", "s")` must each throw `IllegalArgumentException`; another exception, or a return made, gets its own line |
| Each return keeps its own data | `checkTaxReturn`: two returns, lines added to each, two totals |
| Step 4: `report` returns the same text | `checkReports`: ten returns, line by line, the first differing line named |
| Step 4: the given refund test still passes | `checkTests`: `./mvnw test` exits 0, skipped tests are not counted as passed, and the given test's own result in the Surefire report ran with no failure or error |
| Step 5: each rule in a class outside the report routine | `checkPlacement`: `Class.method`, the class built, a method (not a field) declared, three different methods, each called from `ReturnReport`, the class not a given one |
| Step 6: a test of the learner's own ran and passed | `checkOwnTest`: every Surefire report under `target/surefire-reports`; a test case other than the given one, with no `skipped`, `failure` or `error`. None at all, one only skipped (`@Disabled`), and one failed each get their own line |
| Step 6: it calls the penalty method and checks the amount | `checkOwnTest`: the source file of a passing test class of the learner's own, comments and strings left out, holds a call to the method `placement.txt` names for the penalty and a call whose name starts `assert` |
| The wrapper is there | `main`: names a missing `mvnw` or `.mvn/wrapper/maven-wrapper.properties` before it builds |

The check deletes `target/` before it builds, so it reads only what this build makes.

The ten returns (two shown in `Main`, eight not): `SYN-0042` at 45, 75, 0, 29, 30 and 400 days late;
`SYN-0043`, a refund, at 60; `SYN-0051`, 1,234.75 owed, at 40 (2 percent is 24.6950: half-even 24.70,
half-down 24.69); `SYN-0052`, payments equal to the tax, at 90; `SYN-0053`, no payments, at 61. The expected
text is what the given routine returned for each, read from the starting files.

## The answer set (2026-12-14, each run from a fresh copy; rerun after the cold read)

Rows marked † were run again from a fresh copy of the exercise's last commit (`git archive`) after step 6, the
learner's own test, joined the core; the other rows are as before.

| Case | What the check printed |
|---|---|
| The start † | `Not yet: 10 left.`: three `numbers.txt` lines, the five fields not private, the constructor making the six invalid returns, `syn0042()`'s stale total, three `placement.txt` lines, and "src/test/java: ./mvnw test ran no test of your own beside the given one ... (step 6)." |
| The answer † | `Done:` ... `all 10 returns, and 2 test(s) passed, the given refund test among them.` |
| After `reset.py` | `Not yet: 10 left.` again (rerun 2026-12-18) |
| Fields private, nothing else changed | `Not yet: the project does not build.` and the 13 errors above |
| Penalty rounded half-down | 1 left: `SYN-0051 ... line 11: ... "Penalty: 24.70", yours returns "Penalty: 24.69"` |
| Penalty rounded half-up † | 4 left: `SYN-0042` at 45, 30 and 400 days (24.69, 24.69, 320.91), and the answer's own 45-day test: "1 of 2 test(s) failed: BalanceCalculatorTest.penalty_isOnePeriod_at45DaysLate ... (step 6: fix the test, or the rule it tests, step 4)." |
| Penalty rounded half-down † | 1 left, as above; the 45-day test passes (24.6850 half-down is 24.68) |
| Each period rounded on its own | 2 left: 49.36 at 75 days, 320.84 at 400 days |
| At least one period charged † | 2 left: `Full periods late: 1` at 0 and 29 days; the 45-day test passes |
| Periods rounded up † | 7 left: a wrong period count on six returns, and the 45-day test (49.37) |
| Penalty on the signed difference (a refund charged) | 2 left: `SYN-0043 ... "Penalty: -10.00"`, and the given refund test fails |
| `refund` without `max(ZERO)` (a negative refund) | 8 left: `"Refund: -1234.25"` on every return that owes |
| Penalty in `double` | 4 left: as half-up (24.685 in `double` is 24.685000000000002) |
| Static lines, count and total (shared by every return) | 12 left: the two-returns line (`105.35 and 105.35, not 100.35 and 5.00`), the stale total, and every report |
| The outcome decided with `equals(BigDecimal.ZERO)` | 1 left: `SYN-0052 ... "Outcome: nothing owed", yours returns "Outcome: refund due"` |
| A zero printed without `money()` | 8 left: `"Refund: 0.00", yours returns "Refund: 0"` |
| Fields private, but a new method writes the interest line without the total | 1 left: `SampleReturns.syn0042(): its stored total is not the sum of its two lines (step 2).` |
| One field left package-private | 1 left: `these fields are not private: lineCount` |
| `placement.txt` names `ReturnReport.report` | 1 left: `ReturnReport is a given class. Move the penalty rule out ...` |
| `placement.txt` class misspelt | 1 left: `no class Balancecalculator was built from src/main/java` |
| `placement.txt` not `Class.method` | 1 left: `"the calculator" is not Class.method` |
| `numbers.txt`: the two totals swapped | 1 left: `52718.75 is not what the starting program printed` |
| `numbers.txt`: `wages` | 1 left: `subtract the stored total from the report's total. Which line ... has that amount?` |
| `numbers.txt`: `salary` | 1 left: `"salary" is not one of wages, interest` |
| `numbers.txt`: `about 52k` | 1 left: `"about 52k" is not a number` |
| `numbers.txt`: `52,400.00` (right) | `Done:` |
| The given test deleted | 1 left: `./mvnw test did not run the given test refundCase_printsRefundAndNoPenalty` |
| The learner's own test expects 24.69 (fails) † | 1 left: `1 of 2 test(s) failed: BalanceCalculatorTest.penalty_isOnePeriod_at45DaysLate:18 penalty 24.68 ==> expected: <0> but was: <1> (step 6: fix the test, or the rule it tests, step 4).` |
| No test of the learner's own (`BalanceCalculatorTest.java` deleted) † | 1 left: `src/test/java: ./mvnw test ran no test of your own beside the given one. Write one that calls the method placement.txt names for the penalty and checks the amount it gives (step 6).` |
| The learner's own test marked `@Disabled` † | 1 left: `./mvnw test skipped your test BalanceCalculatorTest.penalty_isOnePeriod_at45DaysLate, so it did not run. Take away what stops it, such as @Disabled (step 6).` |
| The learner's own test asserts a number it made itself, with no call to the penalty † | 1 left: `Your test class BalanceCalculatorTest passed, but it does not both call BalanceCalculator.penalty, where placement.txt puts the penalty, and check the amount with an assert, such as assertEquals (step 6).` |
| The learner's own test calls the penalty and prints it, with no assert † | 1 left: the same line |
| The learner's own test in `ReturnReportTest`, beside the given one (right) † | `Done:` ... `2 test(s) passed` |
| `placement.txt`'s penalty line blank, the own test passing † | 2 left: `placement.txt, "penalty": type Class.method ...`, and `Your test passed, and waits for placement.txt to name the penalty's Class.method ... (step 5).` |
| `mvnw` deleted | `Not yet: the Maven wrapper is missing ... git restore mvnw .mvn` |
| An unused `import java.math.RoundingMode` (right) | `Done:` |
| A `switch` inside the penalty's period count (right) | `Done:` |
| `other-split/`, with its `LatePenaltyTest` (right) † | `Done:` ... `2 test(s) passed` |
| The core only, no stretch (right) | `Done:` ... `1 test(s) passed` (before step 6 joined the core; the core now has two tests) |
| Every `BalanceCalculator` method `static`, called on the class (right) | `Done:` |

**Known limit of step 6.** The check does not run the learner's test against a wrong penalty rule, so it cannot
tell a test that would catch a wrong rule from one that asserts only what the rule happens to give: the rule
sits in a class and method the learner chose, and swapping in a wrong one there is not cheap to do from the
check. It reads the test's source for a call to the penalty method and an `assert...` call, and Surefire's
reports for its result. The README names the 45-day case, but the check does not read the test's values: a test
with both that asserts, say, a 29-day penalty of 0.00 passes. The answer's 45-day test does
fail against half-up rounding and periods rounded up (above). The debrief can ask what each learner's test
would catch.

**Known limit.** The check finds a call from `ReturnReport` to each method `placement.txt` names, by its name; it
does not prove the method holds the rule. Three different `TaxReturn` getters, each called from `report`, would
pass with the rules still worked out inside `report`. An outside review of 2026-12-14 passed the earlier check with
one field named three times; that now fails. The debrief's side-by-side splits catch the rest.

## Not done here

- The asd-ste100 linter (`ste-lint.py`) is not installed on this machine, so the learner texts are not
  linted.
