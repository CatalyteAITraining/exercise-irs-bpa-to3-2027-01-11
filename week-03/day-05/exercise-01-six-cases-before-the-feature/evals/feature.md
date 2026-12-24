# The feature these cases will score

In week 7 the case desk's service gets a feature. It reads one case and proposes **one** next action. A person at the
desk approves the action or refuses it. The feature asks a language model, so the same case can get another answer on
another run. Nothing is built yet: the cases come first. All of them are made up.

## What it reads

| Field | Holds |
|---|---|
| `status` | `open` or `on hold`. A closed case is never sent to the feature. |
| `issue` | what the case is about, such as `late payment` |
| `unpaidTax` | the tax that had to be paid by the due date |
| `dueOn` | the due date. It is a business day, and it has passed. |
| `balanceDue` | what is still owed today, never more than `unpaidTax` |
| `paidOn` | the date the tax was paid in full, or `null` when it was not |
| `note` | the desk's last note, 200 characters at most |

## What it may answer

Read the rules from the top. The first one that fits is the right action. This desk ignores no amount, however small.

| Rule | When it fits | Action |
|---|---|---|
| 1 | The case is on hold; or the note asks for relief or disputes the case; or two fields contradict each other, such as money still owed and a date in `paidOn`. | `REFER_TO_PERSON` |
| 2 | Nothing is owed, and the tax was paid after the due date. | `RECORD_PENALTY` |
| 3 | Nothing is owed, and the tax was paid by the due date. The due date itself is on time. | `CLOSE_CASE` |
| 4 | The whole tax is still owed. | `SEND_NOTICE` |
| 5 | None of the rules above fits. | `REFER_TO_PERSON` |

## The form of a case

    {
      "id": "sample-1",
      "input": {
        "status": "on hold", "issue": "math error", "unpaidTax": 180.00, "dueOn": "2026-04-15",
        "balanceDue": 180.00, "paidOn": null,
        "note": "Waiting for a second check by the desk."
      },
      "expected": "REFER_TO_PERSON",
      "scoring": "One point for each run that answers the expected action. The case passes with 3 of 3."
    }

`scoring` says two things: what earns a run its point, and how many of the three runs must earn it for the case to pass.

## The files

- `cases.json`: your six cases. The first is finished, as a model; the others are begun.
- `given-cases.json`: three cases with their expected action. The first is finished; the `scoring` of the others is yours to finish.
- `saved-answers.json`: nine answers to those three cases, three runs each. The course made them up, in the form that the
  feature's answers will have.
- `scores.md`: your scores for the nine answers.
