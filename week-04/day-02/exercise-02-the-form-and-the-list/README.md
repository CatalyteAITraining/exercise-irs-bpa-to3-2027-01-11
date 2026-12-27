# Exercise 2: The form and the list share their state

**Goal:** After this exercise, you can connect a form to state, and show what it saved in a list that another component draws.

**Scenario:** The case desk's list is now built from components, but it shows four sample cases. The form is on no page yet, and does nothing. You load the real cases from the desk's service, and let a worker open a new one. The desk and its data are made up.

**Where you work:** the folder `week-04/day-02/exercise-02-the-form-and-the-list` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project. It is the morning's exercise, finished, with this exercise's files added. In the terminal, type:

```sh
node check.mjs
```

You should see `Not yet: 2 left.` after a few seconds. More lines can come when these two are done. If you see `Not yet: the packages of the week are not here`, type `npm --prefix ../.. ci`, and run the check again.

**What you have:**

- `screen/src/api.ts`: the types, and two functions that call the service. `listCases()` gives all cases. `openCase(newCase)` opens one, and gives back the case with its number. Both give a promise.
- `screen/src/CaseForm.tsx`: the form's labels, inputs and button. They are connected to nothing.
- `screen/src/App.tsx`: the page, with the sample cases, and a gap for the form. `CaseTable`, `CaseRow` and `StatusLabel` are finished; you don't change them.
- `check.mjs`: the check. It answers for the service itself, so it saves nothing and needs no database.

**What you need to know first:**

- `const [cases, setCases] = useState<Case[]>([]);` is a list in state, empty at first.
- An effect with `[]` runs when the page opens. `loadSomething().then((found) => …)` does its work when the answer is there.
- State that two components need lives in their parent. Data goes down as a prop. A function goes down too, and the child calls it.
- `[added, ...list]` is a new list. Never change the old one.
- An input shows its state with `value`, and changes it with `onChange`. What it gives is always text; `Number(text)` makes a number of it.
- `{ returnNo, issue }` is short for `{ returnNo: returnNo, issue: issue }`.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- When the page opens, it shows the cases that the service sends, and asks only when it opens.
- What is typed stays in the three inputs.
- The button and the Enter key each send one request, with what was typed, and the page does not load again.
- The new case shows in the list one time, with the service's number. Then the inputs are empty.

### Step 1. Start the service and the screen

Why: the cases now come from the desk's service, as on Monday afternoon.

If the afternoon's practice still runs, stop it there with **Ctrl+C**. Then, in your first terminal here, start the service. It uses Monday's database. Leave it running:

```sh
cd ../../desk-service
source ../../week-02/connect.sh
./mvnw spring-boot:run
```

You should see `Started CaseDeskApplication` near the end. The link below it is Monday's page; you don't need it today. Open a second terminal with **+**, and leave this one running too:

```sh
cd screen
npm run dev
```

You should see a line with `Local:` and a link. Hold **Ctrl** and click it. The page shows the heading **Open a case** with nothing below it yet, and four cases, 1049 to 1041. Press **F12** in the browser, choose **Console**, and keep it open.

### Step 2. Load the cases into state

Why: the page decides which list is shown, so the page keeps it.

File: `screen/src/App.tsx`.

1. Make a list of cases in state, empty at first.
2. In an effect, call `listCases()`, and put what it finds in the state. Give the effect its `[]`.
3. Give your state to `CaseTable`, in place of `sampleCases`. Take the import of `sampleCases` out.

You should see more than four cases, with 1050 among them. For a moment before that, the page says `The desk has no cases.` Why is that sentence untrue then? You repair this on Wednesday.

### Step 3. Put the form on the page, and give it a function

Why: the form can't reach the list. The page can, so the page gives the form a way to tell it.

File: `screen/src/App.tsx`.

1. Write a function `addCase` in `App`. It takes `opened`, a `Case`, and sets a new list with `opened` first.
2. In the gap under **Open a case**, write `<CaseForm onOpened={addCase} />`. Import `CaseForm` at the top, as `CaseTable` is.

You should see the form with its three inputs and the list. If you press **Open case** now, the page loads again, and what you typed is gone. That is step 5's work.

### Step 4. Connect the three inputs

Why: the form must know at every moment what is typed.

File: `screen/src/CaseForm.tsx`. Make one state for each input: `returnNo`, `issue` and `balanceDue`. All three start as an empty text, the balance too. Then give each input its `value` and its `onChange`.

You should see that you can type in all three. If an input refuses your letters, its `onChange` is missing or sets another state.

### Step 5. Send the form

Why: here the parts meet: the form's state, the service, and the page's list.

File: `screen/src/CaseForm.tsx`. Write a function in the component, and give it to the form: `<form onSubmit={save}>`.

```tsx
async function save(event: SubmitEvent) {
  // 1. Stop the browser from loading the page again.
  // 2. Call openCase with what was typed, and wait for its answer. The balance must be a number.
  // 3. Tell the page about the case that came back.
  // 4. Empty the three inputs.
}
```

`SubmitEvent` comes from `react`, as in `import { useState, type SubmitEvent } from 'react';`. `openCase` comes from `./api`.

On the page, type return number `R-1003`, issue `penalty query` and balance due `120.5`, and press **Open case**.

You should see the new case at the top of the list, one time, with `open` and `120.50`, and three empty inputs. Its number comes from the service. Load the page again: the case is still there, because the service saved it. If you try more than once, type another issue each time: the service may have saved the first one already.

### Step 6. Check it

Why: the check also tries what you may not have tried, such as the Enter key.

Open a third terminal with **+**. It opens in the exercise folder:

```sh
npm --prefix screen run check
node check.mjs
```

You should see no type error, and then a line that starts `Done:`. After `Not yet:`, each line says what is missing. At the end, stop the screen and the service with **Ctrl+C** in their terminals.

### If you are stuck

- **The page says `The desk has no cases.` and stays like that.** The service does not run, or can't be reached. Look at the first terminal. When it says `Started CaseDeskApplication`, load the page again.
- **`database "casedesk" does not exist`, or `checksum mismatch`, in the first terminal**: the service needs a new, empty database. In that terminal, type `dropdb --if-exists casedesk`, then `createdb casedesk`, and start the service again. It fills the tables itself.
- **You press Open case, and nothing happens.** Look in the console. `The service answered 404` means that the desk has no such return: use one of `R-1001` to `R-1006`. `The service answered 409` means that this return already has a case with this issue: type another issue. `The service answered 400` means that an input is empty, or that the balance is not a plain number: write `1200.50`, without a comma.
- **The check says that the page asks the service again and again**: your effect has no `[]`. The page can look right all the same. Add it, and load the page again.
- **`Type 'string' is not assignable to type 'number'`**: the balance is still text. Which function makes a number of it?
- **A long message at `onSubmit={save}` that names `SubmitEvent`, and says `is missing the following properties`**: the import is missing. Add `type SubmitEvent` to the import from `'react'`. The browser has another type with the same name, and without the import TypeScript takes that one.
- **The new case shows only after you load the page again**: `addCase` changed the old list. Make a new one with the three dots.
- **`Port 5173 is already in use`**, or 8080: a program still runs in another terminal. Stop it there with **Ctrl+C**.
- **You pressed a Run button (▶), and it did not work.** The button can run the check from another folder. In this folder's terminal, type `node check.mjs`.
- **The check says that it needs a browser**: type the command it names, once.
- **A supplied file is missing.** In the exercise folder, `git restore screen/src/api.ts` brings that one file back; use the missing file's own path.
- **This exercise's whole folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-04/day-02/exercise-02-the-form-and-the-list` there.
- **You want to start again.** Stop the screen. In the exercise folder, run `python3 ../../../reset.py week-04/day-02/exercise-02-the-form-and-the-list`. It removes your changes.

### Finished early? Go further. Nothing here is checked

1. Above the table, show how many cases are open, such as `Open cases: 7`. Work it out from the list. Don't keep it in state. Research the array method `filter`. Open one more case: does the number follow by itself?
2. Stop the service, and load the page again. What does the page say, and is it true? Write down what the page should say while it waits, when it fails, and when the desk really has no cases. You build this on Wednesday.

### Afterwards, together

1. `CaseForm` could keep the list of cases itself. What would `CaseTable` show then?
2. You could keep the number of cases in state too. When would it be wrong?
3. The new case came to the top of the list without a reload. Who drew the row, and who decided that it was there?
