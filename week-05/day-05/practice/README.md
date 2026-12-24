# Week 5, day 5: lines for the "Your turn" slides

You type these with your trainer. In VS Code, open the folder `week-05/day-05` with **File** > **Open Folder**, and open a new terminal.

- During the first talk: [a green run that is wrong](#a-green-run-that-is-wrong), then [six things an assistant did](#six-things-an-assistant-did)
- After the exercise and the break: [explain-your-code.md](explain-your-code.md). The exercise has its own folder, so open `week-05/day-05` again

The payment plan is the one from yesterday. The routine and its rule are made up.

## A green run that is wrong

Suppose an assistant was asked to tidy one method of yesterday's Java, `months`. We wrote this version ourselves, as an assistant might write it. Run the tests:

```sh
cd practice/plans
./mvnw test
```

You should see `Tests run: 32, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

1. Open `practice/plans/src/main/java/casedesk/plans/PaymentPlanRule.java`, and look at the method `months`, from line 40.
2. Open `practice/CDPLN100.cbl`, lines 82 to 99. Compare the two, line by line. Where do they differ?
3. The old routine was run for one more case. Open `practice/plans/samples/a-trusted.csv` and add this line at the end, below case 500126:

```text
500127,07,12000.00,24,00,24,150.00,506.25,506.25
```

4. Save, and run `./mvnw test` again.

You should see this line, and `Tests run: 33, Failures: 1`:

```text
PaymentPlanRuleTests.givesWhatTheRoutineGives:35 expected: <24> but was: <36>
```

5. Put the method right. The routine says: 36 months at most. The Java says: always 36. Replace lines 41 to 45 with these two:

```java
        int most = balance.compareTo(LARGE_BALANCE) > 0 ? 36 : 24;
        int months = Math.min(monthsAsked == 0 ? 12 : monthsAsked, most);
```

6. Save, and run the tests once more.

You should see `Tests run: 33, Failures: 0`.

## Six things an assistant did

Each of these is a change that an assistant might make to the payment plan. Take them one at a time. Open `practice/plans/samples/a-trusted.csv` and `practice/CDPLN100.cbl`. Use yesterday's 26 cases, 500101 to 500126. For each of the six, answer on paper:

- Does one of the cases show the mistake? Which one?
- If none does, who or what can tell you?

| | What the assistant did | Lines of the routine |
|---|---|---|
| 1 | It rounded the charge to the nearest cent. | 104 |
| 2 | It joined a small last payment to the payment before it. | 109, and 136 to 138 |
| 3 | It gave office 14 twelve months, "so that all offices follow the same rule". | 94 to 97 |
| 4 | It gave every balance over 10,000.00 a plan of 36 months. | 88 to 93 |
| 5 | It kept office 14's 11 months, and wrote above them: "This office closes in December." | 94 to 97 |
| 6 | It left winter relief out, and didn't say so. | 126 to 130 |

Work on your own for three minutes, then compare with your neighbor.

## If you are stuck

- **`Tests run: 32` after you added the line**: the file is not saved, or the line stands in another file.
- **More than one test fails**: the new line may have joined the line above it. Case 500126 and case 500127 each need a line of their own.
- **`./mvnw: No such file or directory`**: the terminal is not in `practice/plans`. From `week-05/day-05`, type `cd practice/plans`.
- **You want to start again.** From `practice/plans`, run `python3 ../../../../reset.py week-05/day-05/practice`.
- **This folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-05/day-05/practice` there.
