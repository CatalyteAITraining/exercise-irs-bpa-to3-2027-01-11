# Exercise 1: A screen everybody can use

**Goal:** After this exercise, you can find what stops a person on a screen, say who is stopped, and repair it.

**Scenario:** The case desk is a federal screen, so Section 508 applies to it. A colleague who uses a screen reader and a colleague who uses only the keyboard will start at the desk next week. The screen looks finished, and it had six faults. One is repaired for you as an example. You find the other five, repair them, and write down who each one stops. The desk and its data are made up. Section 508 is real United States law.

**Where you work:** the folder `week-04/day-03/exercise-01-a-screen-everybody-can-use` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). The keyboard, the colors and the browser's tools you try in your own browser. AI tools: none.

**Start from:** the supplied screen. It is yesterday's, with faults put in. The language of the page is repaired already, as you did it in class. So you need nothing of your own. First stop any program that still runs, with **Ctrl+C** in its terminal. Then, in the terminal, type:

```sh
node check.mjs
```

You should see `Not yet: 5 left.` after some seconds. These are five things that the check looked at, not five faults. The check says who is stopped. It doesn't say where the fault is. If you see `Not yet: the packages of the week are not here`, type `npm ci` in a terminal in the folder `week-04`.

**What you have:**

- `screen/`: the screen. In `src`, you change `App.tsx`, `Field.tsx`, `CaseForm.tsx` and `styles.css`.
- `scan.mjs`: the automated scan. `node scan.mjs` opens your screen by itself, with made-up cases, and prints the faults it can see.
- `who-is-stopped.md`: a table with six rows. The first is filled in as the example, and five are yours.
- `check.mjs`: the check. It starts your screen by itself and changes nothing.

**What you need to know first:**

- A label belongs to an input when the label's `htmlFor` and the input's `id` are the same.
- `aria-describedby` on an input holds the `id` of a message. A screen reader can then read the message together with the input.
- Every picture has an `alt`. For a picture that only decorates, it is empty: `alt=""`.
- Text of normal size needs a contrast of at least 4.5 to 1 with its background. Pale text stops people with low vision, and everybody in bright light.
- A real `button` works with Tab, Enter and Space. A `div` does not.
- In the browser's tools, **Elements** has a tab **Accessibility**. It shows the name, the role and the description of the chosen part.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- The scan finds nothing.
- Each input has a name, and a case can be opened with the keyboard alone.
- A message about an input reaches somebody who can't see the screen.
- `who-is-stopped.md` has six full rows, with the example. The check can't judge your reasons. You compare them in the recap.

### Step 1. See the screen, and run the scan (about 6 minutes)

Why: the scan is quick, so it goes first.

First terminal, the service. It uses the database `casedesk` from Monday. Leave it running:

```sh
cd ../../desk-service
source ../../week-02/connect.sh
./mvnw spring-boot:run
```

You should see `Started CaseDeskApplication`. If it says `database "casedesk" does not exist`, type `createdb casedesk`, and start the service again. Second terminal, opened with **+**. Leave it running too:

```sh
cd screen
npm run dev
```

Hold **Ctrl** and click the link beside `Local:`. You should see the form and the list of cases. Third terminal:

```sh
node scan.mjs
```

You should see `The scan finds 3 kinds of fault.` Under each kind, `Here:` shows the piece of the page.

### Step 2. Repair what the scan found (about 20 minutes)

Why: one repair in the right file repairs every place that uses it.

Take the three kinds one at a time:

1. Find the file. Search in `screen` for a word from the `Here:` line, such as `desk.svg`. The search is the magnifying glass at the left of VS Code. Three inputs are listed, and all three come from one component.
2. Repair it. For the pale status, choose *on hold* in **Elements**, and measure as you did in class. Then choose darker letters in `styles.css`.
3. Write its row in `who-is-stopped.md`: what was wrong and where, who is stopped by it and how, and `scan` in the last column. Look at the first row: a few words about a person and their work are enough.
4. Run `node scan.mjs` again.

You should see one kind fewer each time, and at the end `The scan finds 0 kinds of fault.` In your browser, click the word `Issue` above its input. You should see the cursor in the input.

### Step 3. Find the other two by hand (about 20 minutes)

Why: the scan says 0, and two faults are still there.

1. Put the mouse away. Open a case for the return `R-1003` with the keyboard alone. Where do you get stuck? Find that part in `CaseForm.tsx`, and repair it. It belongs to a form, so its type is `submit`, and it needs no `onClick`. Try again.
2. Now empty the inputs, and open a case again. You should see `Give the return number.` and `Give the issue.` on the screen.
3. Choose the first input in **Elements**, and open **Accessibility**. Read its name and its role. What would a person hear about the message?
4. Repair it in `Field.tsx`. That component is used three times, so each message needs an `id` of its own. The supplied `messageId` is one: it is different for each field. Give it to the message, as in class: `id={messageId}`. Then let the input point at it while there is a message.

After the first repair, you should see the new case at the top of the list. After the second, two messages can show at once, and each input has its own. The tools should show the message as the input's **Description**. Write both rows in `who-is-stopped.md`, and say by which hand test you found each.

### Step 4. Run the check (about 4 minutes)

Why: a repair counts when somebody can do the work again.

Third terminal:

```sh
node check.mjs
```

You should see `Done: nobody is stopped by the six faults any more. Compare your reasons in the recap.` After `Not yet:`, each line says who is still stopped. At the end, stop the screen and the service with **Ctrl+C**.

### If you are stuck

- **`Port 5173 is already in use`, `Found another Vite dev process`, or `Port 8080 was already in use`**: another screen or service still runs. Stop it in its terminal with **Ctrl+C**.
- **The page says `The desk has no cases.`**: the service is not running. Look at the first terminal.
- **The page is white**: read the second terminal. It names the file and the line.
- **`node scan.mjs` prints a long error with `ExpectError`**: the screen can't be drawn, because there is a mistake in the code. Type `node check.mjs`. Its first line names the file and the line.
- **`npm run check finds 1 type error`**: the text after it names the file, and the line and column in parentheses.
- **The scan still names `label`**: compare the label's `htmlFor` with the input's `id`. In a component, both come from the same prop, in `{ }`.
- **The service refuses your case, and nothing happens on the page**: this return already has a case with the same issue. Write another issue. The screen doesn't tell you this yet. This afternoon it does.
- **`who-is-stopped.md has 4 full rows of 6`**: a row counts when it says what was wrong in three words or more, who is stopped and how in four words or more, and how you found it.
- **A supplied file is missing.** In this folder's terminal, type `git restore` and its path, such as `git restore scan.mjs`. The file comes back as it was last committed, without your changes.
- **You want to start again.** Stop both programs. In the exercise folder, type `python3 ../../../reset.py week-04/day-03/exercise-01-a-screen-everybody-can-use`. It removes your changes.

### Finished early?

1. Turn on a screen reader on your own computer, and listen to the form once. Windows has Narrator (**Ctrl+Windows+Enter** turns it on and off). A Mac has VoiceOver (**Command+F5**). Can you open a case by listening alone? This shows you the tool. It doesn't show you the life of a colleague who uses it every day and knows it well.
2. Look at the W3C's page that shows one website before and after its repair: <https://www.w3.org/WAI/demos/bad/>. Which of today's six faults do you find there?

### Afterwards, together

1. Which two faults did the scan miss, and what would you have reported if you had stopped at the scan?
2. Read one of your rows aloud, but only who is stopped and how. Can the others say what the fault was?
3. One repair in `Field.tsx` repaired three inputs. Where in your own systems is one repair enough, and where would you need fifty?
