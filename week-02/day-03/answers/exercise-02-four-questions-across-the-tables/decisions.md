# Exercise 2: Four questions across the tables: the answer

The answer is `queries/q1.sql` to `queries/q4.sql`, with `s1.sql` and `q2-again.sql` for "Finished early?". `commands.sh` builds a database of its own and compares every query with `expected/`. The reading is the day's (week 2, day 3), § Join tables on their link to § Build a step on the step before.

## Each question, and what gives a wrong answer away

| Question | Rows | What decides it | Who or what gives it away |
|---|---|---|---|
| 1. Open and closed cases for every worker | 7 | Two `LEFT JOIN`s, and a count of each status | W20 has no case. W16 has one, and it is on hold. Both must show 0 and 0 |
| 2. Filed, and never paid | 4 | One test for a return, one `NOT EXISTS` for a payment on any of the returns | Priya Shaw has no return. Quinn Abbot and Vic Irons have a return and no case. Omar Tate and Vic Irons have two returns. Rosa Dell's only payment is not posted yet, and it counts |
| 3. Less than half the average of its own status | 4 | A subquery tied to the outer row by status | Half the average is 572.86 for open, 500.00 for on hold and 22.50 for closed. Over all cases it is 400.00 |
| 4. Pairs on the same case | 4 | The table joined to itself, `<` on the worker number, `DISTINCT` | W02 with W07 share two cases, and so do W05 with W12 |

Stretch 1 gives cases 1101 and 1108. Case 1106 owes 1,150.00 with 200.00 waiting, so it is not in the answer.

## The answer set

Run on 2026-12-22 on the writer's machine, with PostgreSQL 15.18. Each query was written to a file as the README says, and compared with `expected/`. Every right form gave no difference, and every wrong one differed.

| Question | Form | Rows | Compared with `expected/` |
|---|---|---|---|
| q1 | right: sum(CASE ... ELSE 0) | 7 | no difference |
| q1 | right: count(CASE ... THEN 1 END) | 7 | no difference |
| q1 | right: two scalar subqueries | 7 | no difference |
| q1 | right: a grouped subquery, LEFT JOIN and COALESCE | 7 | no difference |
| q1 | inner joins | 6 | differs |
| q1 | LEFT JOIN, then an inner join to tax_case | 6 | differs |
| q1 | WHERE on the status after the LEFT JOIN | 5 | differs |
| q1 | count(*) of what is left counts the empty row | 7 | differs |
| q1 | count(CASE ... ELSE 0) counts every row | 7 | differs |
| q1 | sum(CASE) with no ELSE: blank, not 0 | 7 | differs |
| q1 | open taken as not closed, so on hold is counted | 7 | differs |
| q1 | payment joined too, so cases are counted twice | 7 | differs |
| q2 | right: IN and NOT IN, no NULL in either list | 4 | no difference |
| q2 | right: join to the return, DISTINCT, NOT EXISTS | 4 | no difference |
| q2 | right: LEFT JOINs, GROUP BY, HAVING count(payment) = 0 | 4 | no difference |
| q2 | no test for a return | 5 | differs |
| q2 | inner join to the case: returns with no case are lost | 2 | differs |
| q2 | any return or case with no payment | 8 | differs |
| q2 | right people, no DISTINCT: repeated | 6 | differs |
| q2 | NOT IN a list that holds a NULL (from a LEFT JOIN) | 0 | differs |
| q2 | only posted payments counted | 5 | differs |
| q2 | no ORDER BY | 4 | differs |
| q2 | NOT EXISTS not tied to the outer row | 0 | differs |
| q3 | right: a grouped subquery joined on status | 4 | no difference |
| q3 | right: a WITH step | 4 | no difference |
| q3 | average of all cases | 5 | differs |
| q3 | the inner query compares status with itself | 5 | differs |
| q3 | less than the average, not half | 7 | differs |
| q3 | open and on hold averaged together | 3 | differs |
| q3 | no ORDER BY | 4 | differs |
| q3 | open cases only | 2 | differs |
| q3 | an average doubled by a join to payment | 5 | differs |
| q4 | right: GROUP BY instead of DISTINCT | 4 | no difference |
| q4 | right: two workers and EXISTS | 4 | no difference |
| q4 | no condition on the pair: a worker with themself | 14 | differs |
| q4 | <> instead of <: each pair twice | 8 | differs |
| q4 | no DISTINCT: one row for each shared case | 6 | differs |
| s1 | payments not posted ignored | 3 | differs |
| s1 | inner join: cases with no waiting payment lost | 1 | differs |
| s1 | no COALESCE: a NULL drops the case | 1 | differs |
| s1 | all payments taken off, posted ones too | 2 | differs |

`NOT IN` is right in question 2 as most learners write it, because no value in its list is empty. It returns nothing when the list is made with a `LEFT JOIN`.

## Trainer gaps

- Not run on a course workstation yet. Test there: `psql`, `createdb` and `dropdb` are installed, the server answers with the line in `week-02/connect.sh`, and `psql` shows a long table one page at a time.
- No program checks this exercise: `diff` does. Walk the room to see that each number was written before its query ran.
