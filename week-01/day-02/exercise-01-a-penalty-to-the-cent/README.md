# Exercise 1: A penalty to the cent, in a class

**Goal:** After this exercise, you can hold a return's data and its penalty rule in a class, with money in BigDecimal rounded where the rule says.

**Scenario:** An old program works out the late penalty of invented tax returns with `double` and `int`, and some of its answers are wrong. You predict which. Then you write a class whose objects own their data and give the rule's penalty to the cent.

**Where you work:** the folder `week-01/day-02/exercise-01-a-penalty-to-the-cent` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**), which then opens in the exercise folder. AI tools: none.

**Errors are part of the work:** you will see compiler errors and `Not yet` lines from the check. Each one says what to fix next; reading them is the skill this exercise practises.

**Start from:** the files in this folder, as supplied. In the terminal, `java Check.java` prints `Not yet: 8 left.` To get the files again, run this in the terminal in the exercise folder: `python3 ../../../reset.py exercise-01-a-penalty-to-the-cent`. `python3` runs a Python script, and `reset.py` is the course's script that puts this folder back as supplied. It removes your changes here.

**What you have:**

- `src/main/java/PenaltyByDouble.java`: the old program. It holds the five cases below as lines of text and prints a penalty for each. Do not change it.
- `src/main/java/TaxReturn.java`: an empty class with its imports, for you to fill.
- `prediction.txt`: two lines for step 1.
- `Check.java` (the check), `pom.xml` and `mvnw` (the Maven project). You need not read them.
- Today's reading, from "Compare text with equals" to "Write methods that take and return values": its sketches show each part you write.

The course made up every name, line and amount.

**What you need to know first:**

- The penalty rule: "the penalty is 2 percent of the amount owed for each full 30 days the payment is late, worked out on the whole amount and rounded once, at the end, to the cent by the half-even rule; a refund carries no penalty, and the days late are zero or more."
- Integer division: "Integer division rounds toward `0`." So 29 / 30 is 0 and 75 / 30 is 2. In COBOL terms, it is a COMPUTE into a field with no decimal places and no ROUNDED: the fraction is dropped.
- `BigDecimal` is Java's exact decimal number. Build each amount from text: `new BigDecimal("0.02")`. In COBOL terms, it does the job of a `PIC S9(7)V99` field: exact cents, never a binary fraction.
- Half-even takes a tie, a value exactly halfway between two cents, to the neighbor whose last digit is even: 24.6850 becomes 24.68. In COBOL terms, COMPUTE ROUNDED takes a tie up (half-up), so it would give 24.69; here the rule names half-even, and the code names it too.
- Compare amounts with `compareTo`, not `equals`: for `equals`, "2.0 is not equal to 2.00". `a.compareTo(b) > 0` means `a` is more than `b`; `== 0` means equal. In COBOL terms, it is `IF A > B` on two numeric fields, which compares the values whatever their decimal places.
- `java Check.java` compiles and runs one Java source file in one command, with no `javac` step. `java src/main/java/PenaltyByDouble.java` in step 1 works the same way. A project of several files is still compiled first, as on Monday.
- A switch expression is a `switch` that gives back a value. In COBOL terms, it does the job of EVALUATE, and its `default` is WHEN OTHER.
- An instance field is a variable each object has its own copy of. In COBOL terms, a class is like a copybook layout, and each object is one record made from it, with its own copy of every field.
- `==` compares references, and `equals` compares content. In COBOL terms, `IF CODE-A = CODE-B` on two PIC X fields compares the characters, which is what `equals` does; procedural COBOL has no object references, so it has nothing like `==`.
- The old program uses `split`, `Double.parseDouble`, `Integer.parseInt` and `Math.round`, which the reading does not teach. A comment in the file says what each does.

**Done when:** `java Check.java` prints `Done:`.

The check reads `prediction.txt` and calls your methods on the five cases below and on six returns you are not shown.

The five cases. Each return's tax is already computed.

| Case | Return | Status | Tax | Payments | Days late | Penalty by the rule |
|---|---|---|---|---|---|---|
| 1 | SYN-0043 | J | 1900.00 | 2150.00 | 45 | 0.00 (a refund of 250.00) |
| 2 | SYN-0042 | S | 6584.25 | 5350.00 | 29 | 0.00 |
| 3 | SYN-0042 | S | 6584.25 | 5350.00 | 30 | 24.68 |
| 4 | SYN-0042 | S | 6584.25 | 5350.00 | 45 | 24.68 |
| 5 | SYN-0042 | S | 6584.25 | 5350.00 | 75 | 49.37 |

### Before step 1.

In the **Terminal**, run the check:

```sh
java Check.java
```

The first run downloads Maven, which can take a minute. You should see `Not yet: 8 left.` and one line for each thing left.

### Step 1. Predict, then run the old program

**Why:** You find where `double` and `int` part from the rule, before you write a class that must not.

Read `main` in **File:** `src/main/java/PenaltyByDouble.java` beside the rule. Do not run it yet. In **File:** `prediction.txt`, write after `predicted:` the case numbers you expect it to get wrong, or `none`.

Then run it in the **Terminal**:

```sh
java src/main/java/PenaltyByDouble.java
```

You should see five lines, one for each case, from `Case 1` to `Case 5`, each ending with a penalty. Compare each line's penalty with the table's "Penalty by the rule" for that case. A case is wrong when the two amounts differ (`0.0` and `0.00` are the same). Write after `wrong:` the cases it did get wrong. Leave your `predicted:` line as you wrote it: a wrong prediction is fine. Then `java Check.java` prints `Not yet: 6 left.`

### Step 2. Give each return its own data

**Why:** Each return owns its income lines, so a line added to one never shows in another. The check makes two returns and adds lines to one.

In **File:** `src/main/java/TaxReturn.java`, write these fields and methods. The check makes each return with `new TaxReturn()`, as the reading does, then fills `statusCode`, `tax` and `payments` itself. It needs only the names and types in the table; plain, `public` or `private` all work, because the check is allowed past `private` to fill and call them, as a test tool can be.

| Field or method | What it holds or does | Why |
|---|---|---|
| fields for the income lines | this return's lines alone | your choice: the reading's array of 20 with a count, or a running total |
| `String statusCode` | the filing-status code: `S`, `J` or `H` | the check fills it |
| `BigDecimal tax`, `BigDecimal payments` | the tax and the payments total | the check fills them |
| `void addIncomeLine(BigDecimal amount)` | adds the amount to this return's lines | the return named before the dot gets the line |
| `BigDecimal getIncomeTotal()` | the sum of the lines; 0 with no lines | in an array, a slot with no line is `null` |

A method that gives back one value of its object is named `get` plus what it gives: `getIncomeTotal()`. That is Java's usual naming, and later tools in the course look for it.

<details><summary>Stuck? One way to write the fields and methods</summary>

This is the array choice, as the reading has it:

```java
    BigDecimal[] incomeLines = new BigDecimal[20];
    int lineCount = 0;
    String statusCode;
    BigDecimal tax;
    BigDecimal payments;

    void addIncomeLine(BigDecimal amount) {
        incomeLines[lineCount] = amount;
        lineCount++;
    }

    BigDecimal getIncomeTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < lineCount; i++) {
            total = total.add(incomeLines[i]);
        }
        return total;
    }
```

For a running total instead, keep one `BigDecimal` field that starts at `BigDecimal.ZERO`, add each amount to it in `addIncomeLine`, and return it from `getIncomeTotal()`.

</details>

In **File:** `prediction.txt`, after `fields:`, write which you chose, `array` or `running total`, and one reason. Any reason is accepted; the debrief compares them.

You should see `Not yet: 4 left.` after `java Check.java`.

### Step 3. Compare the status code as text

**Why:** The code arrives as text, as from a line of a file. Two texts with the same characters can be two objects, and "a test written with literals passes, and the fault waits for text read from a file" ("Compare text with equals"). A literal is text written in quotes in the code, such as `"J"`; Java keeps one object for equal literals, so `==` on two of them gives `true` by chance. Text read from a file is a new object each time, so there `==` gives `false`. The check makes every code it gives your class as new text, as a file does, so only a comparison of the characters passes.

In **File:** `src/main/java/TaxReturn.java`, add `boolean hasStatus(String code)`: `true` when this return's `statusCode` holds the same characters as `code`, otherwise `false`. `statusCode.equals(code)` and `code.equals(statusCode)` both pass: the check always fills `statusCode` and never passes `null`, so neither side is ever `null`.

| Part | What to write | Why |
|---|---|---|
| the comparison | `equals`, not `==` | "`==` compares references: do two variables point at the same object? `equals` compares content: do two objects hold the same characters?" ("Compare text with equals") |

You should see `Not yet: 3 left.` after `java Check.java`.

### Step 4. Look up the deduction with a switch expression

**Why:** You choose a value by a code that arrives as text, as from a file. A real return takes the deduction from the income before the tax is worked out. These returns arrive with their tax worked out, so nothing in your class reads `deduction()` yet: the check calls it alone.

In **File:** `src/main/java/TaxReturn.java`, add `BigDecimal deduction()`, a switch expression on `statusCode`: 10000.00 for `S`, 20000.00 for `J`, 15000.00 for `H`. For any other code it refuses, with this last case, as the reading's sketch has it:

```java
        default -> throw new IllegalArgumentException("unknown filing status: " + statusCode);
```

A caller that asks for code `X` then stops with `IllegalArgumentException: unknown filing status: X`, and gets no amount.

<details><summary>Stuck? One way to write it</summary>

```java
    BigDecimal deduction() {
        return switch (statusCode) {
            case "S" -> new BigDecimal("10000.00");
            case "J" -> new BigDecimal("20000.00");
            case "H" -> new BigDecimal("15000.00");
            default -> throw new IllegalArgumentException("unknown filing status: " + statusCode);
        };
    }
```

The `return` gives back the value the switch chooses. A switch on a `String` compares with `equals`, so the codes the check makes from text match.

</details>

You should see `Not yet: 2 left.` after `java Check.java`.

### Step 5. Work out the amount owed and the refund

**Why:** The penalty is worked on the amount owed, and a refund carries none. Neither amount is ever negative.

In **File:** `src/main/java/TaxReturn.java`, add:

| Method | What it gives |
|---|---|
| `BigDecimal amountOwed()` | the tax less the payments when that is more than zero; otherwise 0.00 |
| `BigDecimal refund()` | the payments less the tax when that is more than zero; otherwise 0.00 |

Use `compareTo` for "more than zero".

<details><summary>Stuck? One way to write amountOwed</summary>

```java
    BigDecimal amountOwed() {
        BigDecimal difference = tax.subtract(payments);
        if (difference.compareTo(BigDecimal.ZERO) > 0) {
            return difference;
        }
        return new BigDecimal("0.00");
    }
```

`refund()` is the same with the subtraction the other way round: `payments.subtract(tax)`.

</details>

You should see `Not yet: 1 left.` after `java Check.java`.

### Step 6. Work out the penalty in BigDecimal

**Why:** The rule states where to round: "Round each period's charge on its own and you get 24.68 plus 24.68, which is 49.36".

In **File:** `src/main/java/TaxReturn.java`, add `BigDecimal penalty(int daysLate)`:

| Part | What to write | Why |
|---|---|---|
| the full periods | the days late divided by 30, as an `int` | "Here integer division is what the penalty rule wants: full periods." ("Predict what Java's number types do") |
| the periods as a `BigDecimal` | this line, with your name for the `int`: `BigDecimal periodCount = BigDecimal.valueOf(periods);` | a `BigDecimal` multiplies only by a `BigDecimal` |
| the charge | the amount owed, times 0.02, times the periods, all in `BigDecimal` | "money never goes in `double`" (same section) |
| the rounding | once, on the whole charge, to 2 places, with `RoundingMode.HALF_EVEN` | "Ours names half-even, and the code names it in the call" ("Hold money in BigDecimal") |
| a refund | the amount owed is 0.00, so the penalty is 0.00 | "a refund carries no penalty" |

<details><summary>Stuck? The parts in order, without the code</summary>

1. `int periods = daysLate / 30;` gives the full periods: 0 at 29 days, 1 at 45, 2 at 75.
2. Turn `periods` into a `BigDecimal` with the line in the table.
3. Start from `amountOwed()`, not from the tax: for a refund it is 0.00, so the penalty comes out 0.00 with no `if`.
4. Multiply it by `new BigDecimal("0.02")`, then by the periods. Do not round yet.
5. Round the result once: `.setScale(2, RoundingMode.HALF_EVEN)`. The file already imports `RoundingMode`.

At 75 days, 1234.25 times 0.02 times 2 is 49.3700, which rounds to 49.37. If you see 49.36, your code rounds each period on its own.

</details>

<details><summary>Stuck? One way to write it</summary>

```java
    BigDecimal penalty(int daysLate) {
        int periods = daysLate / 30;
        BigDecimal periodCount = BigDecimal.valueOf(periods);
        BigDecimal charge = amountOwed().multiply(new BigDecimal("0.02")).multiply(periodCount);
        return charge.setScale(2, RoundingMode.HALF_EVEN);
    }
```

</details>

The check never passes negative days late (the rule says "zero or more"), so `penalty` need not refuse them. Then run `java Check.java` in the **Terminal**. You should see a line that starts `Done:`.

### Finished early?

Pick any. Nothing here is checked.

1. For each case the old program got wrong, name the line of `PenaltyByDouble.java` that causes it, and say why.
2. Work the penalty at 75 days rounding each period, then rounding once. Find a number of days late where the two differ more.
3. Research: Java's `RoundingMode` has eight modes. Which suits a rule that must never overcharge, and why?
4. Research: look up method overloading. Add `addIncomeLine(String amount)`, so a line can come from text as well as from a `BigDecimal`.

### Afterwards, together

1. The rule names its rounding mode and also the point where it rounds. Why is the mode alone not enough?
2. Your `amountOwed()` gives 0.00 for a refund. When would a caller need the negative difference, and which method should give it?
3. Two returns made from your class kept their own lines. Which data in a program you maintain would you give its own objects first, and why?

## Answer

`../answers/exercise-01-a-penalty-to-the-cent/`: the finished files, `commands.sh` and `decisions.md`.
