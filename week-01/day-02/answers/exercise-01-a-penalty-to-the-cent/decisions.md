# Exercise 1: A penalty to the cent, in a class: the answer

The answer is two files: `prediction.txt` and `src/main/java/TaxReturn.java`. `commands.sh` puts them over the supplied start in a temporary folder and runs the check; its last line is `Done:`. Each quote below is from the day's reading (day 2), with its section.

## Each change, and why

| Change | Reason, in plain words | The reading's line |
|---|---|---|
| `prediction.txt`, `wrong: 1 3 4` | The old program prints `-5.0` for case 1, a refund, and `24.69` for cases 3 and 4. The rule gives 0.00, 24.68 and 24.68. Cases 2 (`0.0`) and 5 (`49.37`) have the rule's amounts. | "a refund carries no penalty" (§ The anchor); "24.6850, which rounds to 24.68" (§ The anchor) |
| `prediction.txt`, `predicted: 1 4` | Any prediction is right: it is written before the run. This one is an example. | none: the step asks for a prediction |
| `incomeLines`, `lineCount` | Each return has its own array of 20 and its own count. The README leaves this choice to the learner (an array with a count, or a running total); the answer takes the reading's array. | "the field's `new BigDecimal[20]` runs once for each return, so each has its own array" (§ Give each object its own data) |
| `statusCode`, `tax`, `payments` | The check fills them after `new TaxReturn()`, as the reading sets `first.filerId`. | "TaxReturn first = new TaxReturn(); first.filerId = ..." (§ Give each object its own data) |
| `addIncomeLine`, `incomeTotal` | The reading's two sketches. The total adds only the filled slots, from zero. | the sketch in § Write methods that take and return values |
| `hasStatus(String code)` | `statusCode.equals(code)`: true when the two texts hold the same characters. The check makes both texts at run time, so `==`, which compares the two objects, gives `false` for `J` and `J`. Moved from a stretch step into the core by the program owner's ruling at review: "Move two steps back into the core: writing one JUnit test of your own (afternoon exercise) and String equals (morning exercise)." | "`==` compares references: do two variables point at the same object? `equals` compares content: do two objects hold the same characters?" (§ Compare text with equals) |
| `deduction()` | A switch expression on the code, with a `default` that throws for an unknown code. It works on text made at run time, as a line read from a file gives it, because a switch on a String compares content. The README gives the `default` line whole and says nothing reads `deduction()` yet: the tax arrives already worked out. | "For a String code, this training's reading is to end with a `default` that refuses an unknown code." (§ Choose a value with a switch expression) |
| `amountOwed()`, `refund()` | One of the two is the difference, the other 0.00; neither is negative. Compared with `compareTo`. | "The test for zero is `balance.compareTo(BigDecimal.ZERO) == 0`." (§ Hold money in BigDecimal) |
| `penalty(int daysLate)` | Full periods by integer division; the README gives `BigDecimal.valueOf(periods)` whole, as the reading never shows an `int` turned into a `BigDecimal`; the charge on the whole amount owed in `BigDecimal`; one `setScale(2, RoundingMode.HALF_EVEN)` at the end. A refund's amount owed is 0.00, so its penalty is 0.00. | "Here integer division is what the penalty rule wants: full periods." (§ Predict what Java's number types do); the penalty rule (§ The anchor) |

## What else the check accepts

Step 2 still follows the reading's sketches closely for the three fields the check fills and the two line methods. One decision is left to the learner, how to keep the lines; the rest stays, because the reading teaches these parts and the hour's new work is the money rule.

- Any prediction after `predicted:`: numbers from 1 to 5, or `none`, with spaces or commas.
- Other names for the lines and the count, or a running total in place of the array: the check reads only the three fields it fills and the six methods.
- Any access on the fields and methods (plain, `public`, `private`): the check reads them by reflection, and the README says so; an extra constructor beside a no-argument one; `addIncomeLine(String)` from the stretch.
- `hasStatus` written with `code.equals(statusCode)`, `equalsIgnoreCase`, or any other comparison of content; `boolean` or `Boolean` as its return type.
- Negative days late: never passed, so `penalty` may refuse them or not. The README says so.
- An `if` chain with `equals` in place of the switch.
- Zero of any scale (`BigDecimal.ZERO`, `0.00`), and `max(BigDecimal.ZERO)` for the owed and refund amounts.
- The rate times the periods first, then times the amount; `BigDecimal.valueOf(periods)` or `new BigDecimal(periods)`.
- Amounts compared with `equals` where the result is the same (`if (amountOwed().equals(BigDecimal.ZERO)) return BigDecimal.ZERO;` in `penalty`). The debrief, not the check, takes this up.

## Each requirement, and the clause that checks it

| What the README asks | Clause of `Check.java` |
|---|---|
| Step 1: case numbers after `predicted:` | `readCases(..., "predicted:")`: blank, a value not 1 to 5, otherwise accepted |
| Step 1: the cases the program got wrong after `wrong:` | `readCases(..., "wrong:")`, then compared with `DOUBLE_WRONG` = {1, 3, 4}: an extra case and a case left out each have a line |
| Step 2: fields `String statusCode`, `BigDecimal tax`, `BigDecimal payments`; `new TaxReturn()` | `checkFields`, by reflection: missing or wrong type, `static`, `final`, no constructor with no arguments |
| Step 2: `addIncomeLine`, `incomeTotal`; each return its own lines | `checkLines`: no lines gives 0; 52400.00 and 318.75 give 52718.75; lines of a second return do not show in the first, nor the first's in the second |
| Step 3: `hasStatus(String code)`, true for the same characters, false otherwise | `checkHasStatus`: J and J, S and S give `true`, J and S, H and J give `false`; the return's code and the argument each made by `new String(...)`, so `==` gives `false` for the same characters and fails |
| Step 4: `deduction()` for S, J, H; an unknown code refused | `checkDeduction`: each code as `new String(...)`, so `==` fails; code `X` must throw |
| Step 5: `amountOwed()`, `refund()`, never negative | `checkOwedAndRefund`: all 11 returns, including payments equal to the tax and two refunds |
| Step 6: `penalty(int daysLate)` to the cent | `checkPenalty`: the 5 shown cases, then 1234.25 owed at 0 days (0.00), 1234.75 at 45 (24.70; half-down gives 24.69), 7.25 at 90 (0.44; `double` gives 0.43), 1234.25 at 365 (296.22; per period 296.16), payments equal to the tax at 60 (0.00), a refund of 312.40 at 90 (0.00) |

The check compares every amount with `compareTo`, so scale never decides. It never reads the source text.

## The answer set, with the line each printed

Run on 2026-12-14 from a fresh copy, and again after the cold read's fixes (each case written into the start's `TaxReturn.java` or `prediction.txt`, everything else as the answer has it). After `hasStatus` moved into the core (step 3), the rows marked † were run again from a fresh copy (`git archive`) the same day; the other rows' lines are as before, with their step numbers moved on by one from step 3.

| Case | Line printed |
|---|---|
| The start † | `Not yet: 8 left.`, then: the two blank lines of `prediction.txt`; "add these fields ... String statusCode, BigDecimal tax, BigDecimal payments"; "add the methods void addIncomeLine(BigDecimal amount) and BigDecimal getIncomeTotal() (step 2)"; "add the method boolean hasStatus(String code) (step 3)"; "add the method BigDecimal deduction() (step 4)"; "add the methods BigDecimal amountOwed() and BigDecimal refund() (step 5)"; "add the method BigDecimal penalty(int daysLate) (step 6)" |
| The start's count after each step † | step 1: `Not yet: 6 left.`; step 2: 4; step 3: 3; step 4: 2; step 5: 1; step 6: `Done:`, as the README states |
| The answer † | `Done: your TaxReturn gives the rule's penalty to the cent for all 11 returns, and each return keeps its own lines.` |
| `wrong: 7` | "\"7\" after wrong: is not one of the case numbers 1 to 5 ..." |
| `wrong: 1 2 3 4` | "case 2 is on your line, but the program printed the same amount as the README's table for it (0.0 and 0.00 are the same amount) ..." |
| `wrong: 1 4`; `wrong: none` | "your line leaves out a case whose printed penalty differs from the README's table ..." |
| `predicted: none`, `wrong: 1,3,4`; `predicted: 2 5` | `Done:` |
| Half-up rounding | "penalty(30) for case 3 ... gives 24.69, not 24.68. 24.6850 is a tie, and that rounds it up. The rule rounds half-even. If you worked it in double: ..." |
| Half-down rounding; `RoundingMode.DOWN` | "penalty(45) for a return with 1234.75 owed ... gives 24.69, not 24.70. 24.6950 is a tie, and that rounds it down ..." |
| No rounding | "... gives 24.6850, not 24.68. Round the penalty to the cent" |
| Each period rounded on its own | "penalty(75) for case 5 ... gives 49.36, not 49.37. That rounds each period's charge on its own ..." |
| At least one period charged (days rounded up) | "penalty(29) for case 2 ... gives 24.68, not 0.00. 29 days is no full 30 days ..." |
| Days divided as a decimal (1.5 periods) | "penalty(29) ... gives 23.86, not 0.00. 29 days is no full 30 days ..." |
| A penalty on a refund | "penalty(45) for case 1 ... gives -5.00, not 0.00. Nothing is owed here, and a refund carries no penalty" |
| A negative amount owed † | `Not yet: 2 left.`: "amountOwed() ... gives -250.00, not 0.00: when the payments are more than the tax ..." and the refund-penalty line |
| A negative refund | "refund() for a return with tax 6584.25 and payments 5350.00 gives -1234.25, not 0.00: a refund is never negative ..." |
| `double` arithmetic, then half-even; `double` with `Math.round`; `new BigDecimal(0.02)` | the half-up line of case 3, with "If you worked it in double: a double cannot hold 0.02 exactly ..." |
| A shared array (`static` lines and count) | "Two returns share their lines: lines added to one show in the other's getIncomeTotal() ..." |
| All 20 slots summed | "getIncomeTotal() on a return with no lines stops with NullPointerException ... A slot that holds no line is null ..." |
| `static String statusCode` † | `Not yet: 5 left.`: "statusCode is static, so all returns share one value ...", and four "waits for step 2 to pass" lines |
| A field missing (`paid`) † | `Not yet: 5 left.`: "add these fields ... BigDecimal payments ...", and the four waiting lines |
| The code compared with `==` in `deduction()` † | "deduction() refused the code S, made from text as a line read from a file gives it. Compare text by its content: == compares references (step 4)." |
| `hasStatus` with `statusCode == code` † | `Not yet: 1 left.`: "hasStatus(\"J\") on a return whose code is J gives false, not true. Both codes hold the same characters but are two objects, made from text as a line read from a file gives them: == compares references, equals compares content (step 3)." |
| `hasStatus` that always gives `true` † | "hasStatus(\"S\") on a return whose code is J gives true, not false (step 3)." |
| `hasStatus` misnamed (`hasCode`) † | "add the method boolean hasStatus(String code) (step 3)." |
| `hasStatus` with `code.equalsIgnoreCase(statusCode)` (right) † | `Done:` |
| An unknown code given 0.00 | "deduction() for the unknown code X gives 0.00. Refuse a code the rule does not know ..." |
| `equals` in `penalty` (same result) | `Done:` (accepted, above) |
| `equals` in `refund` (`amountOwed().equals(BigDecimal.ZERO)` fails on 0.00) | "refund() for a return with tax 1900.00 and payments 2150.00 gives 0.00, not 250.00 (step 5)." |
| Does not build | the `[ERROR]` line, then "Not yet: the project does not build ..." |
| No constructor with no arguments † | `Not yet: 6 left.`: "the check makes each return with new TaxReturn() ...", and the waiting lines |
| Every field and method `private` † | `Done:` |
| Four other right answers (max, rate first, `if` with `equals` and a running total with private fields, an extra constructor and `addIncomeLine(String)`) | `Done:` |

The hidden `double` case (7.25 owed at 90 days) is never the first failure of a `double` answer: case 3 stops it first. It stays for an answer that is right at the tie by chance.

## Where it ran

On 2026-12-14: OpenJDK 21.0.13 and Maven 3.9.12 through the exercise's wrapper, outside a workstation. From a fresh clone tagged `start`: `Not yet: 7 left.` on the start, `Done:` with the answer copied over it, `Not yet: 7 left.` after `python3 reset.py exercise-01-a-penalty-to-the-cent`. From a clone made before the day was added, given the day by `git pull`: the same three lines. `commands.sh` ends with `Done:`. Those runs were before step 3 (`hasStatus`) joined the core. After it, the same day, from a fresh copy of the exercise's last commit (`git archive`): `Not yet: 8 left.` on the start, `Done:` with the answer over it, and `commands.sh` ends with `Done:`; the clone tagged `start`, the reset and the `git pull` runs were not repeated.

On 2026-12-18, on the Google Cloud Workstation where the exercise is taught (Temurin 25.0.5), from a fresh clone of the branch: the start printed `Not yet: 8 left.`; the old program printed the five lines with cases 1, 3 and 4 wrong; a learner's path using the README's "Stuck?" code gave 6, 4, 3, 2 and 1 left after steps 1 to 5 and `Done:` after step 6; `commands.sh` ended with `Done:`; `reset.py` put the folder back; and two wrong answers each left one line: half-up rounding the line in the table above, and `==` in `hasStatus` "hasStatus("J") on a return whose code is J gives false, not true. ... == compares references, equals compares content (step 3)." The asd-ste100 linter is not installed on this machine, so test 8's lint is not run.
