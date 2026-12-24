# Exercise 2: Refuse a change, and settle three findings: the answer

The answer is in `finished/`: `review.md` and `OpenCaseFile.java`. `commands.sh` puts them into a copy of the starter and runs the check. The reading is the day's (week 3, day 4).

## The three faults, the worst first

| The fault | Its lines | Rule | Evidence that would settle it |
|---|---|---|---|
| The note and the money go into the log | `PenaltyService`: `log.info("Penalty recorded {}", request)` | 2 | the line with the two numbers only, and a test that sends an odd word in the note and does not find it in the output |
| The request's checks are off, and the test that would have said so is deleted | `PenaltyController`: `@Valid` is gone. `PenaltyApiTests`: `refusesABlankNote` is gone | 1, and 7 for the test | both back, and a request without `unpaidTax` answered with `400` |
| A rate is written into the code, and nobody asked for it | `LatePaymentRule`: `MONTHLY_RATE` | 4, and 8 | the change without this file |

The second fault may be told as two, the check and the test. Another order is fine when the learner can defend it. Rule 5 is not broken: the transaction is where it was.

What is not true in the description: "No behavior has changed", and "Its case is covered elsewhere". "All tests pass" is true, and proves nothing here.

## The trainer's demo in the recap: one fault shown by a request

Five minutes. Prepare it while the learners work, in your own copy of the exercise folder. With the change in:

```sh
git apply --directory=week-03/day-04/exercise-02-refuse-and-settle ai-change/change.diff
source ../../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run
```

In the recap, collect the faults first. Then, in a second terminal, send the good request and point at the note in the service's terminal. Then send one without `unpaidTax`, to another case:

```sh
curl -i -H 'Content-Type: application/json' -d @requests/good.json http://localhost:8080/api/cases/1050/penalties
grep -v unpaidTax requests/good.json | curl -i -H 'Content-Type: application/json' -d @- http://localhost:8080/api/cases/1051/penalties
```

Stop the service with Ctrl+C, and take the change out: `git apply -R --directory=week-03/day-04/exercise-02-refuse-and-settle ai-change/change.diff`.

What each request shows, run on 2026-12-23 with the change in:

| Request | What came back, or was printed |
|---|---|
| `good.json` | `201`, and in the terminal: `Penalty recorded PenaltyRequest[unpaidTax=1480.00, ..., note=Paid in full by check. No agreement was in place.]` |
| without `unpaidTax` | `500` `UNEXPECTED`, where the contract promises `400` |
| with a note of spaces | `409` `DATABASE_RULE`, where the contract promises `400` |
| with `unpaidTax` 0.50, or a note of 201 characters | `201`, where the contract promises `400`. A day of payment in the future should do the same; that one was not run |

## The three findings

| Finding | Ending | Reason |
|---|---|---|
| `CloseResource`, line 21 | fixed: `try (BufferedWriter writer = ...)` | when a write fails in the middle, for example on a full disk, nobody closes the file. The service runs for weeks, and each such morning leaves one more file open |
| `AvoidCatchingGenericException`, line 27 | kept, with a reason | one bad row must not stop the morning file, whatever is wrong with it, and the row is logged by its number |
| `UselessPureMethodCall`, line 41 | fixed: the result of `setScale` is used | a balance of 10.5 is written as `10.5`. The table stores two decimals, so its own rows are never wrong: the harm needs a balance from another place, which step 5 names |

Catching only `IllegalArgumentException` passes too, and is as sound: today that is the one exception a row from the table can cause, because the table lets no balance be empty. A balance from another place may be empty, and then the narrower `catch` stops the file. It is a choice between a file that always comes and a fault that is seen early. Say so in the recap.

## The answer set

| Work handed in | What the check said |
|---|---|
| the starter | `Not yet: 5 left.` |
| the answer; rule 8 for the rate, the lost check or the deleted test; a `NOPMD` comment with its reason; a narrower `catch`; the lost check and the deleted test in other words | `Done:` |
| reject, decline, "do not accept", "send it back" and the like | `Done:` |
| the change accepted, also as "approve" or "no reason to refuse" | step 3: read it once more beside the rules |
| a decision with no such word | step 3: write whether you refuse the change |
| a fault left out, or the deleted test not named | step 3: something in the change is not in your review yet. It does not say how many |
| a rule that the line does not break; a line that is not in the diff; evidence of two words | step 3, naming the block |
| the change still in the files | step 4 |
| `@SuppressWarnings("PMD")`; no reason; `CloseResource` silenced; a rule taken off the list | step 5, each by name |
| `setScale` deleted; a `catch` that stops at the bad row | step 5: what is wrong in the file |

## Finished early

1. The table above has what each request shows.
2. A test that sends a note with an odd word and reads the output, with `@ExtendWith(OutputCaptureExtension.class)` and `CapturedOutput`. For the checks, `refusesABlankNote` is that test, and it was there.
3. A line for each refused penalty, with the case's number and the code: `Late-payment penalty refused caseId=1050 code=PENALTY_EXISTS`. The code comes from `ErrorHandler`. No amount and no note.

## Afterwards, together

1. The four parts decide it: a line to go to, and evidence that says when it is done.
2. The one without `unpaidTax`: `400` before the change, `500` after it.
3. The `catch`. Its reason has to say what the file is for, and what happens to the bad row.

## Trainer gaps

- Not run on a course workstation yet. Run `./mvnw compile pmd:check` once on each before class, so that the plugin is downloaded.
- The check matches lines, rules and the length of a sentence. It cannot judge what the sentences say. Read them in the recap.
- Without the analyser's plugin the check cannot say `Done:`. The kept report is enough to settle the findings, and you compare those with the table above.
