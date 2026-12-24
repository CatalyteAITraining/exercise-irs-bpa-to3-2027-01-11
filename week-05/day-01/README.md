# Week 5, day 1: the exercises

Two exercises, one in each session. Each starts from its own folder, so you need nothing from another exercise. Each has a core, and you are done when the core is done. There are more steps under "Finished early?" for when you finish the core. Open the exercise's folder in VS Code and follow its `README.md`. The case desk, its people and its data are made up.

| Session | Exercise | What you do | Done when |
|---|---|---|---|
| Morning | [Exercise 1: Three tests for closing a case](exercise-01-three-tests-for-closing-a-case/README.md) | Plan three tests, each at its own level, write them, and break the code to see each one fail | `node check.mjs` prints a line that starts `Done:` |
| Afternoon | [Exercise 2: A search, and a colleague's change](exercise-02-a-search-and-a-change/README.md) | Close a weakness in the search, prove it with a test, and review a change | `node check.mjs` prints a line that starts `Done:` |

Exercise 2's folder holds the morning's work, finished. So open it after lunch, not before.

The folder [practice/](practice/README.md) has the lines for the day's "Your turn" slides.

## Once this week: the week's packages

In VS Code, open the course folder, and in a terminal:

```sh
cd week-05
npm ci
npx playwright install --only-shell chromium
```

You should see `added 32 packages`, with a time after it. The last command fetches the browser that the tests use. If it is there already, the command prints nothing.

## The sign-in server and the database

The sign-in server of this week is in [../sign-in/](../sign-in/). It is for this class only: it knows two people, `robin` and `dana`, and both have the password `practice`. If last week's sign-in server still runs, stop it with **Ctrl+C**, because both use the same port.

The database `casedesk` from last week does not fit this week's service. Each exercise makes it again, empty, in its first steps. The cases from last week go away with it.

Each answer is in [answers/](answers/), in the folder of the same name. Try the exercise first.
