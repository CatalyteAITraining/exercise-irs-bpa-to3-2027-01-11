# Exercise 2: The rules in an old routine

**Goal:** After this exercise, you can turn a COBOL routine into a list of rules that somebody can check line by line, and correct what an assistant said about it.

**Scenario:** The case desk has an old routine. It takes a balance and splits it into monthly payments. Nobody at the desk can explain all of it. The desk wants the rule in Java, so first somebody has to write down what the rule is. An assistant has already explained the routine, and it was partly wrong. The routine, its rule and its cases were made up for this training. It is not an IRS rule.

**Where you work:** the folder `week-05/day-03/exercise-02-the-rules-in-an-old-routine` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Work alone or in pairs. If you don't read COBOL, sit with somebody who does, and take the samples: for each rule, find the case that shows it, and work its numbers out by hand. AI tools: only the saved explanation.

**Start from:** the supplied files. Nothing has to run. There is no COBOL compiler: the routine was run for you, and its answers were saved.

**What you have:**

- `CDPLN100.cbl`: the routine, 140 lines. `CDPLNREC.cpy` is its copybook.
- `about-the-routine.md`: what goes in, what comes out, what each column of the samples means, and the COBOL words in this routine.
- `samples/a-trusted.csv`: 26 cases, one on each line, with what the routine answered.
- `assistant-explanation.md`: the saved explanation, in eight points.
- `rules.md`: the form. You fill it in.
- `check.mjs`: the check. It sees whether the form is full, and whether your lines and cases exist. It can't judge your words.

**What you need to know first:**

- A line is the number that VS Code shows beside the text, not the number in columns 1 to 6.
- A rule says when something happens and what comes out. Then come its lines, and a case that shows it.
- Lines are written like `35-38`, and more than one place like `30, 35-38`.
- A comment tells you what somebody thought once. The code and the samples tell you what happens.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these in `rules.md`:

- At least seven rules, each with its lines and a case number from `samples/a-trusted.csv`.
- Three edge cases.
- What never runs, with its lines, and how you know.
- The two points of the explanation that are wrong, with the line or the case that shows it.
- Three questions for the owner of the rule.

### Step 1. Read the routine (about 14 minutes)

Why: you can judge an explanation only when you have read the thing itself.

Read `about-the-routine.md` first, then `CDPLN100.cbl`. Start at line 52. On paper, follow case 500101 from the samples through the routine. Leave `assistant-explanation.md` closed until step 4.

### Step 2. Write seven rules (about 24 minutes)

Why: this list is what the Java will be built from.

File: `rules.md`, the first table. For each rule, write when it happens and what comes out, in your own words. Then its lines, and one case that shows it. If you find no case that shows a rule, ask yourself whether it runs.

Look in three places: the paragraphs, the values at the top, and the lines with 88.

Short of time? Your trainer gives you the first two rules.

### Step 3. Find three edge cases, and what never runs (about 8 minutes)

Why: at a limit, two people read the same sentence in two ways.

1. Fill in the second table. Look for cases in the samples that stand exactly at a limit, or one cent beside it.
2. Under `What never runs`, write the lines, and how you know.

### Step 4. Check the explanation against your list (about 8 minutes)

Why: a wrong sentence can sound as good as a right one.

Open `assistant-explanation.md`. Two of its eight points are wrong. For each point, look at the lines and the cases. In `rules.md`, write the number of each wrong point, what is true, and the line or the case that shows it.

A point that only leaves something out is not one of the two: that is "Finished early?", item 1.

### Step 5. Write three questions for the owner (about 4 minutes)

Why: the code says what happens. It doesn't say why, or whether anybody still wants it.

Write one question on each line, under the last heading of `rules.md`. Start each line with `-`. A good question names a line or a case.

### Step 6. Run the check (about 2 minutes)

In a terminal:

```sh
node check.mjs
```

You should see `Done: your rule list is full. Now somebody who knows the routine should read it.` After `Not yet:`, each line says what is missing. Then exchange lists with another pair, and read one of their rules against its lines.

### If you are stuck

- **The check says that a line isn't there**: the routine has 140 lines. You may have written the number from columns 1 to 6. Take the number beside the text.
- **The check doesn't know a case**: case numbers have six digits and start with `5001`.
- **You can't find seven rules**: read the values in lines 29 to 39. Ask of each one: what is it for?
- **You find only one wrong point**: take the points one by one. If this point is true, what must stand in the lines, and what must a case show?
- **The Run button (▶) says that a file is missing**: it runs from another folder. Type `node check.mjs` in a terminal in the exercise folder.
- **A supplied file is missing or changed**: type `git restore` and its name, such as `git restore CDPLN100.cbl`. The file comes back without your changes.
- **You want to start again.** In the exercise folder, type `python3 ../../../reset.py week-05/day-03/exercise-02-the-rules-in-an-old-routine`. It empties your list.

### Finished early?

1. A wrong sentence is easier to see than a missing one. What does the routine do that the explanation doesn't say at all? Find one thing, with its line.
2. Write the question that you would have asked the assistant. It should make a wrong answer easy to find.
3. Choose one of your rules. Which two cases, one on each side of a limit, would prove it in Java?

### Afterwards, together

1. Compare one rule of yours with another pair's. Where do the words differ, and which case decides?
2. The explanation had eight smooth sentences. What made you doubt one of them?
3. Which of your questions could change the Java? Who would you ask?
