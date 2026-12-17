# Week 1, day 4: the exercises

Two exercises, one at the end of each session. Each starts from its own folder, so you need nothing from another exercise or another day. Each has a core, which is what done means, and steps under "Finished early?" for when you finish the core. Open the exercise's folder in VS Code and follow its `README.md`. Every return in them is made up.

| Session | Exercise | What you do | Done when |
|---|---|---|---|
| Morning | [Exercise 1: Sort, total and group the returns with streams](exercise-01-sort-total-and-group/README.md) | Sort a batch of returns into a work queue by two keys, total each filing status's late balance due, and count the returns of each status, each with a stream pipeline and no loop | `java Check.java` prints `Done:` |
| Afternoon | [Exercise 2: Read a return file and refuse a broken line](exercise-02-refuse-a-broken-line/README.md) | Read a file of returns inside try-with-resources, refuse a line whose amount is not a number with an exception of your own that names the field and the value, pin that refusal with a test, choose where to catch it and say why, and write one return as JSON and read it back | `java Check.java` prints `Done:` |

Two more folders hold the slides' "Your turn" practice, which nothing checks: [practice/](practice/README.md), small programs you compile with `javac`, and [practice-project/](practice-project/README.md), a Maven project for the tests and JSON.

Each answer is in [answers/](answers/), in the folder of the same name. Try the exercise first.
