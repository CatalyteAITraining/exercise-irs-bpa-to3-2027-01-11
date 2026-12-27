# Exercise 2: A screen that tells the truth

**Goal:** After this exercise, you can show each state of a call, keep what a person typed when a save fails, and hold one rule in three places.

**Scenario:** When the service is down, the case desk says that there are no cases. A worker who believes it goes home early. The desk also has a rule that nobody checks yet: a case above 500,000.00 goes to the large-case team, so this desk can't open it. The desk, its data and its rule are made up.

**Where you work:** the folder `week-04/day-03/exercise-02-a-screen-that-tells-the-truth` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. AI tools: none.

**Start from:** the supplied project. You need nothing of your own. First stop any program that still runs, with **Ctrl+C**. Then open a new terminal. If containers do not run on your workstation, first type this in the same terminal, and again in each new terminal in which you run the check:

```sh
source ../../../week-03/day-04/ordinary-database.sh
```

Then type:

```sh
node check.mjs
```

You should see `Not yet: 7 left.` in less than a minute, or `6 left` if you typed the service's limit with your trainer. That line may stay.

**What you have:**

- `screen/`: this morning's screen, repaired. You change `src/App.tsx` and `src/CaseForm.tsx`. Look for `Yours:` in both. The rest of their code is supplied.
- `service/`: the service. You change one Java file, and you add one migration.
- `check.mjs`: the check. It tests copies, so your files and your database stay as they are.

**What you need to know first:**

- `!isAmount(text) || Number(text) > 100` is true when the text is no amount, or when its number is above 100. `||` means *or*. `isAmount` is supplied.
- `@DecimalMax("500000.00")` allows the limit itself. `BETWEEN 0 AND 500000` in SQL allows both ends too.
- A released migration never changes. A new rule goes in a new file, with the next number.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks at the list in its three states, at the form's messages and its alert, and at the rule in the service and in the database.

### Step 1. Catch the screen saying something untrue (about 7 minutes)

Why: you know what to repair when you have seen it.

First terminal, the screen. Leave it running:

```sh
cd screen
npm run dev
```

Hold **Ctrl** and click the link beside `Local:`. You should see `Loading the cases...`, and under it `The desk has no cases.` Neither is true. The service doesn't run, so the call has failed.

Second terminal, opened with **+**. Make the desk's database new and empty, then start the service and leave it running:

```sh
cd service
source ../../../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run
```

You need the empty database because a case above 500,000.00 may still be in the old one. Step 5 can't add its rule while such a case is there.

You should see `Successfully applied 3 migrations` and `Started CaseDeskApplication`. Reload the page. You should see twelve cases, and the page still says `Loading the cases...`.

### Step 2. Show the three states of the list (about 11 minutes)

Why: *there are none* and *we don't know* are two different answers.

File: `screen/src/App.tsx`. The state starts with `loading`, and nothing changes it. If you need a model, look at the counter you wrote with your trainer, in `../practice/screen/src/OpenCases.tsx`.

1. In `load`, set the state in three places: at the start, when the cases have come, and in the `catch`.
2. The first call can be stopped by React. That isn't a failure. So in the `catch`, ask `signal?.aborted` first. For a real failure, write `console.error(error);` too, so that your own mistakes show in the console.
3. Give the two other states their place, below the line with `role="status"`:
   - for failed, a box with `role="alert"`: the sentence `The cases could not be loaded.` and a button `Try again` that calls `load`.
   - for ready, the table. It may not show in the other two.

Stop the service with **Ctrl+C**, and reload the page. You should see the message and the button. Start the service again, wait for `Started CaseDeskApplication`, and press `Try again`. You should see the cases, and the message is gone. The word `Loading` can be too quick to see. The check answers slowly, so it does see it.

### Step 3. Check the amount before you send it (about 6 minutes)

Why: a person learns at once what to correct, and nothing is sent.

File: `screen/src/CaseForm.tsx`.

1. Change the message for `balanceDue` in `MESSAGES`. It should say what to do, and name both limits. Write the upper one as `500000.00` or `500,000.00`.
2. In `save`, add the check of `balanceDue`, below the two others. First ask `isAmount`, then compare the number with the limit.
3. The line with `return` stops the save. It has to look at all three messages.

Try `500000.01`, then `-1`, then nothing. You should see your message under `Balance due` each time, and no new case in the list.

### Step 4. Keep what was typed when a save fails (about 5 minutes)

Why: without an answer, nobody can say whether the case was opened, so the screen must say that.

File: `screen/src/CaseForm.tsx`. At `Yours:`, add a last branch, `else`, for every other failure. It puts a sentence into the state `failure`: `The case may not have been opened. What you typed is still here.`

Stop the service, and don't reload the page. Fill in the form, and press `Open case`. You should see the sentence below the button, and all three inputs keep their text. Start the service, and press the button again. You should see the new case at the top of the list, and an empty form.

### Step 5. Put the rule in the service and in the database (about 10 minutes)

Why: the screen stops only the people who use the screen.

1. File: `service/src/main/java/casedesk/cases/NewCase.java`. Give `balanceDue` its upper limit, if you haven't typed it with your trainer. The import is `jakarta.validation.constraints.DecimalMax`.
2. A new file in `service/src/main/resources/db/migration`: `V4__balance_due_within_limits.sql`, with two underscores after `V4`. Write one `ALTER TABLE` line, as you did in `psql`. It adds a named `CHECK` to the table `tax_case`, for the column `balance_due`, with both limits.

Stop the service and start it again. You should see `Migrating schema "public" to version "4 - balance due within limits"`, and `Started CaseDeskApplication`.

### Step 6. Try to break the rule in each place, and run the check (about 6 minutes)

Why: you know that a rule works when you have seen it refuse something.

Short of time? Go straight to the check. It tries the rule in each place too.

You have tried the screen already. Third terminal, one command at a time. The first goes past the screen. The second goes past the service too:

```sh
source ../../../week-02/connect.sh
curl -i -H 'Content-Type: application/json' -d '{"returnNo":"R-1003","issue":"too large","balanceDue":500000.01}' http://localhost:8080/api/cases
psql -d casedesk -c "UPDATE tax_case SET balance_due = 500000.01 WHERE case_id = 1044"
```

You should see `400` with `"fields":["balanceDue"]`, and then an error from PostgreSQL that ends its first line with the name of your rule. Now run the check. Your screen and your service may keep running:

```sh
node check.mjs
```

You should see `Done: the screen says what happens in every state, and the rule holds in three places.` After `Not yet:`, each line starts with the part it is about. At the end, stop the screen and the service with **Ctrl+C**.

### If you are stuck

- **`Not yet: the packages of the week are not here`**: in a terminal in the folder `week-04`, type `npm ci`.
- **`Port 5173 is already in use`, `Found another Vite dev process`, or `Port 8080 was already in use`**: another screen or service still runs. Stop it in its terminal with **Ctrl+C**.
- **`dropdb` says the database is being accessed by other users**: a service or a `psql` still uses it. Stop it first.
- **The page is white**: read the first terminal. It names the file and the line.
- **`Loading the cases...` stays forever**: one of the three places in `load` is missing.
- **The message about the list shows for a moment, and then the cases come**: your own stopped call is shown as a failure. Look at point 2 of step 2.
- **The service stops with `is violated by some row`**: a case above 500,000.00 was opened before your rule was there. PostgreSQL checks the old rows too. Stop the service, type step 1's `dropdb` and `createdb` lines again, and start it.
- **The service stops with `Migration checksum mismatch`**: you changed `V4` after it had run. The file is only on your machine, so do the same: `dropdb`, `createdb`, start.
- **`201` where you expected 400**: the service still runs your old code. Stop it and start it again.
- **The check says `The tests have no database`**: containers do not run on your workstation. In the check's terminal, type `source ../../../week-03/day-04/ordinary-database.sh`, and run it again.
- **The check says `The screen stays empty`, and your browser shows the screen**: the workstation was too busy. Run the check again.
- **A supplied file is missing.** In this folder's terminal, type `git restore` and its path, such as `git restore screen/src/amount.ts`. The file comes back as it was last committed, without your changes.
- **You want to start again.** Stop both programs. In the exercise folder, type `python3 ../../../reset.py week-04/day-03/exercise-02-a-screen-that-tells-the-truth`. It removes your changes.

### Finished early?

1. Write the rule in the contract. `service/openapi.yaml` doesn't describe yet how a case is opened. Add a schema `NewCase` with its three fields, and give `balanceDue` its `minimum`, its `maximum` and the reason in a `description`. Then add `post` under `/api/cases`, with its answers. In the folder `service`, `./mvnw test` tells you whether the file is good YAML. It needs the same database for tests as the check.
2. Ask the running service for a case of exactly 500000.00, and for one cent more. Does it agree with your contract at both?

### Afterwards, together

1. The same wrong amount was refused in three places. Who sees each refusal, and what does it tell the team?
2. The alert says that the case *may not* have been opened. When would "was not opened" be untrue?
3. The limit changes to 750,000.00 next year. What do you change, in which order, and who tells you why?
