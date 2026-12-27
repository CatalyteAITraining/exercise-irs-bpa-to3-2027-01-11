# Exercise 2: A screen that tells the truth: the answer

Supplied: the state with its three words, the `Loading` line, the state `failure` with its place, and the two branches that put a refusal at its field. The rest is the learner's.

The answer is in `finished/`: `App.tsx`, `CaseForm.tsx`, `NewCase.java` and the migration `V4__balance_due_within_limits.sql`. `commands.sh` puts them into a copy of the starter and runs the check. `stretch/` holds the contract with the request that opens a case. The reading is the day's (week 4, day 3).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| One state with three words | two true-or-false values allow loading and failed at once | § Give every state of a call its own place on the screen |
| The status paragraph is always there, and only its text changes | a screen reader notices a change in a part that it knows | § A message that appears later |
| `if (signal?.aborted) return;` in the `catch` | a call that we stopped ourselves is not a failure | § Load the cases once |
| `isAmount` before `Number` | `Number('')` is 0, so an empty field would pass | § Check in the form before you send |
| *may not have been opened* | the service may have saved the case, and its answer got lost | § Save, and keep the list and the form right |
| A new file, `V4` | `V1` to `V3` were released, and Flyway compares each file with what ran | § Check one rule in the screen, the service and the database |

## What the walk shows

Run on 2026-12-23 on the writer's machine, with PostgreSQL 15 and Java 21.

| Where a balance of 500000.01 is tried | Answer |
|---|---|
| the form | the message at `Balance due`, and nothing is sent |
| `curl`, past the screen | `400` `CHECK_THE_FIELDS`, `"fields":["balanceDue"]` |
| `psql`, past the service too | `violates check constraint "tax_case_balance_due_within_limits"` |

## What else the check accepts

- `@Max(500000)` in the service, and two constraints or another file name in the database.
- A `Loading` line that comes and goes. An alert that is always there and empty.

## What it refuses

A limit one cent too low, a changed `V1`, `Loading` beside the failure, a `Try again` that does nothing, a form that empties on a failure, and the rule missing from any one of the three places. Each has its own line.

## The debrief questions

1. The screen's: the person, and all is well. The service's: a caller that is not our screen, or a screen that is old. The database's: usually the service's check is missing.
2. When the service saved the case and its answer got lost on the way.
3. First the contract, with its reason. Then the database and the service, because they must allow a larger case before the screen sends one. The screen last. The large-case team knows why.
