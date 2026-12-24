# Week 3, day 2: the exercises

Two exercises, one in each session. Each starts from its own folder, so you need nothing from another exercise or another day. Each has a core, which is what done means, and steps under "Finished early?" for when you finish the core. Open the exercise's folder in VS Code and follow its `README.md`. The case desk, its data and its calendar are made up. The late-payment penalty is real United States tax law, and each desk's page says what it leaves out.

| Session | Exercise | What you do | Done when |
|---|---|---|---|
| Morning | [Exercise 1: One penalty, from the request to the log](exercise-01-one-penalty-end-to-end/README.md) | Write a tax rule and its tests, check a request's fields, refuse what the rule does not allow, and log what was recorded | `java Check.java` prints a line that starts `Done:` |
| Afternoon | [Exercise 2: The contract, and one call to another service](exercise-02-the-contract-and-the-calendar/README.md) | Describe the penalty request in OpenAPI, see a renamed field caught, and put a limit on the wait for a calendar service | `java Check.java` prints a line that starts `Done:` |

The folder [practice/](practice/README.md) has the lines for the day's "Your turn" slides.

Neither exercise uses the database. Both use port 8080 of your workstation, so stop one service before you start another.

Each answer is in [answers/](answers/), in the folder of the same name. Try the exercise first.
