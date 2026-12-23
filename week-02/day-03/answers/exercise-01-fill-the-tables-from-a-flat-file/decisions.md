# Exercise 1: Fill the tables from a flat file: the answer

The answer is `load.sql`, `changes.sql`, `question.sql` and `notes.md`, with `move.sql` and `load-skip.sql` for "Finished early?". `commands.sh` runs them all in a temporary folder and a database of its own, then runs the check. The reading is the day's (week 2, day 3), § Change rows, and read the count.

## Each choice, and why

| Choice | Reason, in plain words |
|---|---|
| Workers first, then assignments | An assignment refers to a worker, and the foreign key `case_assignment_is_for_a_worker` refuses one that is not there |
| `SELECT DISTINCT` on all three columns of the worker | Each worker comes once. If the sheet gives a worker two offices, two different rows are left, and `case_worker_pk` refuses the second |
| Workers: `WHERE worker_no IS NOT NULL` | A line with no worker number names no worker to store |
| Assignments: worker, date or role `IS NOT NULL`, joined with `OR` | A line holds no assignment only when all three are empty. A line with any of them holds one, right or wrong, so it must reach the table |
| Not `WHERE worker_no IS NOT NULL` alone, for the assignments | On the sheets it gives the same rows. It hides a line with a date and a role and no worker, a line the check adds |
| Not `WHERE assigned_on IS NOT NULL` | On sheet 1 it gives the same 13 rows. On sheet 2 it leaves out case 1304's line and says nothing. `WHERE role IS NOT NULL` hides a worker with neither date nor role, a line the check adds |
| No `ON CONFLICT DO NOTHING` | It does not hide the blank date, because `NOT NULL` still refuses it. It does hide a second, different line about the same worker or the same pair |
| Status and closing date in one `UPDATE` | `tax_case_closing_date_only_when_closed` refuses one without the other |
| Both columns of the key in the `DELETE` | W21 is on two cases, and case 1307 has two workers. Either column alone finds 2 rows |
| `WHERE status <> 'closed'`, then `HAVING count(*) >= 2` | The first is about a case, the second about a group. `math error` has one case left after step 5, so it goes |
| Stretch 1: a new row beside W18's | It keeps who had the case first. An `UPDATE` of `worker_no` writes over it |

## The refusal

`ERROR:  null value in column "assigned_on" of relation "case_assignment" violates not-null constraint`, then `DETAIL:  Failing row contains (1304, W18, null, lead).` A `NOT NULL` rule has no name of its own here, so the message names the column. The 5 workers are in, and no assignment: each statement is all or nothing by itself. A learner who writes the two statements as one transaction has 0 of each, which is right too.

## Stretch 2: what the skipping load hides

Sheet 3 gives W12, Kim Doyle, the office Akron on the line for case 1310, and Toledo on the others. The answer's load stops: `duplicate key value violates unique constraint "case_worker_pk"`. With `ON CONFLICT DO NOTHING` it prints `INSERT 0 5` and `INSERT 0 13`, the same as for a good sheet. One of the two offices is stored, and nobody is told that there was another.

## The answer set, with what the check printed

Run on 2026-12-23 on the writer's machine, with PostgreSQL 15.18. Each row is the answer with one change.

| Change | Printed |
|---|---|
| the supplied start | `Not yet: 4 left.` / `- Steps 2 and 3: load.sql has no statement in it yet.` / `- Step 4: the second sheet waits for load.sql.` / `- Step 5: changes.sql has no statement in it yet.` / `- Step 6: question.sql has no query in it yet.` |
| the answer | `Done: your load fills the tables from the first sheet, stops on a bad line, and your changes and your answer are right.` |
| workers with no DISTINCT | `Not yet: 3 left.` / `- Steps 2 and 3: load.sql stops on the first sheet: psql:load.sql:5: ERROR:  duplicate key value violates unique constraint "case_worker_pk"` / `- Step 4: the second sheet waits for steps 2 and 3.` / `- Step 5: changes.sql waits for load.sql.` |
| workers with no WHERE | `Not yet: 3 left.` / `- Steps 2 and 3: load.sql stops on the first sheet: psql:load.sql:4: ERROR:  null value in column "worker_no" of relation "case_worker" violates not-null constraint` / `- Step 4: the second sheet waits for steps 2 and 3.` / `- Step 5: changes.sql waits for load.sql.` |
| assignments with no WHERE | `Not yet: 3 left.` / `- Steps 2 and 3: load.sql stops on the first sheet: psql:load.sql:11: ERROR:  null value in column "worker_no" of relation "case_assignment" violates not-null constraint` / `- Step 4: the second sheet waits for steps 2 and 3.` / `- Step 5: changes.sql waits for load.sql.` |
| assignments: WHERE assigned_on IS NOT NULL (drops the bad line) | `Not yet: 1 left.` / `- Step 4: your load left out a line that has something to store, and said nothing. The line is wrong, so it must reach the table and be refused.` |
| assignments: WHERE every column IS NOT NULL (drops the bad line) | `Not yet: 1 left.` / `- Step 4: your load left out a line that has something to store, and said nothing. The line is wrong, so it must reach the table and be refused.` |
| assignments: COALESCE invents a date | `Not yet: 1 left.` / `- Step 4: your load stored a date that is not in the sheet. Load what the line says.` |
| assignments: ON CONFLICT DO NOTHING | `Not yet: 1 left.` / `- Step 3: the check added a second, different line for W07 on case 1302, and your load kept one and said nothing. Let the table refuse it. Do not use ON CONFLICT.` |
| workers: ON CONFLICT DO NOTHING | `Not yet: 1 left.` / `- Step 2: the check added a line that puts W07 in a second office, and your load kept one office and said nothing. Let the table refuse it. Do not use ON CONFLICT, and take the name and the office from the line as they are.` |
| workers: one office picked with min() | `Not yet: 1 left.` / `- Step 2: the check added a line that puts W07 in a second office, and your load kept one office and said nothing. Let the table refuse it. Do not use ON CONFLICT, and take the name and the office from the line as they are.` |
| assignments: WHERE worker_no IS NOT NULL alone (drops a line with a date and no worker) | `Not yet: 1 left.` / `- Step 3: the check added a line for case 1311 with a date and a role, and no worker. Your load left it out and said nothing. Leave out a line only when its worker, its date and its role are all empty.` |
| assignments: DISTINCT ON the pair | `Not yet: 1 left.` / `- Step 3: the check added a second, different line for W07 on case 1302, and your load kept one and said nothing. Let the table refuse it. Do not use ON CONFLICT.` |
| workers grouped by all three columns (accepted) | `Done: your load fills the tables from the first sheet, stops on a bad line, and your changes and your answer are right.` |
| assignments: WHERE role IS NOT NULL (drops a worker with no role) | `Not yet: 1 left.` / `- Step 3: the check added a line for case 1311 with a worker, no date and no role, and your load left it out and said nothing. It has something to store, so it must reach the table and be refused.` |
| assignments before workers | `Not yet: 3 left.` / `- Steps 2 and 3: load.sql stops on the first sheet: psql:load.sql:6: ERROR:  insert or update on table "case_assignment" violates foreign key constraint "case_assignment_is_for_a_worker"` / `- Step 4: the second sheet waits for steps 2 and 3.` / `- Step 5: changes.sql waits for load.sql.` |
| assignments: NOT (all three IS NULL) (accepted) | `Done: your load fills the tables from the first sheet, stops on a bad line, and your changes and your answer are right.` |
| rows typed by hand, no SELECT for workers (accepted on sheet 1, refused later) | `Not yet: 1 left.` / `- Step 2: the check added a line that puts W07 in a second office, and your load kept one office and said nothing. Let the table refuse it. Do not use ON CONFLICT, and take the name and the office from the line as they are.` |
| DELETE by case only | `Not yet: 1 left.` / `- Step 5: the DELETE removed 1 more than the one mistaken assignment.` |
| DELETE by worker only | `Not yet: 1 left.` / `- Step 5: the DELETE removed 1 more than the one mistaken assignment.` |
| DELETE with no WHERE | `Not yet: 1 left.` / `- Step 5: case 1304 is not assigned to W18 as lead on 2026-12-01; the DELETE removed 12 more than the one mistaken assignment.` |
| UPDATE by issue | `Not yet: 1 left.` / `- Step 5: the UPDATE changed more than the status and the closing date of one case.` |
| UPDATE with no WHERE | `Not yet: 1 left.` / `- Step 5: the UPDATE changed more than the status and the closing date of one case.` |
| UPDATE of the status only | `Not yet: 1 left.` / `- Step 5: changes.sql stops: psql:changes.sql:11: ERROR:  new row for relation "tax_case" violates check constraint "tax_case_closing_date_only_when_closed"` |
| UPDATE also sets the balance to zero | `Not yet: 1 left.` / `- Step 5: the UPDATE changed more than the status and the closing date of one case.` |
| question: no WHERE | `Not yet: 1 left.` / `- Step 6: the rows of question.sql are not those of expected/question.csv. Run the diff, and compare the lines that start with < (yours) and > (expected).` |
| question: open only | `Not yet: 1 left.` / `- Step 6: the rows of question.sql are not those of expected/question.csv. Run the diff, and compare the lines that start with < (yours) and > (expected).` |
| question: HAVING more than two | `Not yet: 1 left.` / `- Step 6: the rows of question.sql are not those of expected/question.csv. Run the diff, and compare the lines that start with < (yours) and > (expected).` |
| question: no HAVING | `Not yet: 1 left.` / `- Step 6: the rows of question.sql are not those of expected/question.csv. Run the diff, and compare the lines that start with < (yours) and > (expected).` |
| question: status in a list, HAVING > 1 (accepted) | `Done: your load fills the tables from the first sheet, stops on a bad line, and your changes and your answer are right.` |
| question: closed_on IS NULL (accepted) | `Done: your load fills the tables from the first sheet, stops on a bad line, and your changes and your answer are right.` |
| question: count(*) in WHERE | `Not yet: 1 left.` / `- Step 6: question.sql stops: psql:question.sql:10: ERROR:  aggregate functions are not allowed in WHERE` |
| notes: the wrong case | `Not yet: 1 left.` / `- Step 4, notes.md: the case is not the one in the DETAIL: line.` |
| notes: the ERROR line pasted as the rule (accepted) | `Done: your load fills the tables from the first sheet, stops on a bad line, and your changes and your answer are right.` |
| notes: `no rows` (accepted) | `Done: your load fills the tables from the first sheet, stops on a bad line, and your changes and your answer are right.` |
| notes: `there are 0` (accepted) | `Done: your load fills the tables from the first sheet, stops on a bad line, and your changes and your answer are right.` |
| notes: `empty` (accepted) | `Done: your load fills the tables from the first sheet, stops on a bad line, and your changes and your answer are right.` |
| notes: `10 rows` | `Not yet: 1 left.` / `- Step 4, notes.md: the number of rows is not what the table holds.` |
| notes: `not 0` | `Not yet: 1 left.` / `- Step 4, notes.md: the number of rows is not what the table holds.` |
| notes: `not empty` | `Not yet: 1 left.` / `- Step 4, notes.md: the number of rows is not what the table holds.` |
| notes: `assigned_on is required` (accepted) | `Done: your load fills the tables from the first sheet, stops on a bad line, and your changes and your answer are right.` |
| notes: `assigned_on may not be null` (accepted) | `Done: your load fills the tables from the first sheet, stops on a bad line, and your changes and your answer are right.` |
| notes: `assigned_on is not required` | `Not yet: 1 left.` / `- Step 4, notes.md: the rule needs the kind of rule and the column, both in the line that holds ERROR:.` |
| notes: 5 rows after the refusal | `Not yet: 1 left.` / `- Step 4, notes.md: the number of rows is not what the table holds.` |

## Trainer gaps

- Not run on a course workstation yet. Test there: `psql`, `createdb` and `dropdb` are installed, the server answers with the line in `week-02/connect.sh`, and the learner's role may create a database.
