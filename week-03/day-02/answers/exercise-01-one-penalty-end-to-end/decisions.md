# Exercise 1: One penalty, from the request to the log: the answer

The answer is seven files, in the places where the exercise has them. The rule's class, the service's constructor and the two 409 methods are supplied; the rest is the learner's. `commands.sh` puts them over the supplied start in a temporary folder and runs the tests and the check. `stretch/` holds the first stretch step. Each quote below is from the day's reading (week 3, day 2) or the desk's page.

## Each part, and why

| Part | Reason, in plain words | Its line |
|---|---|---|
| `months` counts up from `dueOn` | Part of a month counts, and a month ends on the due date's day. Counting always from `dueOn` keeps a due date late in a month right | "A month runs from the due date to the same day of the next month." (the desk's page) |
| `isBefore`, and not `!isAfter` | Tax paid on the very day a month ends has not begun another month | "each month, or part of a month" (the desk's page) |
| `min` with the greatest rate | The limit is a share of the tax, so it can be taken on the rate | "never more than 25 percent of the unpaid tax" (the desk's page) |
| One `setScale`, at the end | Rounding each month gives 1.53 for 101.00 and 3 months, and the right answer is 1.52 | "round once, at the end, to the cent" (the desk's page) |
| Checks on the record, `@Valid` on the parameter | A field's shape is checked at the edge | § Check the fields at the edge |
| Four refusals in the service, in the page's order | They depend on the case, or on two fields together | § Shape or meaning? |
| `ErrorHandler` names status and code | The service layer knows nothing of HTTP | § One class for all the failures |
| Two numbers in the log line | The note can hold anything a worker types | § Leave private data out |

## What else the check accepts

- Any way to write `months` and `amount` that gives the page's answers, such as a rate times the months with `min` on the money. `@Positive` in place of `@DecimalMin` is refused, because the page says 1.00.
- Any other words in the log line. It must be one line at `INFO` with `caseId=` and `penaltyId=`.
- `@ResponseStatus` left on `CaseNotFoundException`, or taken off as the answer does.
- Tests in any form, in any class, as long as one fails on each wrong version.

## Each requirement, and the clause that checks it

| What the README asks | Clause of `Check.java` |
|---|---|
| Step 1: 404 for an unknown case | GET on case 9999 |
| Step 2: the rule | eight pairs of dates; five amounts; two amounts with other rates |
| Step 3: tests that catch a wrong rule | `./mvnw test`; three wrong versions of the rule |
| Step 4: each field's rule | 13 requests with one broken field, on a case that does not exist, so a 404 means that nothing was checked; one request at the edge of every rule |
| Step 5: the good answer and the order | the good request; eight refusals, four of which break two rules |
| Step 6: codes and log line | status, code and content type of each refusal; exactly one line; the note's word is nowhere in the log |

## The answer set, with what the check printed

Run on 2026-12-23 on the writer's machine. The supplied start prints `Not yet: 7 left.` Each row is the answer with one change.

| Change | Printed |
|---|---|
| counts only full months | `Step 2, months: due 2026-04-15 and paid 2026-07-02, your rule counts 2. Part of a month counts, and each month ends on the due date's day.` |
| no limit | `Step 2, amount: for an unpaid tax of 840.00 and 52 month(s), your rule gives 218.40. The limit is 25 percent of the unpaid tax.` |
| rounds each month | `Step 2, amount: for an unpaid tax of 101.00 and 3 month(s), your rule gives 1.53. Round once, at the end, and not each month.` |
| half-even | `Step 2, amount: for an unpaid tax of 101.00 and 1 month(s), your rule gives 0.50. Half a cent goes up.` |
| tests with only the page's two answers | `Step 3: your tests also pass on a rule that counts a month too many when the tax is paid on the very day a month ends. Add a row that fails on it.` |
| those, and the day a month ends | `Step 3: your tests also pass on a rule that has no limit of 25 percent. Add a row that fails on it.` |
| those, and one amount past the limit (accepted) | `Done:` |
| no `@Valid` | `Step 4: a request whose unpaidTax is missing got 404 CASE_NOT_FOUND. ...` |
| no `@Pattern` | `Step 4: a request whose workerNo is 15 got 404 CASE_NOT_FOUND. ...` |
| a second penalty is accepted | `Steps 5 and 6: a second penalty got 201 with no code. The page says 409 PENALTY_EXISTS.` |
| `NOT_LATE` as 400 | `Steps 5 and 6: a payment on the due date got 400 NOT_LATE. The page says 422 NOT_LATE.` |
| the note, or the whole request, in the log | `Step 6: the note is in the log. Log the two numbers, and never the request or the note.` |
| no log line | `Step 6: for the penalty just recorded, the log has 0 INFO lines with caseId=1050 and penaltyId=1. The page asks for one.` |
| a typing mistake in Java | `Not yet: the project does not build.`, then the compiler's lines |

A wrong rule also prints a second line for step 3, because the answer's tests fail on it.

## More worked penalties, for the trainer

| Unpaid tax | Due | Paid | Months | Penalty | What it shows |
|---|---|---|---|---|---|
| 1480.00 | 2026-04-15 | 2026-05-15 | 1 | 7.40 | the very day the month ends |
| 1480.00 | 2026-04-15 | 2026-05-16 | 2 | 14.80 | one day more |
| 101.00 | 2026-04-15 | 2026-05-01 | 1 | 0.51 | half a cent goes up |
| 101.00 | 2026-04-15 | 2026-07-02 | 3 | 1.52 | round once |
| 840.00 | 2022-04-15 | 2026-06-15 | 50 | 210.00 | exactly at the limit |
| 840.00 | 2022-04-15 | 2026-07-20 | 52 | 210.00 | past the limit |

First stretch step: the server uses a thread again for a later request. If the filter does not take `caseId` out at the end, that request's lines carry the wrong case.

Second stretch step: for tax due April 30 and paid May 31, this rule counts 2 months, so the new test fails. Under 26 CFR 301.6651-1(b)(1), a due date on the last day of a month counts calendar months, so the answer is 1. That is why the page keeps such dates out. The check goes by the page, so keep such a test apart, or take it out before the check.

## Trainer gaps

- Not run on a course workstation yet. It needs the Maven libraries there, and port 8080 free.
- The note stays out of the log only at the supplied log settings. With Spring's own lines at `DEBUG`, Spring prints the start of the request, and the start of the note with it. At `TRACE` it prints all of it.
