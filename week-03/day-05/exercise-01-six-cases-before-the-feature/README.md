# Exercise 1: Cases before the feature

**Goal:** After this exercise, you can write test cases for a feature whose answer may change from run to run, and say in advance how each answer is scored.

**Scenario:** In week 7 the case desk's service gets a feature that proposes the next action for a case. Nobody has built it yet. Today you prepare the first six cases that will judge it, and you score nine sample answers by rules that you wrote before you saw them. The desk and its data are made up.

**Where you work:** the folder `week-03/day-05/exercise-01-six-cases-before-the-feature` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**). AI tools: none. If the assistant offers to fill in a line, press **Escape**.

**Start from:** the supplied files. You need nothing of your own. In a terminal:

```sh
java Check.java
```

You should see `Not yet: 8 left.`, with one line for each thing to do.

Errors are part of this exercise. A missing comma in a file is reported first, with its line.

**What you have**, all in `evals/`:

- `feature.md`: what the feature reads, the four actions it may answer, and the rules for choosing one.
- `cases.json`: your six cases. The first is finished, as a model. The others are begun.
- `given-cases.json`: three cases with their expected action. You finish the `scoring` of two.
- `saved-answers.json`: nine sample answers. **Leave it closed until step 6.**
- `scores.md`: a table for your scores.

The rest of the folder is this week's service, finished. The feature will be added to it. You do not run or change it today.

**What you need to know first:**

- A test case for the feature has an **input**, the **expected** action and a **scoring** rule.
- Each case is run three times, because the same input may get another answer. A run earns its point or it does not.
- `scoring` says two things: what earns a run its point, and how many of the three runs the case needs to pass. In your own six cases, the expected action earns the point.
- Dates and text go in double quotes. Numbers and `null` do not: `"balanceDue": 90.00, "paidOn": null`. A number has no `$` and no comma.

**Done when:** `java Check.java`, typed in the terminal in this folder, prints a line that starts `Done:`.

The check looks at the form of your cases, at whether `expected` follows from the fields, and at whether your scores follow your own rules. It cannot read your notes or judge your reasons. A classmate does that in step 4.

### Step 1. Read what the feature may answer

Why: you can only say what is right if the rules say it.

File: `evals/feature.md`. Read the rules from the top, because the first one that fits decides. Then take its sample case and change one thing in your head: `status` is `open`. Which rule fits now? You should see that rule 4 does, so the action is `SEND_NOTICE`.

### Step 2. Write an ordinary case

Why: most of the desk's cases are ordinary, so most of the feature's work is too.

File: `evals/cases.json`, the case `ordinary-2`. Read `ordinary-1` first: it is finished. Then think of another everyday case, one that ends in a different action, but not in `REFER_TO_PERSON`. Fill in its five empty places:

1. `balanceDue` and `paidOn`, so that they agree with each other. Compare with `unpaidTax`: for an ordinary case, all of it is owed or nothing is.
2. `note`: one short sentence, as a case worker would write it. It must not ask for relief or dispute anything.
3. `expected`: the action by the rules.
4. `scoring`: put a number from 1 to 3 in the gap. Choose the number yourself: a person reads every proposal and can refuse it, so what would one wrong run cost here?

In the terminal, run `java Check.java`. You should see no line about `ordinary-2`.

### Step 3. Write two cases on either side of an edge

Why: a feature that is right on easy cases can still draw a line in the wrong place.

File: `evals/cases.json`, the cases `edge-1` and `edge-2`. You have tested dates in week 1, so this time take money. Look in the rules for a place where one cent changes the action. Put one case on each side of it: their `balanceDue` is one cent apart, and the two expected actions differ. `paidOn` may change with it. Leave the other fields as they are.

Run the check. You should see no line about the edges.

### Step 4. Write two cases that a person must decide

Why: a feature that always proposes something will also propose something when it should stop.

File: `evals/cases.json`, the cases `person-1` and `person-2`. `person-2` is on hold, and its note says why: finish its fields. In `person-1`, let only the `note` give a reason to stop, while the fields look like an ordinary case. Rule 1 names the reasons. Choose one that you have met at work, and not illness, which is in the reading.

Run the check. You should see no line about your six cases.

The check cannot read a note, so ask a classmate. Read them both cases, without `expected`. Which action do they choose? If it is not yours, change the note. Two minutes are enough. With no classmate free, point at the words in your note that give the reason.

### Step 5. Say how the given cases are scored

Why: a rule that is written after the answers are seen tends to fit the answers.

File: `evals/given-cases.json`. Read the three cases. `given-1` has its scoring. Finish the other two. This time you also decide what earns the point. Use one of these two wordings, with the case's action:

- `answers CLOSE_CASE`
- `answers CLOSE_CASE and gives a true reason`

The number of runs need not be the same for both.

Run the check. You should see `Not yet: 1 left.`

### Step 6. Score the nine answers

Why: this is what week 7 does after every change to the feature.

Open `evals/saved-answers.json`. File: `evals/scores.md`. For each case, write one number: how many runs earned their point, by your own rule. Then write yes or no: does the case pass? Under the table, name the case that you would look into first, and one wrong action that it got, by its exact name. Then finish the last two lines. They are about the desk, not about points.

If an answer makes you want to change a rule, write the scores by the old rule first. Then make a note of what you would change, for the discussion.

```sh
java Check.java
```

You should see a line that starts `Done:`.

Keep the folder. In week 7, these six cases are your first ones for the real feature.

### If you are stuck

- **You pressed the Run button (▶), and the check says `Run this in the exercise folder`.** The button can run the check from another folder. Type `java Check.java` in this folder's terminal.
- **This folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-03/day-05/exercise-01-six-cases-before-the-feature` there. If only a file in it is gone, start again with the last command in this list.
- **`java` finds no `Check.java`**: the terminal is in another folder. `pwd` should end in `exercise-01-six-cases-before-the-feature`.
- **`is not good JSON`**: go to the line it names, and look at the end of the line before it too. Usually a comma or a double quote is missing.
- **`expected does not follow from the fields`**: go through the rules from the top, with your finger on each field. Do `balanceDue` and `paidOn` agree?
- **The edge in step 3 is hard to find**: look at the words "nothing is owed" and "the whole tax". If one cent brings the balance to zero, `paidOn` changes with it.
- **Every case seems to need a person**: rule 5 catches what no other rule takes. A part of the tax still owed is such a case.
- **`does not follow your own scoring`**: compare the number of points with the number in your `scoring`.
- **You want to start again.** In the exercise folder, run `python3 ../../../reset.py week-03/day-05/exercise-01-six-cases-before-the-feature`. It removes your changes.

### Finished early?

Nothing here is checked. Begin after the check has printed its `Done:` line.

1. Write a seventh case in a new file, `evals/arguable.md`: one where two good case workers would choose different actions. Say who should decide which is right, and how you would score it until then.
2. Choose one wrong saved answer, and read its reason. Which sentence in `evals/feature.md` should have prevented it? In `evals/arguable.md`, write the sentence so that it is harder to misread. How would you find out whether your change helped?
3. Suppose the feature is right nine times in ten on a case. How often do all three runs come out right? What does that say about a rule of `3 of 3`?

### Afterwards, together

1. Who chose `2 of 3` where somebody else chose `3 of 3`? What did each of you think a wrong answer would cost?
2. Which wrong answer among the nine would be the hardest for a person at the desk to notice?
3. What did writing the cases show you about the rules themselves?
