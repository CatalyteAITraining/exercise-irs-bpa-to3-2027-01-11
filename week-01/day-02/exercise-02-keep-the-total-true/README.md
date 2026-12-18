# Exercise 2: Keep the total true, then split

**Goal:** After this exercise, you can protect a return's total with private fields and move its balance rules into classes that give the same report.

**Scenario:** A team keeps a return's report in one long Java method. Its stored total has gone stale, and the penalty rule will change, so each rule must be testable alone. The course made up every name and amount here.

**Where you work:** the folder `week-01/day-02/exercise-02-keep-the-total-true` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**), which then opens in the exercise folder. AI tools: none.

**Errors are part of the work:** step 2 sets off compiler errors on purpose, and the check prints `Not yet` lines until you finish. Each one says what to fix next; reading them is the skill this exercise practises.

**Start from:** the supplied project: `java Check.java` prints `Not yet: 10 left.` To get the files again, run this in the terminal in the exercise folder: `python3 ../../../reset.py exercise-02-keep-the-total-true`. `python3` runs a Python script, and `reset.py` is the course's script that puts this folder back as supplied. It removes your changes here. To put back one file only, `git restore <file>` puts that file back as it was supplied.

**What you have:**

- In `src/main/java`: `TaxReturn` (lines and a stored total), `SampleReturns` (makes `SYN-0042` and `SYN-0043`), `ReturnReport` (a 60-line `report` that works out every amount and returns the text) and `Main` (prints both).
- `src/test/java/ReturnReportTest.java`: one passing JUnit 5 test of the refund case. This project uses no package, so the test and the classes sit in the same unnamed package.
- `numbers.txt` and `placement.txt`, which you fill in, and `Check.java`, the check.
- The day's reading: "Keep fields private so the total stays true", "Split a long routine into collaborating classes", "Pin one behavior with a unit test", "Write a JUnit 5 test class" and "Lay out each test as arrange, act, assert".

**What you need to know first:**

- A private field is used only by its own class: "Use `private` unless you have a good reason not to." In COBOL terms, any paragraph can change a WORKING-STORAGE field; a private field can be changed only by its own class's methods.
- The invariant here: the stored total always equals the sum of the lines. In COBOL terms, it is a control total that must always match its detail records.
- To split, "give each rule to the class whose data it uses". In COBOL terms, it is like moving a paragraph out of a long program into a called subprogram that gets its data through CALL ... USING, so it can be tested on its own.
- The penalty rule: "the penalty is 2 percent of the amount owed for each full 30 days the payment is late, worked out on the whole amount and rounded once, at the end, to the cent by the half-even rule; a refund carries no penalty, and the days late are zero or more."
- "The test for zero is `balance.compareTo(BigDecimal.ZERO) == 0`." `a.max(b)` gives the larger amount; `a.negate()` gives `a` with its sign changed. In COBOL terms, `compareTo` is `IF BALANCE = ZERO` on a numeric field: it compares the value, whatever the decimal places.
- `java Check.java` compiles and runs one Java source file in one command.
- `./mvnw -q compile` builds the project (`-q`: print only errors). `java -cp target/classes Main` runs `Main` from `target/classes`, where Maven puts built classes.
- A compiler error such as `[ERROR] src/main/java/Main.java:[9,61] ...` names the file, then the line (9) and the column (61).
- A constructor refuses a value by throwing: `throw new IllegalArgumentException("filer id is required");` stops it, and no object reaches the caller ("Refuse an invalid object in the constructor"). In COBOL terms, it is an edit check that rejects a bad record before it is written, so no later step sees it.
- `./mvnw test` prints `Tests run: N, Failures: F, ...`: how many tests ran and failed. In COBOL terms, a test is like one record of a test deck with its expected result, but it calls one method alone instead of running the whole program.
- A test method is marked `@Test`, and `assertEquals(expected, actual)` fails the test when the two differ: "expected first, actual second." For an amount, compare with `compareTo`, as in `assertEquals(0, due.compareTo(BigDecimal.ZERO), "amount owed " + due)`: "`0.00` is not `equals` to `0`" ("Lay out each test as arrange, act, assert").

**Done when:** `java Check.java` prints a line that starts `Done:`.

The check runs your code on ten returns (eight not shown here) and runs `./mvnw test`, with the given test and one of your own. It calls only these, so keep their names and parameters:

| Class | Method |
|---|---|
| `TaxReturn` | `public TaxReturn(String filerId, String filingStatus)` |
| `TaxReturn` | `public void addIncomeLine(BigDecimal amount)` |
| `TaxReturn` | `public BigDecimal getIncomeTotal()` |
| `SampleReturns` | `public static TaxReturn syn0042()` |
| `ReturnReport` | `public static String report(TaxReturn taxReturn, BigDecimal tax, BigDecimal[] payments, int daysLate)` |

Apart from step 3's refusals, the check gives only valid input: a non-blank filer id; status `S`, `J` or `H`; one income line or more, none negative; two-place amounts; any number of payments; days late zero or more.

### Before step 1.

Terminal:

```sh
java Check.java
```

The first run downloads Maven (about a minute). You should see `Not yet: 10 left.` and one line for each thing left, such as `- placement.txt, "balance": type Class.method after the colon (step 5).`

### Step 1. See the stale total

Why: you see the fault before you fix it.

Terminal:

```sh
./mvnw -q compile
java -cp target/classes Main
```

1. The first command builds the project.
2. The second command runs `Main`.

File: `numbers.txt`. After each colon, write:

- the stored total of `SYN-0042`, from the first line printed;
- the income total in its report, from the line `Income total`;
- the line the stored total leaves out: `wages` or `interest`.

Run `java Check.java` again.

You should see two different totals for `SYN-0042`, and no `numbers.txt` line in the check's list.

### Step 2. Make the fields private

Why: with private fields, only `TaxReturn` can change the lines and the total, so it can keep them equal.

File: `src/main/java/TaxReturn.java`. Mark each field `private`.

Terminal:

```sh
./mvnw -q compile
```

Each `[ERROR]` line is a place outside `TaxReturn` that uses a field that "has private access". Change each place:

| Where the compiler stops | What to write | Why |
|---|---|---|
| A place that reads `filerId`, `filingStatus` or `incomeTotal` | A call to its get method: `getFilerId()`, `getFilingStatus()` or `getIncomeTotal()` | "access only through operations with well-defined contracts" |
| A place that writes an income line into the array | A call that changes the line and the total together | "The return's total must always equal the sum of its lines" |
| A place that adds up the lines itself | The stored total, which is now true | One class keeps the total |

<details><summary>Stuck? The line written straight into the array</summary>

`SampleReturns.syn0042()` writes the interest line into the array and moves `lineCount` on, so the total never hears of it. Replace those two lines with the one method that changes the line and the total together:

```java
        taxReturn.addIncomeLine(new BigDecimal("318.75"));
```

In `report`, the loop that adds up the lines becomes one call: `BigDecimal income = taxReturn.getIncomeTotal();`

</details>

You should see no output from `./mvnw -q compile`. Then `java -cp target/classes Main` prints a stored total for `SYN-0042` equal to the income total in its report.

### Step 3. Refuse an invalid return

Why: a return with no filer or an unknown status should never exist. "If it can't be made, no later method has to check for it" ("Refuse an invalid object in the constructor").

File: `src/main/java/TaxReturn.java`. In the constructor, before it sets any field:

| Check | What to write | Why |
|---|---|---|
| The filer id | `throw new IllegalArgumentException("filer id is required")` when it is `null` or blank (`isBlank()`) | Check `null` first: `\|\|` reads its right side only when the left is false, so `isBlank` is never called on `null` |
| The filing status | `throw new IllegalArgumentException("unknown filing status: " + filingStatus)` when it is `null` or not `S`, `J` or `H` | Compare with `equals`, as this morning's text comparison showed |

<details><summary>Stuck? One way to write the two checks</summary>

```java
    public TaxReturn(String filerId, String filingStatus) {
        if (filerId == null || filerId.isBlank()) {
            throw new IllegalArgumentException("filer id is required");
        }
        if (filingStatus == null
                || !(filingStatus.equals("S") || filingStatus.equals("J") || filingStatus.equals("H"))) {
            throw new IllegalArgumentException("unknown filing status: " + filingStatus);
        }
        this.filerId = filerId;
        this.filingStatus = filingStatus;
    }
```

</details>

Then, in `src/main/java/Main.java`, add a line that makes a return with the status `X`, and run `Main`. Terminal:

```sh
./mvnw -q compile
java -cp target/classes Main
```

You should see `Main` stop with `IllegalArgumentException: unknown filing status: X`. Take the line out again, then run `java Check.java`: no line about the constructor is left.

### Step 4. Move the three rules out of report

Why: in a class of its own, a test can call a rule alone, without everything else `report` does.

File: `src/main/java/ReturnReport.java`, and new files in `src/main/java`, one class each, named for the class.

Move the three rules below out of `report` into classes you choose. You decide how many classes, their names, and whether each method is `static` or called on an object. The reading's `BalanceCalculator` is one possible split, not the required one, and it does not fit as printed: this project has no `Payments` class, and `report` gets the payments as a `BigDecimal[]`. You decide how the payments reach the balance rule.

| Rule | What it returns | Why |
|---|---|---|
| Balance | The amount owed, zero or more, from the signed difference, tax minus payments | "so that nobody passes a negative amount to `penalty`" |
| Refund | The refund, zero or more | For `SYN-0043`, "`refund` gives 250.00" |
| Penalty | The penalty, by the rule under **What you need to know first** | "rounded once, at the end" |

The moved rules return amounts. `report` keeps every label and line of text, the `Outcome:` line and the deduction among them. The check compares the text for you in step 7.

<details><summary>Stuck? Where to start</summary>

1. Start with the penalty. It needs two values, the amount owed and the days late. Make a class with one method that takes them and returns the penalty. A `static` method is the simplest: `report` calls it on the class, with no `new`.
2. In `report`, replace the penalty's own lines with a call to your method. Keep the check on `daysLate` and the line `int periods = daysLate / 30;`, because `report` still prints `Full periods late`.
3. Run `./mvnw test`. Then move the balance and the refund the same way. Each needs the tax and the payments total, and `report` already adds the payments up into `paid`, so the simplest way in is to pass that total.
4. `report` keeps the `Outcome:` line, so it can keep its own `difference` to choose the outcome.

</details>

<details><summary>Stuck? One way to move the penalty</summary>

A new file, `src/main/java/LatePenalty.java`:

```java
import java.math.BigDecimal;
import java.math.RoundingMode;

/** The late penalty rule. */
public class LatePenalty {

    public static BigDecimal of(BigDecimal owed, int daysLate) {
        int periods = daysLate / 30;
        return owed.multiply(new BigDecimal("0.02"))
            .multiply(BigDecimal.valueOf(periods))
            .setScale(2, RoundingMode.HALF_EVEN);
    }
}
```

In `report`, the penalty's three lines become one:

```java
        BigDecimal penalty = LatePenalty.of(owed, daysLate);
```

</details>

<details><summary>Stuck? One way to move the balance and the refund</summary>

A new file, `src/main/java/Balance.java`:

```java
import java.math.BigDecimal;

/** The balance rules: what is owed and what is refunded, each zero or more. */
public class Balance {

    public static BigDecimal owed(BigDecimal tax, BigDecimal paid) {
        return tax.subtract(paid).max(BigDecimal.ZERO);
    }

    public static BigDecimal refund(BigDecimal tax, BigDecimal paid) {
        return tax.subtract(paid).negate().max(BigDecimal.ZERO);
    }
}
```

In `report`, after `paid` is added up:

```java
        BigDecimal owed = Balance.owed(tax, paid);
        BigDecimal refund = Balance.refund(tax, paid);
```

The `if` on `difference` then sets only `outcome`.

</details>

After each move, run the tests. Terminal:

```sh
./mvnw test
```

You should see `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

### Step 5. Name where each rule went

Why: the check finds your classes by these names, and the room compares splits afterwards.

File: `placement.txt`. After the first three colons, write `Class.method` for each rule. Any parameters and return type are fine: the check looks only for that method name in that class.

On the `why:` line, write one sentence on why you put the penalty rule in the class you chose. Any reason is accepted.

Run `java Check.java`.

You should see no line about `placement.txt` in the check's list.

### Step 6. Write and run a test of your own

Why: the given test pins only the refund case, where the penalty is 0.00. A test of the penalty rule on an amount owed proves the method you moved, alone, and fails the build if a later change breaks it.

File: a new test class in `src/test/java`, such as `PenaltyTest.java`, in a file named for the class, like the given `ReturnReportTest.java`.

Write one test method of your own, marked `@Test`, in three parts:

| Part | What it holds | Why |
|---|---|---|
| Arrange | What your penalty method takes, for an amount owed of 1234.25 (`SYN-0042`) and 45 days late. If the method is called on an object (not `static`), first make that object with `new`, as the reading's sketch makes `new BalanceCalculator()` | "the penalty is 24.68 at 45 days late" ("Pin one behavior with a unit test") |
| Act | A call to the method `placement.txt` names for the penalty | The check looks in your test class for that method's name followed by `(`, so a call on an object (`calculator.penalty(...)`) and a call on the class (`Penalties.lateCharge(...)`) both count |
| Assert | The penalty is 24.68, compared with `compareTo`: in the reading's line `assertEquals(0, due.compareTo(BigDecimal.ZERO), "amount owed " + due)`, put your penalty in place of `due` and `new BigDecimal("24.68")` in place of `BigDecimal.ZERO` | `assertEquals` compares with `equals`, which also compares the number of places: "`0.00` is not `equals` to `0`" ("Lay out each test as arrange, act, assert") |

Name the method for the rule and the case: "Make sure test names contain both the scenario being tested and the expected outcome" ("Lay out each test as arrange, act, assert").

<details><summary>Stuck? One way to write it</summary>

For a static `LatePenalty.of`, in `src/test/java/LatePenaltyTest.java`. Put your own class and method in place of `LatePenalty.of`:

```java
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class LatePenaltyTest {

    @Test
    void penaltyIsOnePeriod_at45DaysLate() {
        // arrange
        BigDecimal owed = new BigDecimal("1234.25");

        // act
        BigDecimal penalty = LatePenalty.of(owed, 45);

        // assert
        assertEquals(0, penalty.compareTo(new BigDecimal("24.68")), "penalty " + penalty);
    }
}
```

</details>

Terminal:

```sh
./mvnw test
```

You should see `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`: the given test and yours.

### Step 7. Run the check

Why: it tests your report on returns you did not see.

Terminal:

```sh
java Check.java
```

You should see a line that starts `Done:`.

### Finished early?

Pick any. Nothing here is checked, and none of it changes what `java Check.java` looks at.

1. Write two more tests of your own: the penalty on 1234.25 owed at 29 days late is 0.00, and at exactly 30 days late it is 24.68. Name each for the rule and the case, then run `./mvnw test`.
2. Research: look up JUnit's `assertThrows`. Write a test that a `TaxReturn` with status `X` is refused.
3. Research: look up the `final` keyword on a field. Make `filerId` final. What does `javac` say if code changes it?
4. Suppose the penalty rate depended on the filing status. Which of your classes would change? Write down why.

### Afterwards, together

1. Why did you give one of the rules to the class you chose, and what change to the rule would make you move it?
2. Why could a split pass ten returns and still be wrong?
3. Which long routine in your own work would you split first, and why that one?
4. Look at two splits side by side: one works out the balance each time its method is called, and one works it out once, when its object is made. If another payment arrived after that object was made, which split would count it?
