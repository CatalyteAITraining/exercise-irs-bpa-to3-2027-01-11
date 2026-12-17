# Practice: share a project with a teammate

For Friday's "Your turn" slides in sections 5.2 to 5.4. Nothing here is checked. Every name and amount is made up.

The project has one rule: a balance due over a limit is sent for review. `start.py` makes `team.git`, a folder that stands in for a team's repository on GitHub. `noor.py` plays your teammate, Noor Haddad: each time you run it, she pushes a commit to `main` in `team.git`.

In the terminal, in this folder, then in `mine`:

| Slide | Commands | You should see |
|---|---|---|
| 5.2 Your turn | `python3 start.py`, `git clone team.git mine`, `cd mine`, `python3 ../noor.py readme`, `git fetch`, `git status`, then `git pull --no-rebase --no-edit` | `main at 32108c9`; Noor pushes `595a85f`; `behind 'origin/main' by 1 commit`; the pull says `Fast-forward` and README.md gains her line |
| 5.3 Your turn: a branch | `git switch -c clearer-message`; in `BalanceReview.java` change `REVIEW:` to `Send to a reviewer:`; `cp ../given/MessageTest.java src/test/java/returns/`; `./mvnw test`; `git add src`; `git commit -m "Make the review message say what to do"`; `git switch main`, then `git switch clearer-message` | `Tests run: 3, Failures: 0`; on `main` the message still says `REVIEW:` |
| 5.3 Your turn: a conflict | `python3 ../noor.py limit`, `git fetch`, `git merge origin/main`; write `return "Send to a reviewer: balance due is over 1500.00";` and delete the markers; `git diff --check`; `./mvnw test`; `git add src`; `git commit --no-edit`; `git log --oneline --graph` | `CONFLICT (content)`; with only your own line, `Tests run: 5, Failures: 1` in `ReviewLimitTest`; with the combined line, `Tests run: 5, Failures: 0` |
| 5.4 Your turn | `git push -u origin clearer-message`, `git status` | `[new branch]`, then `up to date with 'origin/clearer-message'` |

To start again: in the course folder, `python3 reset.py practice-team`. It removes `mine` and builds `team.git` again.
