# Exercise 1: Take the key out, and ask what could go wrong: the answer

The answer is in `finished/`: the filter, the settings, the test, `.gitignore` and a filled-in `threat-model.md`. `local.properties` itself is not there, because no key belongs in a repository. `local.properties.example` shows its one line. `commands.sh` puts all of it into a copy of the starter, makes a new key and runs the check. The reading is the day's (week 5, day 2).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| A new key, and not the old one moved | everybody with a clone knows the old one | § Treat a committed key as known |
| `.gitignore` first, then the file | the file is never in the list that `git add .` takes | § Ask Git what it will take, before it takes it |
| `${CASEDESK_IMPORT_KEY}` with no default | a default is a key in the source again | § Keep the value outside the code |
| The constructor refuses an empty key | an empty setting and an empty header would fit together | § Stop a request before the controller |
| The test has a key of its own | it runs on a machine that has no `local.properties` | § Keep the value outside the code |
| The threat with `nothing` stays in the model | it is the start of a task | § Name what could go wrong, and what stops it |

## What the steps show

Run on 2026-12-24 on the writer's machine, with Java 21 and PostgreSQL 15 in a container.

| Step | What was done | What was printed |
|---|---|---|
| 1 | an import with the old key | `201` |
| 2 | `git status` after the line and the file | only `service/.gitignore` in the list |
| 5 | the new key, the old one, none | `201`, `401`, `401` |
| 6 | the key's part done, the model still empty | `Not yet: 3 left.` |
| 7 | the check, with the answer | `Done:`, in about 12 seconds |

## What the check said

| Work handed in | The check |
|---|---|
| the starter | `Not yet: 7 left.` |
| the answer; a second right answer | `Done:` |
| all of it, without the `if` for an empty key | `Not yet: 1 left.`, the line about an empty key |
| the old key as a default, left in a test, or still taken; the new key in `application.yml`, or in a commit; a door left open; one more way in only; one threat only; a model that names no file, or that has no gap | `Not yet:`, each with a line that names it |

The check reads the form of the threat model, and not its sense. Read the two rows yourself.

## Finished early: a third of each

- A way in: `GET /api/cases` and `?issue=`, used by the screen for everybody who is signed in. It asks for a sign-in.
- A threat: somebody on the network opens the database with an easy password. Way in: the database's port. Harmed: every table, names of taxpayers too. Information disclosure. Nothing in our files stops it. A better password would, and a port that only the service reaches.

## The debrief questions

1. Everybody with a clone, for as long as the clone exists. It no longer matters, because the service refuses that key.
2. A good row names a file. If the others would open a different one, the row is not finished.
3. There is no one right answer. A good one speaks of the harm and of how easy it is, and not only of the letter.
