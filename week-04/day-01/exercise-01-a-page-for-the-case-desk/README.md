# Exercise 1: A page for the case desk

**Goal:** After this exercise, you can write a form and a table that everybody can use, and lay them out for any width.

**Scenario:** The case desk's service answers in JSON, and its workers can't use that. They need a screen: a form to open a case, and a list of the cases. You build the page today, without any program behind it yet. The desk and its data are made up.

**Where you work:** the folder `week-04/day-01/exercise-01-a-page-for-the-case-desk` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied page. It has a heading and colors, and two empty places. In the terminal, type:

```sh
node check.mjs
```

You should see `Not yet: 8 left.` after about a quarter of a minute.

**What you have:**

- `page/index.html`: the page, with a comment where your form goes and one where your table goes.
- `page/style.css`: the colors and the letters, supplied. Your layout goes below them.
- `sample-cases.md`: four cases for your table.
- `open-page.mjs`: gives out the page, so that your browser can open it. `check.mjs`: the check. It changes nothing.

**What you need to know first:**

- A label belongs to a field when its `for` is the same as the field's `id`.
- `<th>` is a heading of a table, and `<td>` is a value.
- `display: flex` puts the children of an element side by side, and `flex-wrap: wrap` lets them drop below when there is no room.
- `overflow-x: auto` lets the content of a box slide sideways inside that box.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- Each of the three fields has a visible label of its own, and the button is in the form.
- Each of the four cases has a row with its six values, and each column has a heading.
- In a window 1200 pixels wide, the form and the table are beside each other. In a window 320 pixels wide, nothing is cut off at the side.

### Step 1. Open the page

Why: you want to see each change in the browser, as soon as you make it.

First stop the practice page, if it still runs, with **Ctrl+C** in its terminal. Then, in the exercise folder:

```sh
node open-page.mjs
```

You should see `Your page: http://localhost:8080/`. Leave it running. Hold **Ctrl** and click the link. A tab opens with the heading `Case desk` and, below it, `Open a case` and `Cases`. After each change, save the file and reload this tab.

### Step 2. Write the form

Why: a worker must know what to type in each field, also a worker who hears the page and doesn't see it.

File: `page/index.html`. In place of the comment `Your form goes here.`, start with this:

```html
<form>
  <!-- Your three labels and fields go here. -->
  <button type="submit">Open case</button>
</form>
```

Then write the three fields, each with its label:

| Label, word for word | The field's `id` |
|---|---|
| Return number | `return-no` |
| Issue | `issue` |
| Balance due | `balance-due` |

Save and reload. You should see three fields and a button. Click the words of each label. Each time, the cursor lands in the field that belongs to it.

### Step 3. Write the table

Why: a value in a list means something only under its heading.

File: `page/index.html`. In place of the comment `Your table goes here.`, start with this. It has the headings and three of the four cases:

```html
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
    <tr>
      <td>1049</td>
      <td>R-1002</td>
      <td>math error</td>
      <td>open</td>
      <td>2026-08-24</td>
      <td>180.00</td>
    </tr>
    <tr>
      <td>1045</td>
      <td>R-1002</td>
      <td>income mismatch</td>
      <td>open</td>
      <td>2026-07-06</td>
      <td>2400.00</td>
    </tr>
    <tr>
      <td>1043</td>
      <td>R-1001</td>
      <td>late filing</td>
      <td>on hold</td>
      <td>2026-06-09</td>
      <td>310.40</td>
    </tr>
  </tbody>
</table>
```

The last case is yours: 1041, in `sample-cases.md`. Write its row below the others.

Save and reload. You should see four rows under six headings.

### Step 4. Give the parts room

Why: a label that stands closer to its own field than to the one above it needs no guessing.

File: `page/style.css`. Put these below the line `Layout. Yours.`, in place of the empty `main { }`:

```css
main { padding: 0 1rem; }
input { width: 100%; padding: 0.4rem; box-sizing: border-box; }
button { margin-top: 1rem; padding: 0.5rem 1rem; }
th, td { padding: 0.4rem 0.6rem; }
```

The rule for `input` is the one you repaired a field with this morning. One more rule is yours, for `label`: a line of its own, which is `display: block`, and `1rem` of space above it, which is `margin-top`.

Save and reload. You should see each label above its field, with more space above the label than below it. The space at the left and the right of the fields is the same.

### Step 5. Put the form beside the list

Why: on a wide window the worker sees both at once.

File: `page/style.css`. The form and the list are the two `section` elements in `<div class="desk">`. Fill in the empty rule `.desk { }`: its children stand side by side, they may wrap, and there are `2rem` between them, with `gap`. Then add these two rules:

```css
.desk section:first-child { flex: 1 1 14rem; }
.desk section:last-child { flex: 3 1 32rem; min-width: 0; }
```

`section:first-child` picks the first of the two, and `section:last-child` the second. The last value, such as `14rem`, is the width that each part starts with.

Close the browser's tools if they are open, and make the window wide. Save and reload. You should see the form at the left and the table at the right. Make the window narrower. At some width the table drops below the form.

### Step 6. Make it fit 320 pixels

Why: a worker who makes everything four times bigger has a window of about this width left.

In the browser's tools (**F12**), click the small picture of a phone and a tablet, and type `320` as the width. If the table is cut off or the whole page slides sideways, put the table in a box that slides by itself:

1. `page/index.html`: `<div class="wide">` before `<table>`, and `</div>` after `</table>`.
2. `page/style.css`: a rule for `.wide` with `overflow-x: auto`.

Reload. You should see that the page stays still, and only the table slides sideways.

Then run the check. Open a second terminal with **+**:

```sh
node check.mjs
```

You should see a line that starts `Done:`. After `Not yet:`, each line says what is missing. Before you go to lunch, stop `open-page.mjs` in the first terminal with **Ctrl+C**. The afternoon needs its port.

### If you are stuck

- **`Port 8080 is in use. Stop the other program first.`**: the practice page or a service still runs in another terminal. Stop it there with **Ctrl+C**.
- **`Not yet: the packages of the week are not here.`**: in the folder `week-04`, type `npm ci`.
- **`The check needs a browser.`**: in the folder `week-04`, type `npx playwright install --only-shell chromium`.
- **The page hasn't changed**: the file isn't saved, or the page isn't reloaded.
- **A click on a label does nothing**: compare its `for` with the field's `id`, letter by letter.
- **A style does nothing**: select the element in **Elements** and look for your rule in **Styles**. If it is not there, look for a missing `}` in the rule above it.
- **`Layout: on a window 320 pixels wide, something is cut off sideways. The first: table.`**: the last word names the first element that is too wide. For the table, do step 6. For another element, look for a fixed `width`, or for padding without `box-sizing: border-box`.
- **You want to start again.** In the exercise folder, run `python3 ../../../reset.py week-04/day-01/exercise-01-a-page-for-the-case-desk`. It removes your changes.

### Finished early?

1. The desk prints its list on Fridays. Research `@media print`. On paper, leave out the form, and let the table use the full width. In the browser, **Ctrl+P** shows what would be printed. Look at it, and then cancel.
2. In a window wider than 80rem, there is room for more space between the two parts. Research `@media (width >= 80rem)`, and add one breakpoint that changes the gap.

### Afterwards, together

1. A click on the label found a mistake that nobody could see. What else on this page looks right and may be wrong?
2. At which width did your table drop below the form? Which numbers in your CSS decide that?
3. Which part of the page would you read first with the sound of a screen reader, and is that the right part?
