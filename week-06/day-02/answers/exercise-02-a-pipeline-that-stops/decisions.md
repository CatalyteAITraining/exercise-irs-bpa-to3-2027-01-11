# Exercise 2: A pipeline that stops: the answer

The answer is in `finished/`: the pipeline file and a filled-in `gates.md`. No key stands in it: the README's command makes one up when it is needed. `commands.sh` puts both files into a copy of the starter and runs the check. The reading is the day's (week 6, day 2).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| a job of its own for the scan | it runs beside the tests, and RESULT shows it by name | § A gate is a job that another job waits for |
| `needs: [tests, secrets]` on `release` | both must have passed, and one is not enough | § A gate is a job that another job waits for |
| `actions/checkout` in the new job | it puts the repository's files on GitHub's machine | § Read a pipeline file |
| no Java in the new job | the scan reads files and builds nothing | § Read a pipeline file |

Also right: one job with the tests, the scan and the release as steps, in this order. A failed step skips the steps after it.

## What the steps show

Run on 2026-12-24 on the writer's machine, with Java 21, PostgreSQL 15 in a container and Gitleaks 8.30.1.

| Step | The work | tests | secrets | release | The run |
|---|---|---|---|---|---|
| 1 | as supplied | passed | | passed | PASSED |
| 2 | a failing test, jobs side by side | failed | | passed | FAILED |
| 2 | a failing test, `needs: [tests]` | failed | | skipped | FAILED |
| 3 | finished | passed | passed | passed | PASSED |
| 3 | a made-up key in a file | passed | failed | skipped | FAILED |
| 3 | the weak password | | no leaks found | | |
| 4 | a failing test and `\|\| true` | passed | passed | passed | PASSED |
| 4 | a failing test and `continue-on-error: true` | passed | passed | passed | PASSED |
| 4 | a failing test and `if: always()` | failed | passed | passed | FAILED |

The scan named `github-pat`, `src/main/resources/import-notes.properties` and line 1. A copy of the file was also in `target/classes`.

## What the check said

The check takes about half a minute.

| Work handed in | The check |
|---|---|
| the starter | `Not yet: 15 left.` |
| the answer; one job with all steps in order | `Done:` |
| a release that waits for the tests only, or for nothing; each of the three lines of step 4 left in; a job's name that is not there | `Not yet:`, each with a line that names it |

The check counts words in `gates.md`, down to the secret scan. Read them yourself. It does not ask for the last part, the dependency scan: that is filled in together, in the recap.

## Finished early

1. A job `libraries` with `actions/checkout`, `actions/setup-java` and `run: ./ci/scan-dependencies.sh`. As a gate, it stops a release on the day a weakness becomes known, though nobody changed a line. Some teams want that. Others let the job warn, and decide. The script does not fetch `osv-scanner`, so on GitHub's machine the job would have to do that first.
2. Mark the test with `@Disabled`, or change what it expects. The pipeline stays green, and only somebody who reads the change sees it. 
3. GitHub starts the jobs at the same time, does the steps with `uses:`, starts the database, and keeps the jar. This was not tried by the writer.

## The debrief questions

1. Commons Text 1.9, critical, 9.8, mended in 1.10.0. Take 1.10.0 or later, run the tests, and scan again. Most teams would stop a release for it.
2. There is no one right answer. A red run that still releases needs somebody who looks at the color. A script that takes the newest jar does not.
3. Read the change. A word that is a password looks like any other word to the scan.
4. Most people find `|| true` first, because it stands at the end of the line. `if: always()` looks like care, and stands far from the tests.
