# Exercise 2: Both saves, or neither

**Goal:** After this exercise, you can add a table with a migration, and make two saves hold together.

**Scenario:** The desk wants its late-payment penalties in a table. Each penalty comes with a note that explains it, and one without the other is no use to anybody. You add the table, save the penalty, and then make the second save fail, to see what stays behind. The desk and its data are made up.

**Where you work:** the folder `week-03/day-03/exercise-02-both-saves-or-neither` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project. It is this morning's service, finished, so you need nothing of your own. First stop any service that still runs, with **Ctrl+C** in its terminal. Then, in a terminal:

```sh
source ../../../week-02/connect.sh
java Check.java
```

You should see `Not yet: 3 left.` after about half a minute.

Errors are part of this exercise. Two of its steps are meant to be refused.

**What you have:**

- `desk-page.md`: the desk's words for the new table. The column names are given.
- In `src/main/resources/db/migration`: `V1` makes the desk's tables, and `V2` adds the rows. Both are released, so never change them.
- In `src/main/java/casedesk/penalties`: yesterday's service, whose penalties are still in memory. `JdbcCaseNotes` is new and ready: it saves the note in the table `case_note`.
- `bad-rows/`: three rows that your table should refuse. `requests/`: two requests to send.
- `decisions.md`, with lines for you to finish. `Check.java`: the check. It works on a copy, in a database of its own, `casedesk_check`.

**What you need to know first:**

- A migration's name is `V`, a number, two underscores, some words, `.sql`. The service runs the new ones at its start, in order, each one once.
- Hibernate then compares the classes with the tables. A whole number in Java, `int`, needs `integer` in the table, a `BigDecimal` needs `numeric`, and a `LocalDate` needs `date`.
- `CONSTRAINT <name>` in front of `PRIMARY KEY`, `UNIQUE`, `FOREIGN KEY` or `CHECK` names the rule.
- Each repository method and each `JdbcClient` statement is saved by itself, unless a transaction is already open.
- `@Transactional` opens a transaction when the method is called, and commits when it returns. If the method throws, everything in it is undone. Its import is `org.springframework.transaction.annotation.Transactional`.

**Done when:** `java Check.java` prints a line that starts `Done:`.

It looks for these:

- From an empty database, the service builds the tables, with yours. `V1` and `V2` are unchanged.
- Your table takes a good row and refuses a row that breaks one of the page's rules. Each rule the page asks a name for has one of yours.
- A good request leaves one penalty and one note. A request whose note is refused leaves neither.
- `decisions.md` has your numbers from steps 4 to 6, and both sentences. The check cannot judge your reasons.

### Step 1. Let the service build its database

Why: from now on nobody runs the SQL files by hand.

First terminal, in the exercise folder. Make the database empty, then start the service and leave it running. There is no `dev` this time:

```sh
source ../../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run
```

You should see `Successfully applied 2 migrations to schema "public", now at version v2`, and then `Started CaseDeskApplication`. Open a second terminal with **+**, and look at what Flyway wrote down:

```sh
source ../../../week-02/connect.sh
psql -d casedesk -c "SELECT version, description, success FROM flyway_schema_history"
```

You should see one row for each file.

### Step 2. Write the next migration

Why: the table's own rules hold for every program that writes to it, not only for yours.

File: `src/main/resources/db/migration/V3__late_payment_penalty.sql`, a new file. Write one `CREATE TABLE`, from the names and rules in `desk-page.md`. You choose the types. `V1__case_desk_tables.sql` shows how the desk names its rules.

First terminal: stop the service and start it again. You should see `Successfully applied 1 migration` and `now at version v3`. Then offer the table three bad rows, in the second terminal:

```sh
psql -d casedesk -f bad-rows/second-penalty.sql
psql -d casedesk -f bad-rows/no-such-case.sql
psql -d casedesk -f bad-rows/not-late.sql
```

You should see one `ERROR` for each file, with the name of your rule in it. Each file ends with `ROLLBACK`, so nothing stays.

If you want to change `V3` after it ran, the next start says `Migration checksum mismatch`. The file is only on your machine, so stop the service, make the database empty again with step 1's `dropdb` and `createdb`, and start.

### Step 3. Save the penalty in the table

Why: the penalty should outlive the service, as the cases do since this morning.

1. File: `src/main/java/casedesk/penalties/LatePaymentPenalty.java`. Map it to the table. Leave `caseId` an `int`: this service needs only the case's number. The database gives the penalty's number now, so take out `setPenaltyId`. The old store shows a red mark until you delete it in part 4.
2. File: `src/main/java/casedesk/penalties/PenaltyRepository.java`, a new file. Besides saving, it answers whether a case has a penalty. A method's name can start with `existsBy`, and it gives back a `boolean`.
3. File: `src/main/java/casedesk/penalties/JpaPenaltyStore.java`, a new file. It implements `PenaltyStore` with your repository, as `JpaCaseStore` does for the cases.
4. Delete `src/main/java/casedesk/penalties/InMemoryPenaltyStore.java`.

First terminal: stop the service and start it again. You should see `Started CaseDeskApplication`. If you see `Schema validation`, the class and the table disagree about the column it names.

### Step 4. Make the second save fail, and look

Why: a request that succeeds would look the same with a transaction or without one.

Look at `requests/unknown-worker.json`. Worker number `W99` has the right form, but nobody at the desk has it. The service does not look the worker up: the database holds that rule, on the table `case_note`. Follow the request through `PenaltyController` and `PenaltyService`, and find the two saves. File: `decisions.md`. Write what you expect in each table after this request, on the first line. A wrong guess is fine.

Second terminal:

```sh
curl -i -H 'Content-Type: application/json' -d @requests/unknown-worker.json http://localhost:8080/api/cases/1050/penalties
psql -d casedesk -c "SELECT penalty_id, case_id, months, amount FROM late_payment_penalty WHERE case_id = 1050"
psql -d casedesk -c "SELECT note_id, case_id, worker_no, note FROM case_note WHERE case_id = 1050"
```

You should see `409` and `DATABASE_RULE`, and then what is in the two tables. The caller was told no. Do the tables agree?

File: `decisions.md`. Write the two numbers of rows on the line for the first try.

### Step 5. Clear up, and put the transaction where it belongs

Why: the penalty that is left over would stop your second try. The service would answer `PENALTY_EXISTS` before it saves anything, and that proves nothing.

Second terminal:

```sh
psql -d casedesk -c "DELETE FROM late_payment_penalty WHERE case_id = 1050"
```

You should see `DELETE 1`.

Now decide which one method should have the transaction round it, and put `@Transactional` there. First terminal: stop the service and start it again. Then send the same request and look again, with step 4's three commands.

You should see the same `409`. Look in both tables: do they agree with the answer this time? If a penalty is still there, think again about the method. Write the two numbers on the line for the second try.

### Step 6. Send a good request

Why: the transaction must keep both rows as surely as it undoes both.

Second terminal:

```sh
curl -i -H 'Content-Type: application/json' -d @requests/good.json http://localhost:8080/api/cases/1050/penalties
```

You should see `201`, 3 months and `22.20`. Look in both tables again, with step 4's last two commands: one penalty and one note. File: `decisions.md`. Write the penalty's `penalty_id` on its line. The penalty's number is not 1. Every try used up a number, also the rows that were refused or rolled back, and PostgreSQL does not give a number twice. A gap is not a lost penalty.

### Step 7. Say why, and run the check

Why: the next person who changes this method needs to know what must stay together.

File: `decisions.md`. Finish the last two sentences: what your two looks show, in your own numbers, and why the transaction would not help if it were only on the store's `save`. Keep the words that are there, because the check looks for them. Then, in the second terminal:

```sh
java Check.java
```

You should see a line that starts `Done:`. After `Not yet:`, each line names the step to go back to.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet: run this check in the exercise folder` or `Not yet: the check cannot reach the database server`.** The button can run the check from another folder, or in a terminal that has not loaded the connection. Type `java Check.java` in your own terminal, in this folder, after `source ../../../week-02/connect.sh`.
- **This exercise's whole folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-03/day-03/exercise-02-both-saves-or-neither` there. If only a supplied file is gone, start again with the last item in this list.
- **`Found non-empty schema(s) "public" but no schema history table`**: the database still has this morning's tables. Stop the service, and do step 1 again.
- **`Migration of schema "public" to version "3 - late payment penalty" failed!`**: the SQL has a mistake, and the line with `ERROR` names it. Nothing was kept, so correct the file and start again.
- **The service starts, but still says version 2**: look at the file's name. It needs a capital `V` and two underscores.
- **`Found more than one migration with version 3`**: you renamed the file, and the old copy is still in the build. Stop the service, run `./mvnw clean`, and start.
- **`409` and `PENALTY_EXISTS`**: a penalty is left on case 1050. Delete it with step 5's command.
- **The penalty is still left over after step 5**: did you start the service again after the change?
- **`dropdb` says the database is being accessed by other users**: stop the service first.
- **You want to start again.** Stop the service. In the exercise folder, run `python3 ../../../reset.py week-03/day-03/exercise-02-both-saves-or-neither`. It removes your changes. Then do step 1 again.

### Finished early?

1. Add a public method to `PenaltyService` that only calls `record`, and gives back its answer. Let `PenaltyController` call the new method. Send the request with `W99` to case 1051, and predict what stays in the tables. Then look. Undo this before you run the check again.
2. The desk now wants to know how each return arrived, `paper` or `online`, in a new column of `tax_return` that must have a value. All the old ones came on paper. Write `V4` for it. The table has rows, so think about the order.

### Afterwards, together

1. The caller got the same `409` twice. How would the desk have found out about the first one?
2. Whose job is it to know that nobody has the number `W99`: the check on the request, the service or the database? What does each choice cost?
3. Where in a program of yours do two updates have to hold together, and what makes sure of it today?
