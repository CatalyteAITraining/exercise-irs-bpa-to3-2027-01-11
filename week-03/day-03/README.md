# Week 3, day 3: the exercises

Two exercises, one in each session. Each starts from its own folder, so you need nothing from another exercise or another day. Each has a core, which is what done means, and steps under "Finished early?" for when you finish the core. Open the exercise's folder in VS Code and follow its `README.md`. The case desk and all its data are made up.

| Session | Exercise | What you do | Done when |
|---|---|---|---|
| Morning | [Exercise 1: Cases that stay, and one report](exercise-01-cases-that-stay/README.md) | Move the service's cases from memory into the desk's tables; then answer a question about every office with SQL of your own | `java Check.java` prints a line that starts `Done:` |
| Afternoon | [Exercise 2: Both saves, or neither](exercise-02-both-saves-or-neither/README.md) | Add a table with a migration; make the second of two saves fail, see what stays, and put a transaction round both | `java Check.java` prints a line that starts `Done:` |

Exercise 2's folder starts from the morning's work, finished. So open it after lunch, not before.

Each new terminal needs `source ../../../week-02/connect.sh` first, typed in the exercise's folder. It tells the terminal where the database server is.

Exercise 1 uses the `casedesk` you built on Tuesday, and builds it only if it is missing. Exercise 2 first makes it empty. Run one service at a time.

The slides' "Your turn" steps use [practice/](practice/README.md), which nothing checks.

The answers are in [answers/](answers/), in folders of the same names. Try each exercise first.
