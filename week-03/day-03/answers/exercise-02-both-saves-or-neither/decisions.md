# Exercise 2: Both saves, or neither: the answer

The answer is in `finished/`: `V3__late_payment_penalty.sql`, the entity, its repository, `JpaPenaltyStore`, `PenaltyService` with one `@Transactional`, and the numbers and sentences. `InMemoryPenaltyStore` is deleted. `commands.sh` puts the answer into a copy of the starter and runs the check. The reading is the day's (week 3, day 3).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| A new file, `V3` | `V1` and `V2` have run elsewhere, and Flyway compares each file with what ran | § Build the tables from numbered files |
| `penalty_id` made by the database | a typed or borrowed key could replace a penalty; the page asks for a number of its own | § Write a class for a table |
| `case_id` is a plain `int` in the class | the service needs only the number, and never walks from a penalty to its case | § Point one class at another |
| `@Transactional` on `PenaltyService.record` | it is the one method that does the whole piece of work: the checks, the penalty and the note | § Put the boundary round one piece of work |

## The table: each rule, and what holds it

| The desk's rule | In `V3` |
|---|---|
| 1. A number of its own, that nobody types | `GENERATED ALWAYS AS IDENTITY`, `PRIMARY KEY` |
| 2. On a case the desk has | `FOREIGN KEY (case_id) REFERENCES tax_case (case_id)` |
| 3. At most one on a case | `UNIQUE (case_id)` |
| 4. Every column has a value | `NOT NULL` |
| 5. Paid after the day it was due | `CHECK (paid_on > due_on)` |
| 6. More than zero | `CHECK (amount > 0)` |

## What the walk shows

Run on 2026-12-23 on the writer's machine, with PostgreSQL 15 and Java 21.

| Step | Request | Answer | Penalties on 1050 | Notes on 1050 |
|---|---|---|---|---|
| 4 | `unknown-worker.json`, no transaction | `409` `DATABASE_RULE` | 1 | 0 |
| - | the same again, before the `DELETE` | `409` `PENALTY_EXISTS` | 1 | 0 |
| 5 | the same after the `DELETE`, with the transaction | `409` `DATABASE_RULE` | 0 | 0 |
| 6 | `good.json` | `201`, 3 months, `22.20` | 1 | 1 |

The good penalty's number depends on how many tries came before it.

## The answer set

| Work handed in | What the check said |
|---|---|
| the starter | `Not yet: 3 left.` |
| the answer; `@Transactional` on the class; the answer with a `V4` | `Done:` |
| no transaction, or one on the store's `save` | step 5: 1 penalty and 0 notes were left |
| the transaction on the controller | step 5: the service layer decides |
| a second penalty, an unknown case, tax paid on the day, 0.00 or empty months accepted | step 2, naming the row the table took |
| the case number as the key; a number that can be typed | step 2, naming the key |
| a rule without a name; amounts too small for the page | step 2, naming the rule or the amount |
| `double precision` for the amount | the service does not start: wrong column type |
| one underscore in the file's name | the service does not start: missing table |
| `V1` changed | step 1: put it back with `git restore` |
| penalties still in memory | step 3: `201`, and no row |
| 0 and 0 written for the first try | step 4: that is not what the step leaves |

## If time runs short

Whoever has no store at minute 35 copies three classes, because `JpaPenaltyStore` does not compile without the other two, and deletes the old store. `PenaltyService` is not copied: it holds step 5's answer. In the exercise folder:

```sh
A=../answers/exercise-02-both-saves-or-neither/finished/src/main
cp $A/java/casedesk/penalties/LatePaymentPenalty.java $A/java/casedesk/penalties/PenaltyRepository.java $A/java/casedesk/penalties/JpaPenaltyStore.java src/main/java/casedesk/penalties/
rm src/main/java/casedesk/penalties/InMemoryPenaltyStore.java
```

The classes need the table. If the learner has no `V3`, or the start says `Schema validation`, copy that file too, make the database empty with step 1's `dropdb` and `createdb`, and start the service:

```sh
cp $A/resources/db/migration/V3__late_payment_penalty.sql src/main/resources/db/migration/
```

Then go on with step 4.

## Finished early

1. The penalty stays on case 1051, and there is no note. Spring opens the transaction when a call comes from outside the object, and `record` was called from inside it. Run on 2026-12-23.
2. `ADD COLUMN received_by text`, then `UPDATE tax_return SET received_by = 'paper'`, then `SET NOT NULL`, then a `CHECK` with a name for the two values. In one step, the required column is refused, because the old rows have no value. Run on 2026-12-23.

## Afterwards, together

1. Not from the answer: both times it was the same. Only by looking in the tables, or when the next request for that case said `PENALTY_EXISTS`.
2. The edge can only check the number's form. The service could look the worker up and give a clearer answer, for one more query, and the worker could still be deleted in between. Nothing gets past the database, but its answer says little. Many teams use the last two together.
3. The learners' own examples. Ask what happens there when the job stops between the two updates.

## Trainer gaps

- Not run on a course workstation yet. Test there what exercise 1's list says.
- The check cannot judge the last two sentences. Read them in the recap.
