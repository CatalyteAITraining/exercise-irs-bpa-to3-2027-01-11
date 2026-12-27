# Week 4, day 2: lines for the "Your turn" slides

You type these with your trainer. There is one small project for the morning and one for the afternoon. Neither exercise uses them, so what you change here may stay. In VS Code, open the folder `week-04/day-02` with **File** > **Open Folder**.

# Morning

Open a terminal (**Terminal** > **New Terminal**), and start the project. Leave it running:

```sh
cd practice/morning
npm run dev
```

You should see `VITE` and a line with `Local:` and a link. Hold **Ctrl** and click the link. The page says `Case workers` and `Akron`. If you see `vite: not found` instead, type `npm ci` in the folder `week-04`, and start again.

Open a second terminal with **+**. You use it for the type check:

```sh
cd practice/morning
npm run check
```

You should see the name of the command, `tsc --noEmit`, and nothing below it. No news means that all types fit.

All files below are in `practice/morning/src`.

## Break a type, and find the message

In `App.tsx`, change `'Akron'` to `'Arkon'`, and save.

1. Look at the page. It opens, and shows the wrong word.
2. Look at the editor. There is a red line under `office`. Hold the mouse over it, and read.
3. In the second terminal, type `npm run check` again.

You should see `src/App.tsx:3:7 - error TS2820`, and the question `Did you mean '"Akron"'?`. Now put `'Akron'` back, save, and run the check once more.

## Write the type of a worker

In `worker.ts`, a comment shows one worker as JSON. Below it, write the interface:

```ts
export interface Worker {
  workerNo: string;
  name: string;
  office: Office;
  openCases: number;
}
```

The browser has a type of its own with the name `Worker`. So if you forget an import of yours, TypeScript takes the browser's type, and says `'workerNo' does not exist in type 'Worker'` or `Property 'name' does not exist on type 'Worker'`. Then add the `import type` line.

In `workers.ts`, say that the list holds workers. Add the import at the top, and `: Worker[]` before the `=`:

```ts
import type { Worker } from './worker';

export const workers: Worker[] = [
```

Run the check: nothing below the command. Then change one `openCases: 2` to `openCases: '2'`, and run it again. You should see `Type 'string' is not assignable to type 'number'.` Change it back.

## Put values into the markup

In `App.tsx`, add an import, and change the line with `{office}`:

```tsx
import { OFFICE_PHONE } from './officePhone';
```

```tsx
<p className="office">{office}: {OFFICE_PHONE[office]}</p>
```

You should see `Akron: 330-555-0115` on the page. Change `office` to `'Toledo'`: the number changes too.

## Write a component with a typed prop

Make a new file, `WorkerLine.tsx`:

```tsx
import type { Worker } from './worker';

interface WorkerLineProps {
  worker: Worker;
}

export default function WorkerLine({ worker }: WorkerLineProps) {
  return <li>{worker.name}, {worker.office}: {worker.openCases} open</li>;
}
```

In `App.tsx`, use it two times. Add the two imports, and put the list under the line with the telephone number:

```tsx
import WorkerLine from './WorkerLine';
import { workers } from './workers';
```

```tsx
<ul>
  <WorkerLine worker={workers[0]} />
  <WorkerLine worker={workers[1]} />
</ul>
```

You should see Robin Vale and Kim Doyle on the page. Now write `wroker` for `worker` in one of the two lines. The editor underlines it before you save. Read the message. If you save it like this, the page is empty: the component has no worker to show. Change it back.

## Make the list from the array

Make a new file, `WorkerList.tsx`:

```tsx
import type { Worker } from './worker';
import WorkerLine from './WorkerLine';

interface WorkerListProps {
  workers: Worker[];
}

export default function WorkerList({ workers }: WorkerListProps) {
  if (workers.length === 0) {
    return <p>No workers to show.</p>;
  }
  return (
    <ul>
      {workers.map((worker) => (
        <WorkerLine key={worker.workerNo} worker={worker} />
      ))}
    </ul>
  );
}
```

In `App.tsx`, import `WorkerList` in place of `WorkerLine`. Then write one line in place of the whole `<ul>`:

```tsx
<WorkerList workers={workers} />
```

You should see four workers. Then try `workers={[]}`: the page says `No workers to show.` Put `workers={workers}` back.

Run the check once more. Then stop the project in the first terminal with **Ctrl+C**, because the exercise uses the same port, 5173.

# Afternoon

VS Code still has the exercise's folder open. Stop whatever still runs in a terminal with **Ctrl+C**. Then open the folder `week-04/day-02` again with **File** > **Open Folder**. In a new terminal (**Terminal** > **New Terminal**), type:

```sh
cd practice/afternoon
npm run dev
```

Hold **Ctrl** and click the link. Open the console of your browser: press **F12** in Chrome or Edge, and choose **Console**. All files below are in `practice/afternoon/src`.

## Make a number change on the page

Click **Check one** three times. You should see `checked is 1`, `2` and `3` in the console, and `Cases checked: 0` on the page.

In `Checked.tsx`, make the number state. Add the import, and change two lines:

```tsx
import { useState } from 'react';
```

```tsx
const [checked, setChecked] = useState(0);
```

```tsx
setChecked(checked + 1);
```

Before you click: what will the page say after one click, and what will the console say? Then click. You should see `Cases checked: 1` on the page, and `checked is 0` in the console.

## Keep what is typed in state

In `NoteForm.tsx`, add the import at the top. In the function, add the state and a function that sends:

```tsx
import { useState, type SubmitEvent } from 'react';
```

```tsx
const [text, setText] = useState('');

function save(event: SubmitEvent) {
  event.preventDefault();
  console.log('saved:', text);
  setText('');
}
```

Then connect the form and the input, and count the letters:

```tsx
<form onSubmit={save}>
```

```tsx
<input id="note" value={text} onChange={(event) => setText(event.target.value)} />
<p>{text.length} characters</p>
```

You should see the count change with each letter. Press **Enter**: the console says `saved:` and your text, the field is empty, and the page does not load again.

## Let the page own the notes

In `NoteForm.tsx`, take a function from the parent. Write the interface above the function, and change the function's first line:

```tsx
interface NoteFormProps {
  onSaved: (text: string) => void;
}
```

```tsx
export default function NoteForm({ onSaved }: NoteFormProps) {
```

In `save`, write `onSaved(text);` in place of the line with `console.log`.

Then change `NotePage.tsx`, so that it is this:

```tsx
import { useState } from 'react';
import NoteForm from './NoteForm';
import type { Note } from './notes';

export default function NotePage() {
  const [notes, setNotes] = useState<Note[]>([]);

  function addNote(text: string) {
    const added: Note = { noteId: notes.length + 1, text };
    setNotes([added, ...notes]);
  }

  return (
    <section>
      <NoteForm onSaved={addNote} />
      <p>Notes: {notes.length}</p>
      <ul>
        {notes.map((note) => <li key={note.noteId}>{note.text}</li>)}
      </ul>
    </section>
  );
}
```

Save two notes. You should see the newer one on top, and `Notes: 2`.

## Load the notes when the page opens

In `NotePage.tsx`, change two imports, and add the effect under the line with `useState`:

```tsx
import { useEffect, useState } from 'react';
import { loadNotes, type Note } from './notes';
```

```tsx
useEffect(() => {
  loadNotes().then((found) => setNotes(found));
}, []);
```

Load the page again. You should see `Notes: 0`, and after a second `Notes: 2`. The console says `loading the notes` two times, because React does this on purpose while you develop.

Stop the project with **Ctrl+C**, because the exercise uses the same port.
