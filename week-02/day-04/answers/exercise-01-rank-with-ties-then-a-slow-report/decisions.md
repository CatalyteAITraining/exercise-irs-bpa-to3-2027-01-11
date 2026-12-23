# Exercise 1: Rank with ties, then a slow report: the answer

The answer is three files: `ranked.sql`, `fix.sql` and `notes.md`. `commands.sh` builds both databases, runs every step in a temporary folder, and runs the check. Quotes are from the day's reading (week 2, day 4), with its section.

## Each choice, and why

| Choice | Reason, in plain words | The reading's line |
|---|---|---|
| The payments are added up by case first, in the step that is given | A case with several payments is one row before it is ranked. 1201 has two, and they make 450.00. The step is given because the ranking is today's work | "Build a step on the step before" (week 2, day 3) |
| `RANK`, not `ROW_NUMBER` | The question asks for every case tied for first | "*Who came first, with everyone who tied* is `RANK`" (§ Give each row its place, and decide what a tie means) |
| `DENSE_RANK` is right too | The two differ only after a tie. First place is the same | "Equal rows share a place, and nothing is skipped" (same section) |
| `WHERE c.status = 'closed'` in the step that ranks | An open case with a larger amount would take first place, and be dropped afterwards. W03 would then lose 1201 and 1203 to the open 1202 | "Filter it out before the ranking step, not after" (§ Where this goes wrong) |
| `PARTITION BY a.worker_no` | One place for each worker's cases. Two workers can have the same name | § Keep every row, and put a total beside it |
| The last `SELECT` filters `place = 1` | `WHERE` cannot read a place in the query that works it out | § Give each row its place, and decide what a tie means |
| The scan of `payment` is the costliest step | Its own cost is 10,537 of 13,907 in the run below. The lines above it hold its cost | "that says nothing about it" (§ Read a plan from the inside out) |
| `CREATE INDEX ... ON payment (case_id)` | `case_id` is the column the report uses to find a case's payments. It has a foreign key, and no index | "PostgreSQL makes an index for a primary key and for a `UNIQUE` rule, but not for the column that refers to another table" (§ Put the index on the column the query looks for) |

The reason, in rows: the first plan read all 1,000,000 payments. The second goes to about 17 payments for each of 100 cases, 1,666 in all. A learner who multiplies the plan's `rows` by its `loops` gets 1,700, because the plan rounds the average.

## The two plans, and what may differ on another machine

Run on 2026-12-22 with PostgreSQL 15.18. In the plan before, the costliest line was `Parallel Seq Scan on payment p  (cost=0.00..10536.67 ...)` under `Gather`. After, a `Nested Loop` with a `Bitmap Heap Scan on payment p` through the index.

- The archive was built and `ANALYZE` run six times, each time with parallel workers and without. The steps were the same each time: a hash join over a full scan of `payment` and a full scan of `tax_case`. Without workers there is no `Gather`, the scan is a plain `Seq Scan on payment p`, and its cost is 16,370 of 20,277.
- It also stayed the costliest with other server settings: `random_page_cost` 1.1, `work_mem` 64 MB, 4 workers, JIT off.
- By time, not by cost, the hash join can come close to the scan. This is why the page and the check compare costs.
- PostgreSQL 18 prints more lines (`Buffers`, `Index Searches`). The page was not run on it.
- After the change, the scan of `payment` runs 100 times (`loops=100`), and its cost is for one run. So do not subtract costs in the second plan. Read what is no longer there: the full scan of `payment`. A full scan of `tax_case` is still there, and that is right for one change.

## "Finished early?"

1. `ROW_NUMBER`: `diff` prints one missing row for W03 and one for W22. Which case of a tie is lost is not fixed. `DENSE_RANK`: `diff` prints nothing.
2. The index on `case_id`, then `paid_on` serves `filter-1.sql` (one case) and `filter-2.sql` (one case since a date): both plans show a `Bitmap Index Scan` on it. `filter-3.sql` (one date) still reads the whole table, because `paid_on` is second in the index.

## "Afterwards, together"

1. W03's and W22's. The case left out, and the people who worked on it, would mind, and nobody would see an error.
2. Each step's own cost: its last number, less that of the steps right under it.
3. Most often `tax_case (opened_on)`, because the report's `WHERE` names it. The plan says that the scan of `tax_case` costs 1,272, and the scan of `payment` 10,537. With an index on `opened_on` alone, the full scan of `payment` stays.

## Each requirement, and the clause that checks it

| What the README asks | Clause of `Check.java` |
|---|---|
| Step 3: a predicted number of rows | the line `Rows I expect` holds a number, right or wrong |
| Step 2: named steps and a ranking function | `WITH`, and one of the three functions with `OVER`, comments left out. When the rows are right, `RANK` or `DENSE_RANK` must be there |
| Step 3: the right rows, columns and order | the query runs on the supplied rows, in a database the check makes and removes |
| "and on other rows" | the query runs again after the check adds more cases, workers with one name, and ties |
| Step 4: the plan before | `before.txt` holds an `EXPLAIN ANALYZE` plan with a full scan of `payment` |
| Step 5: the costliest step | `notes.md` holds one line of `before.txt`, with its cost, and it is the scan of `payment` |
| Step 6: one index that removes the full scan | `fix.sql` is one `CREATE INDEX`. The check takes the other indexes off, runs it alone on the database `archive`, reads the plan, and undoes both |
| Step 6: the plan after | `after.txt` holds no full scan of `payment`, and uses one added index, the one that `fix.sql` names |
| Step 7: a reason, with numbers | the line holds the payments read before (1,000,000, or 999,999 from three processes) and after (1,600 to 1,800, or 17 for each of 100). Numbers with no words are refused. Whether the reason is good is for the recap |

## The answer set, with what the check printed

Run on 2026-12-22 on the writer's machine, with PostgreSQL 15.18. The supplied start prints `Not yet: 6 left.` Each row below is the answer with one change. Above each message the check prints `Not yet: 1 left.`

| Change | Printed |
|---|---|
| ROW_NUMBER | Step 3: ranked.sql misses 2 rows. |
| DENSE_RANK (right) | `Done:` |
| No PARTITION BY | Step 3: ranked.sql misses 4 rows. |
| Smallest first | Step 3: ranked.sql misses 5 rows, and gives 3 rows that should not be there. |
| Largest single payment | Step 3: ranked.sql misses 3 rows, and gives 1 row that should not be there. |
| Number of payments | Step 3: ranked.sql misses 6 rows, and gives 4 rows that should not be there. |
| Status filter after the rank | Step 3: ranked.sql misses 3 rows. |
| No status filter | Step 3: ranked.sql misses 3 rows, and gives 4 rows that should not be there. |
| Status <> 'open' | Step 3: ranked.sql gives 1 row that should not be there. |
| Lead workers only | Step 3: ranked.sql misses 1 row. |
| Posted payments only | Step 3: ranked.sql misses 1 row. |
| Partition by the name | Step 3: ranked.sql is right on the supplied rows. On other rows it misses 1 row. Read the question again, and look for what holds only for these rows. |
| Partition by case | Step 3: ranked.sql gives 5 rows that should not be there. |
| First two places | Step 3: ranked.sql gives 2 rows that should not be there. |
| Sorted by case_id only | Step 3: ranked.sql is right on the supplied rows. On other rows it gives the right rows in another order. Sort by worker_no, then case_id. Read the question again, and look for what holds only for these rows. |
| Another column name | Step 3: ranked.sql gives other columns. They are: worker_no,worker_name,case_id,collected. |
| Cases with no payment as 0 | Step 3: ranked.sql gives 1 row that should not be there. |
| Rows typed in | Step 3: ranked.sql is right on the supplied rows. On other rows it misses 7 rows, and gives 3 rows that should not be there. Read the question again, and look for what holds only for these rows. |
| Right, no window function | Step 2: ranked.sql does not give each case its place yet. Do it in a named step, with a ranking function and OVER. |
| Right, sum and rank in one step | `Done:` |
| No prediction | Step 3: ranked.sql does not say how many rows you expect. Write the number after "Rows I expect". |
| Syntax error | Step 3: ranked.sql stops with an error: psql:ranked.sql:19: ERROR:  syntax error at or near "SELECT" |
| Index: payment (amount, case_id) INCLUDE | Step 6, fix.sql: with this index alone, the report still reads the whole payment table. Which column of payment does the report look for? |
| Index: payment (amount) | Step 6, fix.sql: with this index alone, the report still reads the whole payment table. Which column of payment does the report look for? |
| Index: payment (paid_on) | Step 6, fix.sql: with this index alone, the report still reads the whole payment table. Which column of payment does the report look for? |
| Index: payment (payment_id) | Step 6, fix.sql: with this index alone, the report still reads the whole payment table. Which column of payment does the report look for? |
| Index: payment (amount, case_id): the join column second | Step 6, fix.sql: with this index alone, the report still reads the whole payment table. Which column of payment does the report look for? |
| Index: tax_case (opened_on) | Step 6, fix.sql: this index is on another table than your costliest step. With it alone, the report still reads the whole payment table. |
| Index: tax_case (case_id) | Step 6, fix.sql: this index is on another table than your costliest step. With it alone, the report still reads the whole payment table. |
| Index: two indexes | Step 6, fix.sql: it holds something other than one CREATE INDEX statement. Make one change. |
| Index: payment (case_id, paid_on) (right) | `Done:` |
| Index: payment (case_id) with no name (right) | `Done:` |
| Index: a rewritten query | Step 6, fix.sql: it holds something other than one CREATE INDEX statement. Make one change. |
| Index: EXPLAIN in front | Step 6, fix.sql: it holds something other than one CREATE INDEX statement. Make one change. |
| Index: misspelt column | Step 6, fix.sql: it stops with an error: ERROR:  syntax error at or near "case" |
| Index: partial, wrong rows | Step 6, fix.sql: with this index alone, the report still reads the whole payment table. Which column of payment does the report look for? |
| Step 5: Hash Join | Step 5, notes.md: that step's cost holds the cost of the steps under it. Take those away, and compare again. |
| Step 5: Gather | Step 5, notes.md: that step's cost holds the cost of the steps under it. Take those away, and compare again. |
| Step 5: the tax_case scan | Step 5, notes.md: another step costs more. Compare the last number of each step's cost, after you take away the steps under it. |
| Step 5: Finalize Aggregate | Step 5, notes.md: that step's cost holds the cost of the steps under it. Take those away, and compare again. |
| Step 5: no cost | Step 5, notes.md: copy the whole line, with its cost. |
| Step 5: a made-up cost | Step 5, notes.md: the line is not in before.txt as it is now. Copy it again. |
| Step 5: two lines | Step 5, notes.md: name one step only. |
| Step 5: line under the label (right) | `Done:` |
| No reason | Step 7, notes.md: say in one line why the second plan does less work. |
| After.txt from another index | Step 6: after.txt uses the index other_index, and fix.sql makes payment_by_case. Build the archive again with step 4's first three commands, run fix.sql, then make after.txt. |
| Max() instead, with a decorative row_number | Step 2: the rows are right, but ranked.sql has no ranking function that gives equal amounts an equal place within each worker. |
| Rank() with no PARTITION BY, max() doing the work | Step 2: the rows are right, but ranked.sql has no ranking function that gives equal amounts an equal place within each worker. |
| Reason: it reads fewer rows | Step 7, notes.md: give the number of rows that each plan reads from the costliest table. In a plan, that is a step's actual rows times its loops. The number for the first plan is not there, or is not what the plan shows. |
| Reason: times only | Step 7, notes.md: give the number of rows that each plan reads from the costliest table. In a plan, that is a step's actual rows times its loops. The number for the first plan is not there, or is not what the plan shows. |
| Reason: 17 without the loops | Step 7, notes.md: give the number of rows that each plan reads from the costliest table. In a plan, that is a step's actual rows times its loops. The number for the second plan is not there, or is not what the plan shows. |
| Reason: few words, both numbers (right) | `Done:` |
| Reason: bare numbers | Step 7, notes.md: the numbers alone are no reason. Say what the second plan does in place of the first plan's scan. |
| Reason: 1666 and a million (right) | `Done:` |
| Reason: 17 for each of 100 cases (right) | `Done:` |
| Reason: 999,999 and 1700 (right) | `Done:` |
| After.txt with two indexes | Step 6: after.txt uses more than one index: by_day, payment_by_case. Build the archive again with step 4's first three commands, run fix.sql, then make after.txt. |
| EXPLAIN alone | Step 4: before.txt holds estimates only. Write EXPLAIN ANALYZE, not EXPLAIN alone, and run it again. |
| No EXPLAIN | Step 4: before.txt holds no plan. Is EXPLAIN ANALYZE in front of SELECT in report.sql? Its first line is: payments \| collected |
| Before.txt made after the index | Step 4: before.txt was made after an index was added. Build the archive again with step 4's commands, then make before.txt. |
| After.txt same as before | Step 6: in after.txt the report still reads the whole payment table. Go back to step 5's line in notes.md: which table is it about, and which of that table's columns does the report use? |
| No parallel workers | `Done:` |
| Connect.sh not loaded | Not yet: this terminal does not know where the database is. In the exercise folder, run: source ../../connect.sh   Then run this check again. |

What it cannot see: a query with the right rows that is hard to read, a wrong prediction, and a reason that is not true although its numbers are there. Read them at the recap.
