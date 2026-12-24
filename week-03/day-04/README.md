# Week 3, day 4: the exercises

Two exercises, one in each session. Each starts from its own folder, so you need nothing from another exercise or another day. Each has a core, which is what done means, and steps under "Finished early?" for when you finish the core. Open the exercise's folder in VS Code and follow its `README.md`. The case desk and all its data are made up.

| Session | Exercise | What you do | Done when |
|---|---|---|---|
| Morning | [Exercise 1: A test that looks in the database](exercise-01-a-test-that-looks/README.md) | Write a test that sends a penalty to the service and looks in a real database; take each save out and see the test fail | `java Check.java` prints a line that starts `Done:` |
| Afternoon | [Exercise 2: Refuse a change, and settle three findings](exercise-02-refuse-and-settle/README.md) | Review what an AI assistant changed and refuse it with reasons; then fix or explain three findings of the build's analyser | `java Check.java` prints a line that starts `Done:` |

Exercise 2's folder holds the morning's work, finished. So open it after lunch, not before.

The tests start a PostgreSQL in a container. If your trainer said that containers do not run on your workstation, type this in the exercise's folder, in each new terminal. The tests then use the course's PostgreSQL server:

```sh
source ../ordinary-database.sh
```

It makes a database `casedesk_test` there, and the tests empty that one.

The slides' "Your turn" steps use [practice/](practice/README.md), which nothing checks.

The answers are in [answers/](answers/), in folders of the same names. Try each exercise first.
