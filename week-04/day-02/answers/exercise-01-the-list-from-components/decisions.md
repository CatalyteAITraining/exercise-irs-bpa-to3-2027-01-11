# Exercise 1: The list, built from components: the answer

The answer is five files in `finished/`: `api.ts`, `StatusLabel.tsx`, `CaseRow.tsx`, `CaseTable.tsx` and `App.tsx`. `commands.sh` puts them over the supplied start in a temporary folder and runs the type check and the check. `stretch/` holds the first stretch step. The section names below are from the day's reading (week 4, day 2).

## Each part, and why

| Part | Reason, in plain words | Its section |
|---|---|---|
| `Case` with six fields | The names are copied from the service's JSON. The type check never sees the JSON, so a wrong name stays silent there | Describe the data with a type |
| `status: CaseStatus`, not `string` | A wrong status in the code is refused | A union lists what is allowed |
| Three components, one in each file | Each has one job: a word with a colour, a row, a table | Where to cut |
| The prop is named `deskCase` | `case` is a word of JavaScript's own | Pass data in through props |
| `key={deskCase.caseId}` | The number is different for each case and stays with it. A position doesn't | Why the key |
| `STATUS_CLASS[status]` | Reads the class by the status's name | Read a value by its name |
| `if (cases.length === 0) return …` | An empty table looks broken | When there is nothing to show |

## What else the check accepts

- Other names for the props, all fields passed in one prop or one by one, and arrow functions.
- `status` typed as `string`. The exercise asks for `CaseStatus`, so look for it when you walk round.
- A heading cell for the case's number, and a balance with a dollar sign.
- Any key that is different for each case. A position as key also passes, because React gives no warning for it. Ask about it in the recap.
- Any sentence for the empty list.

## Each requirement, and the line that checks it

| What the README asks | Line of `check.mjs` |
|---|---|
| Six fields, each with its type; no `any` | `Types: …`, and `npm run check finds …` |
| The page uses the three components | `Components: nothing uses <…> yet.` |
| One row for each case, its six values, the status as a word | `List: each case of sampleCases …` |
| No warning about keys | `List: React warns …` |
| One line for an empty list | `Empty list: …` |

The check doesn't see step 7, the two mistakes made on purpose.

## The answer set, with what the check printed

Run on 2026-12-23 on the writer's machine. The supplied start prints `Not yet: 5 left.` Each row is the answer with one change.

| Change | Printed |
|---|---|
| no key | `List: React warns in the browser's console that a row has no key.` |
| a prop of type `any` | `Types: "any" switches the types off. Give each component's props their real type.` |
| `balanceDue: string` | `Types: Case in api.ts must have the six fields of the service: three words, a date as text, and two numbers.`, and a second line with the first type error |
| nothing said for an empty list | `Empty list: when there are no cases, the page must say so in one line.` |
| a status that is only a colour | `List: each case of sampleCases needs one row with its six values. The status is a word, not only a colour.` |
| no `StatusLabel` | `Components: nothing uses <StatusLabel> yet.` |
| a second right answer: other prop names, arrow functions | `Done:` |

## Trainer gaps

- Not run on a course workstation yet. It needs the week's packages, the checks' browser, and port 5173 for the page.
- The minutes are estimates. No learner has timed them.
