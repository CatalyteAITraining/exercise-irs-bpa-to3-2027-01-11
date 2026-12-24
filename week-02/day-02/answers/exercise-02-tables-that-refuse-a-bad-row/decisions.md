# Exercise 2: Tables that refuse a bad row: the answer

The answer is three files: `schema.sql`, `relationships.md` and `refusals.md`. `commands.sh` builds the exercise in a temporary folder and a database of its own, runs all eight bad changes, commits, and runs the check. Each quote below is from the day's reading (week 2, day 2), with its section.

**Tomorrow's start.** `schema.sql` here is the finished schema. It runs as it stands on an empty database, so a learner who did not finish today starts Thursday from it. It holds the stretch's `referred_from` too.

## Each choice, and why

| Choice | Reason, in plain words | The reading's line |
|---|---|---|
| `tax_case_is_about_a_return`, `NOT NULL` on `return_id` | Each case is about one return, and a return with cases cannot be removed (sentences 2 and 10): the foreign key's default does both | the rule `tax_return_belongs_to_taxpayer` (§ Link a child row to its parent) |
| `tax_case_one_per_issue UNIQUE (return_id, issue)` | The pair must differ, not either column alone | "the combination of values in the indicated columns is unique across the whole table" (§ Put each rule on its column) |
| `tax_case_status_known` with `NOT NULL` on `status` | The list alone lets an empty status pass | "a check constraint is satisfied if the check expression evaluates to true or the null value" (§ Put each rule on its column) |
| `tax_case_closing_date_only_when_closed` | Both allowed situations are listed, with `IS NULL` and `IS NOT NULL`, so an empty date cannot slip through | "it lists the two situations that are allowed" (§ Put each rule on its column) |
| `closed_on` and `posted_on` may be empty | Sentence 11 names these two only | the requirement |
| `payment_amount_positive CHECK (amount > 0)` | More than zero, so 0.00 is refused | the requirement, sentence 7 |
| `case_assignment`, key `(case_id, worker_no)` | A worker is on a case only once; the date and the role belong to the pair | § Join many to many with a table of its own |
| `examination_selection`, key `return_id` | The link is also the key, so a return has at most one | § Choose the relationship from the words |
| `referred_from` may be empty (stretch) | Most cases come from no other case. It refers to `tax_case` itself | the requirement of "Finished early?" |

## What else the check accepts

- Any rule names of your own. A name that ends as PostgreSQL's do is refused.
- The closing-date rule written another way, such as `(status = 'closed') = (closed_on IS NOT NULL)`, with `NOT NULL` on `status`.
- `examination_selection` with a key of its own and a `UNIQUE` link.
- Extra rules that no good row or allowed change breaks.
- Many-to-many and one-to-one rows in either order. In `refusals.md`, the rule's name alone or the whole line.
- After the stretch, a `tax_case` to `tax_case` row in `relationships.md`, one-to-many, with or without a sentence number: the requirement has no sentence for it.

## Each requirement, and the clause that checks it

| What the README asks | Clause of `Check.java` |
|---|---|
| Step 2: four relationships, kind and sentence | `relationships` |
| Steps 3 and 4: names, types, named rules | `schema`, `names`, `types` |
| Every table has a primary key; a case's and a payment's is its generated number | `keys` |
| The tables refuse what the requirement forbids | `probes`: 37 changes, 6 of which must be accepted. Each must be refused by the right kind of rule |
| Step 5: the good rows | `good-rows.sql`, run whole |
| Step 6: sentence, and the rule's name | `refusals`: each change is run again on the learner's own tables |
| Step 7: a commit on a branch, supplied files as they were | `committed` |
| "Finished early?" item 2: `referred_from` | `referredFrom`: it prints what is left after the `Done:` line, and takes the column out of the check's own database before the other clauses run |

## What PostgreSQL 15.18 printed for each bad change

| Change | `ERROR:` line |
|---|---|
| 1 | duplicate key value violates unique constraint "tax_case_one_per_issue" |
| 2 | new row for relation "tax_case" violates check constraint "tax_case_closing_date_only_when_closed" |
| 3 | insert or update on table "payment" violates foreign key constraint "payment_is_on_a_case" |
| 4 | update or delete on table "tax_return" violates foreign key constraint "tax_case_is_about_a_return" on table "tax_case" |
| 5 | new row for relation "payment" violates check constraint "payment_amount_positive" |
| 6 | duplicate key value violates unique constraint "case_assignment_once_per_worker" |
| 7 | duplicate key value violates unique constraint "examination_selection_once_per_return" |
| 8 | null value in column "status" of relation "tax_case" violates not-null constraint |

## The answer set, with what the check printed

Run on 2026-12-22 on the writer's machine, with PostgreSQL 15.18. The supplied start prints `Not yet: 6 left.` Each row below is the answer with one change. The rows about `referred_from` were run again on 2026-12-23, with PostgreSQL 15 in a container, after the check stopped counting the stretch.

| Change | Printed |
|---|---|
| the core with no stretch | `Done: your tables accept the good rows, refuse every bad change this check knows, and are committed on your branch.` / `The "Finished early?" column, referred_from, is not there. It is optional.` |
| no UNIQUE pair | `Not yet: 2 left.` / `- Steps 3 and 4, tax_case: sentence 3: a second case for the same return and issue is accepted.` / `- Step 6, refusals.md: change 1 is accepted by your tables, so no rule refuses it yet.` |
| UNIQUE on issue alone | `Not yet: 2 left.` / `- Step 5: a good row is refused, so a rule is too strict, or a column has another name. psql:good-rows.sql:20: ERROR:  duplicate key value violates unique constraint "tax_case_one_per_issue"` / `- Step 6: refusals.md waits for the good rows.` |
| one-sided closing rule (blank slips through) | `Not yet: 2 left.` / `- Steps 3 and 4, tax_case: sentence 5: a closed case with an empty closing date is accepted; sentence 5: an open case with a closing date is accepted; sentence 5: a case on hold with a closing date is accepted.` / `- Step 6, refusals.md: change 2 is accepted by your tables, so no rule refuses it yet.` |
| closing rule in one direction only | `Not yet: 1 left.` / `- Steps 3 and 4, tax_case: sentence 5: an open case with a closing date is accepted; sentence 5: a case on hold with a closing date is accepted.` |
| status may be empty | `Not yet: 1 left.` / `- Steps 3 and 4, tax_case: sentence 11: a case with no status is accepted; sentence 11: a case with a closing date and no status is accepted.` |
| no list of statuses | `Not yet: 1 left.` / `- Steps 3 and 4, tax_case: sentence 4: a status that is not one of the three is accepted.` |
| payment with no foreign key | `Not yet: 2 left.` / `- Steps 3 and 4, payment: sentence 6: a payment on a case that does not exist is accepted.` / `- Step 6, refusals.md: change 3 is accepted by your tables, so no rule refuses it yet.` |
| payment case_id may be empty | `Not yet: 1 left.` / `- Steps 3 and 4, payment: sentence 6: a payment on no case is accepted.` |
| payment with no primary key | `Not yet: 1 left.` / `- Steps 3 and 4, keys: payment has no primary key.` |
| payment keyed by its case and date | `Not yet: 1 left.` / `- Steps 3 and 4, keys: the primary key of payment is payment_id, case_id, paid_on, not its generated key, payment_id.` |
| tax_case with no primary key | `Not yet: 3 left.` / `- Steps 3 and 4: schema.sql stops with an error: psql:schema.sql:46: ERROR:  there is no unique constraint matching given keys for referenced table "tax_case"` / `- Step 5: the good rows wait for the tables.` / `- Step 6: refusals.md waits for the tables.` |
| tax_case with UNIQUE in place of its primary key | `Not yet: 1 left.` / `- Steps 3 and 4, keys: tax_case has no primary key.` |
| amount >= 0 | `Not yet: 1 left.` / `- Steps 3 and 4, payment: sentence 7: a payment of 0.00 is accepted.` |
| posted_on NOT NULL | `Not yet: 2 left.` / `- Step 5: a good row is refused, so a rule is too strict, or a column has another name. psql:good-rows.sql:23: ERROR:  null value in column "posted_on" of relation "payment" violates not-null constraint` / `- Step 6: refusals.md waits for the good rows.` |
| unnamed check | `Not yet: 1 left.` / `- Steps 3 and 4: these rules have the names PostgreSQL gives when you give none, or names like them: payment_amount_check. Write CONSTRAINT and a name that says the rule.` |
| amount numeric | `Not yet: 1 left.` / `- Steps 3 and 4, types: payment.amount is numeric, not numeric(12,2).` |
| ON DELETE CASCADE on the case | `Not yet: 2 left.` / `- Steps 3 and 4, tax_case: sentence 10: the removal of a return that has cases is accepted.` / `- Step 6, refusals.md: change 4 is accepted by your tables, so no rule refuses it yet.` |
| assignment keyed by case alone | `Not yet: 2 left.` / `- Step 5: a good row is refused, so a rule is too strict, or a column has another name. psql:good-rows.sql:29: ERROR:  duplicate key value violates unique constraint "case_assignment_once_per_worker"` / `- Step 6: refusals.md waits for the good rows.` |
| assignment with no key | `Not yet: 2 left.` / `- Steps 3 and 4, keys: case_assignment has no primary key.` / `- Steps 3 and 4, case_assignment: sentence 8: a worker assigned to the same case twice is accepted.` |
| selection as one-to-many (key of its own) | `Not yet: 2 left.` / `- Steps 3 and 4: these rules have the names PostgreSQL gives when you give none, or names like them: examination_selection_pkey. Write CONSTRAINT and a name that says the rule.` / `- Steps 3 and 4, examination_selection: sentence 9: a return selected twice is accepted.` |
| selection with its own key and a UNIQUE link (accepted) | `Done: your tables accept the good rows, refuse every bad change this check knows, and are committed on your branch.` / `Finished early: tax_case also keeps referred_from, and refuses a case that does not exist.` |
| selection with a key of its own and no UNIQUE | `Not yet: 1 left.` / `- Steps 3 and 4, examination_selection: sentence 9: a return selected twice is accepted.` |
| closing rule written the other way round (accepted) | `Done: your tables accept the good rows, refuse every bad change this check knows, and are committed on your branch.` / `Finished early: tax_case also keeps referred_from, and refuses a case that does not exist.` |
| case_id not generated | `Not yet: 2 left.` / `- Step 5: a good row is refused, so a rule is too strict, or a column has another name. psql:good-rows.sql:13: ERROR:  column "case_id" of relation "tax_case" is not an identity column` / `- Step 6: refusals.md waits for the good rows.` |
| a column with another name | `Not yet: 3 left.` / `- Steps 3 and 4, types: tax_case has no column opened_on.` / `- Step 5: a good row is refused, so a rule is too strict, or a column has another name. psql:good-rows.sql:16: ERROR:  column "opened_on" of relation "tax_case" does not exist` / `- Step 6: refusals.md waits for the good rows.` |
| payment before tax_case | `Not yet: 3 left.` / `- Steps 3 and 4: schema.sql stops with an error: psql:schema.sql:39: ERROR:  relation "tax_case" does not exist` / `- Step 5: the good rows wait for the tables.` / `- Step 6: refusals.md waits for the tables.` |
| referred_from with no foreign key (still Done) | `Done: your tables accept the good rows, refuse every bad change this check knows, and are committed on your branch.` / `Finished early: referred_from should accept case 1042 and refuse case 9042, which does not exist.` |
| referred_from `NOT NULL`, its foreign key with no name (still Done) | `Done: your tables accept the good rows, refuse every bad change this check knows, and are committed on your branch.` / `Finished early: referred_from works, but its rule has the name PostgreSQL gives, tax_case_referred_from_fkey. Write CONSTRAINT and a name that says the rule.` / `Finished early: referred_from must have a value on every row, and the good rows have none. Which case would a case that came from no other case name?` |
| referred_from with no foreign key, and amount >= 0 | `Not yet: 1 left.` / `- Steps 3 and 4, payment: sentence 7: a payment of 0.00 is accepted.` |
| relationships: case and worker one-to-many | `Not yet: 1 left.` / `- Step 2, relationships.md: tax_case and case_worker: the kind is "one-to-many". Read its sentence from both ends.` |
| relationships: the many side first | `Not yet: 1 left.` / `- Step 2, relationships.md: payment and tax_case: put the "one" table first.` |
| relationships: case_assignment as two rows | `Not yet: 1 left.` / `- Step 2, relationships.md: 1 of the 4 relationships is not there yet. Also, a row names case_assignment. Name the two things it links.` |
| relationships: a wrong sentence | `Not yet: 1 left.` / `- Step 2, relationships.md: tax_return and examination_selection: sentence 1 does not state this relationship.` |
| relationships: the stretch's tax_case to tax_case row (accepted) | `Done: your tables accept the good rows, refuse every bad change this check knows, and are committed on your branch.` / `Finished early: tax_case also keeps referred_from, and refuses a case that does not exist.` |
| relationships: that row as many-to-many (still Done) | `Done: your tables accept the good rows, refuse every bad change this check knows, and are committed on your branch.` / `Finished early: in relationships.md, tax_case and tax_case: the kind is "many-to-many". Read it from both ends: the case referred from, and the cases that came from it.` |
| relationships: that row, with no referred_from in the schema | `Not yet: 1 left.` / `- Step 2, relationships.md: no sentence states a relationship between tax_case and tax_case.` |
| refusals: a wrong sentence | `Not yet: 1 left.` / `- Step 6, refusals.md: change 2: it does not break sentence 4.` |
| refusals: the whole ERROR line pasted (accepted) | `Done: your tables accept the good rows, refuse every bad change this check knows, and are committed on your branch.` / `Finished early: tax_case also keeps referred_from, and refuses a case that does not exist.` |
| refusals: a blank rule | `Not yet: 1 left.` / `- Step 6, refusals.md: change 1: the rule is blank.` |
| an extra rule, posted on or after paid (accepted) | `Done: your tables accept the good rows, refuse every bad change this check knows, and are committed on your branch.` / `Finished early: tax_case also keeps referred_from, and refuses a case that does not exist.` |
| refusals: an old name | `Not yet: 1 left.` / `- Step 6, refusals.md: change 1: your tables name another rule now. Run it again, and read the name in the line that holds ERROR:.` |
| nothing committed | `Not yet: 1 left.` / `- Step 7: no commit on case-tables holds your schema.sql yet.` |
| a change after the commit | `Not yet: 1 left.` / `- Step 7: not everything is committed: M schema.sql. Use git add and git commit.` |
| committed on main | `Not yet: 5 left.` / `- Step 2, relationships.md: 4 of the 4 relationships are not there yet.` / `- Steps 3 and 4: schema.sql does not make these tables yet: payment, case_assignment, examination_selection.` / `- Step 5: the good rows wait for the tables.` / `- Step 6: refusals.md waits for the tables.` / `- Step 7: you are on main. Make your branch: git switch -c case-tables` |
| good-rows.sql changed | `Not yet: 1 left.` / `- Step 7: a supplied file was changed. Get it back: git restore --source=main requirement.md good-rows.sql changes more-changes   Then commit.` |
| connect.sh not loaded | `Not yet: this terminal does not know where the database is. In work, run: source ../../../connect.sh   Then run this check again.` |
| the server is not there | `Not yet: the database server did not answer as it should. Tell your trainer. It said: createdb: error: connection to server at "localhost" (127.0.0.1), port 5999 failed: Connection refused` |

## Trainer gaps

- Not run on a course workstation yet. Test there: `psql`, `createdb` and `dropdb` are installed; the server answers with the line in `week-02/connect.sh`; it asks for no password; the learner's role may create a database; and its version's messages match the table above.
- Each learner needs a database server of their own. On a shared server, one learner's `dropdb casework` removes everybody's.
- If the server is somewhere else, change the one line in `week-02/connect.sh`. Nothing else names it.
