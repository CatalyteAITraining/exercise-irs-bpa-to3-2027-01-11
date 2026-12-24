# Exercise 1: A view and a procedure for the case desk

**Goal:** After this exercise, you can put a query behind a name that others read like a table, and write a procedure that changes one row or refuses.

**Scenario:** The head of the case desk has two requests: one place to look up the money, and one safe way to close a case. You turn the desk's page, `desk-page.md`, into a view and a procedure. All the data is made up.

**Where you work:** the folder `week-03/day-01/exercise-01-a-view-and-a-procedure-for-the-case-desk` in the course folder. In VS Code, open the day's folder, `week-03/day-01`, with **File** > **Open Folder**, and keep it open all day. The examples in `practice` then stay in the list of files beside your exercise. Commands go in a terminal (**Terminal** > **New Terminal**). It starts in the day's folder. AI tools: none.

**Start from:** the supplied folder. In each new terminal, first go to the exercise's folder and load the connection:

```sh
cd exercise-01-a-view-and-a-procedure-for-the-case-desk
source ../../../week-02/connect.sh
java Check.java
```

You should see `Not yet: 4 left.` Type the check's command in the terminal. Don't use the editor's run button.

**What you have:**

- `desk-page.md`, what the desk asks for, in its own words. It is what the check goes by.
- `setup.sql`, which builds the desk's seven tables from `schema.sql` and `rows.sql`.
- `case-money.sql`, `close-case.sql` and `notes.md`, which you write in. Each is begun for you.

**What you need to know first:**

- `CREATE VIEW <name> AS`, then a `SELECT`, gives the query a name. You read the view like a table, and it runs its query each time. It stores no rows.
- `GROUP BY <columns>` makes one line of all the rows that have the same values in those columns.
- `LEFT JOIN` keeps a row that has no partner. `count(<column>)` counts only the rows where that column has a value. `COALESCE(<value>, 0)` gives 0 in place of `NULL`.
- A procedure is a list of statements that the database keeps under a name. You run it with `CALL`. This is the shape:

  ```sql
  CREATE PROCEDURE <name>(<parameter> <type>, <parameter> <type>)
  LANGUAGE plpgsql
  AS $$
  DECLARE
      <variable> <type>;
  BEGIN
      <statements>
  END;
  $$;
  ```

- After an `UPDATE`, `GET DIAGNOSTICS <variable> = ROW_COUNT;` puts the number of rows it changed in the variable. An `UPDATE` that finds no row is not an error.
- `IF <condition> THEN` ... `END IF;` runs statements only when the condition is true.
- `RAISE EXCEPTION '<text with %>', <value>;` stops the procedure with an error, and puts the value where the `%` is. Everything the call had changed is undone.

**Done when:** `java Check.java`, typed in the terminal in the exercise's folder, prints a line with `Done:` at its start.

It looks for these:

- `case-money.sql` says how many rows you expected, right or wrong. Its view gives the right lines, and is still right after a payment comes in.
- `close-case.sql` makes a procedure that closes the right case, and refuses the others with an error that is true and names the case number. The check tries more cases than you do. It cannot judge every wording, so read your message against each case.
- Your database `closing` is as the four calls leave it, and `notes.md` holds what you saw after each one.
- `notes.md` also says where you would keep the closing rule. The check cannot judge your reason.

Errors are part of this exercise. In step 4, some calls should fail when your procedure is right. Read the message first.

### Step 1. Build the database and read the page

Why: the page has rules that the tables do not show.

Read `desk-page.md`. Then, in the terminal:

```sh
dropdb --if-exists closing
createdb closing
psql -d closing -f setup.sql
psql -d closing -c "SELECT case_id, status, closed_on, balance_due FROM tax_case ORDER BY case_id"
psql -d closing -c "SELECT case_id, amount FROM payment ORDER BY case_id"
```

You should see `Ready: 12 cases, 6 payments.`, then the two lists.

### Step 2. Write the view

Why: three people write this query every morning. After this, it is written once.

File: `case-money.sql`. After `Rows I expect`, on the same line, write in digits how many lines the view should give. Then write the view under the line that is given. It can help to get the `SELECT` right on its own before `CREATE VIEW` goes in front of it.

Terminal:

```sh
psql -d closing -f case-money.sql
psql -d closing -c "SELECT * FROM case_money ORDER BY case_id"
```

You should see `DROP VIEW`, `CREATE VIEW` and your lines. The first time, a notice also says that `case_money` does not exist yet. Compare one case with three payments, and one with none, with the list of payments in step 1.

### Step 3. Write the procedure

Why: a rule that people follow by hand is sometimes forgotten.

File: `close-case.sql`. Before you write, find in the desk's page everything that must be true before a case may be closed. Then decide what the procedure does when one of these is not true.

Terminal:

```sh
psql -d closing -f close-case.sql
```

You should see `DROP PROCEDURE` and `CREATE PROCEDURE`. The first time, a notice also says that `close_case()` does not exist yet. The database has checked the form of your procedure. It has not run it.

### Step 4. Call it on four cases, and look at each one afterwards

Why: `CALL` tells you that it ran. Only the table tells you what it did.

Before each call, decide what you expect, and write it on paper. Then run both lines. The first is the call, and the second shows the case's row.

Terminal, case 1050:

```sh
psql -d closing -c "CALL close_case(1050, '2027-01-25')"
psql -d closing -c "SELECT case_id, status, closed_on FROM tax_case WHERE case_id = 1050"
```

Case 1042:

```sh
psql -d closing -c "CALL close_case(1042, '2027-01-25')"
psql -d closing -c "SELECT case_id, status, closed_on FROM tax_case WHERE case_id = 1042"
```

Case 1052:

```sh
psql -d closing -c "CALL close_case(1052, '2027-01-25')"
psql -d closing -c "SELECT case_id, status, closed_on FROM tax_case WHERE case_id = 1052"
```

Case 1099:

```sh
psql -d closing -c "CALL close_case(1099, '2027-01-25')"
psql -d closing -c "SELECT case_id, status, closed_on FROM tax_case WHERE case_id = 1099"
```

File: `notes.md`. After each call, write what the second line showed.

You should see, for each call, either `CALL`, or `ERROR:` and your own message. A second call on 1050 is refused, because the case is closed by then.

If a case changed that should not have, correct `close-case.sql`. The wrong change is still in the table, so go through these again:

1. The first three commands of step 1, which build the database again.
2. Both your files.
3. The four calls.

### Step 5. Say where the rule belongs, and run the check

Why: this rule can live in the database, as this procedure, or in the Java service. Somebody has to decide.

File: `notes.md`, its last line. Write `database` or `service`, and your reason. Terminal:

```sh
java Check.java
```

You should see a line with `Done:` at its start. If not, each line names its step.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet: this terminal does not know` or `Not yet: run this check in the exercise folder`.** The button can run the check in another terminal or folder. In the terminal where you loaded the connection, in this folder, type `java Check.java`.
- **A supplied file is missing**, such as `rows.sql` or `notes.md`. Copy your own files to another place, then use the last command in this list. It puts every file back as supplied, yours too.
- **This exercise's whole folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-03/day-01/exercise-01-a-view-and-a-procedure-for-the-case-desk` there.
- **The error says `connection to server` and `failed`**: run `source ../../../week-02/connect.sh` in this terminal. If it stays, tell your trainer.
- **`setup.sql: No such file or directory`**, or `Could not find or load main class`: the terminal is in another folder. Open a new terminal, and type the two lines at the top of this page again: `cd` and `source`.
- **`syntax error at or near`**: the word it names is where the database gave up. The mistake is there or just before it, often a missing comma or semicolon. `LINE` counts from `CREATE`, not from the top of the file.
- **`unterminated dollar-quoted string`**: the body starts with `$$` and must end with `$$;`.
- **`column reference "case_id" is ambiguous`**: two things have that name. Give your parameters names of their own, such as `p_case_id`.
- **`procedure close_case(integer, unknown) does not exist`**: the procedure was not made, or it does not take a case number and a date, in that order.
- **`dropdb` says the database is being accessed by other users**: a `psql` is open in another terminal. Type `\q` there.
- **You want to start again**: run `cd ../../..`, then `python3 reset.py week-03/day-01/exercise-01-a-view-and-a-procedure-for-the-case-desk`.

### Finished early?

1. In a file of your own, write a procedure that closes every open case of one tax year that owes nothing, on a stated date, and says how many it closed. Try it on 2024, then on 2023. Should it stop with an error when it finds none?
2. Build the database again as in step 1, and run `close-case.sql`. Close case 1051 on `2026-01-05`, before it was opened. Does anything stop it? Decide where that rule should go, and why. Afterwards, the check asks for step 4's four calls again.
3. Look up `SELECT INTO` in PostgreSQL's page on PL/pgSQL's basic statements. Use it to say in the message which rule stopped the call.

### Afterwards, together

1. What did each refused call leave in the table, and how do you know?
2. A colleague's procedure looks only at what the case owes. Which case does it change wrongly, and who would notice?
3. Where would you keep the closing rule, and what would change your mind?
