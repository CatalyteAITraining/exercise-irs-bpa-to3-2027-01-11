# Exercise 1: Fill the tables from a flat file

**Goal:** After this exercise, you can load a flat file into linked tables, tell a line with nothing to store from a line that is wrong, and change rows without touching others.

**Scenario:** The case desk sends a sheet of its cases each week. Each line repeats the case worker's name and office, and some cases have no worker yet. You store each fact once, in tables that refuse bad rows. Then a second sheet comes, with a wrong line in it. The course made up the desk and all its data.

**Where you work:** the folder `week-02/day-03/exercise-01-fill-the-tables-from-a-flat-file` in the course folder, opened in VS Code with **File** > **Open Folder**. Commands go in a VS Code terminal (**Terminal** > **New Terminal**), in this folder. AI tools: none.

**Start from:** the supplied folder. In each new terminal, type the first line once. It tells the terminal where the database server is.

```sh
source ../../connect.sh
java Check.java
```

You should see `Not yet: 4 left.`, and one line for each.

**What you have:**

- `files/sheet-1.csv` and `files/sheet-2.csv`: the two sheets, one line for each case and worker. Do not change them.
- `sheet-1.sql` and `sheet-2.sql`: each makes the desk's tables, adds its cases, and copies one sheet into the plain table `case_sheet`, which has no rules. Run them; do not edit them.
- `schema.sql`: the desk's seven tables. Read only `case_worker`, `tax_case` and `case_assignment`. You fill the first and the last.
- `load.sql`, `changes.sql`, `question.sql` and `notes.md`: yours to write.
- `expected/question.csv`: the right rows for step 6. Look at it only through `diff`.

**What you need to know first:**

- `INSERT INTO <table> (<columns>) SELECT <columns> FROM <other table>` adds one row for each row the `SELECT` returns. The columns go in the same order in both lists. For one row that you type yourself: `INSERT INTO <table> (<columns>) VALUES (<values>)`.
- `SELECT DISTINCT` returns each different row once.
- An empty place in the file is `NULL` in `case_sheet`. Test for it with `IS NULL` or `IS NOT NULL`.
- `UPDATE <table> SET <column> = <value>, <column> = <value> WHERE <condition>` and `DELETE FROM <table> WHERE <condition>` change every row that meets the condition, and print how many.
- `WHERE` keeps rows before they are grouped. `HAVING` keeps groups after.

**Done when:** `java Check.java` prints a line that starts `Done:`.

The check also tries `load.sql` on the second sheet, and on four bad lines of its own. A wrong line must reach the table and be refused by its rule.

### Step 1. Put the first sheet in the plain table

Why: once the lines are in a table, you can ask them questions before you store anything.

Terminal:

```sh
dropdb --if-exists loads
createdb loads
psql -d loads -v ON_ERROR_STOP=1 -f sheet-1.sql
psql -d loads -c "SELECT * FROM case_sheet ORDER BY case_id"
```

You should see `COPY 16`, then 16 lines. The first time, `dropdb` also says that the database does not exist. That is fine. If the lines fill more than one page, press the space bar for more, and `q` to leave. Some lines have a case and no worker yet.

Count two things in the lines before you go on: how many different workers there are, and how many assignments.

### Step 2. Load the case workers

Why: an assignment refers to a worker, so the workers must be there first.

File: `load.sql`. Under the first comment, write one `INSERT ... SELECT` that fills `case_worker` from `case_sheet`, with each worker once. Do not use `ON CONFLICT` in this file. If the sheet ever says two different things about one worker, the table must refuse it.

Terminal:

```sh
psql -d loads -v ON_ERROR_STOP=1 -f load.sql
```

You should see `INSERT 0` and your count of workers.

### Step 3. Load the assignments

Why: each line that holds an assignment is a fact of its own: who is on which case, since when, in which role.

File: `load.sql`. Under the second comment, write one `INSERT ... SELECT` that fills `case_assignment`. A line holds no assignment only when its worker, its date and its role are all empty. Leave out only those lines.

The workers are in the table already, so start from a new database. These four commands are the whole load, and you will type them again:

```sh
dropdb loads
createdb loads
psql -d loads -v ON_ERROR_STOP=1 -f sheet-1.sql
psql -d loads -v ON_ERROR_STOP=1 -f load.sql
```

You should see `COPY 16`, then your two counts from step 1. If you see `ERROR`, read which column or rule it names. Then correct `load.sql` and run the four commands again.

### Step 4. Load the second sheet

Why: a load is tested by a bad line, not only by good ones.

Do not change `load.sql`. Terminal, the same four commands with the second sheet:

```sh
dropdb loads
createdb loads
psql -d loads -v ON_ERROR_STOP=1 -f sheet-2.sql
psql -d loads -v ON_ERROR_STOP=1 -f load.sql
psql -d loads -c "SELECT count(*) FROM case_assignment"
```

You should see an `ERROR` from `load.sql` this time, on purpose. The `DETAIL:` line shows the row it refused. If there is no `ERROR`, your load left the bad line out and said nothing. Go back to step 3: which lines does your condition leave out?

File: `notes.md`. Write the three answers. Some rules have no name, and then the message names the column.

### Step 5. Make three changes

Why: `UPDATE` and `DELETE` do what the condition says, not what you meant. A count larger than you predicted is how you find out.

First load the first sheet again: run step 3's four commands.

File: `changes.sql`. Three things happened at the desk:

1. Case 1304 is assigned to W18 as `lead`, on 2026-12-01.
2. Case 1306 is closed, on 2026-12-02. Its balance does not change.
3. W21 was never on case 1307. That assignment is a mistake, so remove it.

For the second and the third, predict how many rows your condition finds. Then try the condition by itself. A `SELECT` changes nothing:

```sh
psql -d loads -c "SELECT * FROM <table> WHERE <your condition>"
```

When the rows are the ones you mean, write the change in the file with the same condition. Then run the file:

```sh
psql -d loads -v ON_ERROR_STOP=1 -f changes.sql
```

You should see `INSERT 0 1`, then `UPDATE` and `DELETE`, each with the count you predicted. If you see `ERROR`, read the rule it names. Correct the file, then load the first sheet again before you run it again.

### Step 6. Answer one question for the desk

Why: a total is only as good as the rows in its group.

The question: **of the cases that are not closed, how many are there for each issue, and what do they owe?** Show only issues with two or more such cases.

First look at which statuses there are: `psql -d loads -c "SELECT DISTINCT status FROM tax_case"`.

File: `question.sql`. The columns are `issue`, `cases`, `total`, `smallest` and `largest`. The last three are about `balance_due`. Order the rows by `issue`.

Terminal, on the database as step 5 left it:

```sh
psql -d loads --csv -f question.sql > my-question.csv
diff my-question.csv expected/question.csv
java Check.java
```

`--csv` prints the rows with commas, `>` puts them in a file, and `diff` compares two files line by line. No output from `diff` means they match. A line that starts with `<` is yours, and one with `>` is expected. Skip lines such as `7a8`: they are line numbers.

You should see nothing from `diff`, then a line that starts `Done:`. After `Not yet:`, each line names the step.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet: this terminal does not know` or `there is no`.** The button can run the check in another terminal or folder. In the terminal where you loaded the connection, in this folder, type `java Check.java`.
- **A supplied file or folder is missing**, such as `files` or `expected`. Copy your own files to another place, then use the last command in this list. It puts every file back as supplied, yours too.
- **This exercise's whole folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-02/day-03`, which also puts back the supplied text of every file you changed under `day-03`.
- **The error says `connection to server` and `failed`**: this terminal has not loaded the connection. Run `source ../../connect.sh` in this folder. If the message stays, tell your trainer.
- **`No such file or directory`**: the terminal is in another folder. Close it. Open this exercise's folder with **File** > **Open Folder**, then a new terminal.
- **`duplicate key value violates unique constraint "case_worker_pk"`**: either the same worker comes twice in your `SELECT`, or you loaded twice into one database. Start with `dropdb loads`.
- **`null value in column "worker_no"`**: a line with no worker reached the table. If its date and its role are empty too, which condition keeps it out? If not, the table is right.
- **`tax_case_closing_date_only_when_closed`**: a closed case needs two columns changed together.
- **`duplicate key value violates unique constraint "case_assignment_once_per_worker"`** in step 5: the first change is in already, from your last try. Load the first sheet again, then run the file.
- **You want to start again.** In the course folder, run `python3 reset.py week-02/day-03/exercise-01-fill-the-tables-from-a-flat-file`.

### Finished early?

1. Case 1311 moves from W18 to W15, on 2026-12-03, as `lead`. Write it in a new file, `move.sql`, and run it on your database. There is more than one way. Which one keeps the fact that W18 once had the case?
2. Load `sheet-3.sql` the way you loaded the others. A rule refuses it: which line is behind it? Now copy `load.sql` to `load-skip.sql`. In the copy, add `ON CONFLICT DO NOTHING` before the semicolon of the first `INSERT`. Load the sheet again with it. What does it print, and what does the desk not find out?

### Afterwards, together

1. Some lines went by, and one stopped the load. What did you ask of a line to tell them apart?
2. When the second sheet was refused, what was in each of your two tables? Would you tell the desk that the sheet was loaded?
3. In step 5, which condition did you write first for the mistaken assignment, and what did its count tell you?
