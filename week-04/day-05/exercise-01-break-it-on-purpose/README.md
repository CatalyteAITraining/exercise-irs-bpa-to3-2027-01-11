# Exercise 1: Break it on purpose

**Goal:** After this exercise, you can say which test notices a broken part of an application, and write the test that is missing.

**Scenario:** The case desk has 31 Java tests and a browser test, and all of them pass. Before the desk trusts that, you break the application on purpose, one part at a time. Each time, you say first which test will notice. The desk and its data are made up.

**Where you work:** the folder `week-04/day-05/exercise-01-break-it-on-purpose` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. AI tools: none.

**Start from:** the supplied desk, finished, with its three programs running from this morning. If they don't run, do [Start the three programs](../practice/README.md#start-the-three-programs) first.

**What you have:**

- `break.mjs`: breaks one part, and puts it back.
- `what-noticed.md`: a table for what you expect and what you see. You began it when we did break 3 together.
- `service/`: the service and its Java tests. `screen/`: the screen. Its browser tests are in `screen/e2e/`.
- `check.mjs`: the check.

**What you need to know first:**

- `node break.mjs 2` makes break 2. `node break.mjs back` puts the file back. Only one thing is broken at a time.
- The service runs the code it was started with. After a break in the service, stop it in its terminal with **Ctrl+C** and start it again with `./mvnw spring-boot:run`. The screen needs no restart.
- `./mvnw test`, in `service`, runs the Java tests. They don't use the running service. `npm run e2e`, in `screen`, runs the browser tests against the three running programs.
- `route.fulfill({ json: [] })` answers with an empty list. `route.fulfill({ status: 500 })` answers with a failure.
- `page.getByRole('alert')` finds the part of the page that says what went wrong.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- Nothing is broken, and the supplied files are as they were.
- `what-noticed.md` has four full rows. The row of break 1 may stay empty.
- With nothing broken, all browser tests pass. With break 4, your test from step 3 fails.

It can't judge your words in the table.

You need two terminals besides the three programs. The fourth is open from this morning: it is for `break.mjs` and the check. It must be in the exercise's folder, so type `cd ..` there if it is still in `screen`. Open a fifth with **+**, for the tests.

Is the row of break 3 full? If not, fill it now, from what you saw together.

### Step 1. The service answers, and keeps nothing

Why: `201` is what the service says. Which test looks further?

1. In `what-noticed.md`, in the row of break 2, write which test you expect to notice. Do it before you run anything. "Nothing" is a possible answer.
2. In the fourth terminal, in the exercise's folder (type `cd ..` if it is still in `screen`):

```sh
node break.mjs 2
```

You should see `Changed: service/src/main/java/casedesk/cases/JpaCaseStore.java` and `Start the service again.` In the second terminal, press **Ctrl+C**. Then type `./mvnw spring-boot:run` there, and wait for `Started CaseDeskApplication`.

3. In the fifth terminal, run both kinds of test. If containers do not run on your workstation, type `source ../../../week-03/day-04/ordinary-database.sh` first, in this same terminal:

```sh
cd service
./mvnw test
cd ../screen
npm run e2e
```

The Java tests print a long log. Look at its end: `Tests run: 31` and the number after `Failures:`, then `BUILD SUCCESS` or `BUILD FAILURE`.

One of all these tests fails. Read its message from the top: the test's name, the line `Locator:`, and what was expected. The `>` under it marks the line where the test stopped. Which line is it?

4. In the last column, write what happened, in a few words.
5. In the fourth terminal, put the file back:

```sh
node break.mjs back
```

You should see `Break 2 is mended`. Start the service again, as before.

### Step 2. The list's failure is lost

Why: somebody has made the screen say nothing when the list can't be loaded. This is a mistake in one line of the screen.

1. Write what you expect in the row of break 4.
2. In the fourth terminal:

```sh
node break.mjs 4
```

You should see `Changed: screen/src/CaseDesk.tsx`. The screen needs no restart.

3. See the break for yourself. In the second terminal, stop the service with **Ctrl+C**.
4. Reload the page in your browser. If you see the button `Sign in`, sign in again. You should see `Loading the cases...`, and it stays. Nobody at the desk would know that something is wrong.
5. In the second terminal, start the service again, and wait for `Started CaseDeskApplication`.
6. In the fifth terminal, in `screen`, run the browser tests. The Java tests never open the screen, so they can't notice this one:

```sh
npm run e2e
```

You should see no failed test. Nothing noticed. Write that in the table. Do not put the file back yet.

### Step 3. Write the missing test

Why: this break was invisible only because no test looks there.

Make a new file, `screen/e2e/list-fails.spec.ts`. It is like the test on the [practice page](../practice/README.md), with a different answer and a different thing to look for:

1. Before the sign-in, answer every request for `**/api/cases` with the status 500.
2. Sign in as `robin`.
3. Expect what a person should see now: the alert, and the button `Try again`.

Save. In the table's row "4 again", write what you expect. Then, in the fifth terminal, in `screen`:

```sh
npm run e2e
```

You should see `1 failed`, and it is your new test: the break is still there. The `>` should mark your line with `alert`. If it marks another line, mend your test first.

### Step 4. Prove it

Why: a test that always fails is as useless as one that never does.

In the fourth terminal:

```sh
node break.mjs back
```

In the fifth, run `npm run e2e` again. You should see no failed test. In the row "4 again", write what happened: with the break, and without it. Then, in the fourth terminal:

```sh
node check.mjs
```

You should see a line that starts `Done:`. After `Not yet:`, each line says what is missing.

Leave the three programs running if you go on with "Finished early?".

### If you are stuck

- **`Cannot find module`, with `break.mjs` or `check.mjs`**: the fourth terminal is still in `screen`. Type `cd ..`.
- **`empty-list.spec.ts` fails**: it still looks for `has 12 cases`, from this morning. Write `has no cases` again.
- **All tests pass after break 2**: the service still runs the code from before the break. Stop it and start it again.
- **`Something is broken already`**: type `node break.mjs back` first.
- **`... is not as it was supplied, so nothing was changed`**: you changed that file. The message gives the command that puts it back.
- **`ERR_CONNECTION_REFUSED`, or a browser test stops while it signs in**: one of the three programs does not run.
- **Your new test passes with break 4 in place**: does it look for the alert? Is the word in `getByRole` spelled `alert`?
- **Your new test fails with nothing broken**: compare the address in `page.route` with the one on the [practice page](../practice/README.md). The line must stand before the sign-in.
- **`Could not find a valid Docker environment`**: containers do not run here. In the fifth terminal, in `service`, type `source ../../../../week-03/day-04/ordinary-database.sh`, and run again.
- **The check says that the sign-in server does not answer**: start it again, in the first terminal.
- **You want to start again.** In the exercise folder, run `python3 ../../../reset.py week-04/day-05/exercise-01-break-it-on-purpose`. It removes your changes, your new tests too.

### Finished early?

1. Do break 1: the service has lost its upper limit. Write first which test you expect to notice, and what the database will do. The message holds a surprise: which status came, and who sent it?
2. Make break 4 once more, run your new test, and read its trace with `npx playwright trace`. The [practice page](../practice/README.md) has the commands. Find the request for `cases`, and the step after it. Then put the file back.

### Afterwards, together

1. Which break did you expect another test to notice? What does the test that did notice look at?
2. Every test passed with break 4 in place. What did that tell you, and what did it not?
3. Your new test never asks the service. What does it prove, and what doesn't it?
