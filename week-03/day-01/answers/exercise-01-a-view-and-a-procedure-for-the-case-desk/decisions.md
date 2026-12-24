# Exercise 1: A view and a procedure for the case desk: the answer

The answer is three files: `case-money.sql`, `close-case.sql` and `notes.md`. `commands.sh` builds the database, runs every step in a temporary folder, and runs the check. `finished-early.sql` is the answer to the first step under "Finished early?". Quotes are from the day's reading (week 3, day 1), with its section, or from `desk-page.md`.

## Each choice, and why

| Choice | Reason, in plain words | Where it comes from |
|---|---|---|
| `LEFT JOIN` from the case to its payments | Eight of the twelve cases have had no payment, and the desk wants them too | "Many cases have had no payment. They must be there too" (the desk's page) |
| `count(p.payment_id)`, not `count(*)` | A case with no payment is still one line of the join, so `count(*)` would say 1 | Week 2, day 3 |
| `COALESCE(sum(p.amount), 0)` | The sum of no rows is `NULL` | "with 0 in both columns" (the desk's page) |
| `balance_due` as it stands | A posted payment is off it already, and the desk wants the column unchanged. Taking the payments off again makes 1042 owe 350.00 | "so show this column as it is" (the desk's page) |
| Every payment, posted or not | The desk asks what was paid, not what was posted | "posted or not" (the desk's page) |
| No `ORDER BY` in the view | The one who reads it sorts it | "Sort when you read the view, not inside it" (§ Give a query a name) |
| The three conditions in the `WHERE` | The statement finds no row unless all three are true, and the count says so | "That is often shorter than a look first and an `UPDATE` after" (§ Write a small procedure) |
| `status = 'open'`, not `<> 'closed'` | A case on hold is not closed either | "so it stays on hold" (the desk's page) |
| An error, not a notice | A program that calls this must not go on as if the case were closed | "it stops with an error" (the desk's page) |
| One message for all refusals | It names the case and the three conditions. A message for each reason is a better answer, and needs a `SELECT INTO` first | "Its message names the case number" (the desk's page) |

Where the rule belongs has no one right answer. The course puts the rules of the business in the service (§ Decide where a rule belongs). A good reason for the database: other programs change the same table, and all of them would have to call the procedure.

## The four calls

| Call | What happens | The row afterwards |
|---|---|---|
| 1050 | `CALL` | closed, 2027-01-25 |
| 1042 | refused: it owes 1250.00 | open, no closing date |
| 1052 | refused: it is closed already | closed, 2026-09-30, the old date |
| 1099 | refused: there is no such case | no row |

Case 1052 owes nothing. A procedure that looks only at the balance closes it again, prints `CALL`, and puts today's date over the old one. No rule of the table stops that.

## "Finished early?"

1. `finished-early.sql`. For 2024 it closes one case, 1051. For 2023 it closes none, and that is no error: a list with nothing in it is a normal result, unlike one case that somebody asked for by number.
2. Nothing stops it. The table's rule says only that a closed case has a closing date. "Not closed before it was opened" must always be true of a row, so a constraint is a good place: `CHECK (closed_on >= opened_on)`.
3. `SELECT status, balance_due INTO v_status, v_balance FROM tax_case WHERE case_id = p_case_id;`, then `IF NOT FOUND`, then one `IF` for each reason.

## "Afterwards, together"

1. What was there before. The `SELECT` after each call shows it.
2. It writes a new closing date over 2026-09-30. Nobody sees an error, so perhaps nobody notices until a report on last September is wrong.
3. Ask who else changes the table, how often the rule changes, and who tests it.

## Each requirement, and the clause that checks it

| What the README asks | Clause of `Check.java` |
|---|---|
| Step 2: a predicted number of rows | the line `Rows I expect` holds a number, right or wrong |
| Step 2: the view gives the right lines | `case_money` is a view, with the desk's five columns in order, and one right line for each case. The order of the lines does not matter |
| "still right after a payment comes in" | the check adds three payments and one case in its own database, and reads the view again |
| Step 3: closes the right case | cases 1050, 1051 and 1049, which owes nothing in the check's own rows, on three dates. Only that case's row changes, and only its status and closing date |
| Step 3: refuses the others | a case that owes 1250.00, one that owes 0.01, one closed before, one on hold that owes nothing, one that does not exist. Each time the call must fail, the table must be as it was, and the message must hold the case number. "Case ... does not exist" is refused for a case that exists |
| Step 4: what you saw | `notes.md` holds the status and the closing date for each of the four cases, and the learner's database `closing` holds 1042, 1050 and 1052 as the calls leave them |
| Step 5: where the rule belongs | the line holds `database` or `service`, and a few words more. Whether the reason is good is for the recap |

## The answer set, with what the check printed

Run on 2026-12-23 on the writer's machine, with PostgreSQL 15. The supplied start prints `Not yet: 4 left.` Each row below is the answer with one change. Above each message the check prints `Not yet: 1 left.`, except in the last two rows.

| Change | Printed |
|---|---|
| `JOIN`, not `LEFT JOIN` | Step 2: case_money has no line for case 1041. Which cases does the desk want to see? |
| `count(*)` | Step 2: case_money is not right for case 1041, in the column payments. Read the desk's words for that column again. |
| No `COALESCE` | Step 2: case_money is not right for case 1041, in the column paid: it is empty. Read the desk's words for that column again. |
| Posted payments only | Step 2: case_money is not right for case 1042, in the column payments. Read the desk's words for that column again. |
| The payments taken off the balance again | Step 2: case_money is not right for case 1042, in the column balance_due. Read the desk's words for that column again. |
| A materialized view | Step 2: case_money is not a view. It stores its rows, so it does not see the next payment. |
| `CREATE TABLE ... AS` | Step 2: case_money is not a view. It stores its rows, so it does not see the next payment. |
| No prediction | Step 2: case-money.sql does not say how many rows you expect. Write the number after "Rows I expect". |
| Two subqueries in place of the join (right) | `Done:` |
| No condition on the status | Step 3: case 1052 was closed before. The call changed the table, and the desk's page says it must not. |
| `status <> 'closed'`, so a case on hold is closed too | Step 3: case 1043 is on hold and owes nothing, in the check's own rows. The call changed the table, and the desk's page says it must not. |
| No condition on the balance | Step 3: case 1042 is open and owes money. The call changed the table, and the desk's page says it must not. |
| No `IF` and no error | Step 3: case 1042 is open and owes money. The call changed nothing, and it ended with no error. Who would know that the case is not closed? |
| `RAISE NOTICE` in place of the error | Step 3: case 1042 is open and owes money. The call changed nothing, and it ended with no error. Who would know that the case is not closed? |
| A message without the case number | Step 3: case 1042 is open and owes money. The call was refused, and the message does not name the case number: ERROR:  This case was not closed. |
| `current_date` in place of the given date | Step 3: case 1050 is open and owes nothing, so it can be closed. After the call, its row is not what the desk asked for. Look at its status, its closing date and what it owes. |
| The closing date is not set | Step 3: case 1050 is open and owes nothing, so it can be closed. The call stopped with: ERROR:  new row for relation "tax_case" violates check constraint "tax_case_closing_date_only_when_closed" |
| The `UPDATE` does not name the case | Step 3: closing case 1050 also changed case 1049. |
| A function, not a procedure | Step 3: close_case is not one procedure. Make it with CREATE PROCEDURE, once. |
| The date first, then the case | Step 3: case 1050 is open and owes nothing, so it can be closed. The call stopped with: ERROR:  procedure close_case(integer, unknown) does not exist |
| The parameter is named `case_id` | Step 3: case 1050 is open and owes nothing, so it can be closed. The call stopped with: ERROR:  column reference "case_id" is ambiguous |
| `SELECT INTO`, then three tests, each with its own message (right) | `Done:` |
| Notes: 1052 with the new date | Step 4, notes.md: for case 1052, this is not what the table holds after a right call. Write the status and the closing date or none, or no row. If that is what you saw, correct close-case.sql if it is wrong, build the database again as step 4 says, and make the calls again. |
| Notes written under the labels (right) | `Done:` |
| A place and no reason | Step 5, notes.md: you named the place. Give your reason too, in one line. |
| No semicolon after `END IF` | Step 3: close-case.sql stops with an error: psql:close-case.sql:24: ERROR:  syntax error at or near "END" |
| `rows.sql` changed by mistake | Step 1: the supplied files do not run any more: psql:rows.sql:54: ERROR:  syntax error at or near ";". Put the folder back with the reset in "If you are stuck". |
| `hold.sql`'s message kept | Step 3: case 1042 is open and owes money. The call was refused, and the message is not true. The desk has this case: ERROR:  Case 1042 does not exist. |
| Only the cases 1050 and 1051 may be closed, by number | Step 3: case 1049 is open and owes nothing, so it can be closed. The call stopped with: ERROR:  Case 1049 was not closed. It must exist, be open and owe nothing. |
| The four calls were never made | Step 4: in your database closing, the cases 1042, 1050 and 1052 are not as a right procedure leaves them. Build the database again as step 4 says, and make the four calls. |
| The check run in another folder | Not yet: run this check in the exercise folder, week-03/day-01/exercise-01-a-view-and-a-procedure-for-the-case-desk, as: java Check.java |
| `connect.sh` not loaded | Not yet: this terminal does not know where the database is. In the exercise folder, run: source ../../../week-02/connect.sh   Then run this check again. |

What it cannot see: whether the three refused calls were made, because they leave nothing behind; a procedure that also changes another table; a procedure that is right and hard to read, a wrong prediction, a note copied from a neighbour, and whether the reason is a good one. Read them at the recap.
