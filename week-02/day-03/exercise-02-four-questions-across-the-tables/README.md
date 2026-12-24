# Exercise 2: Four questions across the tables

**Goal:** After this exercise, you can turn a question in plain words into a query over several tables, and find out when its answer is wrong.

**Scenario:** The head of the case desk has four questions. The answers are in the desk's tables. The course made up the desk and all its data.

**Where you work:** the folder `week-02/day-03/exercise-02-four-questions-across-the-tables` in the course folder, opened in VS Code with **File** > **Open Folder**. Commands go in a VS Code terminal (**Terminal** > **New Terminal**), in this folder. AI tools: none.

**Start from:** the supplied folder. You need nothing from this morning's exercise.

**What you have:**

- `schema.sql`: the desk's seven tables. Keep it open beside your query: it says how the tables are linked.
- `rows.sql`: the rows. `setup.sql` runs both files. Do not change these three.
- `queries/q1.sql` to `queries/q4.sql`: one file for each question, yours to write.
- `expected/`: the right rows. Look at them only through `diff`, after you have predicted.

**What you need to know first:**

- `JOIN ... ON` pairs rows that meet a condition, and drops a row with no partner. `LEFT JOIN` keeps every row of the table on its left.
- A row with several partners comes back several times. `count(*)` counts rows, and `count(<column>)` counts the rows where that column has a value. `FILTER (WHERE ...)` after a count makes it count only some rows.
- A query in parentheses can stand for one value, for a list, or for a table with a name.
- `EXISTS (...)` asks whether at least one row is there. The inner query can use a column of the outer row.
- One table can be used twice in a query, under two names.

Deciding which of these a question needs is the exercise.

**Done when:** for each of the four questions, `diff` prints nothing, and your first prediction is in its query file, right or wrong.

### Step 1. Build the database and look at it

Why: you cannot predict an answer from tables you have not seen.

Terminal. In each new terminal, type the first line once:

```sh
source ../../connect.sh
dropdb --if-exists questions
createdb questions
psql -d questions -v ON_ERROR_STOP=1 -f setup.sql
psql -d questions -c "SELECT * FROM case_worker"
psql -d questions -c "SELECT * FROM case_assignment"
psql -d questions -c "SELECT * FROM tax_case"
```

You should see `Ready: 9 taxpayers, 14 cases, 7 case workers.`, then the three tables. If a table does not fit, press the space bar for more, and `q` to leave.

### Step 2. Answer question 1

Why: a list with somebody missing looks complete.

> **Question 1.** For every case worker, how many open cases and how many closed cases are they assigned to? A worker with none shows 0 in both columns.

- Columns: `worker_no`, `worker_name`, `open_cases`, `closed_cases`. "Open" is the status `open`: a case on hold is in neither column.
- Order: by `worker_no`.

File: `queries/q1.sql`. After `Rows I expect`, write your number first. A quick estimate is enough: do not work it out by hand. Then write the query under it.

Terminal:

```sh
psql -d questions --csv -f queries/q1.sql > my-q1.csv
diff my-q1.csv expected/q1.csv
```

If you see `ERROR`, correct the query before you run `diff`. `--csv` prints the rows with commas, `>` puts them in a file, and `diff` compares two files line by line. You should see nothing: the files match. A line that starts with `<` is yours, and one with `>` is expected. Skip lines such as `7a8`: they are line numbers.

When they differ, look at your own rows first, with `psql -d questions -f queries/q1.sql`. Is a row missing, there twice, or there with a wrong number? Each has its own cause.

### Step 3. Answer question 2

Why: "never" is about rows that are not there.

> **Question 2.** Which taxpayers filed a return and never paid anything? Somebody who has no return is not in the answer. Somebody who filed a return and has no case is.

- A payment is on a case, a case is about a return, and a return belongs to a taxpayer. The question is about the taxpayer, over all their returns.
- A payment counts from the day it is paid, posted or not.
- Columns: `taxpayer_ref`, `full_name`. Each taxpayer is there once.
- Order: by `taxpayer_ref`.

Look at the three other tables that this question needs:

```sh
psql -d questions -c "SELECT * FROM taxpayer"
psql -d questions -c "SELECT * FROM tax_return"
psql -d questions -c "SELECT * FROM payment"
```

File: `queries/q2.sql`. Terminal: the two commands of step 2, with `q2` in all four places. You should see nothing from `diff`.

### Step 4. Answer question 3

Why: a case is small or large only beside others of its kind.

> **Question 3.** Which cases owe less than half the average of their own status? An open case is compared with the open cases, a closed one with the closed, and a case on hold with those on hold. The case itself is part of its average.

- Columns: `case_id`, `status`, `balance_due`.
- Order: by `case_id`.

File: `queries/q3.sql`. Terminal: the same two commands, with `q3`. You should see nothing from `diff`.

### Step 5. Answer question 4

Why: the desk plans leave by who can stand in for whom.

> **Question 4.** Which pairs of case workers are assigned to the same case? Show each pair once, however many cases they share. A worker is not a pair with themself.

- Columns: `worker_no`, `other_worker_no`. The smaller number goes first: `W02`, then `W07`.
- Order: by `worker_no`, then by `other_worker_no`.

File: `queries/q4.sql`. Terminal: the same two commands, with `q4`. You should see nothing from `diff`.

### If you are stuck

- **You pressed a Run button (▶) on a query, and no rows came.** Run it with the step's `psql` command, in the terminal where you loaded the connection.
- **A supplied file or folder is missing**, such as `queries` or `expected`. Copy your own queries to another place, then use the last command in this list. It puts every file back as supplied, yours too.
- **This exercise's whole folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-02/day-03`, which also puts back the supplied text of every file you changed under `day-03`.
- **You do not know where to start**: say what one row of the answer stands for. Then find the table that has one row for each of those, and start from it.
- **A row is missing**: which join drops a row with no partner?
- **A row is there that should not be**: is your condition about one case, or about everything that person has?
- **A row is there twice, or a number is too large**: run your query without the grouping. Which row was repeated, and by which table?
- **No rows at all**: does your inner query give a list with an empty value in it, or did you forget to tie it to the outer row?
- **`column reference "worker_no" is ambiguous`**: two tables have that column. Write the table's short name and a dot before it.
- **`diff` shows only the first line**: a column has another name. Name it with `AS`.
- **The error says `connection to server` and `failed`**: run `source ../../connect.sh` in this folder. If the message stays, tell your trainer.
- **You want to start again.** In the course folder, run `python3 reset.py week-02/day-03/exercise-02-four-questions-across-the-tables`.

### Finished early?

1. A payment lowers `balance_due` only when it is posted. Some payments are still waiting: their `posted_on` is empty. Which **open** cases still owe more than 1,000.00 once their waiting payments are taken off? Columns: `case_id`, `still_owing`, in order of `case_id`. Write it in named steps with `WITH`, in a new file, `queries/s1.sql`. Compare it with `expected/s1.csv`.
2. Answer question 2 in another way, in a new file, `queries/q2-again.sql`. Do both give the same number of rows? If they do not, which one is right, and what did the other one repeat or lose?

### Afterwards, together

1. For which question was your predicted number of rows wrong, and what had you not thought of?
2. Which wrong answer looked the most believable before the `diff`?
3. At work there is no `expected` folder. What would you check before you send such an answer?
