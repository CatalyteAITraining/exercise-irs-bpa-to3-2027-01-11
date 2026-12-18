# Exercise 2, Load the returns into a Map, one entry per taxpayer and year: the answer's decisions

For the trainer, and for a learner after trying. The quotes are from the day's reading, day 3's
`curated.md`, by section and line. Every name, code and amount is made up for the course.

## Run it

In a terminal in the exercise folder, `week-01/day-03/exercise-02-one-entry-per-taxpayer`:

```sh
sh ../answers/exercise-02-one-entry-per-taxpayer/commands.sh
```

It works in any clone. It copies the supplied start into a temporary folder, puts this answer over it, runs
the commands the steps give (`./mvnw -q compile`, `java -cp target/classes returns.Main`, `./mvnw test`), and
ends with the check's `Done:` line. Your own folder is not touched.

Last passed: 2026-12-14, on the course team's Linux machine (OpenJDK 21.0.13, Maven 3.9.12 through the
wrapper), outside a workstation. **Trainer gap:** the run on the Google Cloud Workstation, where the
learners work, has not been done. Run `java Check.java` once there before the day, and try two wrong answers
of the set below there (the key class with `equals` and no `hashCode`, and the loader that keeps the first
return).

## What the starting files do

- `TaxReturn` holds the filing status as a `String` code. Its constructor refuses a code other than `S`, `J`
  or `H` with an `if`, and `standardDeduction()` is day 2's switch on the code (day 2's `curated.md`, "Choose
  a value with a switch expression", line 206). `taxableIncome()` is the income less the deduction, never
  below 0.00.
- `TaxpayerYear` is a final class with two private final fields, a constructor that refuses a `null` taxpayer
  id, two accessors, and no `equals` or `hashCode`: `Object`'s versions, which compare identity.
- `ReturnLoader.byTaxpayer` makes a `HashMap` and returns it empty.
- `GivenReturns.all()` gives seven returns, in arrival order, by `List.of`. `TP-0104` filed `R-2004`
  (22,150.00) and then `R-2007` (22,450.00), both for 2026. `TP-0101` filed for 2026 and for 2025, so a key
  of the taxpayer id alone would merge two returns that belong apart.
- `Main` prints the count of returns, the count of entries, and a lookup with a new key for `TP-0104`, 2026.
- The four given tests: `ReturnLoaderTest` (six entries; `R-2007` kept) fails at the start; `TaxReturnTest`
  (each status's deduction; zero when the deduction is more than the income) passes at the start and must
  still pass after the enum.

What `Main` prints, as seen on each run of the steps (2026-12-14):

| After | `Entries in the map` | `TP-0104 for 2026` |
|---|---|---|
| The start (step 1) | 0 | `no entry found` |
| Step 2, the loop, with the given key class | 7 | `no entry found` |
| Step 3, the record key | 6 | `R-2007, taxable income 12450.00` |
| Step 4, the enum | 6 | `R-2007, taxable income 12450.00` |

`./mvnw test`: `Tests run: 4, Failures: 2` and `BUILD FAILURE` at the start and after step 2; `Tests run: 4,
Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS` after step 3 and after step 4.

`prediction.txt`: `predicted:` takes any whole number (a learner's prediction is not wrong); `entries:` is 7,
what `Main` prints at the end of step 2. Most learners predict 6, as the two keys hold the same values; the
collapsed "Ran it?" block at the end of step 2, and the step 3 `Why:` line, give the reason it is 7.

The count is not shown before the learner has run step 2: the README's expected output for step 2 sits in a
collapsed block after the `entries:` instruction, and until `entries:` holds 7, `Check.java` says only that
`TaxpayerYear` is not a record yet, not that its keys are unequal or how many entries the map holds.

## Each change, its reason, and the line it rests on

| Change | Reason | Reading |
|---|---|---|
| `byTaxpayer`: an enhanced `for` over `returns`, `put` under `new TaxpayerYear(r.getTaxpayerId(), r.getTaxYear())` | One entry for each taxpayer and year; a second return with an equal key replaces the first, so the later one stays | § 12, line 627: "A repeated key replaces: “If the map previously contained a mapping for the key, the old value is replaced.”" and "So a taxpayer listed twice in a file ends as one entry, the later one." |
| `TaxpayerYear` becomes `public record TaxpayerYear(String taxpayerId, int taxYear)` | The class had no `equals` or `hashCode`, so two keys with the same values were two keys; a record has both, from its components | § 13, line 636: "A hash map uses the key's `hashCode` to pick a slot, then `equals` to find the match." Line 689: "A record keeps the contract for free" |
| The record's compact constructor throws `IllegalArgumentException` for a `null` taxpayer id | The given class refused it; the record keeps the refusal | § 13, line 689: "to keep the null check, add a compact constructor (section 10)"; § 10, line 539, the compact constructor |
| New `FilingStatus` enum: `SINGLE`, `JOINT`, `HEAD_OF_HOUSEHOLD`, each with its code and its deduction; `getStandardDeduction()`; `fromCode` | A fixed set of three codes; each constant carries its deduction, so no switch on text is needed | § 9, line 477: "An enum can't hold an invalid code."; line 479: "The enum class body can include methods and other fields."; the `IncomeKind` sketch, lines 484 to 508; line 532: "R-1001's filing status is still a code; making it an enum is the same move" |
| `fromCode` loops over `values()` and throws `IllegalArgumentException` after the loop | The code is checked once; any other code is refused, as the starting `if` refused it | § 9, line 511: "The code is checked once, in `fromCode`" |
| `TaxReturn`: the field becomes `FilingStatus`; the constructor calls `FilingStatus.fromCode`, and the starting `if` goes; `getFilingStatus()` returns `FilingStatus`; `standardDeduction()` returns `filingStatus.getStandardDeduction()` | The return holds the status; the deduction comes from the enum; the given `TaxReturnTest` stays green | § 9; day 2's `curated.md`, "The anchor", line 28, for the deductions 10,000.00, 20,000.00 and 15,000.00 |
| The constructor keeps its `String filingStatusCode` parameter | `GivenReturns` and the tests give codes, as a file would; the README's table fixes it | The README, Done when |

The deductions are the week's made-up ones, as the day 2 reading gives them and as the starting switch holds
them: `S` 10000.00, `J` 20000.00, `H` 15000.00.

## What else the check accepts

- Any names for the enum's constants (`S`, `J`, `H` passed), and `fromCode` written as a switch expression
  over the code with a `default` that throws (passed).
- Any `Map` the loader makes: `LinkedHashMap` passed. The check looks up each taxpayer and year with a new key;
  it does not read the order.
- More tests of the learner's own beside the given four, when they pass (`Done:` reports 5).
- Any whole number after `predicted:`.
- The enum's code accessor (`code()`) is not required; the answer has it.
- The stretch: any of it, or none. `Done:` comes from the core.

## Each requirement and the clause that checks it

| What the README asks | Clause in `Check.java` |
|---|---|
| Step 2: `predicted:`, a whole number | `checkPrediction`: blank and not a whole number each get their own line; any number passes |
| Step 2: `entries:`, the count at the end of step 2 | `checkPrediction`: blank, not a whole number, and not 7 each get their own line |
| Step 2: one entry per taxpayer and year, the later return kept | `checkLoader` and `loads`: calls `byTaxpayer` on the 7 given returns (6 entries; each of the 6 keys, made new, finds its return; `TP-0104`, 2026 finds `R-2007`), then on 6 returns not shown (4 entries; `TP-0201`, 2026, filed three times as `H-05`, `H-06`, then `H-01`, finds `H-01`, the last to arrive and the smallest id, so a loader that keeps the greatest id fails). Each return found must also hold its own taxpayer id, tax year and total income. An empty map, `null`, a wrong count, a key that finds nothing, a key that finds the wrong return, and a return whose contents are not as it arrived each get their own line |
| Step 3: equal keys for one taxpayer and year | `checkKey`: two keys from `TP-0104` and 2026 are `equals`, with the same `hashCode`; keys of another year or another taxpayer are not equal |
| Step 3: a record | `checkKey`: `Class.isRecord()`, asked only once the key works, so a working class gets its own line |
| Step 3: a `null` taxpayer id refused with `IllegalArgumentException` | `checkKey`: no exception, and another exception type (`NullPointerException` from `Objects.requireNonNull`), each get their own line |
| Step 4: an enum of three constants | `checkEnum`: `Class.isEnum()`; `getEnumConstants().length == 3` |
| Step 4: `fromCode` and `standardDeduction` | `checkEnum`: `fromCode("S")`, `("J")`, `("H")` give three different constants, each with its deduction, compared with `compareTo`; `fromCode("X")`, `("Q")` and `("")` must each throw `IllegalArgumentException` (the README: every code but `S`, `J` and `H`): a value returned and another exception each get their own line |
| Step 4: `TaxReturn` holds a `FilingStatus` | `checkTaxReturn`: an instance field of type `FilingStatus`, and `getFilingStatus()` returning `FilingStatus`; then `getFilingStatus()` is called on a return made with each code, `S`, `J` and `H`, and must give the constant `fromCode` gives for that code |
| Step 4: the constructor refuses every code but `S`, `J` and `H` | `checkTaxReturn`: `X`, `Q` and `""`, each `IllegalArgumentException` only |
| Step 4: the deduction comes through | `checkTaxReturn`: `taxableIncome()` on five returns: S 48,250.00 (38,250.00), J 50,000.00 (30,000.00), H 15,000.01 (0.01), H 15,000.00 (0.00), S 9,999.99 (0.00), by `compareTo` |
| The 4 given tests run and pass | `checkTests`: `./mvnw test`; each given test's own result in its Surefire report: failed, skipped (`@Disabled`) and missing each get their own line; a failing test of the learner's own gets a line too |
| The wrapper is there | `main`: names a missing `mvnw` or `.mvn/wrapper/maven-wrapper.properties` before it builds |

The check deletes `target/` before it builds, so it reads only what this build makes. It calls the learner's
code; it reads no source text.

## The answer set

Each case is a fresh copy of the exercise folder with the change named, run with `java Check.java`
(2026-12-14). The line is the check's summary line, then the lines it listed.

| Case | What the check printed |
|---|---|
| The start | `Not yet: 7 left.`: prediction.txt, "predicted": type a whole number after the colon, before you run Main in step 2. Any number is accepted (step 2).; prediction.txt, "entries": type the number Main prints on "Entries in the map" at the end of step 2, with the given key class (step 2).; TaxpayerYear is not a record yet. Write TaxpayerYear as a record (step 3).; ReturnLoader.byTaxpayer returns an empty map for the 7 given returns. Put each return in the map under a new TaxpayerYear of its taxpayer id and tax year (step 2).; src/main/java/returns/FilingStatus.java: no FilingStatus was built. Write it as an enum in package returns, one constant for each code, each carrying its standard deduction (step 4).; TaxReturn: no field holds a FilingStatus, and its getFilingStatus() returns String. Hold the filing status as a FilingStatus, made once from the code in the constructor, and return it from getFilingStatus() (step 4).; ./mvnw test: 2 of the 4 given tests failed: ReturnLoaderTest.byTaxpayer_putsSevenReturnsOnSixEntries, ReturnLoaderTest.byTaxpayer_keepsTheLaterReturnOfOneTaxpayerAndYear. The lines below this list name what each expected (steps 2 to 4). |
| The answer | `Done: TaxpayerYear is a record, the 7 given returns load into 6 entries with R-2007 kept for TP-0104 in 2026, 6 returns you were not shown load into 4, FilingStatus carries each deduction, and 4 test(s) passed, the 4 given tests among them.` |
| Key a final class with `equals`, no `hashCode` | `Not yet: 3 left.`: TaxpayerYear: two equal keys made from TP-0104 and 2026 give different hash codes (2015999862 and 1467515503), so a map can look in the wrong slot. A record writes equals and hashCode together (step 3).; ReturnLoader.byTaxpayer holds 7 entries for the 7 given returns, not 6: TP-0104 filed twice for 2026. The keys of one taxpayer and year are not equal yet: make TaxpayerYear a record (step 3).; ./mvnw test: 2 of the 4 given tests failed: ReturnLoaderTest.byTaxpayer_putsSevenReturnsOnSixEntries, ReturnLoaderTest.byTaxpayer_keepsTheLaterReturnOfOneTaxpayerAndYear. The lines below this list name what each expected (steps 2 to 4). |
| Key a class with neither (the given class), the rest done | `Not yet: 3 left.`: TaxpayerYear: two keys made from TP-0104 and 2026 are not equal, so a map holds them as two taxpayers. Write TaxpayerYear as a record (step 3).; ReturnLoader.byTaxpayer holds 7 entries for the 7 given returns, not 6: TP-0104 filed twice for 2026. The keys of one taxpayer and year are not equal yet: make TaxpayerYear a record (step 3).; ./mvnw test: 2 of the 4 given tests failed: ReturnLoaderTest.byTaxpayer_putsSevenReturnsOnSixEntries, ReturnLoaderTest.byTaxpayer_keepsTheLaterReturnOfOneTaxpayerAndYear. The lines below this list name what each expected (steps 2 to 4). |
| Key a final class with right `equals` and `hashCode`, not a record | `Not yet: 1 left.`: TaxpayerYear works as a key, but it is a class with its own equals and hashCode. Step 3 asks for a record, which gets equals and hashCode from Java (step 3). |
| Key `equals` and `hashCode` on the taxpayer id only | `Not yet: 3 left.`: TaxpayerYear: the key for TP-0104 in 2026 is equal to the key for TP-0104 in 2025. Keys are equal only when the taxpayer id and the tax year are both the same (step 3).; ReturnLoader.byTaxpayer holds 5 entries for the 7 given returns, not 6: TP-0104 filed twice for 2026. Put each return under a key of its own taxpayer id and tax year (step 2).; ./mvnw test: 1 of the 4 given tests failed: ReturnLoaderTest.byTaxpayer_putsSevenReturnsOnSixEntries. The lines below this list name what each expected (steps 2 to 4). |
| Record with no compact constructor | `Not yet: 1 left.`: TaxpayerYear: a key with no taxpayer id (null) was made. The given class refused it: refuse it with IllegalArgumentException in a compact constructor (step 3). |
| Record whose compact constructor uses `Objects.requireNonNull` | `Not yet: 1 left.`: TaxpayerYear: a key with no taxpayer id (null) stopped with java.lang.NullPointerException. Refuse it with IllegalArgumentException, as the given class did (step 3). |
| Enum with `H` at 1500.00 | `Not yet: 2 left.`: FilingStatus.fromCode("H").getStandardDeduction() gives 1500.00, not 15000.00, the deduction for H (step 4).; ./mvnw test: 1 of the 4 given tests failed: TaxReturnTest.taxableIncome_subtractsEachStatusDeduction. The lines below this list name what each expected (steps 2 to 4). |
| Enum written, `TaxReturn` left with its `String` status | `Not yet: 1 left.`: TaxReturn: no field holds a FilingStatus, and its getFilingStatus() returns String. Hold the filing status as a FilingStatus, made once from the code in the constructor, and return it from getFilingStatus() (step 4). |
| No enum, `TaxReturn` as given | `Not yet: 2 left.`: src/main/java/returns/FilingStatus.java: no FilingStatus was built. Write it as an enum in package returns, one constant for each code, each carrying its standard deduction (step 4).; TaxReturn: no field holds a FilingStatus, and its getFilingStatus() returns String. Hold the filing status as a FilingStatus, made once from the code in the constructor, and return it from getFilingStatus() (step 4). |
| Loader skips a key already there (`containsKey`), so the first return stays | `Not yet: 2 left.`: ReturnLoader.byTaxpayer on the 7 given returns: the entry for TP-0104 in 2026 holds R-2004, not R-2007. TP-0104 filed twice for 2026, and the later return replaces the earlier one, as put does when the key is in the map already (step 2).; ./mvnw test: 1 of the 4 given tests failed: ReturnLoaderTest.byTaxpayer_keepsTheLaterReturnOfOneTaxpayerAndYear. The lines below this list name what each expected (steps 2 to 4). |
| Loader skips a taxpayer and year already seen in a `Set<String>` | `Not yet: 2 left.`: ReturnLoader.byTaxpayer on the 7 given returns: the entry for TP-0104 in 2026 holds R-2004, not R-2007. TP-0104 filed twice for 2026, and the later return replaces the earlier one, as put does when the key is in the map already (step 2).; ./mvnw test: 1 of the 4 given tests failed: ReturnLoaderTest.byTaxpayer_keepsTheLaterReturnOfOneTaxpayerAndYear. The lines below this list name what each expected (steps 2 to 4). |
| Loader keys every return with the year 2026 | `Not yet: 2 left.`: ReturnLoader.byTaxpayer holds 5 entries for the 7 given returns, not 6: TP-0104 filed twice for 2026. Put each return under a key of its own taxpayer id and tax year (step 2).; ./mvnw test: 1 of the 4 given tests failed: ReturnLoaderTest.byTaxpayer_putsSevenReturnsOnSixEntries. The lines below this list name what each expected (steps 2 to 4). |
| Stretch only (`IncomeLine`, its demo, `form.txt`), no core | `Not yet: 7 left.`: prediction.txt, "predicted": type a whole number after the colon, before you run Main in step 2. Any number is accepted (step 2).; prediction.txt, "entries": type the number Main prints on "Entries in the map" at the end of step 2, with the given key class (step 2).; TaxpayerYear is not a record yet. Write TaxpayerYear as a record (step 3).; ReturnLoader.byTaxpayer returns an empty map for the 7 given returns. Put each return in the map under a new TaxpayerYear of its taxpayer id and tax year (step 2).; src/main/java/returns/FilingStatus.java: no FilingStatus was built. Write it as an enum in package returns, one constant for each code, each carrying its standard deduction (step 4).; TaxReturn: no field holds a FilingStatus, and its getFilingStatus() returns String. Hold the filing status as a FilingStatus, made once from the code in the constructor, and return it from getFilingStatus() (step 4).; ./mvnw test: 2 of the 4 given tests failed: ReturnLoaderTest.byTaxpayer_putsSevenReturnsOnSixEntries, ReturnLoaderTest.byTaxpayer_keepsTheLaterReturnOfOneTaxpayerAndYear. The lines below this list name what each expected (steps 2 to 4). |
| The answer, one given test marked `@Disabled` | `Not yet: 1 left.`: ./mvnw test skipped ReturnLoaderTest.byTaxpayer_keepsTheLaterReturnOfOneTaxpayerAndYear. Take away what stops it, such as @Disabled, so it runs as it was given (step 6). |
| The answer, `TaxReturnTest.java` deleted | `Not yet: 1 left.`: ./mvnw test did not run TaxReturnTest.taxableIncome_subtractsEachStatusDeduction, TaxReturnTest.taxableIncome_isZeroWhenTheDeductionIsMoreThanTheIncome. Get the given tests back with: git restore src/test/java (step 6). |
| The answer, plus a test of the learner's own that fails | `Not yet: 1 left.`: ./mvnw test did not end with BUILD SUCCESS: 1 test(s) of your own failed. The lines below this list say which (step 6). |
| The answer, plus a test of the learner's own that passes (right) | `Done: TaxpayerYear is a record, the 7 given returns load into 6 entries with R-2007 kept for TP-0104 in 2026, 6 returns you were not shown load into 4, FilingStatus carries each deduction, and 5 test(s) passed, the 4 given tests among them.` |
| `fromCode` returns `null` for an unknown code | `Not yet: 1 left.`: FilingStatus.fromCode("X") returns null. Refuse every code that is not S, J or H, such as X or a blank, with IllegalArgumentException (step 4). |
| Enum with a fourth constant | `Not yet: 1 left.`: FilingStatus has 4 constants. Write one for each code, S, J and H (step 4). |
| `taxableIncome` without `.max(0.00)` | `Not yet: 2 left.`: TaxReturn.taxableIncome() for status S and income 9999.99 gives -0.01, not 0.00: the income less the status's deduction, never below 0.00 (step 4).; ./mvnw test: 1 of the 4 given tests failed: TaxReturnTest.taxableIncome_isZeroWhenTheDeductionIsMoreThanTheIncome. The lines below this list name what each expected (steps 2 to 4). |
| Enum constants named `S`, `J`, `H` (right) | `Done: TaxpayerYear is a record, the 7 given returns load into 6 entries with R-2007 kept for TP-0104 in 2026, 6 returns you were not shown load into 4, FilingStatus carries each deduction, and 4 test(s) passed, the 4 given tests among them.` |
| Loader uses `LinkedHashMap` (right) | `Done: TaxpayerYear is a record, the 7 given returns load into 6 entries with R-2007 kept for TP-0104 in 2026, 6 returns you were not shown load into 4, FilingStatus carries each deduction, and 4 test(s) passed, the 4 given tests among them.` |
| `fromCode` as a switch expression (right) | `Done: TaxpayerYear is a record, the 7 given returns load into 6 entries with R-2007 kept for TP-0104 in 2026, 6 returns you were not shown load into 4, FilingStatus carries each deduction, and 4 test(s) passed, the 4 given tests among them.` |
| `prediction.txt` as given | `Not yet: 2 left.`: prediction.txt, "predicted": type a whole number after the colon, before you run Main in step 2. Any number is accepted (step 2).; prediction.txt, "entries": type the number Main prints on "Entries in the map" at the end of step 2, with the given key class (step 2). |
| `predicted: six`, `entries: 6` (the count after step 3) | `Not yet: 2 left.`: prediction.txt, "predicted": "six" is not a whole number, such as 5 (step 2).; prediction.txt, "entries": 6 is not what Main prints at the end of step 2, with the given key class. Step 3's record changes the count; write the count from before it (step 2). |
| `predicted: 7` (right) | `Done: TaxpayerYear is a record, the 7 given returns load into 6 entries with R-2007 kept for TP-0104 in 2026, 6 returns you were not shown load into 4, FilingStatus carries each deduction, and 4 test(s) passed, the 4 given tests among them.` |
| A missing `;` in the loader | `Not yet: the project does not build. Each [ERROR] line above names a file, then [line,column]: the line number, then the place in the line. Fix the first one. Then run java Check.java again.`, after `[ERROR] src/main/java/returns/ReturnLoader.java:[17,77] ';' expected` |
| `TaxReturn`'s constructor changed to take a `FilingStatus` | `Not yet: the project does not build. Each [ERROR] line above names a file, then [line,column]: the line number, then the place in the line. Fix the first one. Then run java Check.java again.`, after `[ERROR] src/main/java/returns/GivenReturns.java:[15,58] incompatible types: java.lang.String cannot be converted to returns.FilingStatus` |
| The answer with the stretch (`stretch/`) over it (right) | `Done: TaxpayerYear is a record, the 7 given returns load into 6 entries with R-2007 kept for TP-0104 in 2026, 6 returns you were not shown load into 4, FilingStatus carries each deduction, and 4 test(s) passed, the 4 given tests among them.` |
| Loader replaces a key once only (keeps the second of three) | `Not yet: 1 left.`: ReturnLoader.byTaxpayer on 6 returns you were not shown: the entry for TP-0201 in 2026 holds H-06, not H-01. TP-0201 filed three times for 2026: H-05, then H-06, then H-01, the last to arrive, and the later return replaces the earlier one, as put does when the key is in the map already (step 2). |
| Loader keeps the return with the greatest id (in the given returns, the later one) | `Not yet: 1 left.`: ReturnLoader.byTaxpayer on 6 returns you were not shown: the entry for TP-0201 in 2026 holds H-06, not H-01. TP-0201 filed three times for 2026: H-05, then H-06, then H-01, the last to arrive, ... (step 2). |
| Loader puts a new return with the later id and the first return's income | `Not yet: 1 left.`: ReturnLoader.byTaxpayer on the 7 given returns: the entry for TP-0104 in 2026 holds R-2007 for TP-0104 in 2026 with a total income of 22150.00, not the return R-2007 as it arrived (TP-0104, 2026, 22450.00). Put each return in the map as it is (step 2). |
| `TaxReturn` maps any code but `J` and `H` to `SINGLE`, so `X` is accepted | `Not yet: 1 left.`: TaxReturn: a return with the code "X" was made. The constructor refuses every code that is not S, J or H with IllegalArgumentException, as fromCode does (step 4). |
| `TaxReturn` refuses `X`, and maps any other code but `J` and `H` to `SINGLE` | `Not yet: 1 left.`: TaxReturn: a return with the code "Q" was made. The constructor refuses every code that is not S, J or H with IllegalArgumentException, as fromCode does (step 4). |
| `fromCode` refuses `X`, and returns `SINGLE` for any other unknown code | `Not yet: 1 left.`: FilingStatus.fromCode("Q") returns SINGLE. Refuse every code that is not S, J or H, such as X or a blank, with IllegalArgumentException (step 4). |
| `fromCode` returns `SINGLE` for a blank code | `Not yet: 1 left.`: FilingStatus.fromCode("") returns SINGLE. Refuse every code that is not S, J or H, such as X or a blank, with IllegalArgumentException (step 4). |
| `getFilingStatus()` always returns `FilingStatus.SINGLE` (the field right) | `Not yet: 1 left.`: TaxReturn.getFilingStatus() for a return made with the code J gives SINGLE, not JOINT, the status FilingStatus.fromCode("J") gives. Keep the status made from the return's own code, and return it (step 4). |
| An empty answer: the record and the enum, `byTaxpayer` with no loop, `prediction.txt` blank | `Not yet: 4 left.`: the two prediction.txt lines; ReturnLoader.byTaxpayer returns an empty map for the 7 given returns ... (step 2).; ./mvnw test: 2 of the 4 given tests failed: ... (steps 2 to 4). |
| `mvnw` deleted | `Not yet: the Maven wrapper is missing: this folder needs mvnw and .mvn/wrapper/maven-wrapper.properties. To get them back, run this in this folder: git restore mvnw .mvn` |

After the commit, from a fresh clone tagged `start`: the answer copied in gave `Done:`; then `python3
../../../reset.py week-01/day-03/exercise-02-one-entry-per-taxpayer` printed `week-01/day-03/exercise-02-one-entry-per-taxpayer is back as it
was supplied.` and the check printed `Not yet: 7 left.` again. With `start` moved to the commit before this
exercise (a clone made before the day, given it by `git pull`), the reset restored the folder from `HEAD`
and the check again printed `Not yet: 7 left.`.

## The stretch, in `stretch/`

Not needed for `Done:`. Copied over the answer, it still prints `Done:` (the last row above).

- `IncomeLine`: a record of a description and an amount; its compact constructor refuses a `null` part and a
  negative amount with `IllegalArgumentException` (§ 10, the `Payment` record, lines 547 to 556).
  `IncomeLineDemo` printed `IncomeLine[description=interest, amount=318.75]`, then `Exception in thread "main"
  java.lang.IllegalArgumentException: an income line cannot be negative: -5.00`.
- `ReturnLoader.inArrivalOrder`: an `ArrayList` filled in arrival order, returned as `List.copyOf` (§ 14, line
  704: “Any attempt to add, set, or remove elements from these collections causes an
  UnsupportedOperationException to be thrown.”). `statusesSeen`: a `HashSet<FilingStatus>` (§ 11, "A set is a
  collection that does not contain duplicate elements."). `Main` printed `In arrival order: 7 returns, the
  first R-2001` and `Statuses seen: 3`, then the added line stopped it with `Exception in thread "main"
  java.lang.UnsupportedOperationException`.
- `form.txt` (core step 5 since 2026-12-16, in the answer folder, no longer in `stretch/`): composition, with its reason. Each form has a case, and the recap hears two:
  - an interface (§ 5), as `TaxRule`: the two credits share only `amountFor`; the income-limit check is then
    written in each class;
  - an abstract class (§ 7, the template method of `LatePenalty`): the limit check sits once in the base class,
    and each credit fills in its amounts; it uses up the one superclass, and "Within one module ... subclassing
    may be appropriate" (§ 8, line 408);
  - composition (§ 8): one `Credit` class holds its amounts and an income-limit part, and a year's new limit is
    a new part, as `Penalty` holds a `RateSchedule`.

## Not done here

- The run on the workstation (trainer gap, above), with two wrong answers of the set tried there.
- The asd-ste100 linter (`ste-lint.py`) is not installed on this machine, so the learner texts are not
  linted.
- The cold read (step 8): a fresh reader does it next.

## Stretch step 4 (added 2026-12-17, not checked)

A `TreeMap` sorts its keys, so `TaxpayerYear` must say how two keys order: implement
`Comparable<TaxpayerYear>` with a `compareTo` (taxpayer id, then year), or the map is given a `Comparator`.
Without either, the first `put` throws `ClassCastException`.
