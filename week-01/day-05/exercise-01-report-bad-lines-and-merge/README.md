# Exercise 1: Report the bad lines, then merge a teammate's change

**Goal:** After this exercise, you can make a change on your own branch, and merge a teammate's change to the same lines so both survive.

**Scenario:** A batch program reads a file of returns and stops at the first amount it cannot read. You make it report each bad line and finish its run. While you work, your teammate Noor Haddad changes the same lines: she adds a total. The course made up every name, line and amount. `teammate.py` plays Noor.

**Where you work:** the folder `week-01/day-05/exercise-01-report-bad-lines-and-merge` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**): type them there rather than using the **Run** button VS Code shows above a Java file. The steps, and the check, expect each command typed in the terminal, in the folder the step names. AI tools: none.

**Start from:** the supplied folder. Type the check in the terminal, in the exercise folder, before step 1:

```sh
java Check.java
```

You should see `Not yet: 5 left.` From step 1 on you work in the folder `work`, one level down, so the same check is typed as `java ../Check.java`: `..` means the folder one up, the exercise folder, where `Check.java` is. Either way it is the same check. To start again, see "If you are stuck".

**What you have:**

- `start.py` makes the shared repository in step 1. It is a folder, `shared.git`, that stands in for a team's repository on GitHub.
- `given/BadAmountTest.java`: the test for your change. It fails until you make the change.
- In the repository, package `returns`:
  - `BatchReport`: its method `run` reads the batch. It is the only Java file you edit.
  - `ReturnFile`: `fromLine` turns one line into a `TaxReturn`, or throws `BadLineException` when an amount cannot be read.
  - `Reject`: one bad line's number and reason. `BatchResult`: the accepted returns and the rejects.
  - `Main`: runs the batch on `returns.txt`, 8 lines, two of them with a bad amount.
- `teammate.py` for step 4, and `Check.java`, the check.
- `history`, which the two scripts use. Do not change it.

**What you need to know first:**

- A `try` block inside a loop deals with one line at a time. When its `catch` block ends, the loop goes on to the next line. In COBOL terms, it is the edit check that writes a bad record to the reject file and reads the next, where the supplied program stops at the first bad record.
- `in.getLineNumber()` gives the number of the line just read, counted from 1: the record count you would keep to say where a bad record is. `e.getMessage()` gives an exception's reason.
- Noor's total is a control total: a running sum of the accepted returns' balance due, like one you keep in WORKING-STORAGE and print at the end of the run.
- A branch is a movable pointer to a commit. `git switch -c` makes one and moves you onto it. It is like copying a member into your own development library to change it, while the production library stays as it is.
- `HEAD` is the commit you are on now, the last commit of your branch. `HEAD~1` is the one before it.
- `origin` is the repository you cloned from. `git fetch` brings its new commits in and changes none of your files. `origin/main` is your clone's note of where `main` on `origin` was at your last fetch. It is like getting the latest copy of the shared library without touching your own.
- When two branches change the same lines differently, `git merge` stops and marks both versions in the file. The marks are three lines, called conflict markers: `<<<<<<<` opens your side, `=======` divides it from the other side, and `>>>>>>>` closes it. In COBOL terms, two programmers changed the same lines of one member, and someone has to put the two changes together by hand.
- A merge commit is the commit that concludes a merge. It has two parents, the commits it joins: the last one of your branch and the last one of the branch you merged. An ordinary commit has one parent, the commit it was made on.
- A pull request asks to merge one branch into another. The base receives the change. The compare branch holds it. It is like a change request that someone reviews before code is promoted to production.
- `git push -u` sends your branch and sets it to track the branch of the same name on `origin`: from then on, `git push` and `git status` know which branch on `origin` is yours.

**Done when:** `java ../Check.java`, typed in the terminal in the folder `work`, prints a line that starts `Done:`.

The check changes nothing in your repository. It looks for these:

- A branch other than `main` is checked out. It holds a commit of yours that changes the loop in `BatchReport`, Noor's commit, and a merge commit that joins the two.
- `git status` ends with `nothing to commit, working tree clean`, and no conflict marker is left.
- The batch in your last commit reports each bad amount with its line number and the exception's message. It accepts every other return and totals only those. The check runs it on batches you are not shown, one of them empty.
- A line that is wrong in another way, such as an unknown filing status, still stops the run. So does an `IOException`.
- Noor's line in `Main` is kept. The three given tests, the build files and the 8 lines of `returns.txt` are as supplied. All tests pass.
- Your last commit is pushed to your branch on `origin`, and your branch is set to track that one, which step 6's `-u` does. `main` there holds only Noor's change.
- `pull-request.txt` is filled in, with one sentence after `why:`.

### Step 1. Make the shared repository and clone it

Why: a team shares one repository, and each person works in a clone of it. Nothing you do in yours reaches the others until you push.

If your trainer gave you an empty repository on GitHub, read "If your shared repository is on GitHub" first.

`python3` runs a Python script, and `start.py` is one the course supplies. Terminal, in the exercise folder:

```sh
python3 start.py
git clone shared.git work
cd work
```

You should see `The shared repository is ready: shared.git, main at 2d2ef51.` Then `Cloning into 'work'...` and `done.` Stay in the folder `work` from now on.

### Step 2. Make a branch, and see the given test fail

Why: your change gets a branch of its own, so `main` keeps working while yours is half done. The failing test shows the fault before you fix it.

Terminal, in `work`:

```sh
git switch -c report-bad-lines
cp ../given/BadAmountTest.java src/test/java/returns/
./mvnw test
```

The first Maven run may download files for about a minute.

You should see `Switched to a new branch 'report-bad-lines'`. Near the end you should see these lines, then `BUILD FAILURE`:

```text
[ERROR]   BadAmountTest.run_reportsEachBadAmountAndGoesOn:19 » BadLine income is not an amount: '88x00.00'
[ERROR] Tests run: 2, Failures: 0, Errors: 1, Skipped: 0
```

The first bad amount stopped the whole run. This failure is the one you want.

### Step 3. Report each bad line, and commit

Why: one bad line must not cost the batch its good lines, and it must not vanish in silence. So you catch the exception for one line, record it, and let the loop go on.

File: `work/src/main/java/returns/BatchReport.java`. The loop in `run` has one line inside it:

```java
accepted.add(ReturnFile.fromLine(line));
```

Your goal: make the loop report each line whose amount cannot be read, and go on to the next line.

- Each report is a `Reject` added to `rejects`, with the line's number and the exception's message.
- Catch only `BadLineException`. Do not catch `Exception`: that would also hide a fault of the program.
- You are done when `BadAmountTest` passes and `Main` prints the two rejected lines below.

`run` no longer needs `BadLineException` after `throws`. While it stays there, each caller must still catch or declare it, so you can delete it. Keep `IOException`.

<details><summary>Stuck? One way to write it</summary>

```java
            try {
                accepted.add(ReturnFile.fromLine(line));
            } catch (BadLineException e) {
                rejects.add(new Reject(in.getLineNumber(), e.getMessage()));
            }
```

</details>

Terminal, in `work`:

```sh
./mvnw test
java -cp target/classes returns.Main
```

You should see `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`. Then `Main` prints:

```text
Accepted: 6
Rejected: 2
line 3: income is not an amount: '61,200.00'
line 6: balanceDue is not an amount: '12O.00'
```

Line 6 holds a letter O in place of a zero. Now commit the change and its test together:

```sh
git add src
git commit -m "Report each line whose amount cannot be read"
git status
```

You should see `2 files changed` and, last, `nothing to commit, working tree clean`.

### Step 4. Fetch Noor's change, and merge it

Why: Noor's change reached the shared `main` after you made your branch. You merge it into your branch, so you settle any conflict there and not on `main`.

Terminal, in `work`:

```sh
python3 ../teammate.py
git fetch
git log --oneline -2 origin/main
git merge origin/main
```

The third command shows the last two commits of the shared `main`.

You should see Noor's commit, `5a98ad0 Total the balance due of the accepted returns`. Then the merge stops:

```text
Auto-merging src/main/java/returns/BatchReport.java
CONFLICT (content): Merge conflict in src/main/java/returns/BatchReport.java
Automatic merge failed; fix conflicts and then commit the result.
```

You did nothing wrong: this conflict is set up on purpose, and reading it is the skill. You both changed the same lines, and Git cannot choose.

Open `work/src/main/java/returns/BatchReport.java` and find the lines between the markers. Before you go on, say in one sentence what your side wanted, and in one what Noor's wanted.

### Step 5. Keep both changes, test, and conclude the merge

Why: one block alone loses the other person's change, so you write lines that do both.

File: `work/src/main/java/returns/BatchReport.java`. With step 3's version, the loop now holds:

```text
<<<<<<< HEAD
            try {
                accepted.add(ReturnFile.fromLine(line));
            } catch (BadLineException e) {
                rejects.add(new Reject(in.getLineNumber(), e.getMessage()));
            }
=======
            TaxReturn taxReturn = ReturnFile.fromLine(line);
            accepted.add(taxReturn);
            totalDue = totalDue.add(taxReturn.balanceDue());
>>>>>>> origin/main
```

Above `=======` is your side: report a bad line and go on. Below it is Noor's: add each accepted return's balance due to a total. Git has already joined the rest of her change: `totalDue` starts at zero above the loop, `BatchResult` holds it as a third value, and `Main` prints it.

If you get lost before the commit, run `git merge --abort`, then `git merge origin/main` again.

VS Code may show links above the markers, such as **Accept Current Change**. Do not select them. Edit the text by hand:

1. Decide where Noor's three lines belong, and move them there. You'll write why in step 7. A line that cannot be read must add nothing to the total, and its report must still be written.
2. Keep your `catch` block.
3. Delete the three marker lines, `<<<<<<<`, `=======` and `>>>>>>>`. Delete your old line too, `accepted.add(ReturnFile.fromLine(line));`.
4. Save the file.

<details><summary>Stuck? One way to write it</summary>

```java
            try {
                TaxReturn taxReturn = ReturnFile.fromLine(line);
                accepted.add(taxReturn);
                totalDue = totalDue.add(taxReturn.balanceDue());
            } catch (BadLineException e) {
                rejects.add(new Reject(in.getLineNumber(), e.getMessage()));
            }
```

</details>

Git does not check what you wrote, so test before you commit. Terminal, in `work`:

```sh
./mvnw test
java -cp target/classes returns.Main
```

You should see `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`. Then `Main` prints both changes: `Balance due, accepted returns: 3955.75`, and your two rejected lines. If a test fails, its name says whose change was lost: `BadAmountTest` is yours, `TotalDueTest` is Noor's.

Then conclude the merge:

```sh
git add src
git commit --no-edit
git log --oneline --graph
```

`--no-edit` takes the message Git wrote, so no editor opens. In `git log`, `--oneline` shows each commit on one line, and `--graph` draws the lines of work.

You should see the two lines of work join. Your own two ids differ:

```text
*   0286126 Merge remote-tracking branch 'origin/main' into report-bad-lines
|\  
| * 5a98ad0 Total the balance due of the accepted returns
* | 723dad7 Report each line whose amount cannot be read
|/  
* 2d2ef51 Read a batch of returns from a file
```

### Step 6. Push your branch

Why: your commits are only in your clone. A push sends them to your branch on the shared repository, not to `main`. With `-u`, a later `git push` needs no names.

Terminal, in `work`:

```sh
git push -u origin report-bad-lines
```

You should see ` * [new branch]      report-bad-lines -> report-bad-lines`, and a line that says your branch is set up to track `origin`.

### Step 7. Write the pull request

Why: a team wants someone to read your change before it reaches `main`. A pull request tells that reader what changed and how you know it works. A shared folder has no page to open one on, so you write down what it would hold.

File: `pull-request.txt`, in the exercise folder, one up from `work`. `start.py` made it. Write after each colon:

| Label | What to write |
|---|---|
| `base:` | The branch that should receive your change |
| `compare:` | The branch that holds your change |
| `title:` | What the change does, in a few words |
| `description:` | One or two lines: what changed, and the name of the test that covers it |
| `why:` | One sentence: why Noor's total sits where you put it in the loop |

Leave `link:` blank. Save the file.

<details><summary>Stuck? One way to fill it in</summary>

```text
base: main
compare: report-bad-lines
title: Report each line whose amount cannot be read
description: The batch reports each line whose amount cannot be read, with its line number and reason, and finishes.
BadAmountTest covers it. Noor's total of the accepted returns is kept, and all three tests pass.
why: Noor's total sits inside the try, after the line is read, so a line that can't be read adds nothing to it and is still reported.
```

</details>

You should see five labels with your text after them.

### Step 8. Run the check

Why: it runs the files of your last commit, not the ones on your screen, on batches you have not seen.

Terminal, in `work`:

```sh
java ../Check.java
```

You should see, after about 10 seconds, a line that starts `Done:`. After `Not yet:`, each line names what is left and the step.

### If you are stuck

- **You want to start the merge again.** Before its commit, run `git merge --abort` in `work`. Then run `git merge origin/main` again. After its commit, and before you push, run `git log -1 --oneline`. Only if it shows the merge commit, run `git reset --hard HEAD~1`. `HEAD~1` is the commit before the one you are on, so this undoes the merge and any change you have not committed.
- **The file also has a line that starts `|||||||`.** Delete it and the lines below it, down to `=======`: they show the code before both changes.
- **`git merge` says `Not possible to fast-forward`.** A fast-forward moves your branch forward to the other branch's commit without a merge commit, and your Git is set to allow only that. Run `git merge --no-ff origin/main`, which makes a merge commit.
- **You want to start the whole exercise again.** Open a new terminal in the course folder, and run the command below. It removes your work in this exercise and runs `start.py` for you. Then go on from step 1's `git clone`.

  ```sh
  python3 reset.py exercise-01-report-bad-lines-and-merge
  ```

- **The terminal shows a page of text and no prompt.** Type `q`. If that does nothing, an editor is open. In nano, press Ctrl+X. In Vim, press Esc, type `:wq` and press Enter.

### If your shared repository is on GitHub

Use this only when your trainer has given you an empty repository there. Use its address in place of `<address>`: your trainer says which form to copy, and how to sign in. Steps 2 to 6 are the same, and `teammate.py` finds the address itself.

- In step 1, run `python3 start.py <address>`, then `git clone <address> work` and `cd work`. To start again, run the reset, then `python3 start.py` with the address of a new empty repository.
- In step 7, open your repository's page on GitHub. Select **Pull requests**, then **New pull request**. Choose the base and the compare branch, write the title and the description, and create it. Do not merge it. Copy the same text into `pull-request.txt`, and the pull request's address after `link:`.

### Finished early?

Work in `work`, on the same branch.

1. Report a line with the wrong number of fields too.
   1. Today a line with too few fields stops the run, and one with a seventh field is accepted. In `ReturnFile.java`, in `fromLine`, the line after `split` can refuse it: when `f.length` is not 6, throw `new BadLineException("expected 6 fields, found " + f.length)`.
   2. Write a test of your own in a new file, `src/test/java/returns/ShortLineTest.java`. Copy the shape of `BadAmountTest`. Give it a line with 4 fields, then a good line.
   3. Run `./mvnw test`. You should see `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`. Do not commit yet.
2. Commit in two parts, so each commit makes one change.
   1. Add a ninth line to `returns.txt`: `R-5009|Indy Rook|J|51300.00`. You now have two changes: the rule with its test, and the sample file.
   2. Run `git add src`. Then compare: `git diff` shows what is not staged, and `git diff --staged` shows what the next commit will hold. You should see `returns.txt` in the first and the two Java files in the second.
   3. Commit the rule and its test: `git commit -m "Report a line with the wrong number of fields"`.
   4. Run `git add returns.txt`, then both diffs again. You should see nothing in the first and `returns.txt` in the second.
   5. Commit it: `git commit -m "Add a short line to the sample file"`. Then run `git push`.

   Run the check only when everything is committed and pushed. It prints one more line for the new rule.

3. Research, nothing to run: how does `git rebase` differ from `git merge`? Why do teams avoid rebasing a branch they have already pushed? Write two sentences for yourself.
4. Run `git log --oneline --graph --all`. Which commit has two parents? Which commit does `origin/main` point at, and which does `origin/report-bad-lines`?

### Afterwards, together

1. Git stopped at one block and joined Noor's other lines by itself. What did it compare, and what could it not know?
2. Suppose you had kept only your block. Which test would fail, and what if Noor had sent no test?
3. Your pull request's tests pass. What does that show the person who reads it, and what is left for them to judge?
