# Exercise 2: Load the returns into a Map, one entry per taxpayer and year

**Goal:** After this exercise, you can load returns into a Map with a record key, one entry per taxpayer and year, and hold filing status as an enum.

**Scenario:** A batch of returns arrives, and one taxpayer filed twice for one year: a corrected return came after the first. The lookups need one entry for each taxpayer and year, holding the later return. The filing status is still a one-letter code, and a typo in a code compiles. The course made up every name, code and amount.

**Where you work:** the folder `week-01/day-03/exercise-02-one-entry-per-taxpayer` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project: `java Check.java` prints `Not yet: 7 left.` To get the files again, run this in the terminal in the exercise folder: `python3 ../../../reset.py week-01/day-03/exercise-02-one-entry-per-taxpayer`. It removes your changes here.

You'll see failing tests and build errors on purpose here. Reading them is the skill.

**What you have:**

- In `src/main/java/returns`, package `returns`:
  - `TaxReturn`: id, taxpayer id, tax year, filing status code (`S`, `J` or `H`, a `String`), total income, each read with a get method such as `getTaxpayerId()`, and `taxableIncome()`.
  - `TaxpayerYear`: the map's key, a taxpayer id and a tax year, with no `equals` or `hashCode`.
  - `ReturnLoader`: `byTaxpayer`, which returns an empty map. You fill it in.
  - `GivenReturns`: seven returns in arrival order. `TP-0104` filed `R-2004`, then `R-2007`, both for 2026. Do not change it.
  - `Main`: loads the returns and prints three lines.
- In `src/test/java/returns`: four given JUnit 5 tests. Do not change them.
- `prediction.txt`, for step 2, and `Check.java`, the check.
- Today's reading, sections 9 to 14, from "9. Replace a code with an enum" to "14. Hand out a collection without handing out your state". The slides teach them as the afternoon's blocks 3.4 to 3.6; "section" below means the reading's numbering.

**What you need to know first:**

- `Map<TaxpayerYear, TaxReturn>` has `TaxpayerYear` keys and `TaxReturn` values. Read `List<TaxReturn>` as "a list of returns". *In COBOL:* a `List` is an `OCCURS` table that grows as you add, with no size to declare.
- `put(key, value)` adds an entry: "If the map previously contained a mapping for the key, the old value is replaced." `get(key)` gives the value, or `null` when there is no entry. *In COBOL:* `get` is a KSDS `READ` by key, held in memory for one run; a missing key gives `null`, not `INVALID KEY`, and a `put` of a key that is there replaces, where a KSDS `WRITE` gives a duplicate-key status.
- An **enhanced `for`**, such as `for (TaxReturn r : returns) { ... }`, runs its body once for each item in `returns`, with `r` holding that item. *In COBOL:* a `PERFORM VARYING` over a table, with no subscript to keep.
- A **hash code** is a whole number worked out from an object's `hashCode` method. "A hash map uses the key's `hashCode` to pick a slot, then `equals` to find the match." The versions a class gets from `Object` compare **identity**: whether two references point to the same object in memory, not whether two objects hold the same values. *In COBOL:* a KSDS compares the bytes of the key field; a Java map asks the key's own `equals` and `hashCode`.
- A record gets a private final field and a public accessor (the method that reads a part) for each part, named like the part with no `get` (`taxpayerId()`), and `equals`, `hashCode` and `toString`. Section 13 shows one in one line: `public record EmployerYear(String employerId, int taxYear) { }`. A **compact constructor** is a record's constructor written with no parameter list, such as `public Payment { ... }`: it runs on the values before the fields are set, so it can refuse one. Section 10's `Payment` has one. *In COBOL:* a record is a copybook record layout that Java writes the code for, and its parts can't be changed after it is made.
- `throw new IllegalArgumentException("...")` stops the method and hands the caller an error that names a bad value. *In COBOL:* the edit check that rejects a record, except that the program stops unless the caller handles the error.
- An enum's constants are its only values, and "The enum class body can include methods and other fields." Section 9's `IncomeKind` gives each constant a code, and its `fromCode` finds the constant for a code or refuses it. *In COBOL:* an enum is like 88-level condition names on a `PIC X` code, except that a `FilingStatus` variable can hold only its constants, where the `PIC X` field can still hold any letter.
- `./mvnw -q compile` builds the project (`-q`: print only errors). `java -cp target/classes returns.Main` runs `Main` of package `returns` from `target/classes`, where Maven puts built classes. `./mvnw test` runs the tests.

**Done when:** `java Check.java` prints a line that starts `Done:`.

The check calls your code on the 7 given returns and 6 unseen ones, and runs `./mvnw test`, where the 4 given tests must pass. Keep these names and parameters:

| Class | What the check calls |
|---|---|
| `TaxpayerYear` | `TaxpayerYear(String taxpayerId, int taxYear)`, a record |
| `ReturnLoader` | `public static Map<TaxpayerYear, TaxReturn> byTaxpayer(List<TaxReturn> returns)` |
| `FilingStatus` | `public static FilingStatus fromCode(String code)` and `public BigDecimal getStandardDeduction()` |
| `TaxReturn` | `public TaxReturn(String returnId, String taxpayerId, int taxYear, String filingStatusCode, BigDecimal totalIncome)`, `public FilingStatus getFilingStatus()` and `public BigDecimal taxableIncome()` |
| `GivenReturns` | `public static List<TaxReturn> all()` |

`fromCode` and the `TaxReturn` constructor must refuse every code but `S`, `J` and `H`, such as `X` or a blank `""`, with `IllegalArgumentException`, and `TaxpayerYear` a `null` taxpayer id. Each income is zero or more, with two places.

### Before step 1.

Terminal:

```sh
java Check.java
```

The first run downloads Maven (about a minute). You should see `Not yet: 7 left.`, one line for each thing left, and then what `./mvnw test` said of the two tests that fail.

### Step 1. See what the lookups get now

Why: you see the empty map and the two failing tests before you change anything.

Terminal:

```sh
./mvnw -q compile
java -cp target/classes returns.Main
./mvnw test
```

They build the project, run `Main`, and run the four given tests.

You should see `Returns given: 7`, `Entries in the map: 0` and `TP-0104 for 2026: no entry found`. Then `Tests run: 4, Failures: 2` and `BUILD FAILURE`: the two `ReturnLoaderTest` tests fail, and the two `TaxReturnTest` tests pass. The `[ERROR]` lines above `BUILD FAILURE` name the two failing tests and what each expected; the `[ERROR]` lines after it say that Maven stopped because tests failed, which is expected here.

### Step 2. Predict, then put each return in the map

Why: a lookup by taxpayer and year needs each return in the map under its key. When a key is in the map already, `put` replaces the old value.

First, in **File:** `prediction.txt`, write after `predicted:` how many entries you expect the map to hold after this step, with the given key class. Reason it out from "What you need to know first": what `put` does with a key already in the map, and how keys of a class with no `equals` or `hashCode` of its own compare. `GivenReturns` holds seven returns, two of them from `TP-0104` for 2026. Any whole number is accepted.

Then, in **File:** `src/main/java/returns/ReturnLoader.java`, in `byTaxpayer`, write a loop in place of the comment `// Step 2: ...`:

| Part | What it holds | Why |
|---|---|---|
| The loop | An enhanced `for` over `returns` | Every return goes in |
| The key | `new TaxpayerYear(...)` of the return's `getTaxpayerId()` and `getTaxYear()` | One entry for each taxpayer and year |
| The put | `byTaxpayer.put(` the key, the return `)` | "the old value is replaced" |

<details><summary>Stuck? One way to write it</summary>

```java
for (TaxReturn r : returns) {
    byTaxpayer.put(new TaxpayerYear(r.getTaxpayerId(), r.getTaxYear()), r);
}
```

</details>

Terminal:

```sh
./mvnw -q compile
java -cp target/classes returns.Main
```

Write the number `Main` prints on `Entries in the map` after `entries:` in `prediction.txt`. Leave `predicted:` as you wrote it: a wrong prediction is fine. Then compare the two numbers, and open the block below.

<details><summary>Ran it? What you should see, and why</summary>

`Entries in the map: 7` and `TP-0104 for 2026: no entry found`. Each `new TaxpayerYear(...)` makes a new object, and the given class compares by identity, so `TP-0104`'s two returns go in under two keys that are not equal, and a fresh key for the lookup equals neither. Step 3 fixes that.

</details>

### Step 3. Make the key a record

Why: the given key class has no `equals` or `hashCode` of its own, so two keys made with `new` for `TP-0104` and 2026 are not equal: two entries for one taxpayer and year. A record writes both methods from its two parts.

Goal: replace the class in `src/main/java/returns/TaxpayerYear.java` with a record of `taxpayerId` and `taxYear`, in that order, that still refuses a `null` taxpayer id. Main should then show one entry for TP-0104 (the expected lines are below).

<details><summary>Stuck? What to write</summary>

| Part | What it holds | Why |
|---|---|---|
| The header | `public record TaxpayerYear(String taxpayerId, int taxYear)`, in that order | The check makes keys with `(String, int)`; the accessors `taxpayerId()` and `taxYear()` keep their names |
| A compact constructor | `public TaxpayerYear { ... }`: throw `new IllegalArgumentException("taxpayer id is required")` when `taxpayerId` is `null` | The given class refused it; "to keep the null check, add a compact constructor" (section 13) |
| Nothing else | No fields, accessors, `equals` or `hashCode` | The record writes them |

</details>

<details><summary>Stuck? One way to write it</summary>

```java
package returns;

public record TaxpayerYear(String taxpayerId, int taxYear) {
    public TaxpayerYear {
        if (taxpayerId == null) {
            throw new IllegalArgumentException("taxpayer id is required");
        }
    }
}
```

</details>

Terminal:

```sh
./mvnw -q compile
java -cp target/classes returns.Main
```

You should see `Entries in the map: 6` and `TP-0104 for 2026: R-2007, taxable income 12450.00`.

### Step 4. Make filing status an enum that carries its deduction

Why: a `String` code can hold any text, so only a check at run time stops a typo. An enum holds only its constants, and each carries its own standard deduction, so the switch on the code goes.

Goal: a new enum `FilingStatus` in `src/main/java/returns/FilingStatus.java`, in the form of section 9's `IncomeKind`, whose constants carry the code and the week's made-up deductions (`S` 10000.00, `J` 20000.00, `H` 15000.00), with `getStandardDeduction()` and `fromCode(String code)`, which refuses any other code. Then `TaxReturn` holds a `FilingStatus` in place of the code and takes its deduction from it. Start the file with `package returns;`, then `import java.math.BigDecimal;`, which `IncomeKind` does not need.

<details><summary>Stuck? What to write in FilingStatus</summary>

| Part | What it holds | Why |
|---|---|---|
| The constants | Three, named as you choose: `S` with 10000.00, `J` with 20000.00, `H` with 15000.00, each amount as `new BigDecimal("10000.00")` | The week's made-up deductions, now in the switch in `TaxReturn` |
| Two fields and a constructor | Fields: the code (`String`) and the deduction (`BigDecimal`), each `private final`. Constructor: sets both | "The enum class body can include methods and other fields." |
| `getStandardDeduction()` | `public BigDecimal getStandardDeduction()`, which returns the deduction | The deduction sits with its status |
| `fromCode` | `public static FilingStatus fromCode(String code)`: loop over `values()`, return the constant whose code `equals` the code; after the loop, throw `IllegalArgumentException` | The code is checked once, here |

`values()` is a method every enum has: it gives back all its constants, in the order they are written.

</details>

<details><summary>Stuck? One way to write it</summary>

```java
public enum FilingStatus {
    SINGLE("S", new BigDecimal("10000.00")),
    JOINT("J", new BigDecimal("20000.00")),
    HEAD_OF_HOUSEHOLD("H", new BigDecimal("15000.00"));

    private final String code;
    private final BigDecimal standardDeduction;

    FilingStatus(String code, BigDecimal standardDeduction) {
        this.code = code;
        this.standardDeduction = standardDeduction;
    }

    public BigDecimal getStandardDeduction() { return standardDeduction; }

    public static FilingStatus fromCode(String code) {
        for (FilingStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("unknown filing status code: " + code);
    }
}
```

</details>

<details><summary>Stuck? What to change in TaxReturn</summary>

In **File:** `src/main/java/returns/TaxReturn.java`:

| Where | What to write | Why |
|---|---|---|
| The field `filingStatus` | Type `FilingStatus`, not `String` | The return holds the status, not the code |
| The constructor | `this.filingStatus = FilingStatus.fromCode(filingStatusCode);` in place of `this.filingStatus = filingStatusCode;` | The code becomes a status once |
| The constructor's `if` that tests for `S`, `J` and `H` | Delete it | `fromCode` refuses every other code |
| `getFilingStatus()` | Return type `FilingStatus` | Callers get the status |
| `standardDeduction()` | `return filingStatus.getStandardDeduction();` in place of the switch | The enum carries the deduction |

</details>

Terminal:

```sh
./mvnw -q compile
java -cp target/classes returns.Main
./mvnw test
```

You should see the same three lines from `Main` as in step 3, then `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

### Step 5. Choose a form for a new rule, and say why

Why: each form of a rule family needs a reason you can give, and a reviewer will ask for it.

A new rule: each filing status gets a made-up credit, `S` 200.00, `J` 400.00 and `H` 300.00, only when taxable income is under 30,000.00. Next year a second credit arrives, with its own amounts and the same kind of income limit, and the limit may change from one tax year to the next. Choose an interface (section 5), an abstract class (section 7) or composition (section 8). Write your choice and one reason in a new file `form.txt` in the exercise folder. Be ready to say why at the recap. You need not write the classes, and any choice with a reason is accepted.

### Step 6. Run the check

Why: it runs your code on returns you did not see, and on a code and a key that must be refused.

Terminal:

```sh
java Check.java
```

You should see a line that starts `Done:`.

### Finished early?

1. In a new file `src/main/java/returns/IncomeLine.java`, in package `returns`, write a record `IncomeLine` of a `String` description and a `BigDecimal` amount. Its compact constructor throws `IllegalArgumentException` for a negative amount. In a new class with a `main` method, also in `src/main/java/returns` and package `returns`, print one valid line, then make one of `-5.00`. Build, then run it with `java -cp target/classes returns.<your class>`. You should see `IncomeLine[description=..., amount=...]`, then `Exception in thread "main" java.lang.IllegalArgumentException` and your message.
2. In `ReturnLoader`, write `inArrivalOrder`, which returns every return in arrival order as a `List<TaxReturn>`, and `statusesSeen`, which returns each filing status that appears as a `Set<FilingStatus>`. Print the size of each from `Main`. You should see 7 and 3.
3. Research: look up `List.copyOf`. Make `inArrivalOrder` return `List.copyOf` of its list. At the end of `Main`, add a return to the list it gives. You should see `Exception in thread "main" java.lang.UnsupportedOperationException`.
4. Research: look up `TreeMap`. If `byTaxpayer` returned a `TreeMap`, what would `TaxpayerYear` need before the map could sort its keys? (Look up `Comparable`.) Write your answer down; nothing here is checked.

After any of these, `java Check.java` still prints `Done:`.

### Afterwards, together

1. `TaxReturn` stays a class, and `TaxpayerYear` is now a record. Why does each suit its form?
2. The map keeps the later return of a taxpayer who filed twice. When would a rule want the first return instead, and what would change in the loop?
3. Filing status was a one-letter code. Which code in your own work would you make an enum, and what would each constant carry?
