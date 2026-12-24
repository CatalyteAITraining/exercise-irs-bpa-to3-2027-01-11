# Exercise 1: The list, built from components

**Goal:** After this exercise, you can build a list from typed components, and read what the type check says about a mistake.

**Scenario:** The case desk had one plain page, and its script changed the table by hand. The desk now wants the same list in React with TypeScript. The start file and four sample cases are given. The components are not written yet. The desk and its data are made up.

**Where you work:** the folder `week-04/day-02/exercise-01-the-list-from-components` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project. You need nothing from Monday or from the morning's practice. In the terminal, type:

```sh
node check.mjs
```

You should see `Not yet: 5 left.` after a few seconds. If you see `Not yet: the packages of the week are not here`, type `npm --prefix ../.. ci`, and run the check again.

**What you have:**

- `screen/src/App.tsx`: the whole screen, with a gap for your table. `main.tsx` puts it on the page; you don't change that file.
- `screen/src/api.ts`: the type `CaseStatus`, and the type `Case`, which is empty.
- `screen/src/sampleCases.ts`: four cases, as the service would send them.
- `screen/src/statusClass.ts`: the class for each status. `styles.css` has the colours.
- `check.mjs`: the check. It changes none of your files.

**What you need to know first:**

- An interface names the fields of an object. Text is `string`, and every number is `number`. A date in JSON is text.
- A component is a function that gives back markup. Its props have an interface of their own.
- `items.map((item) => <Part key={item.id} … />)` makes one part for each item. The key is a value that is different for each item and stays the same.
- `TABLE[name]` reads a value whose name is in the variable `name`.
- `if (…) { return …; }` before the last `return` gives back something else.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- `Case` has the six fields of the service, each with its type. No component uses `any`, the word that switches the types off.
- The page uses `CaseTable`, `CaseRow` and `StatusLabel`, and shows other cases too, not only the four you see.
- Each column has a heading, and React has no warning about keys.
- With no cases, the page says so in one line.

### Step 1. Start the screen

Why: you see each change at once, and you know where the messages come.

If the morning's practice still runs, stop it there with **Ctrl+C**. Then, in your first terminal here, start the screen. Leave it running:

```sh
cd screen
npm run dev
```

You should see `VITE` and a line with `Local:` and a link. Hold **Ctrl** and click the link. The page says `Case desk` and `Cases`, and nothing more. In your browser, press **F12** and choose **Console**. Keep it open.

Open a second terminal with **+**:

```sh
cd screen
npm run check
```

You should see `tsc --noEmit` and nothing below it: the types fit so far.

### Step 2. Write the type of a case

Why: every component below gets its help from this type.

File: `screen/src/api.ts`. Read one case in `sampleCases.ts`. Then write the six fields in `Case`. Copy the names, because one wrong letter makes another field. For `status`, use the type above, `CaseStatus`.

Second terminal:

```sh
npm run check
```

You should see nothing below `tsc --noEmit`. If a field is missing or has the wrong type, the message points at `sampleCases.ts`, where the value stands.

### Step 3. Write the status label

Why: the smallest box is the easiest to begin with, and you can see it alone.

File: `screen/src/StatusLabel.tsx`, a new file. It takes one prop, `status`, of the type `CaseStatus`. It gives back a `<span>` with the word inside. The span's `className` is `STATUS_CLASS[status]`. Mark the function with `export default`.

To see it, import it in `App.tsx` and use it for a moment, below the line with your gap: `<StatusLabel status="on hold" />`.

You should see `on hold` on a pale yellow colour. Take the line out of `App.tsx` again, and its import too.

### Step 4. Write one row

Why: a row knows one case, and nothing about the others.

File: `screen/src/CaseRow.tsx`, a new file. It takes one prop, `deskCase`, of the type `Case`. The name is not `case`, because `case` is a word of JavaScript's own. It gives back a `<tr>` with six `<td>`, in this order: case, return, issue, status, opened, balance due. The status is your `StatusLabel`. Write the balance with two decimals: `toFixed(2)`.

Run `npm run check` in the second terminal. You should see nothing below `tsc --noEmit`. You see the row on the page after the next step.

### Step 5. Write the table, with a key for each row

Why: this is the step that replaces Monday's loop.

File: `screen/src/CaseTable.tsx`, a new file. It takes one prop, `cases`, a list of `Case`. Start from this markup:

```tsx
<div className="wide">
  <table>
    <thead>
      <tr>
        <th>Case</th>
        <th>Return</th>
        <th>Issue</th>
        <th>Status</th>
        <th>Opened</th>
        <th>Balance due</th>
      </tr>
    </thead>
    <tbody>
      {/* one CaseRow for each case */}
    </tbody>
  </table>
</div>
```

Put your `map` in the `<tbody>`. Which field is a good key? Then use the table in `App.tsx`, in place of the gap, and give it `sampleCases`.

You should see four rows. The first is case 1049 with `180.00`, and the last is case 1041 with `0.00`. The console has no red line about a `key`.

### Step 6. Say it when there is nothing

Why: an empty table looks like a page that is broken.

File: `screen/src/CaseTable.tsx`. When the list has no cases, give back only one `<p>` with a sentence of your own, and no table. Write an `if` for it before the last `return`. To see it, write `cases={[]}` in `App.tsx`.

You should see your sentence, and no table. Put `cases={sampleCases}` back.

### Step 7. Make two mistakes, and read them

Why: from now on these messages are your daily help.

Make one mistake at a time. Look at the editor, then run `npm run check` in the second terminal. Before you read the message, say which file it will name. Then put the line back.

1. In `sampleCases.ts`, change one `'open'` to `'opne'`.
2. In `CaseTable.tsx`, change the prop's name `deskCase=` to `deskcase=`, with a small `c`.

The first time, you should see `Type '"opne"' is not assignable to type 'CaseStatus'`, while the page still opens and shows the wrong word. The second time, you should see `Did you mean 'deskCase'?`, and the page is empty until you put the line back.

Then go to the exercise folder in the second terminal, and run the check:

```sh
cd ..
node check.mjs
```

You should see a line that starts `Done:`. After `Not yet:`, each line says what is missing.

### If you are stuck

- **The page is empty, and white.** A component stopped. Read the first red line in the console, and run `npm run check`.
- **`Property 'caseId' does not exist on type 'Case'`**: the type in `api.ts` does not have the field, or has it with another name.
- **`Cannot find name 'CaseRow'`**: the import at the top of the file is missing.
- **Nothing shows where the rows should be.** With `{` and `}` around the body of the small function in `map`, it needs a `return`. With round brackets it doesn't.
- **`Port 5173 is already in use`**: a screen still runs in another terminal, perhaps the morning's practice. Stop it there with **Ctrl+C**.
- **You pressed a Run button (▶), and it did not work.** The button can run the check from another folder. In this folder's terminal, type `node check.mjs`.
- **`Cannot find module` and `check.mjs`**: the terminal is in another folder. `pwd` prints where it is. If it ends in `screen`, type `cd ..`.
- **The check says that it needs a browser**: type the command it names, once.
- **A supplied file is missing.** In the exercise folder, `git restore screen/src/statusClass.ts` brings that one file back; use the missing file's own path.
- **This exercise's whole folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-04/day-02/exercise-01-the-list-from-components` there.
- **You want to start again.** Stop the screen. In the exercise folder, run `python3 ../../../reset.py week-04/day-02/exercise-01-the-list-from-components`. It removes your changes.

### Finished early? Go further. Nothing here is checked

1. Sort the list by the balance due, the greatest first, without changing the list you were given. JavaScript's `sort` changes the array it is called on. Prove that yours didn't: after your sort, `console.log(cases[0].caseId)` must still say 1049. Write both lines below your `if` from step 6, and take the `console.log` out afterwards.
2. When a case has a balance of 0, show `nothing due` in place of `0.00`. Research how JSX chooses between two values with `? :`.

### Afterwards, together

1. Monday's script made each row with `createElement`. Which mistakes were possible there, and can't happen here?
2. The type check saw `'opne'` in your file. Would it see the same word if the service sent it?
3. Two workers want the row in another order. Which files change, and which don't?
