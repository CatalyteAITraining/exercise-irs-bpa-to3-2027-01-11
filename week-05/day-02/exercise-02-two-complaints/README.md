# Exercise 2: Two complaints

**Goal:** After this exercise, you can go from a person's complaint to the file and the line that cause it, with written evidence, and mend one of two faults.

**Scenario:** Two people at the case desk have complained. They say what they saw, in their own words. Nobody knows where the faults are, and all supplied tests pass. You find both. You mend the first, and the second if you have time. The desk, its people and its data are made up.

**Where you work:** the folder `week-05/day-02/exercise-02-two-complaints` in the course folder, opened in VS Code with **File** > **Open Folder**, and your own browser. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied desk: its service and its screen. The two faults are in it.

**What you have:**

- `complaints.md`: the two complaints.
- `findings.md`: a form with one part for each complaint. You fill it in.
- `service/openapi.yaml`: what the screen and the service have agreed on. It is right.
- `check.mjs`: the check. It tries the desk in a browser of its own, without a window.

**What you need to know first:**

- An idea is a guess with a place: what it could be, and where you look to find out. Write it before you look.
- **F12** opens the browser's tools. **Network** lists each request of the page. Click one: **Headers** has its whole address, and **Response** has the answer.
- `service/openapi.yaml` says how each request and each answer must look.
- In the service's terminal, go down a stack trace to the first line that starts with `at casedesk.`: that is our own code.
- `psql -d casedesk -c "SELECT ..."` shows the rows. The payments are in the table `payment`, with a column `case_id`.
- `robin` and `dana` both have the password `practice`.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- For each complaint, `findings.md` has two ideas with all three columns filled in, the cause in one sentence, and the file with the number of the line.
- The first fault is mended, and you say what you saw after your fix.
- In the browser, a search shows the cases that it should, and an empty search shows all of them.

The second fix is for those who have time. The check tells you at the end whether it is done.

### Step 1. Start the three programs

Why: a complaint is about the whole desk, so you need the whole desk.

If the practice's service still runs, stop it with **Ctrl+C**. First terminal, the sign-in server. Leave it running:

```sh
cd ../../sign-in
./mvnw spring-boot:run
```

You should see `Started SignInApplication` near the end. Second terminal, with **+**. Make a new, empty database, and start the service. Leave it running:

```sh
cd service
source ../../../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run
```

You should see `Started CaseDeskApplication` near the end. Third terminal:

```sh
cd screen
npm run dev
```

Hold **Ctrl** and click the link after `Local:`. Sign in as `robin`, with the password `practice`. You should see a list of 12 cases.

### Step 2. Find the cause of complaint 1

Why: what a person tells you is where the fault shows. That is not always where it is.

1. Read complaint 1 in `complaints.md`. Do what Robin did. You should see what Robin saw.
2. In `findings.md`, write two ideas about the cause, each with the place where you will look. Change nothing yet.
3. Look in those places. Write what you saw, and whether the idea stands or falls. An idea that falls stays in the table: it saves the next person the work.
4. Write the cause in one sentence, and the file and the number of the line.

### Step 3. Mend it, and look again

Why: a fix is proved by the same steps that showed the fault.

Change as little as you can, and save. A change in the service needs a new start of the service. Then do once more what Robin did. In `findings.md`, write what you see now.

### Step 4. Find the cause of complaint 2

Why: this time the browser can tell you that something failed, and not what.

Start this 25 minutes before the end at the latest. If complaint 1 is not mended by then, write what you have, and come back to it.

1. Do what Dana did, with the cases that the complaint names. Then try two or three other cases.
2. Write two ideas, each with a place to look.
3. Look. Go from the browser to the service's terminal, and from there to the rows of the case. For the rows, open a fourth terminal, and type `source ../../../week-02/connect.sh` there first.
4. Write the cause in one sentence. The line where the program stopped is not the whole cause: say also which rows make it stop.

### Step 5. Check it

In the fourth terminal, in the exercise folder. The sign-in server must run. If containers do not run on your workstation, type `source ../../../week-03/day-04/ordinary-database.sh` first, in this same terminal:

```sh
node check.mjs
```

You should see a line that starts `Done:` in less than a minute. After `Not yet:`, each line says what is missing. At the end, stop all three programs with **Ctrl+C**.

### If you are stuck

- **You have no idea to write**: write one idea for each side. "The screen asks for the wrong thing" and "the service answers the wrong thing" are two ideas, and one look between them settles both.
- **The Network view is empty**: it shows only what happens while it is open. Do the step on the page again.
- **You can't find the failure in the service's terminal**: press the button on the page once more, and look at the end of the terminal. The time of the line must be the time of your click.
- **Every line of the stack trace looks foreign**: go down further. The lines of Java itself come first here.
- **`The sign-in server does not answer`**: start it as in step 1.
- **You are signed in, and every call gets 401**: the sign-in server was started again since. Close the tab, open the address in a new one, and sign in again.
- **`Port 8080 was already in use`**, or `Port 5173 is already in use`: another program still runs. Stop it in its terminal.
- **`Not yet: the packages of the week are not here`**, or `vite: not found`: in a new terminal, type `cd ../..`, and then `npm ci`.
- **`command not found: psql`, or `connection refused`**: type `source ../../../week-02/connect.sh` first, in the same terminal, in the exercise folder.
- **`Could not find a valid Docker environment`**: containers do not run here. See step 5.
- **You want to start again.** Stop the screen. In the exercise folder, run `python3 ../../../reset.py week-05/day-02/exercise-02-two-complaints`. It removes your changes, your notes too.

### Finished early? Go further. Nothing here is checked

1. Mend the second fault. Start the service again, do what Dana did, and run `node check.mjs` once more.
2. All supplied tests passed with both faults in. Which test would have caught each one, and at which level?
3. The log does not say for which case it failed. Research how an earlier week wrote the case number into a log line.

### Afterwards, together

1. Which of your ideas fell, and what did you see that made it fall?
2. For complaint 2, the browser, the log and the rows each told you a part. Which part did each one tell?
3. Robin thought: "it was me." What could the screen have said, so that Robin knew better?
