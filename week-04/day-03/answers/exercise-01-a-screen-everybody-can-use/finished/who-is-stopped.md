# Six faults, and who is stopped by them

Write one line for each fault, after you have repaired it. A few words are enough. The first fault is repaired, and its line is the example.

| | What was wrong, and where | Who is stopped by it, and how | Found by the scan, or by hand |
|---|---|---|---|
| 1 | The page named no language, in index.html | Somebody who uses a screen reader hears English words with wrong sounds | scan |
| 2 | The picture beside the heading had no alt, in App.tsx | Somebody who uses a screen reader: it says a file name in place of nothing | scan |
| 3 | The labels were not tied to their inputs, in Field.tsx | Somebody who uses a screen reader hears "edit text" and not which field it is; a click on the label does nothing | scan |
| 4 | "on hold" was pale letters on a pale color, in styles.css | Somebody with low vision, or a screen in bright light, can't read the status | scan |
| 5 | "Open case" was a div with a click, in CaseForm.tsx | Somebody who uses only the keyboard can't reach it, so can't open a case | by hand, with Tab |
| 6 | The message under a field was not tied to it, in Field.tsx | Somebody who uses a screen reader is in the field and is not told what is wrong with it | by hand, by reading the page's code |
