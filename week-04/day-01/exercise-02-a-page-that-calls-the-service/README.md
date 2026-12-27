# Exercise 2: A page that calls the service

**Goal:** After this exercise, you can load data from a service, send a form to it, and tell the user when a call fails.

**Scenario:** The page has its form and its table, but the table is empty and the button does nothing useful. The service holds the cases. You write the program between them. The desk and its data are made up.

**Where you work:** the folder `week-04/day-01/exercise-02-a-page-that-calls-the-service` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied page. It is the morning's page, finished, with an empty table. In the terminal, type:

```sh
node check.mjs
```

You should see `Not yet: 5 left.` after about a quarter of a minute. The check answers for the service itself, so nothing has to run, and it saves nothing.

**What you have:**

- `page/desk.js`: the page's program, begun. `rowFor` is finished, and `loadCases` and `openCase` are yours. This is the only file you change.
- `page/index.html`: the page. The form's `id` is `open-case`, the body of the table is `cases`, and the empty line for messages is `message`.
- `../../desk-service`: the service. It answers `/api/cases`, and it gives out your page too. You change nothing there.

**What you need to know first:**

- `const response = await fetch(address)` waits for the answer. `response.ok` is true for a status from 200 to 299, and `await response.json()` gives the data.
- `append` puts an element at the end of its parent, and `prepend` at the start.
- `event.preventDefault()` stops the form's own sending.
- `throw new Error('...')` inside `try` goes straight to `catch`. A call that got no answer goes there too.

One case, as the service sends it:

```json
{"caseId":1049,"returnNo":"R-1002","issue":"math error","status":"open","openedOn":"2026-08-24","balanceDue":180.00}
```

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- Every case that the service sends is in one row, with its six values. A tag in the words is shown as it was sent.
- The button sends one `POST` with JSON, and the page does not load again. The service's answer comes first in the list.
- When a call fails, a line on the page says so. That holds for an answer such as 409, and for no answer at all.

### Step 1. Start the service

Why: this service gives out both the page and the data, so they share one address.

First terminal. Make a new, empty database, and start the service. Leave it running:

```sh
cd ../../desk-service
source ../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run
```

You should see a long line near the end that closes with `Your page: http://localhost:8080/`. The first start on a machine takes longer. While it starts, read step 2 in the editor, and begin step 3. Hold **Ctrl** and click the link. You should see the form, and a table with headings and no rows.

The new database is needed because the one from week 3 has a table that is not the same for every learner.

### Step 2. Read how one row is made

Why: every case becomes a row in the same way, so one function does it. You wrote one like it this afternoon, for the notes.

File: `page/desk.js`, the function `rowFor`. It is finished. Read it, and find two lines:

1. Which line keeps a tag harmless that somebody typed as an issue?
2. Which line gives the balance its two decimals?

### Step 3. Load the cases

Why: the worker wants to see the list as soon as the page is there.

File: `page/desk.js`, the function `loadCases`. You typed the same shape this afternoon, in `loadNotes`. Open `practice/page/notes.js`, in the folder `week-04/day-01`, with **File** > **Open File**, and follow it. In a `try`:

1. Fetch `/api/cases`.
2. If `response.ok` is false, throw an error.
3. For each case in the answer, append its row to `list`. Name the variable of your loop `deskCase`: `case` is a word of the language, and you can't use it as a name.

Start the `catch` as in `loadNotes`, with `} catch (error) {` and `console.error(error);`. Then your own mistakes show in the Console too. Below that, give `message` one line of text for the worker, such as `The cases could not be loaded.`

Save and reload. You should see 12 cases, from 1052 down to 1041. In the tools, **Network** has a line `cases` with the status 200.

### Step 4. Open a case

Why: this is what the desk needs the page for.

File: `page/desk.js`, the function `openCase`:

1. Stop the form's own sending. Do this first.
2. Empty `message`, so that an old message does not stay.
3. Put this below. It makes an object from the three fields, and sends it:

   ```javascript
     const newCase = {
       returnNo: document.getElementById('return-no').value,
       issue: document.getElementById('issue').value,
       balanceDue: Number(document.getElementById('balance-due').value)
     };
     try {
       const response = await fetch('/api/cases', {
         method: 'POST',
         headers: { 'Content-Type': 'application/json' },
         body: JSON.stringify(newCase)
       });
       // Yours: what happens after the answer.
     } catch (error) {
       console.error(error);
       // Yours: one line for the worker.
     }
   ```

   What a person typed is always text. `Number` makes a number from it.

In place of the first comment:

1. If `response.ok` is false, throw an error.
2. Take the service's answer, and put its row first in the list.
3. Empty the form with `form.reset()`.

In place of the second comment, give `message` one line, such as `The case was not opened.`

Save and reload. Open a case with the return number `R-1005`, the issue `missing form` and the balance `120.50`. You should see it as the first row, with the number 1053 and today's date. You typed neither. Reload: the case is still there, because the service saved it.

### Step 5. See it fail

Why: a screen that says nothing after a failure makes the worker press again.

1. The form is empty again. Type the same case once more, all three fields, and press the button. You should see your message, and no new row. In **Network**, the last `cases` line has the status 409: the desk does not take a second case with the same return and the same issue.
2. Stop the service in the first terminal with **Ctrl+C**. Do not reload the page, because the service gives out the page too. Press the button. Your message stays on the page, and **Network** has a new `cases` line. It is marked as failed: no answer at all. On the workstation it may show a status such as 502 instead: the workstation's gateway answered in the service's place, and your look at `response.ok` caught it.

Then run the check. Open a second terminal with **+**:

```sh
node check.mjs
```

You should see a line that starts `Done:`. After `Not yet:`, each line says what is missing.

### If you are stuck

- **`Port 8080 was already in use`**: the morning's page or another service still runs in another terminal. Stop it there with **Ctrl+C**.
- **`Migration checksum mismatch`**: the database is last week's. Stop the service, and do `dropdb` and `createdb` from step 1 again.
- **`dropdb` says that the database is being accessed by other users**: a service still runs. Stop it first.
- **The table stays empty**: look in **Network**. No line `cases` means that your code never got as far as `fetch`. A line with 200 means that the mistake comes after it: look in the **Console**. Nothing there? Then look whether `console.error(error);` stands in your `catch`, and whether your loop appends each row to `list`.
- **The page loads again when you press the button, and a `?` stands in the address**: `event.preventDefault()` is missing, or an error came before it.
- **`undefined` in a cell**: the name in your code is not the name in the JSON. Capital letters count.
- **`toFixed is not a function`**: the balance is not a number there. Look at which object you gave to `rowFor`.
- **Your message comes, and the case is in the list after a reload**: the service saved it, and an error came later in your `try`. Read the red line in the Console, which `console.error(error)` in the `catch` prints.
- **You want to start again.** In the exercise folder, run `python3 ../../../reset.py week-04/day-01/exercise-02-a-page-that-calls-the-service`. It removes your changes.

### Finished early?

Start the service again with `./mvnw spring-boot:run` and wait for the line with your page's address.

1. While a case is being saved, the worker can press the button again. Research a button's `disabled`. Switch the button off before the call, and on again afterwards, also when the call fails. `finally` is the word to look for.
2. The message is the same for every failure. For the status 404, say that the desk has no such return. Try it with `R-9999`.

The next case you open does not get the number 1054. The database gave that number to the case it refused, and does not use it again. Stop the service with **Ctrl+C** when you are done.

### Afterwards, together

1. You saw two kinds of failure in step 5. Which one did `fetch` tell you about, and which one did you have to look for?
2. Why does the page show the service's answer, and not what the worker typed?
3. The page now has a list and the service has one. Name a moment when they are not the same.
