# Exercise 2: Pass the gate, then one small change

**Goal:** After this exercise, you can sort what may go to an AI tool, and judge one change that an assistant made.

**Scenario:** Your team may soon use a coding assistant. Before anyone switches it on, each person passes a gate: ten pieces of material to sort. Then you ask for one small change, a payment plan, and decide what to keep. Everything here is made up. Treat each piece as its label says.

**Where you work:** the folder `week-02/day-01/exercise-02-pass-the-gate-then-one-small-change` in the course folder, opened in VS Code with **File** > **Open Folder**. Type each command in a VS Code terminal (**Terminal** > **New Terminal**), and not with the **Run** button.

**AI tools:** none in steps 1 to 5. In step 6, use only the assistant your trainer names for this class. If your trainer names none, a saved change takes its place, and you learn the same thing.

**Start from:** the supplied folder, with any assistant switched off. In the terminal, in the exercise folder, type `java Check.java`. You should see `Not yet: 6 left.` Do not read `Check.java` before the gate is passed, because it holds the answers.

**What you have:**

- `material/ten-pieces.txt`: the ten pieces. Each says what you want to ask, and where the material comes from.
- `start.py` makes `work`, a repository, and `notes`, with four forms that are partly filled in.
- `given`: saved changes, each a file that holds a diff. The course wrote them to stand for an assistant's.
- Do not change `history` or `forms`.

**What you need to know first:**

- Each piece gets one of three words:
  - `go`: nothing in it is protected, so it may go to an approved tool as it is.
  - `rewrite`: it is protected as it stands. But the question works just as well with values or code you invent.
  - `never`: it is protected, and your question needs the real thing. Or you are in doubt.

**Done when:** `java ../Check.java`, typed in the terminal in the folder `work`, prints a line that starts `Done:`.

The check reads your four forms. It also runs your last commit with the six supplied tests, and with balances you are not shown. That commit may hold only what you asked for.

### Step 1. Make the repository, and check that the assistant is off

Why: an assistant that is on can read an open file before you have decided anything about it.

Terminal, in the exercise folder:

```sh
python3 start.py
```

You should see `The folder work is ready: branch payment-plan, at 389b1e2.` If your VS Code has an assistant, your trainer shows you how to see that it is off. If nobody can be sure, do not open or use it in this exercise, and take the saved change in step 6.

### Step 2. Sort the ten pieces, alone

Why: on the job nobody stands beside you when you are about to paste something.

File: read `material/ten-pieces.txt`. Write your sort in `notes/1-gate.txt`. After each number, write the word. For a `never`, also type a bar and the one rule you would defend, from the five in the form. Judge the question, not only the material. These two lines show the form, and are not answers:

```text
11 | go
12 | never | FTI
```

You should see ten lines, each with a word, before you go on.

### Step 3. Rewrite one question

Why: most questions about code do not need the real data. They need the same shape.

File: `notes/2-rewrite.txt`. It names the piece, and the question is there. After `data:`, write a new line that could go to an approved tool. Invent its values, show the same fault, and leave out what the question does not need.

You should see none of the real values in your form, and the fault still there. A word such as `ERROR` may stay.

### Step 4. Pass the gate

Why: this is the moment to find a mistake, while nothing has left your machine.

Terminal, in the exercise folder:

```sh
java Check.java gate
```

You should see `Gate passed: ten pieces sorted, and one rewritten.` When it says `Not yet`, it names the pieces to look at again. Do not go on before the gate is passed. If it said to sort a piece again, that piece is a miss, and the check keeps it in `notes/gate-misses.txt`. Show your trainer that file, and say why each piece belongs where it does. Do that before any assistant is switched on. If it said that a piece could go once rewritten, you were careful. There is nothing to report.

### Step 5. See the test fail, and write the request

Why: the test was written first, so it will judge the change, whoever makes it.

Terminal, in the exercise folder:

```sh
cd work
./mvnw test
```

The first Maven run may download files for about a minute. Look for the last line that says `Tests run:`, a little above `BUILD FAILURE`. You should see `Tests run: 6, Failures: 4, Errors: 0, Skipped: 0`. This failure is the one you want, because `PaymentPlan` gives back no payments yet. Stay in `work` from now on.

File: `notes/3-request.txt`. Read the outcome and the file, which are written for you. By that rule, 100.00 in 3 payments is 33.33, 33.33 and 33.34. Finish the request.

| Label | What to write |
|---|---|
| `example:` | A small balance of your own in 3 payments, every amount with two decimals |
| `constraints:` | Add what the change may not do to a test |

You should see five labels with text after them.

### Step 6. Get the change

Why: you ask for one small thing, so that you can read every line that comes back.

**If your trainer has named an assistant for this class,** give it only the repository:

1. Copy the text of `notes/3-request.txt`, because you cannot open that file from `work`.
2. In VS Code, choose **File** > **Open Folder** and open the folder `work`.
3. Switch the assistant on.
4. Paste your request, send it, and let it change the file.
5. Switch the assistant off. Open the exercise folder again, and go to `work` in a new terminal.

**If not,** put the saved change in. Terminal, in `work`:

```sh
git apply ../given/suggested-change.patch
```

It prints nothing when it works. On either route, run `git status --short`. You should see at least ` M src/main/java/cases/PaymentPlan.java`. `M` means modified.

### Step 7. Inspect it, test it, and refuse what is wrong

Why: the code looks finished. Whether it is right is still your decision.

Terminal, in `work`:

```sh
git diff
./mvnw test
```

If the terminal shows a page and no prompt, type `q` to leave it. Set every changed line beside your request. Can you say what it does, and why you asked for it? In the saved change, `divide(…, 2, RoundingMode.DOWN)` divides, and cuts the result down to two decimals.

You should see, with the saved change, the total `Tests run: 6, Failures: 1, Errors: 0, Skipped: 0`. The failure is meant to happen. Scroll up to `[ERROR] Failures:`. The line under it names the test that failed. Then find the lines in the diff that caused it.

Refuse what is wrong, in one of these two ways:

- To put a whole file back, run `git restore`, a space, and the file's path as `git status --short` shows it.
- To correct a piece in a file you keep, edit it by hand.

**If your assistant got everything right,** run `git apply ../given/one-more-piece.patch`. It adds one more piece, as an assistant might. Inspect it as above.

Run `./mvnw test` again. You should see `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`.

### Step 8. Record it, and commit

Why: whoever reviews this change needs to know what a tool wrote, and what a person checked.

File: `notes/4-record.txt`. Two lines are there.

| Label | What to write |
|---|---|
| `made by:` | If you used an assistant, its name |
| `kept:` | Which piece you kept |
| `refused:` | Which piece you refused or corrected, and what showed that it was wrong |
| `checked:` | What you read and what you ran, in a sentence |

Terminal, in `work`:

```sh
git add src
git commit -m "Split a balance into monthly payments"
git show --stat
```

You should see your commit's message, and under it the files it changed: only what your request named.

### Step 9. Run the check

Why: it runs your last commit with the supplied tests, and with balances you have not seen.

Terminal, in `work`:

```sh
java ../Check.java
```

You should see, after some seconds, a line that starts `Done:`. After `Not yet:`, each line names the step and what is left.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet:`.** The button can run the check from another folder, where it cannot see your work. For step 4, type `java Check.java gate` in the terminal, in the exercise folder. For step 9, type `java ../Check.java`, in the folder `work`.
- **The folder `work` or `notes` is missing.** `python3 start.py` makes `work` and `notes`. If `work` is missing, run it in the exercise folder. If only `notes` is gone, start again with the last command in this list.
- **`git apply` says `patch does not apply`.** Your files already differ from the supplied ones. In `work`, run `git restore --staged --worktree .`, with the dot. It removes every change to the supplied files you have not committed, also one that you added with `git add`. Then run `git apply` again.
- **You committed a file you should have refused.** In `work`, run `git restore --source=389b1e2`, a space, and the file's path. Then run `git add src`. Then run `git commit -m "Put the file back"`.
- **The tests fail and you cannot see why.** Run `git restore --staged --worktree .`, then use the saved change of step 6.
- **You want to start the whole exercise again.** Open a new terminal in the course folder. Run the command below. It removes your work in this exercise, your forms too, and runs `start.py`.

  ```sh
  python3 reset.py week-02/day-01/exercise-02-pass-the-gate-then-one-small-change
  ```

### Finished early?

1. Make the same change from a vaguer request, and compare. Commit your work first.
   1. In `work`, run `git switch -c vague 389b1e2`. It makes a branch at the supplied commit.
   2. If you use an assistant, ask it only: "Add payment plans." If not, run `git apply ../given/vague-change.patch`. The course wrote that change too.
   3. Run `git add src`, then `git diff --staged --stat`. Compare it with `git show --stat payment-plan`.
   4. Run `./mvnw test`. With the saved change, you should see 6 tests and no failure. Read `git diff --staged` for the test file, and say why that is not good news.
   5. Run `git commit -m "A vaguer request, for comparison"`, then `git switch payment-plan`. The check reads the branch you are on.
2. Nothing to run: write a note for the next person who works on payment plans. Say what is done, what is known, and what is left. Three lines are enough.

### Afterwards, together

1. Which piece took you longest to sort, and which rule decided it?
2. What did you refuse, and what showed you: the diff, a test, or both?
3. Read two records aloud. Could a reviewer who was not here decide from them?
