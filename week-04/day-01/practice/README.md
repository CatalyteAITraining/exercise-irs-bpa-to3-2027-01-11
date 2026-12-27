# Week 4, day 1: lines for the "Your turn" slides

You type these with your trainer. The page here is only for practice: neither exercise uses it, so what you change may stay. In VS Code, open `week-04/day-01` with **File** > **Open Folder**. Then open a new terminal (**Terminal** > **New Terminal**):

```sh
cd practice
node open-page.mjs
```

You should see two links. Leave it running. For the morning, hold **Ctrl** and click the first link. Your page opens in a new tab of your browser. After each change: save the file, go to that tab, and reload it.

Type the short lines yourself. Copy a block that is longer than five lines, and read it, unless the text says to type it.

To open the browser's tools, press **F12** in the page's tab, or right-click the page and choose **Inspect**.

# Morning

The files are `practice/page/index.html` and `practice/page/style.css`.

## Change a heading that is not yours to change

In the tools, on the **Elements** tab, double-click the words `Desk notes` in the `h1`. Type other words and press **Enter**. The page changes. Now reload it. You should see `Desk notes` again.

## Add a labeled field and a row

In `index.html`, put a second field below the first one:

```html
<label for="text">Text</label>
<input id="text">
```

You should see the field. Click the word `Text`: the cursor lands in the field.

Then put a row under the first one:

```html
<tr><td>2</td><td>W15</td><td>2026-09-02</td><td>Asked for page 2</td></tr>
```

Last, make the four headings real ones: change each `<td>` in the `thead`, and each `</td>`, to `<th>` and `</th>`. You should see them in bold.

## Say which rule wins

In `style.css`, under the line `Which rule wins?`, type these. Before you save, say which color the heading `Late notes` gets:

```css
.late { color: #8a1c1c; }
h2 { color: #1f4e5f; }
```

You should see it in dark red, and the other `h2` in blue-green. In **Elements**, click the red heading. In **Styles**, the color of the `h2` rule has a line through it. Now add a third rule at the end, and say first what changes:

```css
h2 { color: #3d4551; }
```

You should see `Write a note` in gray. `Late notes` stays red.

## Repair a field that sticks out

Type this under `A field as wide as its place`:

```css
label { display: block; margin-top: 1rem; }
input { width: 100%; padding: 0.4rem; }
```

Save and reload. You should see each label on a line of its own, above its field. Look at the space beside the fields. You should see it at the left, and almost none at the right: each field is wider than its place. Add one declaration to the rule for `input`:

```css
input { width: 100%; padding: 0.4rem; box-sizing: border-box; }
```

You should see the same space at both sides.

## Put two parts side by side

Type this under `Two parts side by side`:

```css
.parts { display: flex; flex-wrap: wrap; gap: 2rem; }
.write-part { flex: 1 1 14rem; }
.list-part { flex: 3 1 32rem; min-width: 0; }
```

You should see the form and the table beside each other in a wide window. Make the window narrower, until the table drops below.

Now set the width to 320. In the tools, click the small picture of a phone and a tablet, at the top left, and type `320` as the width. The table is cut off, or the page slides sideways. In `index.html`, put the table in a box: `<div class="wide">` above `<table>`, and `</div>` below `</table>`. In `style.css`:

```css
.wide { overflow-x: auto; }
```

You should see the table slide inside its own box, while the rest of the page stays still.

# Afternoon

The exercise had its own folder. In VS Code, open `week-04/day-01` again with **File** > **Open Folder**, and open a new terminal:

```sh
cd practice
node open-page.mjs
```

Hold **Ctrl** and click the second link, `notes.html`. The file is `practice/page/notes.js`.

## Guess, then type it in the Console

In the tools, choose **Console**. Say what each line gives, and then type it. Press **Enter** after each. If Chrome or Edge refuses what you paste, type it by hand.

```javascript
'180' + 20
Number('180') + 20
Number('')
0.1 + 0.2
```

You should see `'18020'`, `200`, `0` and `0.30000000000000004`.

## Make the page react

Where the file says that the button changes the page:

```javascript
button.addEventListener('click', () => {
  hours.textContent = 'Open from 8 to 4';
});
```

You should see the text after a click. Then press **Save note**: the page loads again, and a `?` stands at the end of the address. In `saveNote`, type:

```javascript
  event.preventDefault();
  const note = { noteId: 'new', workerNo: form.elements['worker-no'].value, text: form.elements['text'].value };
  list.prepend(rowFor(note));
```

And in `rowFor`, above `return row;`:

```javascript
  for (const value of [note.noteId, note.workerNo, note.text]) {
    const cell = document.createElement('td');
    cell.textContent = value;
    row.append(cell);
  }
```

Reload, fill in both fields and press **Save note**. You should see your note as the first row, and the page does not load again. Then save a note with the text `<b>late</b>`. You should see the tag as you typed it.

## Put three lines in order

Write down the order in which these print. Then type them in the Console, all on one line:

```javascript
console.log('A'); fetch('/api/notes').then(() => console.log('B')); console.log('C');
```

You should see `A`, `C`, `B`. The Console may print one more line, such as `undefined`, for the value of what you typed.

## Load the notes, and look at the answer

First, in the Console, one line at a time:

```javascript
(await fetch('/api/notes')).ok
(await fetch('/api/nothing')).ok
```

You should see `true`, then `false`, and a line in red for the 404. `fetch` threw no error. Now type this into `loadNotes` in `notes.js`, line by line. The day's second exercise uses the same shape for the cases:

```javascript
  try {
    const response = await fetch('/api/notes');
    if (!response.ok) {
      throw new Error('refused');
    }
    for (const note of await response.json()) {
      list.append(rowFor(note));
    }
  } catch (error) {
    console.error(error);
    message.textContent =
      'The notes could not be loaded.';
  }
```

You should see two notes in the list. If the page says that the notes could not be loaded, look in the Console: `console.error(error)` prints what went wrong there, in red. A name that you mistyped shows up in the same way.

## Send a note

In `saveNote`, take out the line that starts with `list.prepend`. Put this in its place:

```javascript
  const response = await fetch('/api/notes', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(note)
  });
  if (response.ok) list.prepend(rowFor(await response.json()));
  else message.textContent = 'The note was not saved.';
```

Reload, and save a note. You should see it at the top, with the number `3`. Then save one with an empty text. You should see `The note was not saved.` In **Network**, click the last `notes`: its status is 400, and under **Payload** is what the page sent.

Stop the server with **Ctrl+C** when you are done. The exercises need its port.

## If you are stuck

- **`Port 8080 is in use. Stop the other program first.`**: a server or a service still runs in another terminal. Stop it there with **Ctrl+C**.
- **The page has not changed**: the file is not saved, or the page is not reloaded.
- **`Cannot find module` and a path that ends in `open-page.mjs`**: the terminal is in another folder. Type `cd practice` in `week-04/day-01`.
- **Nothing happens anymore on the afternoon's page**: look in the Console. The red line names the file and the line. A bracket is often missing just above it.
- **You want to start again.** In the folder `practice`, type `python3 ../../../reset.py week-04/day-01/practice`. It removes your changes.
