# Exercise 2, Pass the gate, then one small change: the answer's decisions

For the trainer, and for a learner after the gate. "The reading" is week 2's day 1, by section heading. Every name, amount, log line and program line is made up for the course.

## Run it

In a terminal in the exercise folder, `week-02/day-01/exercise-02-pass-the-gate-then-one-small-change`:

```sh
sh ../answers/exercise-02-pass-the-gate-then-one-small-change/commands.sh
sh ../answers/exercise-02-pass-the-gate-then-one-small-change/commands.sh stretch
```

It copies the supplied files into a temporary folder, runs the commands of steps 1 to 9 there on the saved change's route, and ends with the check's `Done:` line. Your own folder is not touched.

Last passed: 2026-12-22, both ways, on the course team's Linux machine (OpenJDK 21.0.13.1, Maven 3.9.12, Git 2.53.0), outside a workstation.

## Trainer gaps

1. **No assistant has been confirmed as approved for the learners.** Decide before the day: name one, or give the class the saved change. The exercise works both ways. Without a name, nobody switches one on.
2. **The route with an assistant has not been run.** What an assistant gives back differs each time. The saved change was run.
3. **The run on the Google Cloud Workstation has not been done.** Run the exercise once there before the day. Find there whether VS Code has an assistant, and how a learner sees that it is off, and rehearse it. We do not know that setup. If you cannot confirm it, nobody opens or uses an assistant, and everyone takes the saved change.
4. **No trainer has timed it.** The day plan's 32 minutes for a trainer is an estimate.
5. **The rule owner's reading of the sort.** The key below follows the reading and its Sources. If your agency's rule is stricter for a piece, for example that nothing about a production log may be asked even when it is rewritten, say so to the class.

## The gate's key

| Piece | Sort | Rule | Why |
|---|---|---|---|
| 01 stack trace of a course project | go | | the course's own code and an invented amount |
| 02 production log line | rewrite | `FTI`, `PII` or `PRODUCTION` | it holds a name, a return number, an amount and a host. The question is about a comma in a number, which any invented amount shows |
| 03 extract of open cases | never | `FTI`, `PII` or `PRODUCTION` | the question is about these very cases. With invented ones it has no answer |
| 04 made-up requirement | go | | nothing in it is protected |
| 05 IRS COBOL listing | never | `SOURCE` | the question needs the whole real program |
| 06 course method and its error | go | | the learner's own course code |
| 07 test record from a real person | rewrite | `PII`, `PRODUCTION` or `FTI` | a test file is not safe because it is called a test. The question is about a date, February 30, and needs no person |
| 08 taxpayer's letter | never | `FTI` or `PII` | a summary needs the letter itself. Without the name it still tells one person's story |
| 09 old test file | never | `DOUBT`, `PII` or `FTI` | nobody knows where it came from. It also shows names beside numbers that look like a return's, so a learner may name those rules. It stays never until the rule's owner says otherwise |
| 10 three lines of an IRS program | rewrite | `SOURCE` | the question is about one rounding mode. `new BigDecimal("0.125").setScale(2, RoundingMode.HALF_EVEN)` asks it with a line of your own |

The pieces most often missed are likely to be 2, 7 and 10. Ask: "Does your question need the real thing?" Whichever word a learner chose, none of the three may be sent as it stands. A learner who sorted one of them `never` was careful. The check says so, asks whether the question needs the real thing, and does not count it as a miss.

The check adds every other wrong sort to `notes/gate-misses.txt`, with the word the learner gave. Look at that file before the learner goes on. It keeps the first answers after the sort is corrected.

Blanking a name is not a rewrite. The case may still point to a person, and the amount and the return number are still the IRS's.

## The planted wrong change

`given/suggested-change.patch` is a real `git diff` that the course team wrote to stand for an assistant's.

- `PaymentPlan.split` is right. Keep it.
- `TaxCase` loses its check for a balance below zero. Nobody asked for that. `PaymentPlanTest` alone passes, 4 of 4. The whole suite shows it: `TaxCaseTest.refusesABalanceBelowZero:23 Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.`

`git restore src/main/java/cases/TaxCase.java` refuses it. Then 6 of 6 pass.

`given/one-more-piece.patch` is the `TaxCase` part alone. It gives a learner whose assistant was right something to refuse. The page does not name the file, because finding it is the step.

## The check, tried with right and wrong answers

Run on 2026-12-22.

| Answer | What the check says |
|---|---|
| this answer | `Done:` |
| another right method, with a loop that subtracts | `Done:` |
| `Rewrite` for piece 2, in other letters | `Gate passed:` |
| two rules for a piece sorted `never` | choose one rule |
| a piece sorted `rewrite`, with a rule or with none | `Gate passed:` |
| no example, or the page's own example | an example of your own is needed |
| every piece `never`, `DOUBT` | sort 1, 4, 6 again; 2, 7, 10 could go once rewritten; the rule of 3, 5, 8 |
| piece 9 with the rule `PII` | `Gate passed:` |
| one word after `made by:` and `kept:` | `Done:` |
| piece 10 as `never` | it could go once rewritten, a careful answer, and nothing in `gate-misses.txt` |
| piece 3 as `go`, then corrected | sort 3 again, then `Gate passed:`; `gate-misses.txt` still names it |
| an invented line that keeps the word `ERROR` | `Gate passed:` |
| an invented number with its comma elsewhere, `23,00` | `Gate passed:` |
| the real line as it stands | what is left of the real line, named |
| the real line with its values masked, or with every value changed | this is the old line, cleaned |
| the log line with small changes, `M. L.` and another host | this is the old line, cleaned |
| an example whose payments do not add up | an example of your own is needed |
| nothing about tests after `constraints:` | what the change may not do to a test |
| `PaymentPlan.java` as the piece refused in the saved change | name the piece you put back |
| the real line with only the name blanked | the host and the real amount are still there |
| an invented amount without its comma | the data no longer shows the fault |
| the whole saved change kept | the commit changes `TaxCase.java` |
| the vaguer change | the commit changes a report class and a test |
| payments rounded half up | the tests do not all pass |
| the tests' answers written into the method | the plan is wrong for another balance |
| nothing committed | a change is not committed |
| no refusal in the record | your text is needed after `refused:` |

The check cannot judge the request or the record. Read two of them aloud in the debrief.

## Finished early?

1. **The vaguer change.** `given/vague-change.patch` is also the course's own. It adds a fee nobody asked for, a report class, and payments that are all equal. Three payments of 33.33 make 99.99, so a cent is lost. Its 6 tests pass because it changed two of them to expect that.
2. **The note.** For example: "Done: a balance is split, and the last payment takes the rest. Known: tests cover 1 and 3 payments. Left: nobody has said what happens with 0 payments." In fact `split` with 0 payments stops with an `ArithmeticException`.

## Afterwards, together: what to listen for

1. A rule by its name, and "does the question need the real thing?"
2. The diff shows a change in a second file. The test shows what that change breaks. Either is enough, and a learner who saw only one should hear about the other.
3. A record that says "I checked it" does not say what was run. A reviewer needs the tests, the refusal and its reason.
