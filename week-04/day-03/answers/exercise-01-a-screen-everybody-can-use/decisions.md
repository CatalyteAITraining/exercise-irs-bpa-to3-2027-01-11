# Exercise 1: A screen everybody can use: the answer

The answer is in `finished/`: four changed files of the screen, and the table `who-is-stopped.md` with six rows. The language is repaired in the supplied screen, and its row is the example. `commands.sh` puts them into a copy of the starter and runs the check. The reading is the day's (week 4, day 3).

## Each repair, and its reason

| Fault | Repair | Found by | The reading |
|---|---|---|---|
| The page names no language | `<html lang="en">` in `index.html`, supplied | the scan | § Give every part its name, role and place |
| The picture has no `alt` | `alt=""` in `App.tsx`, because the picture only decorates | the scan | the same |
| No label is tied to its input | `htmlFor={id}` in `Field.tsx`, once for all three | the scan | the same |
| *on hold* is pale: 2.19 to 1 | darker letters, `#6b4200`: 7.97 to 1 | the scan | § Measure contrast |
| *Open case* is a `div` | `<button type="submit">` in `CaseForm.tsx` | Tab goes past it | § Do everything from the keyboard |
| The message belongs to no input | an `id` on the message, and `aria-describedby` on the input, in `Field.tsx` | the accessibility view | § A message that belongs to a field |

The first five break a criterion of WCAG 2.0 A or AA: 3.1.1, 1.1.1, 1.3.1 with 4.1.2, 1.4.3 and 2.1.1. For the sixth, say who is stopped by it. The text of the message is there, which is what 3.3.1 asks for.

## What else the check accepts

- An `alt` with words. The picture says nothing that the heading doesn't, so empty is better.
- Any color with a contrast of 4.5 to 1 or more.
- The supplied `messageId` in `Field.tsx`, in both places. The answer writes the same text there, in full.
- Any words in the table, if a row is full. Only people can judge a reason.

## What it refuses

| Work handed in | What the check says |
|---|---|
| a `placeholder` in place of a tied label | the name of each input is not told |
| a `div` with `role="button"` | somebody who uses only the keyboard can't open a case |
| an `aria-describedby` that points at nothing | somebody is not told what is wrong with an input |
| one fixed `id` on every message | the same. The second input would point at the first message |

## The debrief questions

1. The `div` and the message that belongs to no input. The report would have said *no faults found*, and that would have been true of the scan only.
2. A good row lets the others guess the fault. "Can't open a case, because Tab never gets to *Open case*" does. "Bad for accessibility" does not.
3. One repair is enough where one component, one copybook or one map is used in many places.
