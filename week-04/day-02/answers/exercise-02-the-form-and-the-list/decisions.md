# Exercise 2: The form and the list share their state: the answer

The answer is two files in `finished/`: `App.tsx` and `CaseForm.tsx`. `commands.sh` puts them over the supplied start in a temporary folder and runs the type check and the check. `stretch/` holds the first stretch step. The section names below are from the day's reading (week 4, day 2).

## Each part, and why

| Part | Reason, in plain words | Its section |
|---|---|---|
| `App` owns `cases` | The form adds a case and the table shows it, so their parent keeps the list | Decide who owns the state |
| `useEffect(…, [])` | The page asks the service when it opens, and not after each change | Load the data when the screen opens |
| `setCases([opened, ...cases])` | React needs a new array to see that something changed | Make a new array, don't change the old one |
| Three states in `CaseForm`, all text | Nobody else needs what is half typed. An input always gives text | Let state hold what is typed |
| `onSubmit`, not a click on the button | The Enter key sends the form too | Send the form |
| `event.preventDefault()` first | Without it the browser loads the page again | Send the form |
| The case that came back goes in the list | The service gave it the number, the status and the date | Decide who owns the state |

The answer writes the arrow function inside `<CaseForm onOpened={…} />`. The README asks for a function `addCase`. Both do the same.

## What else the check accepts

- One state object for the three inputs; `parseFloat`; `then` in place of `await`.
- Loading the whole list again after a save, in place of adding the one case. It costs one more request.
- The new case at any place in the list. The README asks for the top.

## Each requirement, and the line that checks it

| What the README asks | Line of `check.mjs` |
|---|---|
| The service's cases, asked for only when the page opens | `List: when the page opens …`, `List: the page asks the service again and again …` |
| What is typed stays | `Form: the page needs the three labelled inputs …` |
| One request, with what was typed, without a reload | `Form: the button must send one request …` |
| The Enter key | `Form: the Enter key in an input must send the form too.` |
| The new case one time, with the service's number | `New case: …` |

## The answer set, with what the check printed

Run on 2026-12-23 on the writer's machine. The supplied start prints `Not yet: 2 left.` Each row is the answer with one change.

| Change | Printed |
|---|---|
| the old list changed in place | `New case: it must show in the list one time, with no reload, and with the number that the service answered.` |
| a row that shows, but nothing was sent | `Form: the button must send one request to the service, and the page must not load again.` |
| an effect without `[]` | `List: the page asks the service again and again. Which list does your effect wait for?` |
| no `preventDefault` | `Form: the button must send one request to the service, and the page must not load again.` |
| an input without `onChange` | `Form: the page needs the three labelled inputs, and what is typed must stay in them.` |
| a click in place of `onSubmit` | `Form: the Enter key in an input must send the form too.` |
| still the sample cases | `List: when the page opens, it must show the cases that the service sends, not the sample cases.` |
| a second right answer: one state object, the list loaded again | `Done:` |

With the real service and a new database, the list has 12 cases, 1052 to 1041. The case of step 5 gets number 1053, and `Open cases:` then says 8.

## Trainer gaps

- Not run on a course workstation yet. It needs Monday's database `casedesk`, and ports 8080 and 5173 free.
- The minutes are estimates. No learner has timed them.
- When the service refuses a case, the page says nothing. That is the plan: Wednesday adds it.
