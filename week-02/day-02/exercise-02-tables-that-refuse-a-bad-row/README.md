# Exercise 2: Tables that refuse a bad row

**Goal:** After this exercise, you can turn a one-page requirement into linked tables that refuse the rows it forbids.

**Scenario:** The case desk keeps its cases in a spreadsheet, and bad rows have crept in. The desk has written down what it needs. Three tables exist already, for taxpayers, their returns and the case workers. A fourth, for cases, is begun. You write the rest, and then you try to break them. The course made up the desk and all its data.

**Where you work:** the folder `week-02/day-02/exercise-02-tables-that-refuse-a-bad-row` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**), in the folder the step names. AI tools: none.

**Start from:** the supplied folder. Type the check in the terminal, in the exercise folder, before step 1:

```sh
java Check.java
```

You should see `Not yet: 6 left.` From step 1 on you work in the folder `work`, one level down, so the same check is typed as `java ../Check.java`.

**What you have:** `start.py` makes the folder `work` in step 1. In it are:

- `requirement.md`: one page, with what the desk told us in numbered sentences, and the names to use.
- `schema.sql`: `taxpayer`, `tax_return` and `case_worker`, given. `tax_case` is begun: it has its key and its own facts, and almost none of its rules.
- `relationships.md` and `refusals.md`: two forms to fill in.
- `good-rows.sql`: rows that keep every rule. `changes/`: four changes that each break one. You run them and do not edit them.

`Check.java`, one level up, builds your tables in a database of its own. It does not touch yours.

**What you need to know first:**

- A relationship is read from both ends. "Several" at both ends is many-to-many, and it gets a join table. "At most one" is one-to-one: a foreign key that is also unique. Otherwise it is one-to-many: a foreign key on the "many" side.
- A foreign key needs its parent table first, so the order of the tables in the file matters.
- `NOT NULL` goes after the column's type. Every other rule goes on a line of its own, `CONSTRAINT <name> <rule>`, and its name says the rule. The given tables show the form.
- A generated key is `integer GENERATED ALWAYS AS IDENTITY`, with a primary key constraint of its own. If you have worked with keyed files, a primary key does the job of the file's key.
- A `CHECK` lets an empty value pass. For a rule about two columns, list the situations that are allowed, with `IS NULL` and `IS NOT NULL`, and join them with `OR`. The day's `notice` table did this for a reply and its date:

  ```sql
  CONSTRAINT notice_reply_and_date_together CHECK (
      (replied_on IS NULL AND reply IS NULL)
      OR (replied_on IS NOT NULL AND reply IS NOT NULL))
  ```

- To allow only some words, write `CHECK (<column> IN ('<word>', '<word>'))`. `=` means "is equal to": one sign, for text too, where Java needs `==` or `equals`. Text goes in single quotes, as in `kind = 'balance due'`. `<>` means "is not equal to".
- A rule can hold for two columns together: `UNIQUE (<column>, <column>)`, or `PRIMARY KEY (<column>, <column>)`.

**Done when:** `java ../Check.java`, typed in the terminal in the folder `work`, prints a line that starts `Done:`.

It looks for these:

- `relationships.md` names every relationship of the requirement, its kind, and the sentence that states it.
- `schema.sql` builds on an empty database, with the names and types of `requirement.md`. Every table has a primary key. Every rule but `NOT NULL` has a name of your own, not one that ends the way PostgreSQL's do (`_key`, `_fkey`, `_pkey`, `_check`).
- Your tables accept the good rows, and refuse what the requirement forbids. The check tries more changes than the four you are given, and says which sentence is broken.
- `refusals.md` names the rule that refused each change, as your tables print it.
- Everything in `work` is committed on a branch other than `main`.

### Step 1. Make your folder and your branch

Why: a branch of your own keeps `main` as it was supplied, so you can always compare.

Terminal, in the exercise folder:

```sh
python3 start.py
cd work
git switch -c case-tables
source ../../../connect.sh
```

The last line tells this terminal where the database server is. In each new terminal, type `cd work`, then this last line again.

You should see `The folder work is ready`, then `Switched to a new branch 'case-tables'`. `source` prints nothing.

### Step 2. List the relationships

Why: the kind of each relationship decides where its key goes. It is quick to change in a list of words, and slow in tables that hold rows.

File: `work/relationships.md`. Read `work/requirement.md` first, all of it. Then add one row for each relationship. There are four besides the given one. Read each sentence from both ends before you write its kind.

You should see five rows, each with two names, a kind and a sentence number.

### Step 3. Write the tables for cases and payments

Why: these two hold the desk's two complaints, so you build them before you add more.

File: `work/schema.sql`. Finish `tax_case`: add its linking column, `NOT NULL` where the desk needs a value, and its named rules. Then write `payment` under it, all of it: its key, its linking column, its own facts, then its named rules. `requirement.md` has the names, the types and the rules.

Terminal, in `work`. These three commands empty the database and build it again. You will type them often:

```sh
dropdb casework
createdb casework
psql -d casework -v ON_ERROR_STOP=1 -f schema.sql
```

If `dropdb` says that the database does not exist, go on: there was nothing to remove.

You should see `CREATE TABLE` five times. If you see `ERROR`, read the line number in it, correct the file and run the three commands again.

### Step 4. Write the last two tables

Why: a many-to-many and a one-to-one each put their key in a place of its own.

File: `work/schema.sql`. Write `case_assignment` and `examination_selection`. For each, ask what identifies a row.

Terminal, in `work`: run step 3's three commands again.

You should see `CREATE TABLE` seven times.

### Step 5. Add the good rows

Why: a table that refuses everything also passes step 6. The good rows show that yours refuses only what it should.

Terminal, in `work`:

```sh
psql -d casework -v ON_ERROR_STOP=1 -f good-rows.sql
```

You should see `INSERT 0 1` seventeen times, with one `ALTER TABLE` among them. If a good row is refused, the message names the rule. Correct it in `schema.sql`, run step 3's commands, then this one. If the message names `taxpayer_ref_unique`, nothing is wrong: the good rows are in already. Run step 3's commands, then this one.

### Step 6. Try four bad changes

Why: a rule you have never seen refuse a row may not work.

Each file in `work/changes/` holds one change that the desk must never see in its tables. Open the first, and decide which sentence of the requirement it breaks. Then run it. Terminal, in `work`:

```sh
psql -d casework -f changes/change-1.sql
```

You should see an `ERROR` this time, on purpose, with the name of one of your rules in it. Do the same for changes 2, 3 and 4.

File: `work/refusals.md`. For each change, write the number of the sentence after `Sentence:`. After `Rule:`, write the name of the rule that refused it, from the line that holds `ERROR:`.

If a change prints `INSERT 0 1` or `DELETE 1`, a rule is missing or too weak. The bad change is now in your tables. Correct `schema.sql`, then run step 3's commands and step 5's again before you go on.

### Step 7. Commit, and run the check

Why: the schema is code, so it goes where the team keeps its code.

Terminal, in `work`:

```sh
git add schema.sql relationships.md refusals.md
git commit -m "Add the case desk's tables"
java ../Check.java
```

You should see `3 files changed`, then, after a few seconds, a line that starts `Done:`. After `Not yet:`, each line names the step, the table and the sentence. When you correct a file, commit it again. If you gave a rule a new name, change it in `refusals.md` too.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet:`.** The button can run the check from another folder, or in a terminal that has not loaded the connection. Type `java ../Check.java` in your own terminal, in the folder `work`.
- **The folder `work` is missing.** Run `python3 start.py` in the exercise folder, then go on from step 1's `cd work`.
- **`python3: can't open file`, or `cd: work: No such file or directory`**: the terminal is in another folder. `pwd` prints which. Close it, open this exercise's folder with **File** > **Open Folder**, and open a new terminal.
- **The error says `connection to server` and `failed`**: this terminal has not loaded the connection. In `work`, run `source ../../../connect.sh`. If the message stays, tell your trainer.
- **`dropdb` says the database is being accessed by other users**: a `psql` is open in another terminal. Type `\q` there.
- **`relation "tax_case" does not exist`**: a table refers to one that comes later in the file. Move the parent up.
- **`syntax error at or near ")"`**: look at the line before for a comma after the last rule.
- **You want to start again.** Close the terminal and open a new one: it starts in the exercise folder. Run `cd ../../..`, which goes up to the course folder. Then run `python3 reset.py week-02/day-02/exercise-02-tables-that-refuse-a-bad-row`. It removes your `work` and makes a new one, with your branch gone. Run `cd week-02/day-02/exercise-02-tables-that-refuse-a-bad-row`, then go on from step 1's `cd work`.

### Finished early?

1. `work/more-changes/` holds four more bad changes, 5 to 8. Say which rule should refuse each, then run it. Change 8 breaks a rule that has no name of yours: what does its message name instead?
2. Some cases are referred from another case. Add a column `referred_from` to `tax_case`: the case it came from. It must accept only a case that exists. Decide whether it may be empty, and write why in a comment (`--`) beside it. Rebuild, add the good rows, commit, and run the check again. It says whether the new column works, and it still prints `Done:`.

### Afterwards, together

1. Which of your rules did a bad change get past the first time, and what did you correct?
2. Where did you put the link between a return and its examination selection, and how do your tables say "at most one"?
3. The service will check these rules too. Which of them would you still keep in the tables, and why?
