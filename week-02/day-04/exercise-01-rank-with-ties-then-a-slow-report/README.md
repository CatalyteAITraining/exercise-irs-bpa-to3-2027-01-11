# Exercise 1: Rank with ties, then a slow report

**Goal:** After this exercise, you can rank rows within a group and keep every tie, and find from its plan why a query is slow.

**Scenario:** The head of the case desk asks which closed cases collected the most. Then you find out why a report on the desk's archive is slow. All the data is made up.

**Where you work:** the folder `week-02/day-04/exercise-01-rank-with-ties-then-a-slow-report` in the course folder, opened in VS Code with **File** > **Open Folder**. Commands go in a terminal there (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied folder. In each new terminal, first load the connection:

```sh
source ../../connect.sh
java Check.java
```

You should see `Not yet: 6 left.`

**What you have:**

- For part 1: `setup.sql` builds the desk's seven tables. `expected/ranked.csv` holds the right rows. `schema.sql` says how the tables are linked.
- For part 2: `archive.sql` builds the same tables with many more rows. `report.sql` is the slow report.
- You write in `ranked.sql`, begun for you, `fix.sql` and `notes.md`.

**What you need to know first:**

- `RANK() OVER (PARTITION BY <group> ORDER BY <value> DESC)` gives each row its place in its group, the largest first. Two equal rows get the same place. With `ROW_NUMBER` they do not.
- `WHERE` cannot read a place that the same `SELECT` works out. Work it out in a named step, and filter in the query after it.
- `EXPLAIN ANALYZE` in front of a `SELECT` runs it and prints its plan. In `cost=0.00..95.00` the last number is the step's cost, and it includes the cost of the steps under it. To get a step's own cost, take away the cost of the steps right under it.
- `Seq Scan` reads the whole table. `Parallel Seq Scan` does too, shared between several processes. An `Index Scan`, or a `Bitmap Heap Scan`, reaches rows through an index.
- `CREATE INDEX <name> ON <table> (<column>);` makes an index.

**Done when:** `java Check.java`, typed in the terminal in this folder, prints a line with `Done:` at its start.

It looks for these:

- `ranked.sql` says how many rows you expected, right or wrong. It has named steps and a ranking function. Its rows are right on the supplied data, and on rows the check adds.
- `notes.md` names the costliest step, and gives your reason with two numbers of rows. The check cannot judge the reason.
- `fix.sql` holds one index. With it alone, the report no longer reads the costliest table whole, and `before.txt` and `after.txt` show it.

Errors are part of this exercise. Read the message first.

## Part 1: rank with ties

### Step 1. Build the database and look at it

Why: you predict from what you know.

Terminal:

```sh
dropdb --if-exists ranking
createdb ranking
psql -d ranking -f setup.sql
psql -d ranking -c "SELECT case_id, status FROM tax_case ORDER BY case_id"
psql -d ranking -c "SELECT case_id, amount FROM payment ORDER BY case_id"
psql -d ranking -c "SELECT case_id, worker_no FROM case_assignment ORDER BY worker_no, case_id"
```

You should see `Ready: 14 cases, 19 payments, 6 case workers.`, then the three lists. In a long list, press the space bar for more, and `q` to leave.

### Step 2. Give every closed case its place

Why: look at all the places before you filter. A wrong place is easy to see here, and hidden later.

> **Question.** For each case worker, which of their closed cases collected the most? Show every closed case tied for first.

- What a case collected is the sum of its payments, posted or not. Leave out a case with no payment. A worker with no closed case left is not in the answer.
- A worker's cases are all those they are assigned to, in any role. One case can have two workers.

File: `ranked.sql`. The first step is given: what each case collected. Run the file to see it. Then write the second: the place of each closed case among its worker's closed cases. End with a `SELECT` of every row of the last step, sorted by worker and place.

Terminal:

```sh
psql -d ranking -f ranked.sql
```

You should see 11 rows. For each worker, do equal amounts have equal places?

### Step 3. Keep the first places

Why: this answers the desk.

File: `ranked.sql`. After `Rows I expect`, write how many rows the answer has. Then change the last `SELECT` so that it gives the answer:

- Columns: `worker_no`, `worker_name`, `case_id`, `collected`
- Order: `worker_no`, then `case_id`

Terminal:

```sh
psql -d ranking --csv -f ranked.sql > my-ranked.csv
diff my-ranked.csv expected/ranked.csv
```

The first line saves your answer in a file, with commas between the columns. You should see nothing from `diff`: the files match. A `<` line is yours, and a `>` line is expected. If a row is missing, ask which step lost it. If your number was wrong, why?

## Part 2: find why a report is slow

### Step 4. Build the archive, and save the plan before

Why: without it, nobody can say what your change did.

Terminal:

```sh
dropdb --if-exists archive
createdb archive
psql -d archive -f archive.sql
psql -d archive -f report.sql
```

You should see a line that starts `Ready:`, then the report's one row, with a count and a sum.

File: `report.sql`. Write `EXPLAIN ANALYZE` on a line of its own, just before `SELECT`. Save the file, and leave the line in from now on. Then:

```sh
psql -d archive -f report.sql > before.txt
```

Open `before.txt` in VS Code. You should see a plan that ends with `Execution Time`.

### Step 5. Write down the costliest step

Why: after the change, it is easy to name whichever step fits it. So write your answer first.

File: `notes.md`. In `before.txt`, work out the own cost of the `Hash Join` and of each scan. Then copy the whole line of the costliest step, with its cost, after the first label.

You should see one line of the plan there. Your neighbour's plan may differ. With `Gather`, several processes share the reading, and `rows` is the count for one of them. In this plan, `loops` then counts those processes, so take costs away as usual. With no `Gather`, one process does it all. The costliest step is the same.

### Step 6. Make one change, and save the plan after

Why: with two changes, you cannot say which one helped.

File: `fix.sql`. Write one `CREATE INDEX`. Your line in `notes.md` tells you the table. Which of that table's columns does the report use to find its rows? Terminal:

```sh
psql -d archive -f fix.sql
psql -d archive -f report.sql > after.txt
```

You should see `CREATE INDEX`, and in `after.txt` a scan through your index. If the table is still read whole, the index is on another table, or on a column the report does not look for. Correct `fix.sql`, run the first three commands of step 4 again, then this step's two. Keep `before.txt`.

### Step 7. Give the reason, and run the check

Why: the next person needs the reason, not only the result.

File: `notes.md`. After the second label, say in one line why the second plan does less work. Give the number of rows that each plan reads from the costliest table, because times change from run to run. Use the second `rows` on the line, the one after `actual`. It is for one run, so multiply it by its `loops`. Terminal:

```sh
java Check.java
```

You should see a line with `Done:` at its start. If not, each line names its step.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet:`.** The button can run the check from another folder, or in a terminal with no connection. Type `java Check.java` in this folder's terminal, after `source ../../connect.sh`.
- **This folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-02/day-04/exercise-01-rank-with-ties-then-a-slow-report` there. If only a file in it is gone, start again with the last command in this list.
- **The error says `connection to server` and `failed`**: run `source ../../connect.sh` in this terminal. If it stays, tell your trainer.
- **`setup.sql: No such file or directory`**: the terminal is in another folder. Open this folder and a new terminal.
- **`dropdb` says the database is being accessed by other users**: a `psql` is open in another terminal. Type `\q` there.
- **You do not know how to start the ranking**: open `../practice/last-filed.sql`. It has the same two steps, on another table: the named step gives the places, and the query after it keeps place 1.
- **`column "place" does not exist`**: the filter is in the same `SELECT` that works it out.
- **You see no `Seq Scan` on a large table in `before.txt`**: an index is there already. Run the first three commands of step 4 again, then make `before.txt`.
- **You want to start again**: run `cd ../../..`, then `python3 reset.py week-02/day-04/exercise-01-rank-with-ties-then-a-slow-report`.

### Finished early?

1. In `ranked.sql`, try the two ranking functions you did not use, one at a time. Predict what `diff` will print each time. Then put your own back.
2. After the check prints its `Done:` line: build the archive again with step 4's first three commands. In `fix.sql`, add `paid_on` after your column, keep the index's name, and run step 6's two commands. The files `filters/filter-1.sql` to `filter-3.sql` ask for one case, one case since a date, and one date. Which will use your index? Predict, then run them.

### Afterwards, together

1. Whose answer changes if the desk takes one case at random when two tie, and who would mind?
2. What did you compare to decide which step costs the most?
3. Which other index did you think of, and what in the plan speaks against it?
