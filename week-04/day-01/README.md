# Week 4, day 1: the exercises

Two exercises, one in each session. Each starts from its own folder, so you need nothing from another exercise. Each has a core, which is what done means, and steps under "Finished early?" for when you finish the core. Open the exercise's folder in VS Code and follow its `README.md`. The case desk and its data are made up.

| Session | Exercise | What you do | Done when |
|---|---|---|---|
| Morning | [Exercise 1: A page for the case desk](exercise-01-a-page-for-the-case-desk/README.md) | Write a form with labels and a table with headings, and lay them out for a wide and a narrow window | `node check.mjs` prints a line that starts `Done:` |
| Afternoon | [Exercise 2: A page that calls the service](exercise-02-a-page-that-calls-the-service/README.md) | Show the service's cases on the page, send a new case, and say so when a call fails | `node check.mjs` prints a line that starts `Done:` |

The folder [practice/](practice/README.md) has the lines for the day's "Your turn" slides.

## Once this week: the week's packages

The packages are programs that others wrote and that this week uses. Do this once, today. Open the course folder in VS Code, and open a new terminal (**Terminal** > **New Terminal**):

```sh
cd week-04
npm ci
npx playwright install --only-shell chromium
```

You should see `added 32 packages` and, after the second line, `Chrome Headless Shell` with `downloaded to` near the end. If the second line prints nothing, the browser is already there. That is a browser without a window. Only the checks use it.

Both exercises and the practice page use port 8080 of your workstation, so stop one before you start another.

Each answer is in [answers/](answers/), in the folder of the same name. Try the exercise first.
