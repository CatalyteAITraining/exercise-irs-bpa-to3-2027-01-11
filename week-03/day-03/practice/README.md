# Practice: today's demos and "Your turn" slides

Not an exercise, and nothing checks it. The slides tell you what to type and what to run, and when. The data is made up.

There are two small projects, each with a database of its own, so nothing here touches your exercises.

## `classes-and-tables`: classes for tables, your own SQL, and one transaction

In a terminal in the course folder:

```sh
source week-02/connect.sh
cd week-03/day-03/practice/classes-and-tables
dropdb --if-exists practice
createdb practice
psql -d practice -v ON_ERROR_STOP=1 -f db/tables.sql -f db/rows.sql
```

You should see `CREATE TABLE` eight times, and `INSERT 0 3` at the end.

The program runs one demo and stops. The last word names the demo:

```sh
./mvnw -q spring-boot:run -Dspring-boot.run.arguments=save-new
```

| Part of the day | Last word | Look for |
|---|---|---|
| A class for a table | `save-new` | an `insert` without a number, and the number the database gave |
| Point one class at another | `lazy` | two queries, the second sent by a get method |
| A store that uses a repository | `store` | one query, and a record with no tie to the table |
| Two workers, one number | `same-key` | a `select`, then an `update` |
| Count the queries | `list`, then `list-joined` | 5 queries, then 1 |
| Your own SQL | `count` | your SQL, with a `?` where `:status` stood, and a record for each row |
| An `INSERT` that gives back its key | `returning` | one `insert`, and the number the database made |
| All or nothing | `add-worker` | the `insert` is sent, with `@Transactional` and without it |

Lines that start with `>>` are the program's own. The others are the SQL it sent. In that SQL, `fr1_0` and `t1_0` are short names that Hibernate makes up, and a `?` stands where a value was sent. After `same-key` and `add-worker`, look in the table:

```sh
psql -d practice -c "SELECT * FROM case_worker ORDER BY worker_no"
```

What you type yourself, in `src/main/java/practice`:

| Your turn | Files | You should see |
|---|---|---|
| A class for `case_note` | `CaseNote.java`, new | with no demo named, `>> Name a demo` |
| A repository, and one more part for a view | `CaseNoteRepository.java`, new; `TaxpayerView.java`; `TaxpayerStore.java` | `>> Name a demo`; then `store` prints `ref=TP-0104` |
| What the cases owe | `IssueReport.java`, `IssueCount.java` | `count` prints `owed=3650.00` for `income mismatch` |
| `@Transactional` | `NewWorkerService.java` | after `add-worker`, no `W21` in the table |

Before you run `add-worker` a second time, delete the worker:

```sh
psql -d practice -c "DELETE FROM case_worker WHERE worker_no = 'W21'"
```

A class that does not compile stops every demo. The two new files are in `../answers/practice/`. To copy them, in this folder's `classes-and-tables`:

```sh
cp ../../answers/practice/CaseNote*.java src/main/java/practice/
```

For **two rows, two terminals**, open `psql -d practice` in both, and type this in the first:

```sql
BEGIN;
INSERT INTO case_worker (worker_no, worker_name, office) VALUES ('W21', 'Jo Park', 'Dayton');
INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) VALUES (1044, 'W21', '2027-01-27', 'lead');
SELECT * FROM case_worker WHERE worker_no = 'W21';
```

Type the `SELECT` in the second terminal too. It needs `source week-02/connect.sh` first, in the course folder. Then type `ROLLBACK;` in the first, and look again. `\q` leaves `psql`.

To put the database back, run the last three commands of the first block. To put the supplied files back, in the course folder: `git restore week-03/day-03/practice`. It removes your changes to them, and leaves your new files.

## `migrations`: files that run once

In a terminal in the course folder:

```sh
source week-02/connect.sh
cd week-03/day-03/practice/migrations
dropdb --if-exists migrations
createdb migrations
./mvnw -q spring-boot:run
```

You should see `Successfully applied 2 migrations`. Run the last line again: `No migration necessary.` Then add a third file, and run it:

```sh
cp next/V3__notice.sql src/main/resources/db/migration/
./mvnw -q spring-boot:run
```

You should see `now at version v3`. Now take the two words `NOT NULL` after `subject text` out of `src/main/resources/db/migration/V3__notice.sql`, save it, and run once more. You should see `Migration checksum mismatch for migration version 3`. The two numbers under it are the checksum of the file that ran, and of the file as it is now.

To correct a file that has run, put `NOT NULL` back, and run: `No migration necessary.` Then write the correction in a new file beside it, with the next number in its name:

```sql
ALTER TABLE notice RENAME COLUMN subject TO title;
```

Run once more. You should see `now at version v4`. One right name is in `../answers/practice/`.

For a new required column, open `psql -d migrations` and type the statements of `next/required-column.sql`, one at a time. The first is refused, and that is meant.

To start again, delete your `V3` and `V4` files from `src/main/resources/db/migration`, run `./mvnw -q clean`, and then the last three commands of the first block here.
