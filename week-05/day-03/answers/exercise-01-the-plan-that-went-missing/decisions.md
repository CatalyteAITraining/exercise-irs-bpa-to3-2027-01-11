# Exercise 1: The plan that went missing: the answer

The answer is in `finished/`: `findings.md`, `CallbackStore.java` and `CallbackApiTests.java`. `commands.sh` puts them into a copy of the starter and runs the check. `stretch/` holds `save` as one statement. The reading is the day's (week 5, day 3).

## The cause

`CallbackStore.java`, line 28: the `UPDATE` looks for the row of the worker, and not for the row of the case. Robin's plan for case 1043 overwrote Robin's plan for case 1042. One row changed, so no row was added, and 1043 got none.

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| `WHERE case_id = :caseId` | a case has one plan, whoever makes it | § Read the statement that ran, and then the row |
| `worker_no` in the `SET` too | another worker may take over the case, and the row must name that worker | the same: a column that is missing from the `SET` |
| `UPDATE` and then `INSERT` stay | the count tells the program whether there was a row | § Two ways to replace a row |
| The test sends two plans by one worker | that is what Robin did, and no old test did it | § Write the test before the fix |
| The test asks the table, or the service, for the first case too | the second plan is there with the fault as well, in the wrong place | the same |
| No new migration | the table was right: its key is the case | the same |

## What the walk shows

Run on 2026-12-24 on the writer's machine, with PostgreSQL 15 and Java 21.

| | Before the fix | After it, on a new database |
|---|---|---|
| The answer | `200`, with the plan for 1043 | the same |
| The log | `Callback saved caseId=1043` | the same |
| The count | `affected 1 rows` | `affected 0 rows`, then an `INSERT` with `affected 1 rows` |
| The table | one row: 1042, with 1043's day and note | two rows, each with its own |

## What else the check accepts

One statement with `ON CONFLICT (case_id) DO UPDATE`, or a test that asks the service for case 1042.

## What it refuses

The worker still in the condition; a row that keeps the old worker's number; a second plan that is dropped; the fix without a test that fails on the old code; an empty line in `findings.md`; a changed migration.

## Finished early

1. For a new case the trace shows one `INSERT` with `affected 1 rows`. For a case that has a plan, it shows the same. So the count no longer says which of the two happened.
2. `plansACall` protects the simplest way: one plan for one case. `movesTheCallToAnotherDay` protects the rule that a new plan replaces the old one.

## The debrief questions

1. All three were true, and none of them was about the right row. The row in the table settles it.
2. It holds *a worker may have calls for many cases*. *One plan for each case, whoever makes it* needs a test with two workers. The check has one.
3. Case 1042 lost Robin's older plan. Find the rows that were overwritten since the release. The table doesn't keep the old plan. The log has the worker, the case and the day of each save, but not the note. The rest only the workers know.
