# Week 4, day 2: the exercises

Two exercises, one in each session. Each starts from its own folder, so you need nothing from another exercise. Each has a core, which is what done means, and steps under "Finished early?" for when you finish the core. Open the exercise's folder in VS Code and follow its `README.md`. The case desk and its data are made up.

| Session | Exercise | What you do | Done when |
|---|---|---|---|
| Morning | [Exercise 1: The list, built from components](exercise-01-the-list-from-components/README.md) | Write the type of a case, then a status label, a row and a table, each as a component with typed props | `node check.mjs` prints a line that starts `Done:` |
| Afternoon | [Exercise 2: The form and the list share their state](exercise-02-the-form-and-the-list/README.md) | Load the cases from the service, connect the form to state, and show a new case in the list | `node check.mjs` prints a line that starts `Done:` |

The folder [practice/](practice/README.md) has the lines for the day's "Your turn" slides.

The practice projects and both exercises use port 5173 of your workstation. Stop one with **Ctrl+C** before you start another. The afternoon's exercise also starts the desk's service, on port 8080.

If a command says `vite: not found` or `tsc: not found`, or that the week's packages are not here, type `npm ci` in the folder `week-04`, once.

Each answer is in [answers/](answers/), in the folder of the same name. Try the exercise first.
