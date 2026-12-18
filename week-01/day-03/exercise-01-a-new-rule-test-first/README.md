# Exercise 1: A new tax rule, test first, behind TaxRule

**Goal:** After this exercise, you can write a new tax rule test first behind `TaxRule`, and apply it with two other rules through one array.

**Scenario:** A team keeps its tax rules as classes behind one interface, and a new rule arrives: a surcharge on a large balance due. The course made up every name, amount and rate here.

**Where you work:** the folder `week-01/day-03/exercise-01-a-new-rule-test-first` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project: `java Check.java` prints `Not yet: 4 left.` To get the files again, run this in the terminal in the exercise folder: `python3 ../../../reset.py week-01/day-03/exercise-01-a-new-rule-test-first`. It removes your changes here.

You'll see red tests and build errors on purpose here. Reading them is the skill.

**What you have:**

- In `src/main/java/returns`: the reading's `TaxReturn` and `TaxRule`; two rules that implement `TaxRule`, `StatusAllowance` and `LowIncomeCredit`; and `RuleReport`, whose `main` prints the report of two returns.
- `src/test/java/returns/LowIncomeCreditTest.java`: three passing tests. Copy its form.
- `Check.java`, the check.
- The day's reading: "1. Write the failing test before the code", "2. Choose test inputs from partitions and boundaries", "3. Run one test over a table of cases", "5. Write a contract as an interface" and "6. Call every rule through one type"; and day 2's "Hold money in BigDecimal" and "Lay out each test as arrange, act, assert".

**The new rule:** the large-balance surcharge applies to a return whose balance due is 5000.00 or more. Its amount is 1.5 percent of the balance due, rounded to the cent by the half-even rule. The balance due is `taxReturn.balanceDue()`.

**What you need to know first:**

- Red and green: "Red is the run where the new test fails, and green the one where it passes." A test that names a class not written yet does not compile, and "this course counts that as the first red". *In COBOL:* a parallel run compares the old job's output with the new one's after the code exists; a unit test checks one rule, in code, and here it is written before the code.
- A **partition** is a group of inputs the rule treats the same way: here, balances under 5000.00, and balances of 5000.00 or more. "A boundary value is an input at a partition's edge." Here the edge is 5000.00: 4999.99 is the last balance below it. "The 9,250.00 row catches a `>` written for `>=`". *In COBOL:* the test deck habit of one record for each kind of case, plus test records at each limit.
- An **interface**, such as `TaxRule`, lists methods that a class promises to have. A class implements the interface with `implements TaxRule`; its methods are `public` "because the interface's are". "`appliesTo` is a default method: one with a body that implementing classes get unless they override it." It returns `true`. `@Override` on a method says it replaces one from the interface; javac refuses it if there is nothing to replace. *In COBOL:* like a subprogram's `LINKAGE SECTION`, which says what a `CALL` must pass, except that javac checks it: a class missing a method won't build.
- A **constant** is a `private static final` field: one value for the whole class, set once and never changed. *In COBOL:* a `WORKING-STORAGE` item with a `VALUE` clause that nothing moves to.
- "A **parameterized test** is one JUnit method, run once for each row." `@ParameterizedTest` marks the method, and `@CsvSource` holds the rows, each a string of values split by commas, as in the reading's `FilingThresholdTest`. Each row is reported on its own. *In COBOL:* a test deck run through one program, one result for each input record.
- Compare two amounts with `compareTo`, as in `assertEquals(0, due.compareTo(BigDecimal.ZERO), "amount owed " + due)`: "`0.00` is not `equals` to `0`". *In COBOL:* an `IF` compares numeric values, so 75.00 and 75.0000 are equal; `BigDecimal`'s `equals` also compares the number of places.
- **Half-even** rounding sends a 5 in the dropped place to the even neighbor: 0.125 rounds to 0.12, and 0.135 to 0.14. It differs from Tuesday's `COMPUTE ROUNDED`, which is half-up. Round as day 2 does: `raw.setScale(2, RoundingMode.HALF_EVEN)`.
- An **enhanced `for`**, such as step 7's `for (TaxRule rule : rules) { ... }`, runs its body once for each item of the array, with `rule` holding that item. *In COBOL:* a `PERFORM VARYING` over a table, with no subscript to keep.
- `./mvnw test` builds the project and its tests, runs them, and prints `Tests run: N, Failures: F, ...`, N counting the 3 given tests and yours. `[ERROR] ...Test.java:[19,25]` names the file, then the line (19) and the column (25). *In COBOL:* like a compile-and-go job and its listing, where an error names its line number; Java adds the column.

**Done when:** `java Check.java` prints a line that starts `Done:`.

The check calls your rule on eleven balances due, most not shown here (`amountFor` only where the rule applies). It runs `./mvnw test`, which must end in `BUILD SUCCESS`, then your tests against its own versions of your class: on a right one whose amounts carry four places (75.0000), every test must pass, so compare with `compareTo`, not `equals`; on each of three wrong ones, one test must fail an assert. Keep these names and parameters:

| Class | What the check calls |
|---|---|
| `LargeBalanceSurcharge`, in `src/main/java/returns` | `public LargeBalanceSurcharge()`, with no parameters; `public boolean appliesTo(TaxReturn taxReturn)`; `public BigDecimal amountFor(TaxReturn taxReturn)` |
| `LargeBalanceSurchargeTest`, in `src/test/java/returns` | each test in it. Use only `new LargeBalanceSurcharge()`, `appliesTo` and `amountFor` of your class |
| `RuleReport` | `public static TaxRule[] rules()`; `public static String report(TaxReturn taxReturn, TaxRule[] rules)` |

Its returns owe from -90.00 to 80000.00, in two-place amounts; it gives `report` arrays of zero or three rules it makes.

**Your test list:** before step 1, write your own test list for the rule, as a comment at the top of `src/test/java/returns/LargeBalanceSurchargeTest.java`. Choose one balance from each partition (no surcharge, surcharge), each edge on its own, and the amount at the edge. Give each balance a few words on why you chose it. Then "turn exactly one item on the list into an actual, concrete, runnable test", one at a time, as the steps below do.

<details><summary>Stuck? One test list</summary>

```java
// Test list for the large-balance surcharge (5000.00 or more, 1.5 percent):
// - 0.00: inside the partition where the surcharge does not apply
// - 4999.99: the last balance below the edge
// - 5000.00: the edge itself, "5000.00 or more"
// - 5000.01: the first balance above the edge
// - at 5000.00 the surcharge is 75.00
```

</details>

### Before step 1.

Terminal:

```sh
java Check.java
```

The first run on a machine downloads Maven (about a minute). You should see `Not yet: 4 left.` and one line for each thing left, such as `- src/test/java/returns/LargeBalanceSurchargeTest.java is not there yet. Write your first test there (step 1).`

### Step 1. Write the first test, and see it not compile

Why: the test states what the rule must do before any code does it. Start from 4999.99, just below the edge.

File: `src/test/java/returns/LargeBalanceSurchargeTest.java`, a new file. Write a class `LargeBalanceSurchargeTest` with one test:

| Part | What it holds | Why |
|---|---|---|
| `package returns;` and the imports | As in `LowIncomeCreditTest.java`, with `assertFalse` | The test sits in the package of the rule it tests |
| A helper, `returnOwing(String balanceDue)` | A `TaxReturn` whose tax assessed is `balanceDue` and whose payments are `0.00`; any valid id, status code, income and dates | `balanceDue()` is `taxAssessed.subtract(paymentsMade)`, so the return owes what you pass |
| One method marked `@Test` | `assertFalse` on `new LargeBalanceSurcharge().appliesTo(returnOwing("4999.99"))` | 4999.99 is the last balance below 5000.00 |

Name the method for the rule and the case, such as `surchargeDoesNotApply_justBelow5000`.

<details><summary>Stuck? One way to write it</summary>

```java
package returns;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LargeBalanceSurchargeTest {
    private static final LocalDate DUE = LocalDate.of(2028, 4, 17);

    private static TaxReturn returnOwing(String balanceDue) {
        return new TaxReturn("SYN-3191", "J", new BigDecimal("70000.00"),
                new BigDecimal(balanceDue), new BigDecimal("0.00"), DUE, DUE);
    }

    @Test
    void surchargeDoesNotApply_justBelow5000() {
        assertFalse(new LargeBalanceSurcharge().appliesTo(returnOwing("4999.99")));
    }
}
```

</details>

Terminal:

```sh
./mvnw test
```

You should see `BUILD FAILURE`, a line ending `LargeBalanceSurchargeTest.java:[19,25] cannot find symbol` (your line number may differ), and `symbol:   class LargeBalanceSurcharge`. That is the first red: the class does not exist yet. The `[ERROR]` lines after it are Maven's advice on getting help; skip them, here and in later steps.

### Step 2. Write the smallest class that builds, and see the test fail

Why: a test that you have seen fail can catch a wrong rule. The smallest class gives the wrong answer on purpose.

File: `src/main/java/returns/LargeBalanceSurcharge.java`, a new file:

```java
package returns;

import java.math.BigDecimal;

public class LargeBalanceSurcharge implements TaxRule {
    @Override
    public BigDecimal amountFor(TaxReturn taxReturn) {
        return new BigDecimal("0.00");
    }
}
```

1. `implements TaxRule` lets code call the class through the interface.
2. `amountFor` has no body in the interface, so the class needs one to build. For now it gives 0.00.
3. With no `appliesTo`, the class gets the default, `true`.

Terminal:

```sh
./mvnw test
```

You should see `Tests run: 4, Failures: 1, Errors: 0, Skipped: 0` (the 3 given tests and yours), `BUILD FAILURE`, and a line ending `surchargeDoesNotApply_justBelow5000:19 expected: <false> but was: <true>` (your line number may differ): the default says the rule applies at 4999.99.

### Step 3. Make the test pass

Why: green with the least code. The test asks only whether the rule applies, so only `appliesTo` changes.

File: `src/main/java/returns/LargeBalanceSurcharge.java`. Add a constant at the top of the class, as `LowIncomeCredit` has `INCOME_LIMIT`, and a method marked `@Override`:

| What to write | Why |
|---|---|
| `private static final BigDecimal THRESHOLD = new BigDecimal("5000.00");`, at the top of the class | The edge, built from a `String`, as day 2 builds amounts |
| `public boolean appliesTo(TaxReturn taxReturn)` | Your class then gives the rule's answer, not the default's |
| It returns `taxReturn.balanceDue().compareTo(THRESHOLD) >= 0` | The rule applies at 5000.00 "or more", as in the reading's `return totalIncome.compareTo(THRESHOLD) >= 0;` |

Terminal:

```sh
./mvnw test
```

You should see `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

### Step 4. Test every edge as one table

Why: the rest of your `appliesTo` items are rows of one test, as the reading's `FilingThresholdTest` is. They pass at once, because step 3's `>=` already decides them. They are still worth writing: they pin the edge, so a later change to `>` fails the build. The check shows that they can fail, by putting a `>` version in your class's place.

File: `src/test/java/returns/LargeBalanceSurchargeTest.java`. Replace step 1's test with one method marked `@ParameterizedTest`, with a `@CsvSource` that holds one row for each `appliesTo` item of your list: the balance, then `true` or `false`. Keep 4999.99 as a row. The method takes `String balanceDue, boolean expected`, and asserts `assertEquals(expected, ...)` on `appliesTo(returnOwing(balanceDue))`. Import `org.junit.jupiter.params.ParameterizedTest`, `org.junit.jupiter.params.provider.CsvSource` and `assertEquals`.

<details><summary>Stuck? One way to write it</summary>

```java
    @ParameterizedTest(name = "{index}: balance due {0} -> applies {1}")
    @CsvSource({
        "0.00,    false",
        "4999.99, false",
        "5000.00, true",
        "5000.01, true"
    })
    void surchargeApplies_fromTheEdgeUp(String balanceDue, boolean expected) {
        assertEquals(expected, new LargeBalanceSurcharge().appliesTo(returnOwing(balanceDue)));
    }
```

</details>

Terminal:

```sh
./mvnw test
```

You should see `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0` with the four rows above (3 given tests and one run per row). If a row at or above 5000.00 fails, step 3 has `>`.

### Step 5. Test the amount, and see it fail

Why: the last item of your test list. The amount is still the 0.00 of step 2, so this test goes red first.

File: `src/test/java/returns/LargeBalanceSurchargeTest.java`. Add a method marked `@Test`:

| What it holds | Why |
|---|---|
| `surcharge`, what `amountFor` gives for `returnOwing("5000.00")` | 1.5 percent of 5000.00 is 75.00 |
| `assertEquals(0, surcharge.compareTo(new BigDecimal("75.00")), "surcharge " + surcharge)` | `compareTo` compares the value alone |

<details><summary>Stuck? One way to write it</summary>

```java
    @Test
    void surchargeIs75_atExactly5000() {
        BigDecimal surcharge = new LargeBalanceSurcharge().amountFor(returnOwing("5000.00"));
        assertEquals(0, surcharge.compareTo(new BigDecimal("75.00")), "surcharge " + surcharge);
    }
```

</details>

Terminal:

```sh
./mvnw test
```

You should see `Tests run: 8, Failures: 1` and a line ending `surchargeIs75_atExactly5000:32 surcharge 0.00 ==> expected: <0> but was: <-1>` (your line number may differ): `compareTo` gives -1, as 0.00 is less than 75.00.

### Step 6. Make the amount test pass

Why: green again, by the rule's rate and rounding.

File: `src/main/java/returns/LargeBalanceSurcharge.java`. Change what `amountFor` returns:

| What to write | Why |
|---|---|
| The balance due times a constant `RATE` of `new BigDecimal("0.015")`, at the top of the class | 1.5 percent is 0.015 |
| Then `.setScale(2, RoundingMode.HALF_EVEN)`, with `import java.math.RoundingMode;` | "rounded to the cent by the half-even rule" |

<details><summary>Stuck? One way to write it</summary>

```java
    @Override
    public BigDecimal amountFor(TaxReturn taxReturn) {
        return taxReturn.balanceDue().multiply(RATE).setScale(2, RoundingMode.HALF_EVEN);
    }
```

</details>

Terminal:

```sh
./mvnw test
```

You should see `Tests run: 8, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

### Step 7. Apply the three rules through one array

Why: `report` now names each given rule by its class, so each new rule means new lines there. Through the `TaxRule` type, "A fourth rule is one class and one array entry; the loop doesn't change."

File: `src/main/java/returns/RuleReport.java`.

1. In `rules()`, add `new LargeBalanceSurcharge()` at the end of the array.
2. In `report`, replace the lines between `String text = "";` and `return text;` with one loop over `rules`. For each rule, add its amount and a line break to `text` when the rule applies, or `does not apply` and a line break when it does not. It is the reading's loop, with `taxReturn` for `r1001`.

<details><summary>Stuck? One way to write it</summary>

```java
    public static String report(TaxReturn taxReturn, TaxRule[] rules) {
        String text = "";
        for (TaxRule rule : rules) {
            if (rule.appliesTo(taxReturn)) {
                text += rule.amountFor(taxReturn) + "\n";
            } else {
                text += "does not apply\n";
            }
        }
        return text;
    }
```

</details>

Terminal:

```sh
./mvnw -q compile
java -cp target/classes returns.RuleReport
```

1. Builds the project; it prints nothing when it builds.
2. Runs `main` of `returns.RuleReport` from `target/classes`.

You should see, under `TaxReturn SYN-3101, balance due 5512.00`, the lines `8400.00`, `does not apply` and `82.68` (1.5 percent of 5512.00); and under `TaxReturn SYN-3102, balance due -90.00`, the lines `12600.00`, `394.00` and `does not apply`.

### Step 8. Run the check

Why: it tests your rule on balances you did not see, and swaps in wrong versions of your class to see your tests catch them.

Terminal:

```sh
java Check.java
```

You should see a line that starts `Done:`.

### Finished early?

1. Files: `LowIncomeCredit.java` and `LargeBalanceSurcharge.java` both work out a base amount times a rate, rounded to the cent by the half-even rule. Move those steps into an abstract class, `PercentRule implements TaxRule`, with a `final` `amountFor` and two abstract methods, such as `baseFor(TaxReturn taxReturn)` and `rate()`, as the reading's `LatePenalty` in "7. Share fixed steps in an abstract class". These rules round half-even, unlike `LatePenalty`'s `HALF_UP`. Then both rules `extends PercentRule`. Run `./mvnw test` and `java Check.java` again.
2. Turn the amount test into a second `@ParameterizedTest`, with rows such as 5000.00 and 75.00, and 12000.00 and 180.00.
3. Research: look up JUnit's `@ValueSource`. Write your `false` rows as one `@ValueSource` test of balances that must not be surcharged. Which form reads better to a reviewer, and why?
4. Research: a COBOL `EVALUATE` would pick one rule per record. Write down one rule from your own work that should *not* apply alongside others, and how `appliesTo` could express that.

Nothing here is checked, and after any of these `java Check.java` still prints `Done:`.

### Afterwards, together

1. Your test at exactly 5000.00 passed on its first run. With no check to swap your class, how would you show it can catch a wrong rule?
2. A study in the reading found the order of test and code "had no important influence". What did writing these tests first catch?
3. Which branch of a routine you maintain would you make a class behind one interface first, and why?
