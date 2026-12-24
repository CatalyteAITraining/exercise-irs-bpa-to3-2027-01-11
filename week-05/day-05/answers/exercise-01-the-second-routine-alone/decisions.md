# Exercise 1: The second routine, alone: the answer

`finished/` holds the test class, the rule and two open questions. `commands.sh` puts them over the supplied start in a folder of its own and runs the check. No program and no database is needed.

## The rules

| # | Rule | Lines of `CDPRI200.cbl` | Trusted samples |
|---|---|---|---|
| 1 | A balance of zero or less gets 0 points, however old the case is. | 33 to 36 | 500302, 500303 |
| 2 | One point for each full 250.00. The rest is cut off. | 37, 38 | 500304 to 500306 |
| 3 | 10 more points when the case is open more than 90 days. | 25, 39 to 41 | 500307 with 90 days, 500308 with 91 |
| 4 | Only the last two digits of the points are kept. | 26, 42 | 500311, 500313, 500314 |

## Why

- **The limit stands in the data.** Line 39 says only `PR-OLD-CASE`. Line 25 says what that is: 91 to 999.
- **The odd result.** `PR-POINTS` is `PIC 9(02)`, and line 42 moves a longer number into it. In the saved run, 99 points stayed 99, and 100 points became 0. So a case of 24,999.99 is worked first, and a case of 25,000.00 is worked last. The Java does the same with `points % 100`.
- **Why it isn't repaired.** Nobody here knows whether the desk counts on it, or has worked around it for years. It is a question for the owner of the rule. The test keeps it until the owner answers.
- **`balance.signum() <= 0`** and `compareTo` both work. `equals` doesn't, because it also compares the number of decimals.
- **`divide` with `RoundingMode.DOWN`:** the routine has no `ROUNDED`, so 249.99 gives 0 points.

## What else the check accepts

- `daysOpen >= 91` in place of `daysOpen > 90`.
- The cases as rows in the test class, with `@CsvSource`, in place of the file.
- Any name for the methods of your tests. Your trainer reads the name of the odd one.

## What a wrong answer prints

Run on 2026-12-24 on the writer's machine. The supplied start prints `Not yet: 3 left.` Each row is the answer with one change.

| Change | One of its lines |
|---|---|
| the points stop at 99 | `4 of your tests fail with your rule.` |
| 90 days already count as old | `3 of your tests fail with your rule.` |
| the points are rounded | `Your rule does not give what the trusted samples say.` |
| the odd result repaired in the test | `1 of your tests expect something else than the trusted samples say.` |
| the odd result only in the test over all cases | `The routine gives an odd result for some cases. No test of its own holds one.` |
| a list of the 14 answers in place of the rule | `Every trusted sample is right, and another case is not` |
| no question | `open-questions.md has no question yet.` |

## Finished early

1. The second question in `finished/open-questions.md` is one: should a case that owes nothing really get no points, even after 120 days? Case 500303 raises it.
2. Each limit in the routine has a trusted sample on both sides, except zero: the samples have 0.00 and nothing just above it. Ask for a balance of 0.01, open for 100 days: a case that owes one cent, and is old. A second gap is no limit in the routine, but a wrong Java slips through it: no sample has 200 points or more. With `points >= 100 ? points - 100 : points` in place of `points % 100`, all your tests pass, and a balance of 50,000.00 gets 100 points. The check notices it, with a case that isn't in the samples.
3. For example: a case that owes nothing gets no points. Every full 250.00 gives one point. A case open for more than 90 days gets 10 more. Only the last two digits count, so 100 points become 0.
