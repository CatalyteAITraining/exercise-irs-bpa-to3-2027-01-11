# Exercise 2: Move the rule: the answer

Supplied: the tests of the morning, the empty rule, the first paragraph in Java (in the README, as the example), the assistant's Java. The rest of the rule and the note are the learner's.

The answer is in `finished/`: `PaymentPlanRule.java` and `where-wrong.md`. `commands.sh` puts them into a copy of the starter and runs the check. The reading is the day's (week 5, day 4).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| One paragraph, then the tests | a failure is then in the few lines just moved | § Move one paragraph, then run the tests |
| `setScale(2, RoundingMode.DOWN)` for the charge | the `COMPUTE` has no `ROUNDED`, so COBOL cuts off | § Give each COBOL number its Java type |
| `compareTo` and `signum` for every limit | `equals` also compares the decimals | § Give each COBOL number its Java type |
| `divide` with a scale and a mode, then `remainder` | that is what `DIVIDE ... GIVING ... REMAINDER` does | § Give each COBOL number its Java type |
| `4500-WINTER-RELIEF` is not moved | nothing performs it | § Move one paragraph, then run the tests |
| The last payment has no smallest amount | the code has no such test, and the comment above it is older than the code | § Move one paragraph, then run the tests |

## What the walk shows

Run on 2026-12-24 on the writer's machine, with Java 21. What was not moved yet gave zeros.

| Moved so far | Failures of 32 | Where the file test stops |
|---|---|---|
| nothing | 32 errors | the rule is not written yet |
| `1000` | 29 | line 35, the months |
| `2000` too | 27 | 19 rows at line 36, the charge; 4 at line 35 |
| `3000` too | 26 | 19 rows at line 37, the payment; 4 at line 35 |
| `4000` too | 25 | 23 rows at line 38, the last payment |
| `5000` too | 0 | |

## What else the check accepts

The learner's own tests in place of the supplied ones, small methods or one long one, other names, and one row in the note.

## What it refuses

The assistant's Java as it is, a rule that knows only the samples, tests that no longer notice the assistant's mistakes, a changed sample file, and a note without a line number of the routine.

## The debrief questions

1. A careful reader finds the limit. The cent and the small last payment are easy to miss, because a comment or a habit speaks for them.
2. The limits, the rounding, and every sentence that repeats a comment.
3. A question to the owner of the rule, with the case and the test's name. If the owner decides on a change, it is a change of its own, with its own test.
