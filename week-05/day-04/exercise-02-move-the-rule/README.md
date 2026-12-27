# Exercise 2: Move the rule

**Goal:** After this exercise, you can move a COBOL rule into Java one paragraph at a time, and show with tests that nothing changed.

**Scenario:** The tests are ready, so the payment plan rule can move. The assistant's Java is there too, and you know that it is wrong somewhere. You write the rule so that it does what the routine does, odd results too. The case desk, its routine and its rule are made up.

**Where you work:** the folder `week-05/day-04/exercise-02-move-the-rule` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. AI tools: a saved answer is supplied, in `assistant/`. You may use an approved assistant for one paragraph at a time. You answer for each line that you keep.

**Start from:** the supplied project. You need nothing of your own. The tests are supplied. Another set for the same rule works too, if you copy its `PaymentPlanRuleTests.java` over this one. In a new terminal, type:

```sh
cd plans
./mvnw test
```

You should see `Tests run: 32, Failures: 0, Errors: 32` and `The rule is not written yet`.

**What you have:**

- `CDPLN100.cbl` and `CDPLNREC.cpy`: the routine and its copybook.
- `plans/`: the Java project with this morning's tests. You change one file there, `src/main/java/casedesk/plans/PaymentPlanRule.java`. The tests stay as they are.
- `assistant/`: the assistant's answer and its Java.
- `where-wrong.md`: a form that you fill in.
- `check.mjs`: the check. It tests copies, so your files stay as they are.

**What you need to know first:**

- What you have not moved yet gives a zero with two decimals: `new BigDecimal("0.00")`. `BigDecimal.ZERO` has none, and the tests notice.
- The file test compares in the order of the paragraphs, and it stops at the first difference. So its line number tells you where you are: 34 is the status, 35 the months, 36 the charge, 37 the payment, 38 the last payment. In your own tests, the numbers may be others.
- `BigDecimal.valueOf(n)` makes a `BigDecimal` out of a whole number, such as the months. `divide` and `multiply` take only a `BigDecimal`.
- `a.subtract(b)` takes one amount from another, and `a.multiply(b)` multiplies them.
- The assistant's Java has three things that you have not typed: `Math.min(a, b)` gives the smaller number. `a.divideAndRemainder(b)` gives an array: `[0]` is how many times `b` goes in, and `[1]` is what is left. `1L` is the number 1 as a `long`. And `a ? b : c` is from week 4's screens: if `a`, then `b`, or else `c`.
- A comment in the routine is not the routine. The code decides.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It asks for four things. All tests pass, and they are still the tests that found the assistant's mistakes. The rule is also right for cases that are not in the samples. `where-wrong.md` has at least one full row, with the line of the routine. And it says what you kept from the assistant, and how you checked it.

### Step 1. Choose the order (about 6 minutes)

Why: a small step keeps a mistake close to its cause.

File: `CDPLN100.cbl`. Read `0000-MAIN`. Which paragraphs does it perform, and in which order? Which one is never performed?

You should see five numbered paragraphs that it performs, `1000` to `5000`. A sixth one is never performed, so it doesn't move.

Then choose how you work: type each paragraph yourself, or take the assistant's lines for one paragraph and compare them with the routine before you keep them. Either way, one paragraph, then the tests, then the next.

**You read no COBOL?** A rule list says each paragraph in plain words. The course's list is at `week-05/day-03/answers/exercise-02-the-rules-in-an-old-routine/finished/rules.md` in the course folder. If you wrote one, use that. Take the assistant's lines for that paragraph, and check them against the list and the tests.

**Working as two?** One reads the paragraph and says what each line does. The other types the Java, and says which line of the routine it comes from. Change places after each paragraph.

**Short of time?** Start from the assistant's whole class: `cp ../assistant/PaymentPlanRule.java src/main/java/casedesk/plans/`. Then go through the steps below, and repair what the tests and the routine show. You should see `Failures: 12` at the start. Each repair makes that number smaller, until it is 0. The names of the odd tests that fail say where to look. The numbers in steps 2 to 4 are then not yours.

### Step 2. Move the balance and the months (about 15 minutes)

Why: these two paragraphs decide which cases get a plan at all.

File: `plans/src/main/java/casedesk/plans/PaymentPlanRule.java`.

1. Move `1000-CHECK-BALANCE`. Two kinds of case are finished there, so each has its own `return`. All others get a plan with zeros for now. This paragraph is given, as the example:

   ```java
   private static final BigDecimal ZERO = new BigDecimal("0.00");

   public PaymentPlan planFor(String office, BigDecimal balance, int monthsAsked) {
       // 1000-CHECK-BALANCE
       if (balance.signum() <= 0) {
           return new PaymentPlan(PlanStatus.NO_BALANCE, 0, ZERO, ZERO, ZERO);
       }
       if (balance.compareTo(new BigDecimal("50.00")) < 0) {
           return new PaymentPlan(PlanStatus.PAY_IN_FULL, 1, ZERO, balance, balance);
       }
       return new PaymentPlan(PlanStatus.PLAN_MADE, 0, ZERO, ZERO, ZERO);
   }
   ```

   Compare it with the paragraph, line by line. Then run the tests. You should see `Failures: 29`.
2. Move `2000-SET-MONTHS`, and return the months in place of the 0. Mind each limit: does it hold for the number itself, or only above it? Run the tests. You should see `Failures: 27`, and most lines of the file test now at 36. Four stay at 35 until step 4.

### Step 3. Move the charge (about 9 minutes)

Why: here is the cent that nobody may notice.

File: `PaymentPlanRule.java`. Move `3000-ADD-CHARGE`. Look at the `COMPUTE`: what does it do with a third decimal? You need the total in the next step. You should see `Failures: 26`, and most lines of the file test now at 37.

### Step 4. Move the payment (about 14 minutes)

Why: the smallest payment changes the number of months, so this paragraph goes back to an earlier result.

File: `PaymentPlanRule.java`. Move `4000-SPLIT-TOTAL`. You need `divide` with a scale and a rounding mode, and `remainder`. Models of both are in `../practice/README.md`, under "Divide, and compare with a limit". Open it with **File** > **Open File**. You should see `Failures: 25`, and every line of the file test now at 38.

### Step 5. Move the last payment (about 6 minutes)

Why: only now can a whole row be right, so the tests pass together.

File: `PaymentPlanRule.java`. Move `5000-LAST-PAYMENT`. You should see `Tests run: 32, Failures: 0, Errors: 0` and `BUILD SUCCESS`.

### Step 6. Write where the assistant was wrong (about 6 minutes)

Why: the next person who asks an assistant should know what to look for.

File: `where-wrong.md`. Compare the assistant's Java with the routine and with yours. Write one mistake: what its Java does, what the routine does with its line, such as line 67, and which test or case showed it. Below the table, say what you kept and how you checked it.

A line is the number that VS Code shows beside the text, as yesterday. You should see no empty cell in your row, and a number in its second cell.

### Step 7. Run the check (about 4 minutes)

Why: it also tries 50 cases that are not in the samples.

In the terminal:

```sh
cd ..
node check.mjs
```

You should see `Done: the rule is in Java, and it does what the routine does, odd results too.` After `Not yet:`, each line says what is missing. If it names a case that is not in the samples, follow that case through the routine by hand.

### If you are stuck

- **`expected: <0.00> but was: <0>`**: a zero without decimals. Write `new BigDecimal("0.00")`.
- **`expected: <12.50> but was: <12.51>`**, or a longer number: the charge needs `setScale` with two decimals and the right mode. Does the `COMPUTE` say `ROUNDED`?
- **`Non-terminating decimal expansion`**: `divide` got no scale and no rounding mode.
- **`incompatible types: int cannot be converted to BigDecimal`**: wrap the whole number: `BigDecimal.valueOf(months)`.
- **`cannot find symbol`**: look at the spelling of the name below it, capital letters too. If it is `RoundingMode`, the line `import java.math.RoundingMode;` at the top of the class is gone.
- **`incompatible types: BigDecimal cannot be converted to int`**: a whole number of payments needs `.intValue()` at the end.
- **Other numbers of failures than in the steps**: see whether your zeros have two decimals, and whether you return what you have moved so far. The line numbers matter more than the count.
- **Only cases with a small last payment still fail**: look at `5000-LAST-PAYMENT` again. Does its code look at the smallest payment?
- **All samples are right, and the check names another case**: take a limit that no sample touches. Work the case out on paper, paragraph by paragraph, and compare it with your Java.
- **A supplied file is missing or changed.** In this folder's terminal, type `git restore` and its path, such as `git restore plans/samples/a-trusted.csv`.
- **You want to start again.** Type `python3 ../../../reset.py week-05/day-04/exercise-02-move-the-rule`. It removes your changes.

### Finished early?

1. Look for another mistake in the assistant's Java, and give it a row too.
2. Make each paragraph a small method, and give it the name that its rule has in your rule list. Run the tests after each one. They stay green, because you change only the form.

### Afterwards, together

1. Which mistake would you have found without the tests? Which one never?
2. The assistant's Java was easy to read, and it was wrong. What do you read first the next time?
3. A result still looks wrong, and it is in the Java now. What is the next step, and whose is it?
