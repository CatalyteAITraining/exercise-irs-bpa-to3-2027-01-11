# Exercise 1: Review it before it merges

**Goal:** After this exercise, you can split a vague requirement into work items, and review a teammate's change by running it.

**Scenario:** The case desk asks your team for something, and its request leaves a lot unsaid. You write down what it leaves open, and split it into work items. Your teammate Noor Haddad has already sent a change for one of them, and you review it. Every name, case and amount is made up.

**Where you work:** the folder `week-02/day-01/exercise-01-review-it-before-it-merges` in the course folder, opened in VS Code with **File** > **Open Folder**. Type each command in a VS Code terminal (**Terminal** > **New Terminal**), and not with the **Run** button. AI tools: none.

**Start from:** the supplied folder. In the terminal, in the exercise folder, type `java Check.java`. You should see `Not yet: 5 left.`

**What you have:**

- `given`: the desk's request, Noor's description, and work item 7. Leave `work-item-7.txt` closed until step 4.
- `start.py` makes `shared.git`, which stands in for the team's repository on GitHub. It also makes `notes`, with four forms that are partly filled in.
- The code: `TaxCase` is one case, `CaseStatus` its status, and `Main` shows case 1042 with the balance you type.
- `Check.java`, the check. Do not change it, `history` or `forms`.

**What you need to know first:**

- A fact has a source you can name. An assumption is what you take as true so that you can go on. A question goes to the person who asked.
- `git diff main...small-balance-rule`, with three dots, shows what that branch changed since it left `main`. A line with `+` was added, and one with `-` was removed.
- `a.compareTo(b)` is below 0 when `a` is smaller, 0 when they are equal, and above 0 when `a` is larger.
- A reviewer decides one of three things. `approve` means it can merge. `request changes` means it must not merge as it is, and your comment says what would settle it. `comment` leaves the decision open.

**Done when:** `java ../Check.java`, typed in the terminal in the folder `work`, prints a line that starts `Done:`.

The check reads your four forms, and compares your evidence with what Noor's change really prints. Noor's branch must be as Noor left it. It cannot judge how good your sentences are. The class does that together, afterwards.

### Step 1. Make the shared repository and clone it

Why: to review a change by running it, you need it on your own machine.

Terminal, in the exercise folder:

```sh
python3 start.py
git clone shared.git work
cd work
```

You should see `The shared repository is ready: shared.git, main at 54a0a46.` Then Git prints `Cloning into 'work'...` and `done.` Stay in the folder `work` from now on.

### Step 2. Separate the facts, the assumptions and the questions

Why: someone will decide what the desk did not say. Better that you ask now than that the code decides later.

File: read `given/requirement.txt`. Then fill in `notes/1-problem.txt`. One fact is there already.

- Write one more fact, and where it came from.
- Write one assumption.
- Write two questions for the desk. Ask what would change the code.

<details><summary>Stuck? One line of each kind, from another request</summary>

The request was: "Remind taxpayers when a case has been open too long."

```text
fact: The desk wants a reminder to go to the taxpayer.
from: the request

assumption: A day is a calendar day, not a working day.

question: How many days is too long?
```

</details>

Run `java ../Check.java`. You should see a line about step 3, and no longer one about step 2.

### Step 3. Split the request into three work items

Why: one large change is hard to review. Three small ones can each be built, checked and merged alone.

File: `notes/2-work-items.txt`. Item 1 is started, and needs its check. Write items 2 and 3, so that the three together deliver the whole request.

| Label | What to write |
|---|---|
| `item 2:` | What will be true when it is done |
| `file:` | The Java file that would deliver it. You may invent its name |
| `check:` | How someone else can tell that it is done |

The desk has not answered yet. Where a check needs an amount, choose one and write `assumed` after it.

You should see three items, and none of them needs a later one to be checked.

### Step 4. Read the work item and Noor's change

Why: a reviewer compares what was asked, what the description claims, and what the code does.

File: read `given/work-item-7.txt`, which holds what the desk answered. Then read `given/noor-pull-request.txt`.

Terminal, in `work`:

```sh
git switch small-balance-rule
git diff main...small-balance-rule
```

You should see `Switched to a new branch 'small-balance-rule'` and then the diff, which changes three files. If the terminal shows a page and no prompt, type `q` to leave it. Look at which balances Noor's tests use.

### Step 5. Run the change where its description makes a claim

Why: passing tests show only the cases somebody thought of.

Terminal, in `work`:

```sh
./mvnw test
java -cp target/classes cases.Main 40.00
```

The first Maven run may download files for about a minute. You should see the total `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`, then `Case 1042, balance 40.00: stays open`.

Noor's description says "exactly" about one balance. Run the second command again with that balance, then with one cent less, and with one cent more. You should see one line for each. Compare them with the work item. Do not change Noor's code.

### Step 6. Write your decision, with the evidence

Why: Noor has to act on your review without asking what you meant.

File: `notes/3-review.txt`.

| Label | What to write |
|---|---|
| `decision:` | `approve`, `comment` or `request changes` |
| `output:` | The line printed for the balance with "exactly", copied from the terminal |
| `test:` | The test that covers this balance, or `none` |
| `comment:` | What you ran, what you saw, and what would settle it |

You should see a comment about the change, and not about Noor, that Noor could act on.

### Step 7. Write the description the change should have had

Why: the description stays with the change. In a year it is what someone reads to learn why the rule is there.

File: `notes/4-description.txt`. It holds what Noor wrote.

Suppose your review has been answered, and every balance you ran has a test. Keep what is good, replace what is not, and fill in the rest.

| Label | What a reviewer needs there |
|---|---|
| `title:` | What the change does, in 72 characters or fewer |
| `what:` | The rule, in a sentence |
| `why:` | Why the desk needs it, in a sentence |
| `tested:` | Which balances were tested |
| `look first:` | The line or the case to start with |
| `work item:` | The word `Closes`, then the item's number with its `#` |

You should see six labels with text after each one.

### Step 8. Run the check

Why: it compares the output you copied with what Noor's change prints, and finds what is missing in a form.

Terminal, in `work`:

```sh
java ../Check.java
```

You should see a line that starts `Done:`. After `Not yet:`, it names the first step that is not finished. Finish that one, and run it again.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet:`.** The button can run the check from another folder, where it cannot see your work. Type `java ../Check.java` in the terminal, in the folder `work`.
- **The folder `work` or `notes` is missing.** `python3 start.py` makes `shared.git` and `notes`, and `git clone shared.git work` makes `work`. If only `work` is missing, run `git clone shared.git work` in the exercise folder. If `notes` is missing too, do step 1 from its start. If only `notes` is gone, start again with the last command in this list.
- **You changed Noor's code, and have not committed.** In `work`, run `git restore --staged --worktree .`, with the dot. It removes every change to Noor's files that you have not committed, also one that you added with `git add`.
- **You committed on Noor's branch.** In `work`, run `git reset --hard origin/small-balance-rule`. It puts the branch back as Noor sent it, and removes your commit.
- **`java -cp` says it could not find or load the class.** You are not in `work`, or `./mvnw test` has not run yet.
- **You want to start the whole exercise again.** Open a new terminal in the course folder. Run the command below. It removes your work in this exercise, your forms too, and runs `start.py`. Then go on from step 1's `git clone`.

  ```sh
  python3 reset.py week-02/day-01/exercise-01-review-it-before-it-merges
  ```

### Finished early?

1. Answer a review comment. Noor has commented on a change of yours, in `given/comment-on-your-change.txt`. Write your answer in a new file, `notes/5-answer.txt`: agree and say what you will change, or give your reason in two sentences. If a change of yours from last week has a comment, answer that one too.
2. Act on your own review, test first, on a branch of your own.
   1. In `work`, run `git switch -c include-the-limit`.
   2. In `SmallBalanceRuleTest.java`, add a test for the balance you ran. Run `./mvnw test`. You should see `Tests run: 5, Failures: 1`.
   3. Correct `SmallBalanceRule.java`. Run the tests again. You should see `Tests run: 5, Failures: 0`.
   4. Commit both files. The check still passes, because Noor's branch has not moved.
3. Nothing to run: read the last line of `given/work-item-7.txt`. Which line of `SmallBalanceRule` does it? Which test would fail if someone removed it?

### Afterwards, together

1. What did your three runs tell you that the tests did not?
2. The tests passed and the description was clear. What did that leave open?
3. Where would the trail from request to test break if the description did not name item 7?
