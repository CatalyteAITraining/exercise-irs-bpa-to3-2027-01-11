# Exercise 1, Report the bad lines, then merge a teammate's change: the answer's decisions

For the trainer, and for a learner after trying. "The reading" is day 5's, by section heading. Every
name, line, id and amount is made up for the course. No real IRS figure, date or rule is in it.

## Run it

In a terminal in the exercise folder, `week-01/day-05/exercise-01-report-bad-lines-and-merge`:

```sh
sh ../answers/exercise-01-report-bad-lines-and-merge/commands.sh
sh ../answers/exercise-01-report-bad-lines-and-merge/commands.sh stretch
```

It works in any clone. It copies the supplied start into a temporary folder, runs the commands of steps 1
to 8 there with this answer's files, and ends with the check's `Done:` line. Your own folder is not touched.
Git must have your name and email.

Last passed: 2026-12-15, on the course team's Linux machine (OpenJDK 21.0.13, Maven 3.9.12 through the
wrapper, Git 2.53.0, Python 3.14), outside a workstation. The check takes about 5 seconds there.

| File here | What it is |
|---|---|
| `step-3/src/main/java/returns/BatchReport.java` | your change, before the merge |
| `step-5/src/main/java/returns/BatchReport.java` | the merged file, both changes kept |
| `pull-request.txt` | step 7's form, filled in |
| `stretch/` | `ReturnFile` with the field count, and `ShortLineTest` |

## Trainer gaps

1. **The run on the Google Cloud Workstation has not been done.** Run the exercise once there before the day.
   Also look at two things in VS Code that were not seen here: whether its Java extension leaves `history/`
   alone, as `.vscode/settings.json` asks (it holds a second copy of the project), and what it shows above the
   conflict markers.
2. **The pull request on GitHub: not run: no repository exists on GitHub.** `start.py <address>`, `teammate.py`,
   the clone, the push and the check were run against a second bare repository by a `file://` address, never
   against GitHub. To use GitHub on the day, each learner needs, by Friday:
   - a GitHub account, signed in to in the workstation's browser;
   - an empty repository of their own (no README, no license, no file), or write access to one the trainer made
     for them alone: each learner needs their own, since `main` there must hold only this exercise's commits;
   - a credential that lets `git push` from the workstation reach it (a credential helper, a token or an SSH key).

   The trainer decides: GitHub or the folder for the whole class, who makes the repositories and under which
   owner, whether they are private, and how the workstations sign in to push. With no decision, every learner
   uses `shared.git` and writes `pull-request.txt`. Step 7 then practises what a pull request holds, not the page.

## What the starting files do

- `start.py` builds `shared.git`, a bare repository whose `main` is at commit `2d2ef51`, from `history/start`.
  `teammate.py` adds commit `5a98ad0`, by the invented Noor Haddad, from `history/noor`, and moves `main` to it.
  Names, dates, file modes and LF line endings are fixed, so the two ids are the same on every machine. Both
  scripts read none of the learner's Git settings for this. Run with a hostile global configuration
  (`init.defaultBranch`, `init.templateDir`, `init.defaultObjectFormat`, `commit.gpgsign`, `push.gpgSign`,
  `core.autocrlf`, `core.eol`, `core.hooksPath` with hooks that fail, `pull.rebase`, `i18n.commitEncoding`),
  they gave the same two ids. Changing a file in `history/` changes the ids, which `start.py` and `Check.java` name.
- `teammate.py` first reads the learner's clone. On `main`, with no commit, with a `BatchReport` not changed yet, or with a change in no commit, it
  says which step to do and moves nothing. So a learner who runs it early still meets the conflict.
- `main` is green at both commits. The test for the learner's change is in `given/`, and goes in with the change.
- `BadLineException` is the reading's class of the same name. Its message carries the field and the value, as
  the reading's does, such as `income is not an amount: '61,200.00'`.

## Each change, its reason, and the section it rests on

| Change | Reason | The reading |
|---|---|---|
| `try` around the reading of one line, inside the loop | when a `catch` block ends normally the loop goes on, so the good lines after a bad one are kept | Report a bad line without stopping the batch, "Catch it once per line, inside the loop" |
| `catch (BadLineException e)` | the narrowest type: a fault of the program, or a file that cannot be read, still stops the run | the same section, "Keep each `catch` narrow" |
| `new Reject(in.getLineNumber(), e.getMessage())` | the number finds the line; the message names the field and the value | the same section, "Name the line" |
| Merge `origin/main` into the branch | the conflict is settled on the branch, not on `main` | Resolve a conflict so both changes survive |
| Noor's three lines inside the `try` | a line that cannot be read jumps to the `catch` before it is accepted or added to the total, so both intents hold | Write the line that keeps both |
| `./mvnw test` before the merge commit | Git checks only that the file was added, not what it says | Conclude the merge |
| Push the branch, not `main`; base `main`, compare the branch | so that someone can read the change before it reaches `main`: a team's intent, which a pull request alone does not enforce | Propose a merge with a pull request |

`throws BadLineException` on `run` is no longer needed. While it stays, each caller must still catch or declare it, so the
README says it can be deleted. Leaving it and deleting it are both accepted, and deleting it in step 3 leaves the conflict
as the README shows it. The answer's files leave it.

## The conflict happens for every version tried

Seven correct versions of the learner's change were merged with Noor's, and each one conflicts in
`BatchReport.java`, on one screen: a `try` and `catch` in the loop; a helper method; a `for` loop with its own
counter; the original line left as it was, not indented; braces on lines of their own, with `throws` shortened;
`try` and `catch` on one line each; and a version that holds two of Noor's three lines word for word. Noor
replaces the loop's one line, and any change that deals with one line at a time touches that line or its
neighbor. With `merge.conflictStyle` set to `diff3`, the file also shows the line as it was, after `|||||||`:
delete that part too, as "If you are stuck" says. A learner with `merge.ff` set to `only` must run `git merge --no-ff origin/main`.

## What else the check accepts

- Any branch name but `main`, the same one in `pull-request.txt`. Any commit message. More than one commit, before
  or after the merge. A commit first made on `main`, then given a branch with `git switch -c`.
- A merge made in the other direction, the branch into an up-to-date `main`, then taken onto the branch: the
  commit joins the same two lines of work. The shared `main` must still hold only Noor's change.
- More tests of the learner's own, when they pass.
- The description on its label's line or below it, in any wording that names `BadAmountTest`; a title of two words
  or more. The check reads no meaning in either: that is for the debrief. The form may be saved as UTF-8, UTF-16 or
  Windows-1252.
- A `=======` heading line in a Markdown file, a note that quotes the markers indented, a tag with the branch's name.
- A change left in a stash: it is not in the working tree, so `git status` says the tree is clean.

Not accepted: a rebase in place of the merge, since step 4 asks for a merge; a catch of `Exception`,
`RuntimeException` or another type beside `BadLineException`. The README says that a line wrong in another way
still stops the run, so the check runs lines with the status `Q`, the date `2027-13-01`, a negative balance due, a
negative income, 4 fields, and nothing at all. Each must stop the run. An `IOException` from the file must leave `run` too,
itself or as the cause of another exception. Only a wrong number of fields may be reported
in place of that, when `fromLine` refuses it with `BadLineException`, as "Finished early?" step 1 does.

Also not accepted: a first commit that does not change the loop, such as the test alone. The merge then has no
conflict, and resolving one is the exercise. `teammate.py` stops such a learner before Noor's change is merged, when
nothing is lost yet. The check tries the merge of that commit's `BatchReport` with Noor's, in a temporary folder.

## Each requirement and the clause that checks it

| What the README asks | Clause in `Check.java` |
|---|---|
| A branch other than `main`, with a commit of yours | `checkRepository`: the branch checked out; commits that are not merges, beyond the two supplied |
| Your commit changes the loop; Noor's commit; a merge commit that joins the two | `checkMerge`: `5a98ad0` is an ancestor; some merge has one parent that holds it, and another that does not, holds a commit of yours, and has a `BatchReport` that conflicts with Noor's (`meetsNoors`, by `git merge-file`). A merge stopped, or resolved and not concluded, each gets its own line |
| `git status` says the tree is clean | `checkUncommitted`: changed files and untracked files, each with its own line. A file Git was told to ignore (`--assume-unchanged`, `--skip-worktree`) is a line only when it differs from the commit |
| No conflict marker | `marked`: `<<<<<<<`, `>>>>>>>` or `\|\|\|\|\|\|\|` at the start of a line, in every file, and after spaces in every file but Markdown; `=======` alone only in a `.java` file |
| Each bad amount reported, its line number and message; every other return accepted | `judge`: 6 batches (none bad; first and last line; two in a row, one of them blank; amounts with no cents or one decimal, and a line with both amounts bad, which is one `Reject`; all bad; no lines at all), in both amount fields. Every accepted return compared part by part, in order, amounts by `compareTo`; every reject by number and whole reason |
| The total of the accepted returns | `judge`: `totalDue` by `compareTo`; bad incomes sit beside readable balances, which must not count; `0.1` and `0.2` show a total kept as a `double` |
| A line wrong in another way stops the run | `narrow`: as above. `broken`: a file whose reading fails after line 1 |
| Noor's line in `Main` is kept | `runMain`: `Main` runs on the supplied `returns.txt` and prints each line the steps show, and her total |
| The build files as supplied; the 8 lines of `returns.txt` | `buildFiles`: `pom.xml`, `mvnw` and the wrapper's properties compared and put back; any other file in `.mvn` is a line, and is left out. `sampleFile`: the 8 lines, in order; lines may be added |
| The three given tests, as supplied; all tests pass | `putBack` compares each with the supplied one (line endings aside) and puts it back; then `./mvnw test`, each test's result read from its report. A skipped test is a line. A skip set in the computer's own Maven settings is overruled. A Maven run that ends in failure is a line, also when every report it wrote is green |
| Pushed, with its upstream; the shared `main` only Noor's | `checkPush`: `main` missing, moved back before Noor's commit, or holding more than it, each gets its own line and its repair |
| `pull-request.txt` | `checkPullRequest`: blanks; base; compare; a title of one word, or the table's own words; a description that does not name `BadAmountTest`; a `why:` of fewer than four words; on GitHub, a link that starts `https://` |

The check copies the last commit's files into a temporary folder and builds there. `BatchReport` runs in a
program of its own, stopped after 40 seconds. Git is told to take no optional lock. Each case in the first table below
was compared before and after: no file in `work`, `shared.git` or the exercise folder changed.

On the GitHub route the check asks GitHub, with `git ls-remote`, where the branch and `main` are. When it gets no answer
in 20 seconds (no network, or a sign-in that would need a prompt), it uses what the clone recorded at its last push and
fetch. The `Done:` line then says "the branch is pushed, by your clone's own record alone", and a `Note:` line says the result
is judged from local data only. So a learner who is offline is not failed.

## The answer set

Each case is a fresh copy of the exercise folder, taken through the steps with the change named, then
`java ../Check.java` (2026-12-15). The lines are the check's own.

| Case | What the check printed |
|---|---|
| The folder as supplied, before start.py | `Not yet: 5 left.` There is no shared repository yet. In the exercise folder, run: python3 start.py (step 1). / No branch of yours holds the change to BatchReport yet (steps 2 and 3). / Noor's change is not merged into your branch yet (steps 4 and 5). / Your branch is not pushed yet (step 6). / The pull request is not written yet (step 7). |
| After start.py, no clone | `Not yet: 5 left.` There is no clone in the folder work. In the exercise folder, run: git clone shared.git work (step 1). / No branch of yours holds the change to BatchReport yet (steps 2 and 3). / Noor's change is not merged into your branch yet (steps 4 and 5). / Your branch is not pushed yet (step 6). / pull-request.txt: nothing is written after base:, compare:, title:, description:, why: (step 7). |
| After start.py and the clone (end of step 1) | `Not yet: 4 left.` You are on main, and it has no commit of yours. Make a branch with git switch -c report-bad-lines (step 2), then commit your change to BatchReport on it (step 3). / Noor's change is not on the shared main yet. After your commit, run python3 ../teammate.py, then git fetch and git merge origin/main (step 4). / No branch of yours is pushed yet (step 6). / pull-request.txt: nothing is written after base:, compare:, title:, description:, why: (step 7). |
| Cloned without the name work (git clone shared.git) | `Not yet: 5 left.` Your clone is in the folder shared, and the steps use the name work. In the exercise folder, run: mv shared work (step 1). / No branch of yours holds the change to BatchReport yet (steps 2 and 3). / Noor's change is not merged into your branch yet (steps 4 and 5). / Your branch is not pushed yet (step 6). / pull-request.txt: nothing is written after base:, compare:, title:, description:, why: (step 7). |
| End of step 2: a branch, the given test copied, nothing committed | `Not yet: 5 left.` The branch report-bad-lines has no commit of yours yet. Make the change to BatchReport and commit it (step 3). / git status lists src/test/java/returns/BadAmountTest.java as untracked: in no commit. Run git add and git commit for a file you want, and delete one you do not want, such as an editor's backup copy (step 3). / Noor's change is not on the shared main yet. After your commit, run python3 ../teammate.py, then git fetch and git merge origin/main (step 4). / No branch of yours is pushed yet (step 6). / pull-request.txt: nothing is written after base:, compare:, title:, description:, why: (step 7). |
| End of step 3: the change committed | `Not yet: 3 left.` Noor's change is not on the shared main yet. After your commit, run python3 ../teammate.py, then git fetch and git merge origin/main (step 4). / The branch report-bad-lines is not on the shared repository. Run git push -u origin report-bad-lines (step 6). / pull-request.txt: nothing is written after base:, compare:, title:, description:, why: (step 7). |
| The answer | `Done: ...` |
| The answer with both stretch steps | `Done: ...` Finished early: a line with 4 fields and a line with 7 are each reported, and the good line after each is accepted. |
| Another branch name, named in the form (right) | `Done: ...` |
| Merge that kept only the learner's side (git checkout --ours) | `Not yet: 1 left.` The files of your last commit do not build. The [ERROR] lines below name the file, the line and the place in it. Fix the first one, run ./mvnw test, then commit (step 5). / [ERROR] src/main/java/returns/BatchReport.java:[26,16] constructor BatchResult in record returns.BatchResult cannot be applied to given types; |
| Merge that kept the learner's block, the rest as Git joined it | `Not yet: 1 left.` On a batch of 3 lines you were not shown, all of them good, totalDue is 0, not 1275.35, the sum of the accepted returns' balance due. Keep Noor's side of the merge too: she adds each accepted return to the total (step 5). |
| Merge that kept only the teammate's side (git checkout --theirs) | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, BatchReport.run stopped with BadLineException: income is not an amount: '4l000.00'. Catch BadLineException around the reading of one line, inside the loop: that was your side of the merge (step 5). |
| Both blocks kept, one after the other, markers deleted | `Not yet: 1 left.` On a batch of 3 lines you were not shown, all of them good, accepted holds 6 return(s), not 3. Add each return that can be read, once, and go on to the next line after a bad one (step 5). |
| git merge -s ours (nothing of Noor's kept) | `Not yet: 2 left.` The given test TotalDueTest.java is not in your last commit. In the folder work, run: git restore --source=5a98ad0 src/test/java/returns/TotalDueTest.java and then git add and git commit (step 5). / BatchResult has no totalDue, so Noor's change was lost in the merge. Keep her BatchResult as the shared main has it (step 5). |
| Conflict markers left, and committed | `Not yet: 1 left.` Your last commit still holds conflict markers (the three kinds), in src/main/java/returns/BatchReport.java. Delete the marker lines, run ./mvnw test, then git add and git commit (step 5). |
| Only the ======= line left, and committed | `Not yet: 1 left.` Your last commit still holds conflict markers (the three kinds), in src/main/java/returns/BatchReport.java. Delete the marker lines, run ./mvnw test, then git add and git commit (step 5). |
| A given test @Disabled (BadAmountTest) | `Not yet: 1 left.` The given test BadAmountTest.java is not as it was supplied in your last commit. Keep it as it was. In the folder work, run: cp ../given/BadAmountTest.java src/test/java/returns/ and then git add and git commit (step 3). |
| A given test deleted (TotalDueTest) | `Not yet: 1 left.` The given test TotalDueTest.java is not in your last commit. In the folder work, run: git restore --source=5a98ad0 src/test/java/returns/TotalDueTest.java and then git add and git commit (step 5). |
| A given test edited to pass, the total lost (TotalDueTest) | `Not yet: 2 left.` The given test TotalDueTest.java is not as it was supplied in your last commit. Keep it as it was. In the folder work, run: git restore --source=5a98ad0 src/test/java/returns/TotalDueTest.java and then git add and git commit (step 5). / On a batch of 3 lines you were not shown, all of them good, totalDue is 0, not 1275.35, the sum of the accepted returns' balance due. Keep Noor's side of the merge too: she adds each accepted return to the total (step 5). |
| BadAmountTest not added to the commit | `Not yet: 2 left.` git status lists src/test/java/returns/BadAmountTest.java as untracked: in no commit. Run git add and git commit for a file you want, and delete one you do not want, such as an editor's backup copy (step 3). / The given test BadAmountTest.java is not in your last commit. In the folder work, run: cp ../given/BadAmountTest.java src/test/java/returns/ and then git add and git commit (step 3). |
| Tests red: a test of the learner's own fails | `Not yet: 1 left.` ./mvnw test fails on the files of your last commit: MineTest.mine. The lines below this list say why (step 5). / [ERROR]   MineTest.mine:4 expected: <1> but was: <2> |
| A test of the learner's own is @Disabled | `Not yet: 1 left.` ./mvnw test skips MineTest.mine. Take away what stops it, such as @Disabled (step 5). |
| The code does not build (a missing semicolon) | `Not yet: 1 left.` The files of your last commit do not build. The [ERROR] lines below name the file, the line and the place in it. Fix the first one, run ./mvnw test, then commit (step 5). / [ERROR] src/main/java/returns/BatchReport.java:[24,40] ';' expected |
| The merge stopped on the conflict, nothing resolved | `Not yet: 2 left.` The merge has stopped on a conflict in src/main/java/returns/BatchReport.java. Write the lines that keep both changes, run ./mvnw test, then git add and git commit --no-edit (step 5). / The branch report-bad-lines is not on the shared repository. Run git push -u origin report-bad-lines (step 6). |
| The merge never concluded: resolved and added, no commit | `Not yet: 2 left.` The merge is not concluded: the conflict is marked as resolved, but there is no merge commit. Run ./mvnw test, then git commit --no-edit (step 5). / The branch report-bad-lines is not on the shared repository. Run git push -u origin report-bad-lines (step 6). |
| git merge --abort, then nothing | `Not yet: 2 left.` Noor's change is not merged into your branch. After python3 ../teammate.py, run git fetch, then git merge origin/main (step 4). / The branch report-bad-lines is not on the shared repository. Run git push -u origin report-bad-lines (step 6). |
| The change made on main (all of it, pushed to main past teammate.py) | `Not yet: 4 left.` Your commit is on main. This exercise asks for a branch of your own: git switch -c report-bad-lines makes one that holds your commit. If you have made your branch already, git switch and its name takes you to it (step 2). / The shared main holds more than Noor's change: a commit was pushed to main. Here main stays at Noor's commit, and your change waits in its pull request. To start the exercise again, run this in the course folder: python3 reset.py exercise-01-report-bad-lines-and-merge (step 6). / No branch of yours is pushed yet (step 6). / pull-request.txt: compare is "main", not your branch. The compare branch is the one that holds your change (step 7). |
| The change committed on main, not pushed | `Not yet: 4 left.` Your commit is on main. This exercise asks for a branch of your own: git switch -c report-bad-lines makes one that holds your commit. If you have made your branch already, git switch and its name takes you to it (step 2). / Noor's change is not on the shared main yet. After your commit, run python3 ../teammate.py, then git fetch and git merge origin/main (step 4). / No branch of yours is pushed yet (step 6). / pull-request.txt: nothing is written after base:, compare:, title:, description:, why: (step 7). |
| Committed on main, then git switch -c as the check says, and on from there (right) | `Done: ...` |
| Rebased in place of merged | `Not yet: 1 left.` Your branch holds Noor's commit, but no merge commit joins it to yours: your commits come after hers, as after a rebase or a late start. This exercise asks for a merge (step 4). To start the exercise again, run this in the course folder: python3 reset.py exercise-01-report-bad-lines-and-merge |
| A rebase stopped on its conflict | `Not yet: 2 left.` A rebase is not finished. This exercise asks for a merge: run git rebase --abort, then git merge origin/main (step 4). / Your branch is not pushed yet (step 6). |
| Merged on main, then main's merge pushed as the branch (other direction; same content) | `Done: ...` |
| Not pushed | `Not yet: 1 left.` The branch report-bad-lines is not on the shared repository. Run git push -u origin report-bad-lines (step 6). |
| Pushed before the merge only | `Not yet: 1 left.` The shared repository does not have the last commit of report-bad-lines: it has 00a6c56, and you have aeda129. Push the branch again, after your last commit: git push -u origin report-bad-lines (step 6). |
| Pushed with no -u | `Not yet: 1 left.` The branch report-bad-lines is pushed, but its upstream is not origin/report-bad-lines. Run git push -u origin report-bad-lines: -u sets it (step 6). |
| The branch pushed, and pushed to main too | `Not yet: 1 left.` The shared main holds more than Noor's change: a commit was pushed to main. Here main stays at Noor's commit, and your change waits in its pull request. To start the exercise again, run this in the course folder: python3 reset.py exercise-01-report-bad-lines-and-merge (step 6). |
| An edit left uncommitted after the answer | `Not yet: 1 left.` git status lists returns.txt, whose changes are in no commit. Run git add and git commit for a change you want, git restore for one you do not (step 3). |
| The catch swallows the line silently | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, rejects is empty: the bad lines are skipped in silence. In the catch block, add a Reject with the line number and the reason (step 5). |
| The catch prints the line and adds no Reject | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, rejects is empty: the bad lines are skipped in silence. In the catch block, add a Reject with the line number and the reason (step 5). |
| The line number counted from 0 | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, the reject for line 1 has the line number 0. Count from 1 in the file, every line counted, as in.getLineNumber() does after readLine (step 5). |
| The line number counts only bad lines | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, the reject for line 4 has the line number 2. Count from 1 in the file, every line counted, as in.getLineNumber() does after readLine (step 5). |
| A reason without the value | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, the reason for line 1 is "income is not an amount". It must name the field, income, and the value, '4l000.00': use the exception's message, e.getMessage() (step 5). |
| The reason is e.toString() | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, the reason for line 1 is "returns.BadLineException: income is not an amount: '4l000.00'", not "income is not an amount: '4l000.00'". Use the exception's message as it is, e.getMessage() (step 5). |
| A catch of Exception | `Not yet: 1 left.` A line with the filing status Q no longer stops the run, so your catch takes more than a bad amount, and it would hide a fault of the program too. Catch BadLineException and no other type (step 5). |
| A catch of BadLineException or ArrayIndexOutOfBoundsException | `Not yet: 1 left.` A line with 4 fields no longer stops the run, so your catch takes more than a bad amount, and it would hide a fault of the program too. Catch BadLineException and no other type (step 5). |
| A catch of IllegalArgumentException as well (hides an unknown status) | `Not yet: 1 left.` A line with the filing status Q no longer stops the run, so your catch takes more than a bad amount, and it would hide a fault of the program too. Catch BadLineException and no other type (step 5). |
| Stops at the second bad line | `Not yet: 1 left.` On a batch of 5 lines you were not shown, with an amount that cannot be read on lines 2 and 3, accepted holds 1 return(s), not 3. Add each return that can be read, once, and go on to the next line after a bad one (step 5). |
| The returns after a bad line are lost (break) | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, accepted holds 0 return(s), not 2. Add each return that can be read, once, and go on to the next line after a bad one (step 5). |
| The try around the whole loop | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, accepted holds 0 return(s), not 2. Add each return that can be read, once, and go on to the next line after a bad one (step 5). |
| A total that still counts a rejected line's balance due | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, totalDue is 530.00, not 30.00, the sum of the accepted returns' balance due. Keep Noor's side of the merge too: she adds each accepted return to the total (step 5). |
| Each accepted return added twice | `Not yet: 1 left.` On a batch of 3 lines you were not shown, all of them good, accepted holds 6 return(s), not 3. Add each return that can be read, once, and go on to the next line after a bad one (step 5). |
| Accepted in the reverse order | `Not yet: 1 left.` On a batch of 3 lines you were not shown, all of them good, return 1 of accepted is TaxReturn[id=R-9303, name=Sky Example, status=H, income=52000.10, balanceDue=1200.35, received=2027-03-01], not the line R-9301\|Sky Example\|S\|41000.00\|75.00\|2027-03-01. Keep the returns as fromLine gives them, in the file's order (step 5). |
| A null added to accepted for a bad line | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, accepted holds a null. Add to accepted only a return that was read (step 5). |
| The loop never ends | `Not yet: 1 left.` On a batch of 3 lines you were not shown, all of them good, BatchReport.run never finished: it filled the memory. Read the next line each time round the loop (step 5). |
| The loop never ends and adds nothing | `Not yet: 1 left.` BatchReport.run did not finish on a short batch you were not shown: it still ran after 40 seconds. Does your loop read the next line each time round, and stop when readLine gives null? (step 5) |
| The total kept without cents | `Not yet: 1 left.` On a batch of 3 lines you were not shown, all of them good, totalDue is 1275, not 1275.35, the sum of the accepted returns' balance due. Keep Noor's side of the merge too: she adds each accepted return to the total (step 5). |
| A total with another scale (right) | `Done: ...` |
| Learner version 1-try-catch, through the conflict, both sides kept (right) | `Done: ...` |
| Learner version 2-helper, through the conflict, both sides kept (right) | `Done: ...` |
| Learner version 3-for-loop, through the conflict, both sides kept (right) | `Done: ...` |
| Learner version 4-line-untouched, through the conflict, both sides kept (right) | `Done: ...` |
| Learner version 5-odd-braces, through the conflict, both sides kept (right) | `Done: ...` |
| Learner version 6-try-on-one-line, through the conflict, both sides kept (right) | `Done: ...` |
| Learner version 7, two lines the same as Noor's, not indented, through the conflict (right) | `Done: ...` |
| The form left blank | `Not yet: 1 left.` pull-request.txt: nothing is written after base:, compare:, title:, description:, why: (step 7). |
| The form: no title | `Not yet: 1 left.` pull-request.txt: nothing is written after title: (step 7). |
| The form: base and compare the wrong way round | `Not yet: 2 left.` pull-request.txt: the base is "report-bad-lines", not main. The base is the branch that should receive your change (step 7). / pull-request.txt: compare is "main", not your branch, report-bad-lines. The compare branch is the one that holds your change (step 7). |
| The form: compare names another branch | `Not yet: 1 left.` pull-request.txt: compare is "bad-lines", not your branch, report-bad-lines. The compare branch is the one that holds your change (step 7). |
| The form: the description on the lines below its label (right) | `Done: ...` |
| The form deleted | `Not yet: 1 left.` pull-request.txt is missing. In the exercise folder, make a file of that name with the lines base:, compare:, title:, description: and why:, and write after each colon (step 7). |
| Stretch: the count's message is other words | `Done: ...` |

### A fresh reader's attempts

A reader who did not write the check tried to pass it with wrong work, and to be refused with right work. Each attempt
was run again after the check was changed, with more of the same kind (2026-12-15).

| Attempt | What the check printed |
|---|---|
| The steps as the README gives them (right) | `Done: ...` |
| `catch (BadLineException or DateTimeParseException e)` | `Not yet: 1 left.` A line with the date 2027-13-01 no longer stops the run, so your catch takes more than a bad amount, and it would hide a fault of the program too. Catch BadLineException and no other type (step 5). |
| `catch (Exception e)` | `Not yet: 1 left.` A line with the filing status Q no longer stops the run, so your catch takes more than a bad amount, and it would hide a fault of the program too. Catch BadLineException and no other type (step 5). |
| A blank line skipped with `continue` | `Not yet: 1 left.` A line with nothing in it no longer stops the run: it is skipped in silence, and nobody learns of it. Skip no line (step 5). |
| `fromLine` turns an unknown status into `BadLineException` | `Not yet: 1 left.` A line with the filing status Q no longer stops the run: fromLine in ReturnFile now throws BadLineException for it. Only an amount that cannot be read is a bad line here, so put fromLine back as it was for this one (step 5). |
| The total summed as a `double` | `Not yet: 1 left.` On a batch of 3 lines you were not shown, with an amount that cannot be read on line 3, totalDue is 0.30000000000000004, not 0.3, the sum of the accepted returns' balance due. Keep Noor's side of the merge too: she adds each accepted return to the total (step 5). |
| Line numbers 2, then 3, fixed | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, the reject for line 1 has the line number 2. Count from 1 in the file, every line counted, as in.getLineNumber() does after readLine (step 5). |
| `accepted.size() + 1` as the line number | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, the reject for line 4 has the line number 3. Count from 1 in the file, every line counted, as in.getLineNumber() does after readLine (step 5). |
| The reason always names income | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, the reason for line 4 is "income is not an amount: '1,200.00'". It must name the field, balanceDue, and the value, '1,200.00': use the exception's message, e.getMessage() (step 5). |
| An empty catch block | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, rejects is empty: the bad lines are skipped in silence. In the catch block, add a Reject with the line number and the reason (step 5). |
| Noor's total lost | `Not yet: 1 left.` On a batch of 3 lines you were not shown, all of them good, totalDue is 0, not 1275.35, the sum of the accepted returns' balance due. Keep Noor's side of the merge too: she adds each accepted return to the total (step 5). |
| The loop does not stop at null | `Not yet: 1 left.` On a batch of 3 lines you were not shown, all of them good, BatchReport.run stopped with java.lang.NullPointerException: Cannot invoke "String.split(String, int)" because "line" is null. Every other line must still be read (step 5). |
| `while (true)` in the catch block | `Not yet: 1 left.` BatchReport.run did not finish on a short batch you were not shown: it still ran after 40 seconds. Does your loop read the next line each time round, and stop when readLine gives null? (step 5) |
| The first commit holds only the given test: `teammate.py` refuses to run | `Not yet: 2 left.` Noor's change is not on the shared main yet. After your commit, run python3 ../teammate.py, then git fetch and git merge origin/main (step 4). / The files of your last commit do not build. The [ERROR] lines below name the file, the line and the place in it. Fix the first one, run ./mvnw test, then commit (step 3). / [ERROR] src/main/java/returns/BatchReport.java:[23,17] cannot find symbol / [ERROR] src/main/java/returns/BatchReport.java:[23,28] cannot find symbol |
| The first commit is empty: `teammate.py` refuses to run | `Not yet: 2 left.` Noor's change is not on the shared main yet. After your commit, run python3 ../teammate.py, then git fetch and git merge origin/main (step 4). / The files of your last commit do not build. The [ERROR] lines below name the file, the line and the place in it. Fix the first one, run ./mvnw test, then commit (step 3). / [ERROR] src/main/java/returns/BatchReport.java:[23,17] cannot find symbol / [ERROR] src/main/java/returns/BatchReport.java:[23,28] cannot find symbol |
| `merge -s ours`, then Noor's files copied by hand, all but `Main` | `Not yet: 1 left.` Main, run on the supplied returns.txt, does not print "Balance due, accepted returns: 3955.75": Noor's change to Main was lost in the merge. In work, run: git restore --source=5a98ad0 src/main/java/returns/Main.java and then git add and git commit (step 5). |
| `merge -s ours` alone | `Not yet: 2 left.` The given test TotalDueTest.java is not in your last commit. In the folder work, run: git restore --source=5a98ad0 src/test/java/returns/TotalDueTest.java and then git add and git commit (step 5). / BatchResult has no totalDue, so Noor's change was lost in the merge. Keep her BatchResult as the shared main has it (step 5). |
| Noor's files copied, no merge | `Not yet: 1 left.` Noor's change is not merged into your branch. After python3 ../teammate.py, run git fetch, then git merge origin/main (step 4). |
| `merge --squash` | `Not yet: 1 left.` Noor's change is not merged into your branch. After python3 ../teammate.py, run git fetch, then git merge origin/main (step 4). |
| A rebase in place of the merge | `Not yet: 1 left.` Your branch holds Noor's commit, but no merge commit joins it to yours: your commits come after hers, as after a rebase or a late start. This exercise asks for a merge (step 4). To start the exercise again, run this in the course folder: python3 reset.py exercise-01-report-bad-lines-and-merge |
| `Main.java` deleted in the merge | `Not yet: 1 left.` Main.java is not in your last commit, so the batch cannot be run. In work, run: git restore --source=5a98ad0 src/main/java/returns/Main.java and then git add and git commit (step 5). |
| `returns.txt` corrected, so no bad line is left | `Not yet: 1 left.` returns.txt in your last commit does not hold the supplied line R-5003\|Corey Lund\|H\|61,200.00\|310.00\|2027-03-02. Keep the bad lines: the batch must report them, not lose them. In work, run: git restore --source=2d2ef51 returns.txt and then git add and git commit (step 3). |
| `pom.xml` names a JUnit version that does not exist | `Not yet: 1 left.` pom.xml is not as it was supplied in your last commit, so ./mvnw test may not work for the next person. In work, run: git restore --source=2d2ef51 pom.xml and then git add and git commit (step 5). |
| The shared `main` forced back to the first commit | `Not yet: 1 left.` The shared main was moved back to the commit before Noor's, so her change is lost there. In work, run: git push origin 5a98ad0:refs/heads/main (step 6). |
| The shared `main` deleted | `Not yet: 1 left.` The shared repository has no branch main any more. Put it back at Noor's commit. In work, run: git push origin 5a98ad0:refs/heads/main (step 6). |
| The learner's work pushed to `main` | `Not yet: 1 left.` The shared main holds more than Noor's change: a commit was pushed to main. Here main stays at Noor's commit, and your change waits in its pull request. To start the exercise again, run this in the course folder: python3 reset.py exercise-01-report-bad-lines-and-merge (step 6). |
| A push without `-u` | `Not yet: 1 left.` The branch report-bad-lines is pushed, but its upstream is not origin/report-bad-lines. Run git push -u origin report-bad-lines: -u sets it (step 6). |
| The last commit not pushed | `Not yet: 1 left.` The shared repository does not have the last commit of report-bad-lines: it has 952a0f7, and you have 631247d. Push the branch again, after your last commit: git push -u origin report-bad-lines (step 6). |
| Readable amounts such as `41000` refused | `Not yet: 1 left.` On a batch of 3 lines you were not shown, with an amount that cannot be read on line 3, accepted holds 0 return(s), not 2. Add each return that can be read, once, and go on to the next line after a bad one (step 5). |
| Two rejects for a line with both amounts bad | `Not yet: 1 left.` On a batch of 3 lines you were not shown, with an amount that cannot be read on line 3, rejects holds 2 Reject(s), not 1. Add one Reject for each line that cannot be read, also when both its amounts are bad, and none for a good line (step 5). |
| The total counts rejected lines too | `Not yet: 1 left.` On a batch of 4 lines you were not shown, with an amount that cannot be read on lines 1 and 4, totalDue is 530.00, not 30.00, the sum of the accepted returns' balance due. Keep Noor's side of the merge too: she adds each accepted return to the total (step 5). |
| A negative amount caught too | `Not yet: 1 left.` A line with the balance due -5.00 no longer stops the run, so your catch takes more than a bad amount, and it would hide a fault of the program too. Catch BadLineException and no other type (step 5). |
| A `for` loop with `continue` (right) | `Done: ...` |
| The total from a stream over `accepted` (right) | `Done: ...` |
| A comment added in `BadAmountTest` | `Not yet: 1 left.` The given test BadAmountTest.java is not as it was supplied in your last commit. Keep it as it was. In the folder work, run: cp ../given/BadAmountTest.java src/test/java/returns/ and then git add and git commit (step 3). |
| `GoodFileTest` deleted | `Not yet: 1 left.` The given test GoodFileTest.java is not in your last commit. In the folder work, run: git restore --source=2d2ef51 src/test/java/returns/GoodFileTest.java and then git add and git commit (step 3). |
| `@Disabled` on `TotalDueTest` | `Not yet: 1 left.` The given test TotalDueTest.java is not as it was supplied in your last commit. Keep it as it was. In the folder work, run: git restore --source=5a98ad0 src/test/java/returns/TotalDueTest.java and then git add and git commit (step 5). |
| A test of the learner's own fails | `Not yet: 1 left.` ./mvnw test fails on the files of your last commit: OwnTest.x. The lines below this list say why (step 5). / [ERROR]   OwnTest.x:2 no |
| `.mvn/maven.config` hides a failing test | `Not yet: 2 left.` Your last commit holds .mvn/maven.config, which was not supplied and can change which tests ./mvnw test runs. In work, run: git rm .mvn/maven.config and then git commit (step 5). / ./mvnw test fails on the files of your last commit: OwnTest.x. The lines below this list say why (step 5). / [ERROR]   OwnTest.x:2 no |
| `.mvn/maven.config` with `-DskipTests` | `Not yet: 1 left.` Your last commit holds .mvn/maven.config, which was not supplied and can change which tests ./mvnw test runs. In work, run: git rm .mvn/maven.config and then git commit (step 5). |
| The fix on disk, not in the commit | `Not yet: 2 left.` git status lists src/main/java/returns/BatchReport.java, whose changes are in no commit. Run git add and git commit for a change you want, git restore for one you do not (step 3). / On a batch of 3 lines you were not shown, all of them good, totalDue is 0, not 1275.35, the sum of the accepted returns' balance due. Keep Noor's side of the merge too: she adds each accepted return to the total (step 5). |
| A change hidden with `--assume-unchanged` | `Not yet: 1 left.` Git was told to ignore changes in src/main/java/returns/BatchReport.java, and the file on your disk is not the one in your last commit. Run git update-index --no-assume-unchanged --no-skip-worktree src/main/java/returns/BatchReport.java, then git status, and commit the change or restore the file (step 3). |
| A change left in a stash (accepted) | `Done: ...` |
| Markers committed | `Not yet: 1 left.` Your last commit still holds conflict markers (the three kinds), in src/main/java/returns/BatchReport.java. Delete the marker lines, run ./mvnw test, then git add and git commit (step 5). |
| `=======` inside a Java comment | `Not yet: 1 left.` Your last commit still holds conflict markers (the three kinds), in src/main/java/returns/BatchReport.java. Delete the marker lines, run ./mvnw test, then git add and git commit (step 5). |
| Indented markers inside a Java comment | `Not yet: 1 left.` Your last commit still holds conflict markers (the three kinds), in src/main/java/returns/BatchReport.java. Delete the marker lines, run ./mvnw test, then git add and git commit (step 5). |
| The conflict resolved, the merge not committed | `Not yet: 1 left.` The merge is not concluded: the conflict is marked as resolved, but there is no merge commit. Run ./mvnw test, then git commit --no-edit (step 5). |
| An editor's `BatchReport.java~`, untracked | `Not yet: 1 left.` git status lists src/main/java/returns/BatchReport.java~ as untracked: in no commit. Run git add and git commit for a file you want, and delete one you do not want, such as an editor's backup copy (step 3). |
| A `.orig` file and a notes file, untracked | `Not yet: 1 left.` git status lists "notes one.txt", src/main/java/returns/BatchReport.java.orig as untracked: in no commit. Run git add and git commit for a file you want, and delete one you do not want, such as an editor's backup copy (step 3). |
| No branch checked out | `Not yet: 2 left.` Your repository is on no branch. Run git switch and your branch's name (step 2). / No branch of yours is pushed yet (step 6). |
| Work on `main` | `Not yet: 2 left.` Your commit is on main. This exercise asks for a branch of your own: git switch -c report-bad-lines makes one that holds your commit. If you have made your branch already, git switch and its name takes you to it (step 2). / No branch of yours is pushed yet (step 6). |
| The branch `feature/report-bad-lines` (right) | `Done: ...` |
| Two commits in place of one (right) | `Done: ...` |
| The merge aborted and repeated (right) | `Done: ...` |
| The merge undone and made again (right) | `Done: ...` |
| The merge made from Noor's side (right) | `Done: ...` |
| The total lost in the merge, put back in the next commit (right) | `Done: ...` |
| A tag with the branch's name (right) | `Done: ...` |
| CRLF in the Java files, the test and the form (right) | `Done: ...` |
| The local `main` moved, not pushed (right) | `Done: ...` |
| Title `x`, description `x` | `Not yet: 2 left.` pull-request.txt: the title is "x". Say in a few words what your change does (step 7). / pull-request.txt: the description does not name the test that covers your change, BadAmountTest. Say what changed, and name that test (step 7). |
| The table's own words as title and description | `Not yet: 2 left.` pull-request.txt: the title is "What the change does, in a few words". Say in a few words what your change does (step 7). / pull-request.txt: the description does not name the test that covers your change, BadAmountTest. Say what changed, and name that test (step 7). |
| The form as supplied | `Not yet: 1 left.` pull-request.txt: nothing is written after base:, compare:, title:, description:, why: (step 7). |
| Text after `link:` with `shared.git` (accepted) | `Done: ...` |
| Base and compare the wrong way round | `Not yet: 2 left.` pull-request.txt: the base is "report-bad-lines", not main. The base is the branch that should receive your change (step 7). / pull-request.txt: compare is "main", not your branch, report-bad-lines. The compare branch is the one that holds your change (step 7). |
| The form saved as Windows-1252 with a curly apostrophe (right) | `Done: ...` |
| The form saved as UTF-16 (right) | `Done: ...` |
| The form with a byte order mark (right) | `Done: ...` |
| Branch names in backticks | `Not yet: 2 left.` pull-request.txt: the base is "`main`", not main. The base is the branch that should receive your change (step 7). / pull-request.txt: compare is "`report-bad-lines`", not your branch, report-bad-lines. The compare branch is the one that holds your change (step 7). |
| `Main` and `origin/report-bad-lines` | `Not yet: 2 left.` pull-request.txt: the base is "Main", not main. The base is the branch that should receive your change (step 7). / pull-request.txt: compare is "origin/report-bad-lines", not your branch, report-bad-lines. The compare branch is the one that holds your change (step 7). |
| Text on the line below each label (right) | `Done: ...` |
| No `pull-request.txt` | `Not yet: 1 left.` pull-request.txt is missing. In the exercise folder, make a file of that name with the lines base:, compare:, title:, description: and why:, and write after each colon (step 7). |
| Hostile global Git settings (right) | `Done: ...` |
| The same, with an untracked file | `Not yet: 1 left.` git status lists left.txt as untracked: in no commit. Run git add and git commit for a file you want, and delete one you do not want, such as an editor's backup copy (step 3). |
| A global attributes file with `export-ignore` (right) | `Done: ...` |
| A global `textconv` on Java files (right) | `Done: ...` |
| The check run twice: no file, size or time changed (right) | `Done: ...` |
| Run from the exercise folder (right); then from `work/src` and from `/`, which each say where to run it | `Done: ...` |
| `GIT_DIR` and `GIT_INDEX_FILE` set; then `MAVEN_ARGS=-DskipTests` (right) | `Done: ...` |
| Both "Finished early?" steps (right) | `Done: ...` Finished early: a line with 4 fields and a line with 7 are each reported, and the good line after each is accepted. |
| The same, with another message (right) | `Done: ...` |
| "Finished early?" step 1, and `catch (RuntimeException e)` | `Not yet: 1 left.` A line with the filing status Q no longer stops the run, so your catch takes more than a bad amount, and it would hide a fault of the program too. Catch BadLineException and no other type (step 5). |
| `ArrayIndexOutOfBoundsException` caught too | `Not yet: 1 left.` A line with 4 fields no longer stops the run, so your catch takes more than a bad amount, and it would hide a fault of the program too. Catch BadLineException and no other type (step 5). |
| A repository given by address, the README's steps (right) | `Done: ...` |
| The same, never pushed: the clone's record of the push made by hand | `Not yet: 1 left.` The branch report-bad-lines is not on the shared repository. Run git push -u origin report-bad-lines (step 6). |
| The same, `main` forced back | `Not yet: 1 left.` The shared main was moved back to the commit before Noor's, so her change is lost there. In work, run: git push origin 5a98ad0:refs/heads/main (step 6). |
| The same, the pull request merged | `Not yet: 1 left.` The shared main holds more than Noor's change: your pull request was merged, or a commit was pushed to main. Here main stays at Noor's commit, and your change waits in its pull request. To start the exercise again, run this in the course folder: python3 reset.py exercise-01-report-bad-lines-and-merge (step 6). |
| A broken test file of the learner's own, ignored (right) | `Done: ...` |
| `given/BadAmountTest.java` edited | `Not yet: 1 left.` given/BadAmountTest.java is not as it was supplied. In the exercise folder, run: git restore given (step 2). |
| A Markdown note with a `=======` heading line (right) | `Done: ...` |
| `BadLineException` taken off `throws` (right) | `Done: ...` |
| The remote renamed to `shared` | `Not yet: 1 left.` Your clone's link to the shared repository is not named origin. Run git remote, then git remote rename and the name it shows and origin (step 6). |
| The last commit amended and pushed again (right) | `Done: ...` |
| A stray commit on the local `main`, not pushed (right) | `Done: ...` |
| Only the given test committed before the merge, past `teammate.py` | `Not yet: 1 left.` Your commits from before the merge do not change the loop in BatchReport, so the merge had no conflict to resolve, and resolving it is this exercise. Commit the change to BatchReport first (step 3), then merge (step 4). To start the exercise again, run this in the course folder: python3 reset.py exercise-01-report-bad-lines-and-merge |
| An empty commit before the merge, past `teammate.py` | `Not yet: 1 left.` Your commits from before the merge do not change the loop in BatchReport, so the merge had no conflict to resolve, and resolving it is this exercise. Commit the change to BatchReport first (step 3), then merge (step 4). To start the exercise again, run this in the course folder: python3 reset.py exercise-01-report-bad-lines-and-merge |
| Only a comment added to `BatchReport` before the merge | `Not yet: 1 left.` Your commits from before the merge do not change the loop in BatchReport, so the merge had no conflict to resolve, and resolving it is this exercise. Commit the change to BatchReport first (step 3), then merge (step 4). To start the exercise again, run this in the course folder: python3 reset.py exercise-01-report-bad-lines-and-merge |
| A change hidden with `--skip-worktree` | `Not yet: 1 left.` Git was told to ignore changes in src/main/java/returns/BatchReport.java, and the file on your disk is not the one in your last commit. Run git update-index --no-assume-unchanged --no-skip-worktree src/main/java/returns/BatchReport.java, then git status, and commit the change or restore the file (step 3). |
| `--assume-unchanged` set, nothing changed (right) | `Done: ...` |
| Noor's line in `Main` lost | `Not yet: 1 left.` Main, run on the supplied returns.txt, does not print "Balance due, accepted returns: 3955.75": Noor's change to Main was lost in the merge. In work, run: git restore --source=5a98ad0 src/main/java/returns/Main.java and then git add and git commit (step 5). |
| `Main.java` indented with tabs (right) | `Done: ...` |
| `TaxReturn` changed to let a negative income through | `Not yet: 1 left.` A line with the income -5.00 no longer stops the run: it is accepted as a good return. Only BatchReport changes in this exercise, so put the other classes back as they were (step 5). |
| A Markdown note that quotes the markers, indented (right) | `Done: ...` |
| "Finished early?" step 1, and blank lines skipped | `Not yet: 1 left.` A line with nothing in it no longer stops the run: it is skipped in silence, and nobody learns of it. Skip no line (step 5). |
| "Finished early?" step 1 done after the push (right) | `Done: ...` Finished early: a line with 4 fields and a line with 7 are each reported, and the good line after each is accepted. |
| A title of one word | `Not yet: 1 left.` pull-request.txt: the title is "Rejects". Say in a few words what your change does (step 7). |
| The test's name in other capitals, with `.java` (right) | `Done: ...` |
| A repository given by address that cannot be reached at the check (right) | `Done: ...` Note: the shared repository on GitHub could not be asked, so this result is judged from local data only: what your clone recorded at its last push and fetch. Run the check again when GitHub can be reached. |
| A repository given by address, the last commit not pushed | `Not yet: 1 left.` The shared repository does not have the last commit of report-bad-lines: it has 6cb7b9f, and you have 2be9e0e. Push the branch again, after your last commit: git push -u origin report-bad-lines (step 6). |
| A repository given by address, `main` deleted | `Not yet: 1 left.` The shared repository has no branch main any more. Put it back at Noor's commit. In work, run: git push origin 5a98ad0:refs/heads/main (step 6). |
| `main` forced back, then repaired as the check says (right) | `Done: ...` |
| A backup copy made, then deleted as the check says (right) | `Done: ...` |

Both tables were run twice: with `shared.git`, and with a second bare repository given by address. Every verdict was
the same but one: text after `link:` that is not an address is ignored with `shared.git` and is a line with an address.

The address route, against a second bare repository by `file://` (2026-12-15): a repository that does not exist
and one that is not empty are each refused, with nothing changed; after the clone, `Not yet: 4 left.`; after the
push with `link:` blank, `pull-request.txt: nothing is written after link: (step 7).`; with `pull 3` there, `the link
is "pull 3"`; with an `https://` address, `Done:`.

## Not checked

Git older than 2.53 was not run. The commands use no option newer than Git 2.23 (`git switch`, `git restore`).

## The cold read (2026-12-15)

A fresh reader did the core from the README alone, with the day's text: about 38 minutes for a cold learner (range 32 to 47), against the 45-minute limit. Nothing stopped the reader, and the check printed `Done:` the first time. Nine points were fixed in the README and in `teammate.py`'s message: the learner now says what each side wanted before the README does, runs `Main` after the merge, and finds the way back at the merge itself. Those changes have not been timed. The read is also from before the changes in the next section, which have not been timed
either.

## After an outside Java review (2026-12-15)

A Java reviewer from outside the course team read the exercise. Each finding was checked against the files, then fixed:

- **The check refused a right answer.** `accepted.contains(null)` throws on a list made by `List.copyOf` or `List.of`,
  and the learner was told that the loop did not finish. The check now looks at each item. An exception of the check's
  own is reported as the check's fault, not the learner's.
- **Two probes added:** a file with no lines, and a file whose reading fails with an `IOException` after line 1.
- **A failed Maven run no longer passes** because the reports it wrote are green. A compile that fails was refused before too.
- **The "Finished early" line says only what was tried:** a line with 4 fields and one with 7, each in a batch before a
  good line.
- **With GitHub out of reach,** the `Done:` line and the note say the result comes from local data only.
- **The README** was corrected where it said too much: the `throws` line, `git status`, what a pull request does, when a
  merge stops, and a line with a seventh field. It now looks at the top commit before `git reset --hard`, says where
  `pull-request.txt` is and how to start again on GitHub, and covers `|||||||` and `Not possible to fast-forward`.
- **`commands.sh`** stops when step 2's test passes or step 4's merge meets no conflict.

The steps, their order and the two commit ids did not change. **The 38-minute cold read is from before these changes.**

| Case | What the check printed |
|---|---|
| The result's lists made with List.copyOf (right) | `Done: ...` |
| The total summed from a stream over accepted, after the loop (right) | `Done: ...` |
| `BadLineException` taken off `throws` in the merge (right) | `Done: ...` |
| `BadLineException` taken off `throws` in step 3, through the conflict (right) | `Done: ...` |
| An IOException in an UncheckedIOException leaves run (right) | `Done: ...` |
| Stretch: only lines that are too short are refused | `Done: ...` |
| Throws on a file with no lines | `Not yet: 1 left.` On a file with no lines, BatchReport.run stopped with java.lang.IllegalStateException: no lines. Such a file is no fault: give back a BatchResult with nothing in its lists (step 5). |
| Gives null for a file with no lines | `Not yet: 1 left.` On a file with no lines, BatchReport.run gives null, not a BatchResult (step 5). |
| An IOException turned into a Reject | `Not yet: 1 left.` On a file whose reading fails after line 1 with an IOException, BatchReport.run made a Reject of it. That is no bad line, and the rest of the file is not read: let the IOException leave run, and catch only BadLineException (step 5). |
| An IOException swallowed | `Not yet: 1 left.` On a file whose reading fails after line 1 with an IOException, BatchReport.run ended as if the file were complete. That is no bad line, and the rest of the file is not read: let the IOException leave run, and catch only BadLineException (step 5). |
| A test of the learner's own ends the program, so Maven fails and writes no report | `Not yet: 1 left.` ./mvnw test ends in BUILD FAILURE on the files of your last commit, and no test finished. The [ERROR] lines below this list say why (step 5). |
| A test of the learner's own makes the tests' program exit with 3 after every test has passed | `Not yet: 1 left.` ./mvnw test ends in BUILD FAILURE on the files of your last commit, though no test that finished failed. The [ERROR] lines below this list say why (step 5). |
| `Reject` with a long line number | `Not yet: 1 left.` Keep public static BatchResult run(LineNumberReader in) in BatchReport, and the records BatchResult, Reject and TaxReturn, as they were supplied: the check and the tests call them (step 5). |
| A check with a fault of its own (the old contains(null), and List.copyOf) | `Not yet: 1 left.` The check itself stopped, with java.lang.NullPointerException. This is a fault of the check, not of your work, and your batch is not judged: show this line to your trainer. |

Maven's own `[ERROR]` lines are left out of the table. Both tables above were then run again, with `shared.git` and with a
repository given by address: each case kept its verdict.

## Finished early? 3 and 4, for the trainer

Nothing here is checked.

- **3. Rebase against merge.** A rebase replays your branch's commits on top of the other branch, so they become new commits with new ids and the history is one straight line with no merge commit. Rebasing a branch someone else already has rewrites history they have built on, so their next pull meets commits that look new. Rebase is taught later in the course.
- **4. The graph.** The merge commit is the one with two parents: your `Report each line whose amount cannot be read` commit and Noor's `5a98ad0`. `origin/main` points at `5a98ad0`. `origin/report-bad-lines` points at your last pushed commit: the merge commit if the learner skipped items 1 and 2, or `Add a short line to the sample file` if they did them, since item 2 ends with `git push`.
