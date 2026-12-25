# Exercise 1: One commit for a release: the answer

The answer is a history, so `commands.sh` makes it: it builds the repository in a copy of the starter, makes the commits, puts the filled-in `what-i-saw.md` from `finished/` beside them, and runs the check. The reading is the day's (week 6, day 3).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| The promotion changes one line | its revert then brings back one thing, the old version | § Promote with one commit |
| `git revert`, not `git reset` | the commit may be on other people's machines already, and the history shows what happened | § Take a release back with one commit |
| `git revert`, not the old number typed again | nobody has to remember the old number | § Take a release back with one commit |
| The connections in a commit of their own | the way back takes away a whole commit, and never half of one | § Keep work out of a promotion |

## What the steps show

Run on 2026-12-24 on the writer's machine, with Git 2.53 and `kustomize`.

| Step | What was done | Test's version | Test's connections |
|---|---|---|---|
| 1 | nothing yet | 2.3.0 | 5 |
| 2 | the promotion | 2.4.0 | 5 |
| 3 | its revert | 2.3.0 | 5 |
| 4 | both in one commit | 2.4.0 | 8 |
| 5 | its revert | 2.3.0 | 5 |
| 6 | two commits | 2.4.0 | 8 |

## What the check said

| Work handed in | The check |
|---|---|
| the starter, before `start.py` | `Not yet: 1 left.` |
| the starter, after it | `Not yet: 7 left.` |
| the answer; the same parts in another order | `Done:` |
| a rollback by hand, or with `git reset`; no commit with both; the end in one commit; 7 connections; a change left uncommitted; an empty form | `Not yet:`, each with a line that names it |

The check counts the words in the form, and not their sense. Read the three sentences yourself.

## Finished early

1. Yes, from `on-a-cluster.txt`: each new copy was ready (`1/1`) before an old one was told to stop. When the new copy never got ready, the three old ones answered, and a request from outside got `200`.
2. The 8 connections stay, because they have a commit of their own.
3. Dev goes back to 2.3.0, and test keeps 2.4.0. There is no conflict, because nothing else touched dev's line since.
4. The old version is back. The new table is still in the database. The old version must be able to live with it.

## The debrief questions

1. Its 8 connections. The testers asked for the old version only.
2. `git restore` for a change that isn't committed. `git commit --amend` for the newest commit, before anybody else has it. `git revert` for a commit that others may have.
3. A good answer is friendly, and gives a reason: if we take the version back tonight, your fix goes too, and nobody will notice. Two commits cost half a minute.
