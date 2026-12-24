# Exercise 1, Review it before it merges: the answer's decisions

For the trainer, and for a learner after trying. "The reading" is week 2's day 1, by section heading. Every name, case, amount and limit is made up for the course. No real IRS figure or rule is in it.

## Run it

In a terminal in the exercise folder, `week-02/day-01/exercise-01-review-it-before-it-merges`:

```sh
sh ../answers/exercise-01-review-it-before-it-merges/commands.sh
sh ../answers/exercise-01-review-it-before-it-merges/commands.sh stretch
```

It copies the supplied files into a temporary folder, runs the commands of steps 1 to 8 there with this answer's forms, and ends with the check's `Done:` line. Your own folder is not touched.

Last passed: 2026-12-22, both ways, on the course team's Linux machine (OpenJDK 21.0.13.1, Maven 3.9.12, Git 2.53.0), outside a workstation.

## Trainer gaps

1. **The run on the Google Cloud Workstation has not been done.** Run the exercise once there before the day.
2. **No trainer has timed it.** The day plan's 30 minutes for a trainer is an estimate.

## The planted defect

Noor's description says that a case that owes "25.00 or less, including exactly 25.00" may close. The code compares with less than:

```java
&& taxCase.balanceDue().compareTo(LIMIT) < 0;
```

| Balance | What the change prints | Work item 7 |
|---|---|---|
| 24.99 | `may close` | may close |
| 25.00 | `stays open` | **may close** |
| 25.01 | `stays open` | stays open |

Noor's two tests use 10.00 and 40.00, so all four tests pass. The review's decision is `request changes`: the change does not do what its description and its work item say, and no test covers the limit. `compareTo(LIMIT) <= 0` corrects it.

A second gap is there for a learner who looks further: no test covers a case on hold. The code does the right thing, through `status() == CaseStatus.OPEN`. It is worth a comment, and alone it would not stop the change.

## What a good form holds

The forms in `notes/` are one answer among many. The learner's forms start with one fact, item 1 without its check, and the words Noor wrote.

- **Facts.** The request states: the desk wants cases with a small balance closed, it wants a list, it wants this before the filing season. The code states: three statuses, and no balance below zero. "Chasing such a case costs more than it brings in" is the desk's claim. It is a fact that the desk says so.
- **Questions that change the code.** What is the largest small balance? Does that exact amount count? What about a case on hold? Who may close a case? What must the list show? A question such as "Which color should the list have?" changes little.
- **Three work items.** The rule, the closing, and the list. A learner may also split off "record who closed it". An item called "write the tests" is not one: each item brings its own test. An item called "do the back end" is too large to check.
- **The order.** The rule comes first, because the closing uses it. Each item can be tested without the ones after it.
- **The description.** It names the rule with its limit, the reason, the balances tested, the line to start with, and `Closes #7`.

## The check, tried with right and wrong answers

Run on 2026-12-22.

| Answer | What the check says |
|---|---|
| this answer | `Done:` |
| the same with `25` for `25.00`, `Request changes`, `fixes #7` and Windows line ends | `Done:` |
| `approve`, with the right output | set the decision beside your output and Noor's description again |
| an output nobody saw, `may close` | the output is not what Noor's change prints |
| the output for 24.99 | run it at the balance the description names |
| `Relates to #7` | needs the line that closes item 7 |
| one work item written three times | 1 of 3 different work items |
| one question | 1 of 2 questions |
| a commit on Noor's branch | a reviewer reports, and the author changes the code |
| a file edited on Noor's branch, not committed | a file on that branch has changed |
| three balances alone after `tested:` | `Done:` |
| Noor's description left as it was | a longer title, a reason, the balance tested, the line to look at, the work item |
| item 1 without its check | 0 of 3 different work items |
| a test of Noor's named as the one that covers 25.00 | look for the balance you ran |
| `24.99 and 25.01` after `tested:` | the balance the description calls exact |

The check cannot tell a good question from a poor one, or a useful comment from a long one. Look at those yourself while they work.

## Finished early?

1. **The comment.** Both answers are right when they give a reason. `notes/5-answer.txt` keeps the stop: a balance below zero means that something earlier went wrong, and a zero would hide it. "You are right, I will change it" is weak here, because the case would then look paid.
2. **The correction.** `stretch/` holds the rule and its test. Before the correction: `Tests run: 5, Failures: 1`. After it: `Tests run: 5, Failures: 0`.
3. **On hold.** `taxCase.status() == CaseStatus.OPEN` does it. No test would fail without it, which is a reason to ask for one.

## Afterwards, together: what to listen for

1. The balance that told them something is 25.00. A learner who ran only 24.99 and 25.01 saw nothing wrong.
2. The tests are true for the balances they use, and the description says what Noor meant. Nobody had compared the two at the limit.
3. Request, then item 7, then the change, then its test. Without `Closes #7` a reader of the change cannot find what was asked, and a reader of the item cannot find the code.

## Sources of the form

The review steps are modelled on GitHub Skills, "Review pull requests": read someone's small change, leave a review with a decision, ask for a change. They are moved to a folder in place of GitHub. The defect, the case and the forms are the course's own.
