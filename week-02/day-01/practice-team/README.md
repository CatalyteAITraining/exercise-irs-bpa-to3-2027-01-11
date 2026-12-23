# Practice: read a change, run it, and look behind a passing test

For Tuesday's "Your turn" slides on reviewing a change and on checking an assistant's work. Nothing here is checked. Every name and amount is made up. AI tools: none.

`start.py` makes `team.git`, a folder that stands in for a team's repository on GitHub. It holds three branches:

- `main` holds one case, `TaxCase`.
- `reminder-rule` is Noor Haddad's change. Its description says: "A reminder is due from day 60, while money is owed. A case on hold gets none."
- `letter-amount` holds a test written before its code: a letter shows whole dollars, and half a dollar goes up.

`given/suggested-change.patch` is a saved change for `letter-amount`. The course wrote it to stand for an assistant's.

In the terminal, in this folder, then in `mine`:

| Slide | Commands | You should see |
|---|---|---|
| Get it | `python3 start.py`, `git clone team.git mine`, `cd mine` | `main at 21c854e` |
| Review a change | `git switch reminder-rule`, `git diff main...reminder-rule`, `./mvnw test`, then `java -cp target/classes cases.Main OPEN 60` and `java -cp target/classes cases.Main ON_HOLD 90` | `Tests run: 4, Failures: 0`, then `Case 1042, OPEN, day 60: reminder due` and `Case 1042, ON_HOLD, day 90: reminder due`. The second is not what the description says |
| Look behind a passing test | `git switch letter-amount`, `./mvnw test`, `git apply ../given/suggested-change.patch`, `./mvnw test`, `git diff`, then `git restore src/test` and `./mvnw test` | `Failures: 2`, then `Failures: 0`, then a changed test in the diff, then `Failures: 1`, with `expected: <1875> but was: <1874>` |

To start again: in the course folder, `python3 reset.py week-02/day-01/practice-team`. It removes `mine` and builds `team.git` again.
