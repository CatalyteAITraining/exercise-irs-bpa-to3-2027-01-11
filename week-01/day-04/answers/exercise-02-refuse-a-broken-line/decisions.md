# Exercise 2, Read a return file and refuse a broken line: the answer's decisions

For the trainer, and for a learner after trying. The quotes are from the day's reading, day 4's
`curated.md`, by section and line; day 3's by its own. Every line, name, id and amount is made up for
the course.

## Run it

In a terminal in the exercise folder, `week-01/day-04/exercise-02-refuse-a-broken-line`:

```sh
sh ../answers/exercise-02-refuse-a-broken-line/commands.sh
```

It works in any clone. It copies the supplied start into a temporary folder, puts this answer over it,
runs the commands the steps give (`./mvnw -q compile`, `java -cp target/classes returns.Main`, `./mvnw
test`), and ends with the check's `Done:` line. `Main` stops on line 27 with the answer's exception, as
the core asks; the script does not count that run's exit code. Your own folder is not touched.

Last passed: 2026-12-15, on the course team's Linux machine (OpenJDK 21.0.13, Maven 3.9.12 through the
wrapper), outside a workstation. **Trainer gap:** the run on the Google Cloud Workstation, where the
learners work, has not been done. Run `java Check.java` once there before the day (it runs Maven five
times: one build and four test runs), and try two wrong answers of the set below there (the reader with
no try, and the test with no `assertEquals` after `assertThrows`). The check sees whether `read` closes
the file by listing the program's open files in `/proc/self/fd`, which a workstation, being Linux, has;
on a system without that folder it judges closing from `ReturnFile.java`'s text alone.

## What changed after the outside review (2026-12-15)

An outside Java reviewer timed the core at 55 minutes against a limit of 45, and found four gaps in the
check. The session agreed these changes:

- `MalformedLineException.java` is supplied with its package, fields, accessors and the constructor's
  signature. The learner adds `extends RuntimeException` and writes the constructor's body. The
  exception now takes and keeps the `NumberFormatException` as its cause (section 13's
  `BatchFailedException`, lines 521 and 526 to 527).
- Test first: after line 27's failure, the learner chooses a malformed balance due, writes its test,
  sees it fail (`./mvnw test`, `Failures: 1`), then writes `amount`. Line 27, the second amount field
  and the missing-file case stay.
- The check accepts a subtype of `MalformedLineException` (`isInstance`), as `assertThrows` does. Each
  wrong version changes one behaviour of `fromLine` for a broken balance due and keeps everything else,
  the cause and the exception's type among them; it is put in at the conversion (the learner's
  `fromLine` renamed, a new `fromLine` that calls it), so the learner's other methods, and tests of
  them, still build. Closing is judged by behaviour, the encoding by a good name outside ASCII and by
  any mention of UTF-8 in `ReturnFile.java`, so a helper method and a constant of any name pass.
- The stretch reads with `BufferedReader.readLine()`, one line at a time, and reads the saved JSON back
  from the file.

## What changed after the learning-practice review (2026-12-16)

The review against the TO3 learning-practices pilot asked for less hand-holding, one decision with a
reason, and the day's JSON point in the core. These changed:

- Steps 2 to 5 give a goal, then a collapsed hint, then one way to write it, in place of a table of
  parts. The scenario no longer names a mainframe abend code (2026-12-17): the library has no IBM source for it.
- Step 5 asks where to catch (`Main`, `read` or `fromLine`) and one sentence on why, in a new
  `decisions.txt`. The check needs a method after `catch is in:` and six words or more after `why:`;
  it does not judge the place, since only a catch where the field is known passes the rest.
- New step 6: a record `ReturnJson` of six `String` parts with `of(TaxReturn)`, and `ReturnJsonTest`,
  which writes R-3001 with Jackson, finds `"balanceDue":"0.00"` and reads it back equal. The check
  calls `of` on a return you are not shown whose income is `1E+3`: `toString()` gives `1E+3` and is
  refused, `toPlainString()` gives `1000`. "Finished early?" item 2 now builds on step 6's record.
- The supplied start now prints `Not yet: 10 left.` The answer set below was recorded on 2026-12-15,
  before these steps; each of its wrong cases still gives the lines shown, and each right case's
  `Done:` line now also says that `ReturnJson` keeps money as plain digits, with one more test passed.
- Checked 2026-12-16: the answer's `commands.sh` prints `Done:` ("3 test(s) passed"), and `ReturnJson`
  with `income().toString()` gives `Not yet: 1 left.`: ReturnJson.of on a return you were not shown,
  income 1E+3 (1000): income is "1E+3", not "1000". Write each amount with toPlainString(), which gives
  plain digits and never a power of ten (step 6).

## What changed after the Week 1 exercises review (2026-12-18)

- The JSON step (step 6) is now "Finished early?" item 2: the afternoon held try-with-resources, an
  exception of your own, a test first, a choice of where to catch, and JSON. The old item 2 (the JSON
  file) is item 3 and builds on it; the research item is item 4. Step 7 is now step 6. The core
  answer no longer holds `ReturnJson` and `ReturnJsonTest`; they are in `stretch/`.
- `Check.java` checks `ReturnJson` and `ReturnJsonTest` only when the learner has written them, so
  the supplied start prints `Not yet: 8 left.` and the core gives `Done:` with no JSON. Checked
  2026-12-18 on the course team's Linux machine: the start prints `Not yet: 8 left.`; `commands.sh`
  ends `Done: ... and 2 test(s) passed ...`; the answer with the stretch over it ends `Done: ...
  ReturnJson keeps money as plain digits and your JSON test passed; and 4 test(s) passed ...`.
- Step 5 no longer says that only one place knows both the field and the text, which gave the
  choice away. It asks what each place has in hand when the exception reaches it, and says to open
  the hint only after writing `decisions.txt`. "Afterwards, together" question 3 no longer asks which
  other place could name the field; it compares two learners' choices.
- "What you need to know first" defines superclass and subtype, and opens with four one-line COBOL
  bridges: OPEN and CLOSE, an `IS NUMERIC` edit, an abend, a test deck.
- The reset line gives the whole path, `week-01/day-04/exercise-02-refuse-a-broken-line`, for
  Day 1's `reset.py`, which finds a folder by its day's path.

The 2026-12-16 notes below describe step 6 as it was then.

## What the starting files do

- `TaxReturn` and `FilingStatus` are the reading's anchor, made `public` in package `returns`. The
  compact constructor refuses a `null` part with `NullPointerException` and a negative amount with
  `IllegalArgumentException`.
- `ReturnFile.read` returns `List.of()`. `ReturnFile.fromLine` is section 17's `fromLine`, which
  "trusts every line" (line 711). The imports `read` needs are already in the file.
- `MalformedLineException`: the class with no `extends`, its two `private final` fields, `getField()` and
  `getValue()`, and the constructor `public MalformedLineException(String field, String value, Throwable
  cause)` whose body sets both fields to `null` (a `final` field must be set, so the start builds).
- `returns.txt`: 50 lines, `R-3001` to `R-3050`, made by a seeded script; line 27, `R-3027`, has the
  income `52,400.00`, a comma a mainframe's edited amount could carry. No line is negative or short.
- `Main` prints `Returns read: N` and the first return. At the start: `Returns read: 0`, `First: none`.
- `ReturnFileTest.fromLine_readsAGoodLine` passes at the start and must still pass.
- `pom.xml` declares `tools.jackson.core:jackson-databind:3.0.3` for the stretch only. The core builds
  and passes with no Jackson call.

What each run printed (2026-12-15):

| After | `Main` | `./mvnw test` |
|---|---|---|
| The start (step 1) | `Returns read: 0`, `First: none` | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` |
| Step 2, the try-with-resources | `Exception in thread "main" java.lang.NumberFormatException: Character , is neither a decimal digit number, decimal point, nor "e" notation exponential mark.`, then `at returns.ReturnFile.fromLine(ReturnFile.java:41)` and `at returns.ReturnFile.read(ReturnFile.java:29)`; no `Returns read` line | |
| Step 3, the exception | `./mvnw -q compile` prints nothing | |
| Step 4, the test, before `amount` | | `Tests run: 2, Failures: 1, Errors: 0, Skipped: 0`, `BUILD FAILURE`; `ReturnFileTest.fromLine_refusesABalanceDueThatIsNotANumber:27 Unexpected exception type thrown, expected: <returns.MalformedLineException> but was: <java.lang.NumberFormatException>` |
| Step 5, `amount` | `Exception in thread "main" returns.MalformedLineException: income is not a number: 52,400.00`, then `at returns.ReturnFile.amount(ReturnFile.java:56)`, `at returns.ReturnFile.fromLine(ReturnFile.java:42)`, and `Caused by: java.lang.NumberFormatException: Character , is neither a decimal digit number, decimal point, nor "e" notation exponential mark.` | `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` |

`prediction.txt`: `predicted:` takes `50`, `49` or `stops` (any case); a learner's prediction is not
wrong. Most will predict `49` or `50`; the right reading is `stops`, as "a short line or a bad amount
would throw from inside it" (section 17, line 711). `seen:` is `java.lang.NumberFormatException` (or
without `java.lang.`).

## Each change, its reason, and the line it rests on

| Change | Reason | Reading |
|---|---|---|
| `read`: `try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) { return lines.map(ReturnFile::fromLine).toList(); }` | `Files.lines` holds the file open until the stream closes; the try closes it, also when line 27 throws | § 17, line 673: "This method must be used within a try-with-resources statement or similar control structure ..."; § 14, line 550: resources are "closed automatically ... after execution of the `try` block"; § 14, line 597: "A file reader in a try-with-resources is closed the same way when a line in the middle throws." |
| The charset named | No reader has to know the default | § 16, line 662: "Write `StandardCharsets.UTF_8` anyway, so no reader has to know the default." |
| `read` keeps `throws IOException` | A missing file is outside the program; the caller can act on it | § 11, line 441: "a missing file is outside the program and a caller can act on it, so it stays the library's checked `IOException`." |
| `MalformedLineException extends RuntimeException`; the constructor `super(field + " is not a number: " + value, cause)`, then the two fields | The log's reader needs which field and which value; fields let a test read them without parsing the message; the cause keeps what `new BigDecimal` said | § 12, line 447: "the log's reader needs which return, which rule, and what value broke it"; line 490: "The fields let a caller or test read the parts without parsing the message."; § 13, line 521: wrap "keeping the original as its *cause*", and lines 526 to 527, `super(message, cause)` |
| Unchecked | The code that parses the line cannot repair it; and a checked one cannot leave the lambda in `lines.map(...)` (seen: `incompatible thrown types returns.MalformedLineException in functional expression`) | § 11, line 441: "A broken rule can't be fixed by the code that ran the check, so today's rule exception is unchecked"; The trade-off, line 786: "A checked exception that can be thrown in the body of the lambda expression may cause a compile-time error" |
| The test before `amount`, and seen to fail | Test first: the failure shows the test can see the fault | Day 3, section 1, line 90: "write a test for the next behavior and see it fail before the code for it exists" |
| The test: `assertThrows(MalformedLineException.class, () -> ReturnFile.fromLine(line))`, then `assertEquals` on `getField()` and `getValue()` | `assertThrows` passes on the type alone; the two asserts pin the parts | § 15, lines 603 and 605: "Today's tests check that the right exception is thrown, carrying the right parts."; "The user guide's example checks the returned exception with `assertEquals`" |
| `amount(field, text)`: catch `NumberFormatException e`, throw `MalformedLineException(field, text, e)` | Catch where the code knows the field's name and text, the narrowest type; pass the caught exception as the cause | § 13, line 498: "catch the most specific exception class possible" |

The test's line breaks `balanceDue`, not `income`, so the test covers the field line 27 does not. The
answer's balance due is `1,250.00`; any text `new BigDecimal` refuses is right.

## What else the check accepts

- `Files.newBufferedReader(file, StandardCharsets.UTF_8)` in the try's parentheses, with a `readLine`
  loop; `var lines = Files.lines(...); try (lines) { ... }`; a helper method that opens the stream,
  closed by `read`'s try; a helper that reads the lines inside its own try-with-resources; the charset
  as `UTF_8` by a static import or as a constant of any name set to `StandardCharsets.UTF_8`.
- `MalformedLineException extends IllegalArgumentException`; `amount` throwing a subclass of
  `MalformedLineException`; the constructor's third part declared `NumberFormatException cause`.
- Any message that holds the field and the value; a test that checks the whole message with
  `assertEquals`, or the cause as well as the field and the value.
- More tests of the learner's own, of other methods of `ReturnFile` among them, when they pass. A test
  that calls `read` on a file of its own. The stretch, any of it or none.
- Not accepted: `Files.readAllLines` with no try-with-resources in `ReturnFile.java`, which does not
  practise it (the reviewer: "Requiring try-with-resources for this exercise is reasonable").

## Each requirement and the clause that checks it

| What the README asks | Clause in `Check.java` |
|---|---|
| Step 2: `predicted:` one of `50`, `49`, `stops` | `checkPrediction`: blank, and a value not one of the three, each get their own line |
| Step 2: `seen:` the exception step 2 printed | `checkPrediction`: blank; `MalformedLineException` (the later exception); any other name: each gets its own line |
| `returns.txt` as supplied | `givenFileIntact`: SHA-256 of the file's text with its line endings made LF, so a checkout that writes CRLF still matches |
| Step 2: one return a line, in order, read as UTF-8 | `checkRead`: `read` on 4 good lines not shown (each status, a `0.00` income, a `0.00` balance, `120000.50`, and the name `Renée Müller`, which comes out wrong in any other encoding), compared part by part, amounts by `compareTo` |
| Step 2: the file closed | `checkRead`, `leftOpen`: after `read` returns, and after a broken line stops it, no entry of `/proc/self/fd` points to the file |
| Step 2: a missing file gives `IOException` | `checkRead`: `read` on a file that does not exist; a list returned, and another exception type, each get their own line |
| Step 2: try-with-resources, the encoding named | `checkSource`: `ReturnFile.java`, comments taken out, holds `try (`; with none, `Files.readAllLines`, an opened stream, and nothing each get their own line. It mentions `UTF_8` or `"UTF-8"`; with neither, another `StandardCharsets` constant and no encoding each get their own line |
| Step 3: unchecked; the constructor and the two methods; the parts and the cause kept; the message | `checkException`: extends `RuntimeException` (no exception yet, and a checked one, each get their own line); a public constructor `(String, String, T)` that takes a `NumberFormatException`, `getField()`, `getValue()`; `("income", "48,200.00", cause)` gives both parts back and `getCause()` is that cause; the message holds both |
| Step 5: each broken amount refused with its field, its value and the cause | `checkRead`: `returns.txt` (line 27, `income`, `52,400.00`), 3 lines not shown (line 2, `balanceDue`, `3400.5O`, a letter O), 2 lines not shown (line 1, `income`, blank). A list returned (skipped or let through), an exception that is not a `MalformedLineException` or a subtype, a wrong field, a wrong value, a cause that is not the `NumberFormatException`: each its own line |
| Step 4: the given test and the learner's tests run and pass | `checkTests`: Surefire reports; the given test missing, skipped or failed; the learner's tests skipped or failed (the line says step 4's test fails until step 5 is written); no test of the learner's own |
| Step 4: the test pins the type, the field and the value | `runAgainst`: the project copied; in `ReturnFile.java`, the learner's `fromLine` renamed `fromLineBeforeTheCheck` and a `fromLine` added that calls it and changes one thing for a broken balance due: lets the `NumberFormatException` cause out; names the field `amount`; carries the whole line as the value. The last two keep the learner's exception type and cause, made with the learner's three-part constructor. A good line and a broken income go through as the learner's code gives them, and every other method of the learner's stays, so each of the learner's tests builds. On each, one of the learner's own tests that passed on the learner's code must fail; the given test does not count. As only the refusal of a broken balance due changes, a test that fails is one that tests that refusal |

The check deletes `target/` before it builds, so it reads only what this build makes.

## The answer set

Each case is a fresh copy of the exercise folder with the change named, run with `java Check.java`
(2026-12-15). The line is the check's summary line, then the lines it listed.

| Case | What the check printed |
|---|---|
| The start | `Not yet: 6 left.`: prediction.txt, "predicted": type 50, 49 or stops after the colon, before you run Main in step 2. Any of the three is accepted (step 2).; prediction.txt, "seen": type the name of the exception on the first line Main printed in step 2, after "Exception in thread "main"" (step 2).; MalformedLineException is not an exception yet. Add extends RuntimeException to the line public class MalformedLineException (step 3).; ReturnFile.read gives an empty list for a file of 4 good lines you were not shown. Read the file's lines inside try-with-resources and turn each into a return with fromLine (step 2).; ReturnFile.java: no try-with-resources opens the file. Open it with Files.lines(file, StandardCharsets.UTF_8) in the parentheses after try (step 2).; ./mvnw test ran only the given test. Write the test of step 4: a line whose balance due is not a number, refused with MalformedLineException (step 4). |
| The answer | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| Reader skips a broken line (a filter that drops each line fromLine throws on) | `Not yet: 1 left.`: ReturnFile.read gives 49 returns for src/main/resources/returns.txt (line 27, R-3027: the income "52,400.00", not a number), and no exception: the broken line was let through or skipped. Refuse it with MalformedLineException (step 5). |
| amount throws a plain IllegalArgumentException with the same message | `Not yet: 2 left.`: ReturnFile.read on src/main/resources/returns.txt (line 27, R-3027: the income "52,400.00", not a number) stopped with java.lang.IllegalArgumentException, not MalformedLineException. Your own exception carries the field and the value: throw new MalformedLineException(field, text, e) there (step 5).; ./mvnw test: your test ReturnFileTest.fromLine_refusesABalanceDueThatIsNotANumber failed on your own code. Step 4's test fails until step 5 is written; after step 5 it must pass. The lines below this list say what it expected (step 5). |
| The constructor left setting null (step 3 not finished, the rest done) | `Not yet: 2 left.`: new MalformedLineException("income", "48,200.00", cause) gives getField() null and getValue() null, not "income" and "48,200.00". In the constructor, set this.field = field; and this.value = value; in place of the two lines that set null (step 3).; ./mvnw test: your test ReturnFileTest.fromLine_refusesABalanceDueThatIsNotANumber failed on your own code. Step 4's test fails until step 5 is written; after step 5 it must pass. The lines below this list say what it expected (step 5). |
| The constructor passes only the message to super, no cause | `Not yet: 1 left.`: new MalformedLineException("income", "48,200.00", cause).getCause() is null. Pass the cause to super(...) after the message: super(message, cause), as section 13's BatchFailedException does (step 3). |
| amount passes null as the cause | `Not yet: 1 left.`: ReturnFile.read on src/main/resources/returns.txt (line 27, R-3027: the income "52,400.00", not a number): MalformedLineException's getCause() is null, not the NumberFormatException that new BigDecimal threw. In the catch, pass e as the third part: throw new MalformedLineException(field, text, e) (step 5). |
| amount passes value and field the other way round | `Not yet: 2 left.`: ReturnFile.read on src/main/resources/returns.txt (line 27, R-3027: the income "52,400.00", not a number): MalformedLineException names the field "52,400.00", not "income". Name the field as the record names it: income or balanceDue (step 5).; ./mvnw test: your test ReturnFileTest.fromLine_refusesABalanceDueThatIsNotANumber failed on your own code. Step 4's test fails until step 5 is written; after step 5 it must pass. The lines below this list say what it expected (step 5). |
| amount passes the value with its comma taken out | `Not yet: 2 left.`: ReturnFile.read on src/main/resources/returns.txt (line 27, R-3027: the income "52,400.00", not a number): MalformedLineException names the value "52400.00", not "52,400.00". Pass the field's text as the line holds it (step 5).; ./mvnw test: your test ReturnFileTest.fromLine_refusesABalanceDueThatIsNotANumber failed on your own code. Step 4's test fails until step 5 is written; after step 5 it must pass. The lines below this list say what it expected (step 5). |
| Exception message is "bad line" | `Not yet: 1 left.`: new MalformedLineException("income", "48,200.00", cause).getMessage() is "bad line". Pass super(...) a message that holds the field and the value, so a stack trace shows both (step 3). |
| Exception checked (extends Exception), throws added to amount and fromLine | `Not yet: the project does not build. Each [ERROR] line above names a file, then [line,column]: the line number, then the place in the line. Fix the first one. Then run java Check.java again.`, after `[ERROR] src/main/java/returns/ReturnFile.java:[29,30] incompatible thrown types returns.MalformedLineException in functional expression` |
| read returns Files.lines(...).map(...).toList() with no try | `Not yet: 2 left.`: ReturnFile.read leaves the file open after it returns. Open the file in the parentheses after try, so Java closes it when the block ends, also when a line throws (step 2).; ReturnFile.java opens the file with no try-with-resources. The stream holds the file open until it is closed: open it in the parentheses after try, so it is closed when the block ends (step 2). |
| read with no try, and an unused method of ReturnFile holds a try-with-resources (the reviewer's case) | `Not yet: 1 left.`: ReturnFile.read leaves the file open after it returns. Open the file in the parentheses after try, so Java closes it when the block ends, also when a line throws (step 2). |
| read uses Files.readAllLines(file, UTF_8) | `Not yet: 1 left.`: ReturnFile.java reads the file with Files.readAllLines. This exercise practises try-with-resources: read the lines with Files.lines in the parentheses after try (step 2). |
| Try-with-resources with Files.lines(file), no encoding | `Not yet: 1 left.`: ReturnFile.java names no encoding. Name it where you open the file: Files.lines(file, StandardCharsets.UTF_8) (step 2). |
| Files.lines(file, CHARSET), CHARSET a constant set to StandardCharsets.ISO_8859_1 | `Not yet: 2 left.`: ReturnFile.read on a file of 4 good lines you were not shown: return 2 (R-4102) has the name "RenÃ©e MÃ¼ller", not "Renée Müller". The file is UTF-8: name StandardCharsets.UTF_8 where you open it (step 2).; ReturnFile.java names the encoding StandardCharsets.ISO_8859_1. The file is UTF-8: name StandardCharsets.UTF_8 where you open it (step 2). |
| read wraps a missing file's IOException in a RuntimeException | `Not yet: 1 left.`: ReturnFile.read on a file that does not exist stopped with java.lang.RuntimeException, not an IOException. A missing file stays the library's checked IOException, which read declares: let it go to the caller (step 2). |
| read gives an empty list for a missing file | `Not yet: 1 left.`: ReturnFile.read on a file that does not exist gives a list of 0 returns, with no exception. Let the IOException go to the caller: the method declares throws IOException (step 2). |
| Only income goes through amount; balanceDue stays new BigDecimal | `Not yet: 2 left.`: ReturnFile.read on a file of 3 lines you were not shown (line 2, R-4202: the balanceDue "3400.5O", not a number) stopped with java.lang.NumberFormatException, which names neither the field nor the value. Catch it where the amount is made, throw new MalformedLineException(field, text, e) there (step 5).; ./mvnw test: your test ReturnFileTest.fromLine_refusesABalanceDueThatIsNotANumber failed on your own code. Step 4's test fails until step 5 is written; after step 5 it must pass. The lines below this list say what it expected (step 5). |
| The test written, step 5 not yet (amount not written): step 4's red | `Not yet: 2 left.`: ReturnFile.read on src/main/resources/returns.txt (line 27, R-3027: the income "52,400.00", not a number) stopped with java.lang.NumberFormatException, which names neither the field nor the value. Catch it where the amount is made, throw new MalformedLineException(field, text, e) there (step 5).; ./mvnw test: your test ReturnFileTest.fromLine_refusesABalanceDueThatIsNotANumber failed on your own code. Step 4's test fails until step 5 is written; after step 5 it must pass. The lines below this list say what it expected (step 5). |
| The learner's test marked @Disabled | `Not yet: 1 left.`: ./mvnw test skipped ReturnFileTest.fromLine_refusesABalanceDueThatIsNotANumber. Take away what stops it, such as @Disabled, so your test runs (step 4). |
| Test asserts nothing beyond assertThrows's type | `Not yet: 1 left.`: Your tests all pass when fromLine throws MalformedLineException naming the field "amount" for a balance due that is not a number, not balanceDue. After assertThrows, check the field the exception carries with assertEquals (step 4). |
| Test asserts the type and that the cause is not null (the reviewer's case) | `Not yet: 1 left.`: Your tests all pass when fromLine throws MalformedLineException naming the field "amount" for a balance due that is not a number, not balanceDue. After assertThrows, check the field the exception carries with assertEquals (step 4). |
| Test asserts the field, not the value | `Not yet: 1 left.`: Your tests all pass when fromLine throws MalformedLineException carrying the whole line as its value, not the field's text. After assertThrows, check the value the exception carries with assertEquals (step 4). |
| Test asserts the value, not the field | `Not yet: 1 left.`: Your tests all pass when fromLine throws MalformedLineException naming the field "amount" for a balance due that is not a number, not balanceDue. After assertThrows, check the field the exception carries with assertEquals (step 4). |
| Test of a broken income only (9,100.00), not the balance due step 4 asks for | `Not yet: 1 left.`: Your tests all pass when fromLine lets NumberFormatException out for a balance due that is not a number, and never throws MalformedLineException. In your test, call ReturnFile.fromLine on a line whose balance due is not a number, inside assertThrows(MalformedLineException.class, ...) (step 4). |
| Test assertThrows(Exception.class, ...) only | `Not yet: 1 left.`: Your tests all pass when fromLine lets NumberFormatException out for a balance due that is not a number, and never throws MalformedLineException. In your test, call ReturnFile.fromLine on a line whose balance due is not a number, inside assertThrows(MalformedLineException.class, ...) (step 4). |
| Test's assertThrows wraps a lambda that throws the exception itself, no call to ReturnFile | `Not yet: 1 left.`: Your tests all pass when fromLine lets NumberFormatException out for a balance due that is not a number, and never throws MalformedLineException. In your test, call ReturnFile.fromLine on a line whose balance due is not a number, inside assertThrows(MalformedLineException.class, ...) (step 4). |
| Test checks the whole message with assertEquals (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| Test checks the field, the value and the cause (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| A balance due with a letter O, 1O0.00, in the test (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| An extra public method in ReturnFile and a test of it (right; the reviewer's coupling case) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 3 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| Test calls read on a temporary file of the broken line (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| Files.newBufferedReader in the try, a readLine loop (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| var lines = Files.lines(...); try (lines) { ... } (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| A helper opens the file, read closes it in its try (right; the reviewer's case) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| A helper reads the file inside its own try-with-resources (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| Files.lines(file, UTF_8) by a static import (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| Exception extends IllegalArgumentException (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| amount throws a subtype of MalformedLineException (right; the reviewer's isInstance case) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| The constructor's third part declared NumberFormatException cause (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| The answer with the stretch over it (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 3 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| returns.txt line 27 changed to 52400.00 | `Not yet: 1 left.`: src/main/resources/returns.txt is not as it was supplied. Keep line 27 broken: your reader must refuse it. Get the file back with: git restore src/main/resources/returns.txt (step 2). |
| returns.txt with every line ended CRLF (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| prediction.txt as given | `Not yet: 2 left.`: prediction.txt, "predicted": type 50, 49 or stops after the colon, before you run Main in step 2. Any of the three is accepted (step 2).; prediction.txt, "seen": type the name of the exception on the first line Main printed in step 2, after "Exception in thread "main"" (step 2). |
| predicted: maybe, seen: returns.MalformedLineException | `Not yet: 2 left.`: prediction.txt, "predicted": "maybe" is not one of 50, 49 or stops. Type one of the three (step 2).; prediction.txt, "seen": returns.MalformedLineException is not the exception step 2's run printed, before your own exception of steps 3 to 5. Copy the name from the first line of step 2's output, after "Exception in thread "main"" (step 2). |
| predicted: Stops, seen: NumberFormatException (right) | `Done: ReturnFile.read reads a file you were not shown inside try-with-resources, as UTF-8, and closes it; it refuses line 27 of returns.txt and two broken lines you were not shown with MalformedLineException, which names the field and the value and keeps the NumberFormatException as its cause; and 2 test(s) passed, yours among them, each wrong version of fromLine failing one of yours.` |
| A missing ; in amount | `Not yet: the project does not build. Each [ERROR] line above names a file, then [line,column]: the line number, then the place in the line. Fix the first one. Then run java Check.java again.`, after `[ERROR] src/main/java/returns/ReturnFile.java:[54,40] ';' expected` |

From a fresh clone tagged `start` (2026-12-15): the check printed `Not yet: 6 left.`; `commands.sh`
ended with `Done:`; the answer copied into the folder gave `Done:`; then `python3 ../../../reset.py
exercise-02-refuse-a-broken-line` printed `exercise-02-refuse-a-broken-line is back as it was supplied.`
and the check printed `Not yet: 6 left.` again. With `start` on the commit before day 4 was added (a
clone made before the day, given it by `git pull`), the reset restored the folder from `HEAD` and the
check again printed `Not yet: 6 left.`.

## The stretch, in `stretch/`

Not needed for `Done:`. Copied over the answer, it still prints `Done:` (the set above).

- `Batch.readGood`: a `BufferedReader` from `Files.newBufferedReader(file, StandardCharsets.UTF_8)` in a
  try-with-resources, and a `readLine` loop that holds one line at a time, not the whole file (the
  reviewer: the earlier `for (String line : lines.toList())` kept every raw line as well as the good
  records). `readLine` gives "A String containing the contents of the line, not including any
  line-termination characters, or null if the end of the stream has been reached without reading any
  characters" (Java 21's `BufferedReader` page); the README quotes its last clause. The catch sits
  around one line's `fromLine`, the loop of section 13's `Batch.run`, so the run sets the line aside
  and reads the next. `Main` printed `set aside: income is not a number: 52,400.00`, `Returns read:
  49`, `First: R-3001 Avery Eastwood, income 117478.05, balance due 0.00`. The catch sits around one
  line, not around `read` in `Main`: there the whole read is lost, and "A batch that stops on its first
  bad record is no use" (§ 13, line 496). A loop, not a stream: The trade-off, line 784, "which is why
  section 13's batch is a loop".
- `ReturnJson` and `ReturnJsonTest`: Jackson 3.0.3, `new ObjectMapper()` "create once, reuse" (§ 19,
  line 737); `writeValueAsString`, the text saved with `Files.write` (§ 17, line 675), read back from
  the file with `Files.readString(saved, StandardCharsets.UTF_8)` and `readValue(fromFile,
  ReturnJson[].class)`, so the test checks what is on disk, not the text in memory (the reviewer's
  change); the array compared as `List.of(back)`; money as strings (§ 18, line 729). `./mvnw test`
  printed `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`; `target/good-returns.json` starts
  `[{"id":"R-3001","name":"Avery Eastwood","status":"S","income":"117478.05","balanceDue":"0.00","received":"2027-05-01"}`.
  The JSON is written in a test, not in `Main`, because `java -cp target/classes` has no Jackson on its
  class path, and `./mvnw test` puts it there. `Files.readString` is not in the reading; the step says
  in one clause what it does.

## The cold read (2026-12-15)

A fresh reader (Opus 5.5, medium effort), given only the learner's folder and the reading's sections
10 to 17 and Wednesday's section 1, did the core from a fresh copy and reached `Done:`. Its estimate
for a cold learner: about 45 minutes (preamble 6, before step 1 2, steps 3, 9, 5, 9, 9, 2), 50 to 55
with one brace or import mistake. Every "You should see" matched. Its "cannot tell" items, each fixed
in the README: sections 6 and 17 cited where only 17 was given (now section 17); the comment at the
end of the class line, which step 3 did not say to delete (now it does); `Main` run in step 5 with no
compile (now says `./mvnw test` built it); step 4's `[ERROR]` lines after `BUILD FAILURE` and step 5's
`... 12 more` (both now explained); in the stretch, the class around `readGood`, the imports, the
status and date conversions, and item 2's use of item 1 (all now given). Words it met first in earlier
days (lambda, compact constructor, enum, arrange-act-assert) are taught on days 2 and 3.

## Not done here

- The run on the workstation (trainer gap, above).
- The asd-ste100 linter (`ste-lint.py`) is not installed on this machine, so the learner texts are not
  linted.
