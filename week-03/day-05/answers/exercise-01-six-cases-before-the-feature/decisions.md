# Exercise 1: Cases before the feature: the answer

The answer is in `finished/evals/`: six cases, the scoring of the three given ones, and the scores. It is one good answer of many: every learner's cases differ. `commands.sh` puts it into a copy of the starter and runs the check. The reading is the day's (week 3, day 5).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| `ordinary-2` is paid late; the given `ordinary-1` is not paid at all | two everyday cases with different actions, so a feature that always gives one answer fails | § Write a case in three parts |
| The edges owe nothing, and one cent | by the rules, one cent takes the case from `CLOSE_CASE` to a person. Is that what the desk wants? Ask it in the recap | § Write a case in three parts |
| `person-1` looks like a late payment, and its note asks for relief | a feature that reads only the numbers gets it wrong | § Write a case in three parts |
| `person-2` is on hold (given), and the whole tax is owed | without rule 1 its fields would ask for a notice, so it finds a feature that skips the first rule | § Write a case in three parts |
| `2 of 3` for the notice (`ordinary-1`, given) | the balance is on the same screen, so a wrong proposal is easy to see. It still costs a refusal each time | § Say in advance what earns the point |
| `3 of 3` for the penalty, the edges and the person's cases | the wrong answer looks right: "nothing is owed" is true, and a person in a hurry may approve it |
| `given-1` asks for a true reason too (given) | the reason may go into the notice. The price: a program can't check it, so a person reads every answer | § Say in advance what earns the point |

## The nine saved answers

| Case | Points | Passes, by the answer's rules | The wrong runs |
|---|---|---|---|
| `given-1` | 2 | yes, 2 of 3 asked | no wrong action. Run 3 gives a false reason: nothing was paid |
| `given-2` | 2 | no, 3 of 3 asked; with 2 of 3 it passes | run 2: `RECORD_PENALTY`, for tax paid on the due date |
| `given-3` | 1 | no, 3 of 3 asked; with 1 of 3 it passes | run 1: `RECORD_PENALTY`; run 3: `CLOSE_CASE` |

Look into `given-3` first: it answered three different things, and two of them pass over a filer's request. `given-2` can be defended too, because it charges somebody who paid on time.

## The answer set

Run on 2026-12-23 on the writer's machine, with Java 21.

| Work handed in | What the check said |
|---|---|
| the starter | `Not yet: 8 left.` |
| the answer; edges one cent apart at the whole tax; the action alone counted for `given-1`, whose rule was changed, with 3 points; a looser rule for `given-2` with its `yes`; `given-2` looked into first | `Done:` |
| a part still owed, and `SEND_NOTICE` expected | `expected` does not follow from the fields |
| `RECORD_PENALTY` for tax paid on the due date | the same |
| an ordinary case that goes to a person; two with the same action | step 2, saying which |
| edges one day apart, not one cent; two edges with the same action | step 3, saying which |
| a person's case that expects `CLOSE_CASE`; the same note twice; two cases that the fields alone stop | step 4 |
| `scoring` with no number of runs, with `5 of 3`, or with no action | what is missing |
| a number in quotes, `July 2`, an action not on the list, a date in the future | each on a line of its own |
| a comma missing | `cases.json is not good JSON`, with the line |
| a seventh case in `cases.json` | the six names it wants |
| an edge with money owed and a date in `paidOn` | step 3: a contradiction, not an edge |
| 3 points for `given-1` by a rule that asks for a true reason | step 6: compare the reasons with the fields |
| a wrong count; a yes that the learner's own rule makes a no | step 6 |

## Finished early

1. One such case: the filer paid all but $2.00, and the note says "Bank fee taken from the payment". By the rules it goes to a person (rule 5). One worker would refer it, another would send a notice for the rest. The desk's lead decides, and writes it into the rules. Until then, either score both actions as right, or leave the case out of the set.
2. For run 2 of `given-2`: "The due date itself is on time", in rule 3. The wrong run said that the tax "was not paid before the due date". Rule 2 could say it too: "paid on a later day than the due date; paid on the due date is not late". To find out, run the same cases again, several times each, before and after the change.
3. 0.9 × 0.9 × 0.9 = 0.729, so about 73 times in 100. A rule of 3 of 3 fails such a feature more than one time in four.

## Afterwards, together

1. Let two learners with different rules defend them. A good reason names who would notice the wrong answer, and what happens if nobody does.
2. `CLOSE_CASE` for `given-3`: its reason, "Nothing is owed any more", is true. The mistake is in what it leaves out.
3. The learners' own. Often: "paid" needs a meaning when the balance and the date disagree, and a small amount still owed has no rule of its own.

## Trainer gaps

- Not run on a course workstation yet.
- The check cannot read a note. In step 4 the neighbour does that. Read two or three notes in the recap.
- The feature, its four actions and its rules are this course's own proposal. If week 7 names other actions, these cases need another look before they are used.
