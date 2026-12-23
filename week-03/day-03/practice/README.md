# Practice: today's demos and "Your turn" slides

Not an exercise, and nothing checks it. The slides tell you what to run, and when. The data is made up.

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

The program runs one demo and stops. The last word names the demo:

```sh
./mvnw -q spring-boot:run -Dspring-boot.run.arguments=save-new
```

| Part of the day | Last word | Look for |
|---|---|---|
| A class for a table | `save-new` | an `insert` without a number, and the number the database gave |
| Point one class at another | `lazy` | two queries, the second sent by a getter |
| A store that uses a repository | `store` | one query, and a record with no tie to the table |
| Two workers, one number | `same-key` | a `select`, then an `update` |
| Count the queries | `list`, then `list-joined` | 5 queries, then 1 |
| Your own SQL | `count` | your SQL, with a `?` where `:status` stood, and a record for each row |
| An `INSERT` that gives back its key | `returning` | one `insert`, and the number the database made |
| All or nothing | `without`, then `with` | the `insert` is sent both times |

Lines that start with `>>` are the program's own. The others are the SQL it sent. After `same-key`, `without` and `with`, look in the table:

```sh
psql -d practice -c "SELECT * FROM case_worker ORDER BY worker_no"
```

For **two rows, two terminals**, open `psql -d practice` in both, and type this in the first:

```sql
BEGIN;
INSERT INTO case_worker (worker_no, worker_name, office) VALUES ('W21', 'Jo Park', 'Dayton');
INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) VALUES (1044, 'W21', '2027-01-27', 'lead');
SELECT * FROM case_worker WHERE worker_no = 'W21';
```

Type the `SELECT` in the second terminal too. Then type `ROLLBACK;` in the first, and look again. `\q` leaves `psql`.

To start again, run the last three commands of the first block.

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

You should see `now at version v3`. Now take the two words `NOT NULL` after `subject text` out of `src/main/resources/db/migration/V3__notice.sql`, save it, and run once more. You should see `Migration checksum mismatch for migration version 3`.

For a new required column, open `psql -d migrations` and type the statements of `next/required-column.sql`, one at a time. The first is refused, and that is meant.

To start again, delete your copy of `V3__notice.sql`, run `./mvnw -q clean`, and then the last three commands of the first block here.
