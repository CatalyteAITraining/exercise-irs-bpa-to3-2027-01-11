# Exercise 1, A new tax rule, test first, behind TaxRule: the answer's decisions

For the trainer, and for a learner after trying. The quotes are from the day's reading (day 3) and day 2's,
by section, with the line of each curated file. Every name, amount, rate and rule is made up for the course.

## Run it

In a terminal in the exercise folder, `week-01/day-03/exercise-01-a-new-rule-test-first`:

```sh
sh ../answers/exercise-01-a-new-rule-test-first/commands.sh
sh ../answers/exercise-01-a-new-rule-test-first/commands.sh stretch
```

It works in any clone. It copies the supplied start into a temporary folder, puts this answer over it (with
`stretch`, also `stretch/`), runs the commands the steps give (`./mvnw test`, `./mvnw -q compile`,
`java -cp target/classes returns.RuleReport`), and ends with the check's `Done:` line. Your own folder is not
touched. The check takes about 10 seconds: it runs Maven six times (one build, one `./mvnw test`, then your
test against four other versions of the class).

Last passed: 2026-12-14, on the course team's Linux machine (OpenJDK 21.0.13, Maven 3.9.12 through the
wrapper), outside a workstation, from a fresh clone tagged `start` and from a clone whose `start` tag is the
commit before this exercise. **Trainer gap:** the run on the Google Cloud Workstation, where the learners work,
has not been done. Run `java Check.java` once there before the day.

## The start

- `TaxReturn` and `TaxRule` are the reading's (§ "The anchor: return R-1001 and its rules", lines 31 to 80;
  § "5. Write a contract as an interface", lines 252 to 263), with a Javadoc line added. The returns and the
  rules are this exercise's own, not R-1001's.
- `StatusAllowance` (S 8400.00, J 16800.00, H 12600.00) has the form of the reading's `StandardDeduction`, with
  other amounts. `LowIncomeCredit` (2 percent of total income below 21500.00, half-even) has the form of the
  reading's `FlatCredit`, with an amount worked from the income, so the stretch's abstract class has two rules
  that share steps.
- `RuleReport.report` names the two given rules by their own classes and ignores its `rules` parameter: the
  "branch per rule" form that § "6. Call every rule through one type" (line 316) replaces. Its Javadoc states
  what it is meant to do.
- `SYN-3101`: status S, income 64880.00, tax 9412.00, payments 3900.00, so 5512.00 due and a surcharge of 82.68.
  `SYN-3102`: status H, income 19700.00, tax 1210.00, payments 1300.00, so -90.00 (an overpayment): the credit
  applies (394.00) and the surcharge does not.
- The new rule is not one of the reading's sketches (standard deduction, flat credit, late-filing flag, filing
  threshold, late penalty). It has one edge, 5000.00, on the side "or more", so a `>` written for `>=` is the
  boundary fault that § 2 names.

## Each change, its reason, and the line it rests on

| Step | Change | Reason | Reading |
|---|---|---|---|
| 1 | `LargeBalanceSurchargeTest` with `returnOwing` and one test: no surcharge at 4999.99 | The first item of the test list; the build fails because the class does not exist | Day 3 § 1, line 90: "Turn exactly one item on the list into an actual, concrete, runnable test"; line 126: "this course counts that as the first red" |
| 1 | `returnOwing` sets tax assessed to the balance and payments to 0.00 | `balanceDue()` is `taxAssessed.subtract(paymentsMade)` | The start's `TaxReturn` |
| 2 | `LargeBalanceSurcharge implements TaxRule`, `amountFor` gives 0.00, no `appliesTo` | The smallest class that builds; the interface's default `appliesTo` gives `true`, so the test fails | Day 3 § 1, line 126: "Add a method that returns `false`, and the first test fails, showing it can catch a wrong answer"; § 5, line 268: "`appliesTo` is a default method" |
| 3 | `appliesTo` returns `balanceDue().compareTo(THRESHOLD) >= 0` | The rule applies at 5000.00 "or more" | Day 3 § 2, line 163: `return totalIncome.compareTo(THRESHOLD) >= 0;`; § 5, line 311: "The methods are `public` because the interface's are" |
| 4 | Step 1's test becomes one `@ParameterizedTest` with a `@CsvSource` row for each `appliesTo` item of the learner's own test list (0.00, 4999.99, 5000.00, 5000.01): passes at once after step 3, and pins the edge | The learner chooses the inputs by partition and edge and writes why in the list (2026-12-16 learning-practices review: a choose-and-justify step, and parameterized tests practiced in Week 1 for Week 5) | Day 3 § 2, line 147: "A boundary value is an input at a partition's edge"; § 3, lines 177 to 200 |
| 5 | Amount 75.00 at 5000.00, by `compareTo` (red) | The list's last item | Day 3 § 2, line 168: "The 9,250.00 row catches a `>` written for `>=`"; day 2 "Lay out each test as arrange, act, assert", lines 510 and 514: "`0.00` is not `equals` to `0`" | Day 3 § 2, line 147: "A boundary value is an input at a partition's edge"; line 168: "The 9,250.00 row catches a `>` written for `>=`"; day 2 "Lay out each test as arrange, act, assert", lines 510 and 514: "`0.00` is not `equals` to `0`" |
| 6 | `amountFor` returns `balanceDue().multiply(RATE).setScale(2, RoundingMode.HALF_EVEN)`, `RATE` 0.015 | The rule's rate and rounding | Day 2 "Hold money in BigDecimal", line 171: `raw.setScale(2, RoundingMode.HALF_EVEN)`; line 162: build amounts from a String |
| 7 | `rules()` adds `new LargeBalanceSurcharge()`; `report` is one loop over `rules` | The rule joins the given two through the `TaxRule` type, and the loop names no rule | Day 3 § 6, lines 337 to 343 (the loop) and line 348: "A fourth rule is one class and one array entry; the loop doesn't change." |

The answer keeps the given `text += ...` form in `report`, so the diff from the start shows only the loop.

Finished early, in `stretch/` (the check never requires it): the amount test as a second
`@ParameterizedTest` too, and `PercentRule`, an abstract
class with a `final` `amountFor` and abstract `baseFor` and `rate`, which `LowIncomeCredit` and
`LargeBalanceSurcharge` extend (day 3 § 7, lines 363 to 383). Both stretch steps passed together: `Done:` with
8 tests of the learner's own.

## Each requirement and the clause that checks it

| What the README asks | Clause in `Check.java` |
|---|---|
| The test file `src/test/java/returns/LargeBalanceSurchargeTest.java` (step 1) | `main`: the file is there |
| `LargeBalanceSurcharge` implements `TaxRule`, with a public constructor that takes nothing (step 2) | `checkRule`: loaded from `target/classes`; `TaxRule.isAssignableFrom`; `getConstructor()` |
| Applies at 5000.00 or more, not below (step 3) | `checkRule`: `appliesTo` on eleven balances due from -90.00 to 80000.00, through the interface's method; the first wrong one is named, and a thrown exception is its own line |
| 1.5 percent of the balance due, rounded to the cent half-even (step 6) | `checkRule`: `amountFor` on the seven balances that apply (5000.00, 5000.01, 5001.00, 5003.00, 5512.00, 12345.67, 80000.00), compared with `compareTo`. Two of them part the rounding rules: 5001.00 (75.015) is 75.02 half-even and half-up, 75.01 half-down; 5003.00 (75.045) is 75.04 half-even and half-down, 75.05 half-up. So only half-even gives both, and `HALF_UP` fails at 5003.00, `HALF_DOWN` and `DOWN` at 5001.00. 5000.01 (75.00015) finds a missing rounding, and `UP` or `CEILING` (75.01) |
| The learner's tests run, none skipped, and pass (steps 1 to 6) | `checkTests`: the Surefire report of `returns.LargeBalanceSurchargeTest`; no report or no test case, a skipped case, and a failed case each get their own line |
| `./mvnw test` ends in `BUILD SUCCESS` (the Done when text; steps 3 and 6 show it) | `checkTests`: Maven's exit code is 0; a red run that neither report explains (a test in another class) gets its own line, and the wrong versions are not tried |
| The tests compare amounts with `compareTo` (step 5) | `checkMutants`: the learner's tests, run in a copy of the folder against a right class whose amounts carry four places (75.0000), must all pass. The copy holds only `TaxReturn`, `TaxRule`, the learner's `LargeBalanceSurchargeTest` and the check's class, so the learner's other classes need not build against it; where the learner's class extends a class of package `returns` (the stretch's `PercentRule`), the check's class extends an empty abstract stand-in of that name, so `PercentRule surcharge = new LargeBalanceSurcharge()` still builds |
| The tests catch a `>` at 5000.00, a rule with no lower side, and a wrong amount at the edge (steps 1, 4 and 5) | `checkMutants`: three wrong classes put in place of the learner's, one copy each; each must make a test fail an assertion (Surefire's `failure`). A test that stops with another exception (Surefire's `error`) does not count, and gets its own line naming the exception |
| The tests use only the constructor, `appliesTo` and `amountFor` (the Done when table) | `checkMutants`: a copy whose tests do not build gets its own line |
| The given `LowIncomeCreditTest` still runs its 3 tests and passes | `checkTests` |
| `rules()` holds the two given rules and the new one at the end of the array (step 7) | `checkRules`: the class names of what it returns, in the order `StatusAllowance`, `LowIncomeCredit`, `LargeBalanceSurcharge` |
| `report` gives one line for each rule in the array it is given, through `TaxRule` (step 7) | `checkReport`: three rules the check makes with `java.lang.reflect.Proxy` (one applies with 12.34, one does not apply and stops with an `IllegalStateException` if its `amountFor` is called, one applies with 56.78), given as an array of three and an empty array; lines compared in order after trimming, blank lines left out, so a report that visits the rules in reverse gives 56.78 first. A call to the second rule's `amountFor` gets its own line |

The check deletes `target/` before it builds, so it reads only what this build makes.

## What else the check accepts

- Any test names, any helper, and the tests in one method or several (run: one method with three asserts,
  `assertEquals(false, ...)` and `assertTrue(... compareTo(...) == 0)`: `Done:`).
- `assertEquals(new BigDecimal("75.00"), surcharge)` passes the learner's own run, as both carry two places, but
  not the check's: the right class with four places makes it fail, and the step asks for `compareTo`.
- Any form of the comparison (`!= -1`, `>= 0`), and `report` built with a `StringBuilder`, an index loop and
  `System.lineSeparator()` (run: `Done:`).
- A trailing new line or none after the last line of `report`.
- The stretch: `LargeBalanceSurcharge` extending an abstract class, and parameterized tests (run: `Done:`), with
  the rule held as its superclass, `PercentRule surcharge = new LargeBalanceSurcharge()`, in the test and in
  `rules()` (run: `Done:`).

What the check refuses that a learner might count as right: a test that reads a constant of the class
(`LargeBalanceSurcharge.THRESHOLD`), as the check's own versions have none. The Done when table says to use only
the constructor, `appliesTo` and `amountFor`. And `rules()` in another order: step 7 says to add the surcharge at
the end of the array, and the report lists the rules in the array's order.

## The answer set (2026-12-14, each run from a fresh copy; all rerun after the outside review's fixes, with the lines below)

Each wrong case starts from the answer with one change, except the start and the stretch-only case, which start
from the supplied folder.

| Case | What the check printed |
|---|---|
| The start | `Not yet: 4 left.`: the test file not there (step 1), no class `LargeBalanceSurcharge` (step 2), `rules()` without it (step 7), and `report ... returned 8400.00 \| does not apply; it should return 12.34 \| does not apply \| 56.78` (step 7) |
| After step 1 (the test, no class) | `Not yet: 4 left.`, after `[ERROR] src/test/java/returns/LargeBalanceSurchargeTest.java:[19,25] cannot find symbol`: no class (step 2), "the tests do not build ... step 1's red", and the two step 7 lines |
| After step 3 (no amount, one test) | `Not yet: 5 left.`: `amountFor ... 5000.00 it gives 0.00`, two wrong versions not caught (`>` at 5000.00; the part above 5000.00), and the two step 7 lines |
| The answer (rerun 2026-12-16 after the parameterized test became core) | `Done: LargeBalanceSurcharge gives the rule's answer on 11 balances due, your 5 test(s) pass on it and catch each of 3 wrong versions of the rule, and RuleReport applies all three rules through one TaxRule array.` |
| The answer with both stretch steps | `Done:` ... `your 8 test(s) pass on it` ... |
| After `reset.py`, from a clone tagged `start`, and from one tagged before this exercise | `Not yet: 4 left.` |
| Run from the course folder, not the exercise folder | `Not yet: run this check in the exercise folder, week-01/day-03/exercise-01-a-new-rule-test-first, ...` |
| Rule wrong at its edge (`>`), the answer's tests | 2 left: `appliesTo: for a balance due of 5000.00 it gives false; ... should give true (step 3).` and `this test of yours failed: surchargeApplies_atExactly5000` |
| Rule wrong at its edge (`>`), and its test moved to 5000.01 to agree | 2 left: the `appliesTo` line, and `Your tests still pass when the surcharge does not apply at exactly 5000.00 (> written for >=). Add a test that it applies to a balance due of 5000.00 (step 4).` |
| A class that does not implement `TaxRule` (same methods, left out of the array) | 2 left: `LargeBalanceSurcharge does not implement TaxRule ... (step 2).` and `rules() does not hold a LargeBalanceSurcharge yet` |
| The rule applied outside the array (`rules()` as given; `report` loops, then calls the surcharge by its class) | 2 left: `rules() does not hold a LargeBalanceSurcharge yet`, and `report ... returned 12.34 \| does not apply \| 56.78 \| 82.68` |
| One test `@Disabled` | 1 left: `./mvnw test skipped this test of yours, so it did not run: surchargeApplies_atExactly5000. Take away what stops it, such as @Disabled (step 1).` |
| The test class `@Disabled` | 1 left: `skipped these tests of yours, so they did not run: ...` (all three named) |
| No `@Test` on the methods | 1 left: `./mvnw test ran no test of LargeBalanceSurchargeTest. Mark each test method @Test ... (step 1).` |
| Tests that assert nothing (they call the methods and print) | 3 left: each of the three wrong versions not caught |
| Only the test below the edge | 2 left: the `>` version and the part-above-5000.00 version not caught |
| A test that fails (75.01 expected) | 1 left: `this test of yours failed: surchargeIs75_atExactly5000` |
| `assertEquals` on two BigDecimals | 1 left: `Your tests fail on a right version of the rule that gives 75.0000 where yours gives 75.00. Compare amounts with compareTo ... (step 5).` |
| Rounded half-up | 1 left: `amountFor: for a balance due of 5003.00 it gives 75.05; 1.5 percent of 5003.00 is 75.045, which is 75.04 rounded to the cent by the half-even rule (step 6).` |
| Rounded half-down | 1 left: `amountFor: for a balance due of 5001.00 it gives 75.01; 1.5 percent of 5001.00 is 75.015, which is 75.02 rounded to the cent by the half-even rule (step 6).` |
| Rounded down (`RoundingMode.DOWN`) | 1 left: the same line for 5001.00 |
| Not rounded | 1 left: `for a balance due of 5000.01 it gives 75.00015; ... 75.00 rounded ...` |
| Rate 0.15 for 0.015 | 2 left: `for a balance due of 5000.00 it gives 750.00 ...` and the learner's amount test failed |
| A test that reads `LargeBalanceSurcharge.THRESHOLD` | 1 left: `The check could not run your test against another version of LargeBalanceSurcharge ... Use only those three (step 1).` |
| `report` that leaves out "does not apply" | 1 left: `report ... returned 12.34 \| 56.78` |
| `report` that loops from the last rule to the first | 1 left: `report does not apply the rules it is given, in their order. ... it returned 56.78 \| does not apply \| 12.34; it should return 12.34 \| does not apply \| 56.78 ...` |
| `report` that calls `amountFor` before `appliesTo` | 1 left: `RuleReport.report called amountFor on a rule whose appliesTo gave false. Call amountFor only when appliesTo gives true, and add "does not apply" otherwise (step 7).` |
| `rules()` in reverse (the surcharge, the credit, the allowance) | 1 left: `RuleReport.rules() should hold StatusAllowance, LowIncomeCredit, then LargeBalanceSurcharge, in that order, one of each, ...; it holds LargeBalanceSurcharge, LowIncomeCredit, StatusAllowance. Add new LargeBalanceSurcharge() at the end of the given array (step 7).` |
| The surcharge first in `rules()` | 1 left: the same line, `it holds LargeBalanceSurcharge, StatusAllowance, LowIncomeCredit` |
| A second test class whose test fails (`./mvnw test` red, both named reports green) | 1 left: `./mvnw test did not end with BUILD SUCCESS, though LargeBalanceSurchargeTest and the given LowIncomeCreditTest passed. The [ERROR] lines above name what failed, such as a test in another class. Fix it or take that class away (step 6).` |
| The edge test throws `IllegalStateException` in place of `assertTrue` | 1 left: `Your tests do not catch the surcharge that does not apply at exactly 5000.00 (> written for >=) with an assertion: surchargeApplies_atExactly5000 (java.lang.IllegalStateException) stopped with an error, which is not a failed assert. Add a test that it applies to a balance due of 5000.00 (step 4).` |
| Every test `@Disabled` | 1 left: `./mvnw test skipped these tests of yours, so they did not run: ...` (all three named) |
| An empty answer: a test class with no methods, and a class whose `amountFor` returns `null` | 5 left: `appliesTo: for a balance due of -90.00 it gives true ...`, `amountFor: for a balance due of 5000.00 it gives null ...`, `./mvnw test ran no test of LargeBalanceSurchargeTest ...`, and the two step 7 lines |
| The given `LowIncomeCreditTest` with one test `@Disabled` | 1 left: `the given LowIncomeCreditTest should run its 3 tests and pass, as it was given. Get it back with: git restore ...` |
| Stretch only (`PercentRule`, both rules on it, the parameterized tests; `RuleReport` as given) | 2 left: `rules() does not hold a LargeBalanceSurcharge yet`, and `report ... returned 8400.00 \| does not apply` |
| One test method with three asserts, its own returns | `Done:` ... `your 1 test(s)` ... |
| `!= -1`, `report` with a `StringBuilder` and an index loop | `Done:` |
| Both stretch steps, with `PercentRule surcharge = new LargeBalanceSurcharge()` in a test and in `rules()` | `Done:` ... `your 8 test(s) pass on it` ... (before the fix: `The check could not run your test against another version of LargeBalanceSurcharge ...`) |

Not yet run where the exercise is taught: at least two of these wrong answers on a workstation (step 6 of the
exercise SOP), with the trainer gap above.

## Stretch steps 3 and 4 (added 2026-12-17, not checked)

- 3: `@ParameterizedTest` with `@ValueSource(strings = {"0.00", "4999.99"})` and an `assertFalse`. One
  table with both answers (`@CsvSource`) shows the edge in one place; `@ValueSource` reads better when every
  row has the same answer. Either is fine if the learner can say why.
- 4: no single answer. Look for a rule that excludes another (for example, one credit or another, never
  both) and for `appliesTo` reading something the other rule also reads.
