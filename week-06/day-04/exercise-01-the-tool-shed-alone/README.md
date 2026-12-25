# Exercise 1: The tool shed, alone

**Goal:** After this exercise, you can put a pipeline in front of a service that you have not seen, ship a change to it that keeps its saved data, and name the cause of a failing pod from its evidence.

**Scenario:** A town lends tools to its neighbors from a shed: drills, ladders, saws. A small service keeps the loans. It has tests, but no pipeline, and it needs a second release. A copy of it on the platform doesn't work. You take care of all three. The town, the shed and its members are made up.

**Where you work:** the folder `week-06/day-04/exercise-01-the-tool-shed-alone` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there, and every command is typed there. AI tools: none.

**On your own, and judged.** You may look at this week's slides, this week's practice, and your own code. Don't ask a neighbor. If a tool doesn't work, ask your trainer. Reading errors is part of the work.

**Start from:** the supplied files. You need nothing from another day, no cluster, no container and no GitHub.

**What you have:**

- The service, version 1.0.0: `src/`, `pom.xml`, four tests, and two migrations. `Containerfile` and `deploy/` are finished. `./render dev` prints what dev would get. The service has no sign-in yet; that is not today's work.
- `case-desk-pipeline/`: the case desk's finished pipeline from Wednesday, with its scripts. The jar's name in it is the tool shed's already. `./pipeline` runs a pipeline file on this machine.
- `release-1.1.0/`: the next release: its finished Java, its version number, and a migration that is only begun. Part B says when to copy it.
- `saved-loans.sql`: a copy of the shed's real database, with 8 loans that version 1.0.0 saved. `./saved-loans load` puts it into your database `toolshed`, and `./saved-loans show` prints the loans.
- `failing-pod/evidence.txt`: what the platform printed about the copy that doesn't work.
- `hand-in.md`: a short form. `check.py`: the check.

**Get ready** (you did this with "Get the exercise ready" in `practice/README.md`): the databases `toolshed` and `toolshed_test` exist, and this folder has a `local.properties`. If not, do that part now.

**Done when:** `python3 check.py a`, `python3 check.py b` and `python3 check.py c` each print a line that starts `Done:`.

The check works on copies, and changes nothing of yours. On a workstation, part a can take up to four minutes and part b about one. A wrong name in part A is shown within seconds. Part c takes a second. After `Not yet:`, each line says what is left. For part C the check looks at the form only: your trainer judges the cause.

| Part | It is met when |
|---|---|
| A. The pipeline moves | Your own work is released. A failing test stops the release, and a key in a file does too |
| B. Release 1.1.0 | Every saved loan is there, unchanged and with its due date. New loans get one too. The earlier tests pass |
| C. The pod that fails | The cause is named exactly, with the line that shows it |

Part C needs nothing from the other two. Part B needs step 1 of part A, the copied pipeline. When your trainer says that everybody goes on to part C, commit what you have, and go on.

### Part A. The pipeline moves to the tool shed

Why: today anybody can release this service with a test that fails.

1. Copy the pipeline. The dot at the end of the first path matters: it also takes the names that begin with a dot, such as `.github`.

```sh
cp -r case-desk-pipeline/. .
```

2. Find what still belongs to the case desk:

```sh
grep -rniE "case-?desk" .github ci
```

You should see five lines, in two files: the name of the tests' database, and the names of the settings. The two lines with an address have the case desk twice: in the name before `=`, and in the database's name at the end.

3. Change those lines for the tool shed. Its tests' database is `toolshed_test`, and its settings have the names that stand in `local.properties.example`. GitHub has only that one database, so in `ci/pipeline.properties` both addresses end in `toolshed_test`. Change the files in `ci/` and `.github/`, not the ones in `case-desk-pipeline/`: VS Code's search by name offers both.
4. Run it. It passes here with a wrong name, too: this machine takes the settings from your `local.properties`, and never reads the names that you changed.

```sh
./pipeline
```

You should see `The run PASSED.` at the end, and a line with `RELEASED:` above it.

On GitHub there is no `local.properties`. There, the settings come from `ci/pipeline.properties`, and the database from the pipeline file. So read your five lines once more. The check compares them: both addresses, `TOOLSHED_DB_URL` and `TOOLSHED_TEST_DB_URL`, must name the database that the pipeline file starts, `toolshed_test`.

5. Commit, and check part A. New files need `git add`:

```sh
git add .
git commit -m "The tool shed gets a pipeline"
python3 check.py a
```

You should see a line that starts `Done:`. The check also puts a failing test and a made-up key into copies of your work, and looks whether the pipeline stops them.

### Part B. Release 1.1.0: every loan has a due date

Why: a new release meets the data that the old one has saved. The tests start with an empty database, so they can't tell you whether that goes well.

This is what the shed asks for:

- Every loan has a due date: the day it was lent, and 14 days. A loan of February 15 is due on March 1.
- That holds for new loans, and for every loan that is saved already, also those that came back long ago.
- The table `loan` gets the column `due_on`. The database refuses a loan without a due date.

**The Java is finished, and the migration is begun. Your work is its last two statements, and the proof on the 8 saved loans.**

1. Load the saved loans, and keep what they look like now:

```sh
./saved-loans load
./saved-loans show > before.txt
```

2. Copy the release, and remove what the old version built. Copy it only once: a second time would write over your migration.

```sh
cp -r release-1.1.0/. .
./mvnw -q clean
```

3. Open `src/main/resources/db/migration/V3__due_date.sql`. The first statement is there. Each of the two comment lines after it says what the next statement has to do: write both. All three forms stand at the end of "Get the exercise ready" in this morning's practice. Leave `V1` and `V2` as they are: they have run already.
4. Run the pipeline now, before you do anything else. It finds mistakes in your SQL, and no more: it passes with an unfinished migration, too, because the tests' table is empty.

```sh
./pipeline
```

You should see `The run PASSED.` If not, look above it for the database's own message. It has `ERROR:` with a colon, and not Maven's `[ERROR]`. For example:

```text
ERROR: syntax error at or near "DAYS"
```

5. The tests began with an empty table. Now start the new release on the saved loans:

```sh
java -jar target/tool-shed-1.1.0.jar
```

If it stops, read the log from the bottom up to the first line with `ERROR:`.

**After every change to the migration, type all three again.** `java -jar` runs the jar that the pipeline built last. Without a new one, the same error comes back:

```sh
./saved-loans load
./pipeline
java -jar target/tool-shed-1.1.0.jar
```

When you see `Started ToolShedApplication`, it runs. Open a second terminal in the same folder. `grep -o` prints each loan on a line of its own:

```sh
curl -s http://localhost:8080/api/loans | grep -o "{[^}]*}"
./saved-loans show > after.txt
diff before.txt after.txt
```

You should see 8 loans, each with a date after `dueOn`, and nothing from `diff`. If you see `null` there, a statement is missing. Compare two of the due dates with their lending day. `./saved-loans show` prints only the columns that 1.0.0 knew, so nothing may differ.

6. Stop the service with **Ctrl+C**. Fill in part B of `hand-in.md`: one sentence. Then commit, and check part B:

```sh
git add .
git commit -m "Release 1.1.0: every loan has a due date"
python3 check.py b
```

You should see a line that starts `Done:`.

### Part C. The pod that fails

Why: you can't change anything on the platform today. You can say what is wrong there, and prove it.

Somebody else put version 1.0.0 on the platform with their own settings. You don't see those. You have only what the platform printed.

1. Open `failing-pod/evidence.txt`. Read it in this morning's order.
2. Fill in part C of `hand-in.md`:
   - the line or lines that show the cause, copied letter for letter, and nothing else beside them
   - the cause, in one sentence. Use the exact names or numbers from the evidence. "The pod is not ready" is what you see, and not why.
3. Commit, and check part C:

```sh
git add .
git commit -m "The cause of the failing pod"
python3 check.py c
```

You should see a line that starts `Done:`. It says that your form is complete. Your trainer judges the cause.

### If you are stuck

- **`cp: target 'release/tool-shed-....jar': No such file or directory`**: `target/` holds the jars of both versions. Type `./mvnw -q clean`, and run `./pipeline` again.
- **You changed the migration, and the same error comes back**: `java -jar` still runs the old jar. After every change: `./saved-loans load`, then `./pipeline`, then `java -jar target/tool-shed-1.1.0.jar`.
- **`expected:<201> but was:<409>`**: the database refused the new loan. The line `The database refused the loan:` above it says which rule it was.
- **You changed `V1__...` or `V2__...`**: `git restore src/main/resources/db/migration` puts the old ones back, as long as you haven't committed the change. Your new file stays. If you have committed it, ask your trainer.
- **The service stops with `Migration checksum mismatch`**: your migration has run already, and you changed it afterwards. `./saved-loans load` puts the database back to what 1.0.0 left. Then go on with `./pipeline`, and `java -jar` after it.
- **`Port 8080 was already in use`**: another service still runs. Stop it with **Ctrl+C** in its terminal.
- **`password authentication failed`**: write the password of the class's server after `TOOLSHED_DB_PASSWORD=` in `local.properties`.
- **`NOT RUN:`**: the pipeline file can't be read. The rest of that line says where. A value must stay as far to the right as it was.
- **`gitleaks` or `kustomize`, `not installed`**: tell your trainer.
- **The check says that something is not committed**: `git status` names it.
- **You pressed a Run button (▶), and it fails**: it can start in another folder. Use the commands above.
- **You want to start again**: `python3 ../../../reset.py week-06/day-04/exercise-01-the-tool-shed-alone`. It puts every file of this folder back as it was supplied, so your work here is gone, committed or not. `local.properties` goes too: copy it again, as in "Get the exercise ready".

### Finished early?

Nothing here is checked.

1. Write a test for the due date, and run `./pipeline`.
2. In part C, which of this morning's four causes can you rule out, and with which line?
3. For a few minutes, 1.0.0 and 1.1.0 run side by side on the platform, on the same database. What happens when 1.0.0 saves a loan then? How would you ship this change in two releases, so that nothing fails?

### Afterwards, together

1. Which wrong name in part A could this machine not show you?
2. The tests passed. What could still have gone wrong with the saved loans, and how did you see that it didn't?
3. Which line named the pod's cause, and which line only showed its effect?
