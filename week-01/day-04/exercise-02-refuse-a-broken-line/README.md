# Exercise 2: Read a return file and refuse a broken line

**Goal:** After this exercise, you can read a file of return lines inside try-with-resources, write a failing test for a broken line before the code, refuse the line with an exception that names its field and value and keeps its cause, and choose where to catch it.

**Scenario:** A batch file of 50 returns arrives, one return a line. Line 27 holds an income with a comma in it, `52,400.00`, and `new BigDecimal` cannot read it. In Java, `new BigDecimal` refuses it with a `NumberFormatException`. The batch must stop on that line with a message that says which field and which value broke it. The course made up every line, name and amount in the file.

**Errors are part of it.** You'll see stack traces and a failing test on the way, and step 4 asks for one. Reading what they say is the skill this exercise practices, so read each message before you change anything.

**Where you work:** the folder `week-01/day-04/exercise-02-refuse-a-broken-line` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project: `java Check.java` prints `Not yet: 8 left.` To get the files again, run this in the terminal in the exercise folder: `python3 ../../../reset.py week-01/day-04/exercise-02-refuse-a-broken-line`. It removes your changes here.

**What you have:**

- In `src/main/java/returns`, package `returns`:
  - `TaxReturn`: the record of today's reading: id, name, filing status, income, balance due and the date received. Its compact constructor refuses a missing part or a negative amount. Do not change it.
  - `FilingStatus`: the enum `S`, `J`, `H`.
  - `ReturnFile`: `read`, which returns an empty list (you fill it in), and `fromLine`, the reading's section 17 `fromLine`, which splits a line on `|` and makes a `TaxReturn`.
  - `MalformedLineException`: its two fields, the two methods that return them, and its constructor's first line. You make it an exception and finish the constructor (step 3).
  - `Main`: reads `returns.txt` with `ReturnFile.read` and prints how many returns it read, and the first one.
- `src/main/resources/returns.txt`: 50 lines, `R-3001` to `R-3050`, each `id|name|status|income|balanceDue|received`, such as `R-3001|Avery Eastwood|S|117478.05|0.00|2027-05-01`. Do not change it.
- In `src/test/java/returns`: `ReturnFileTest`, with one given test that passes. You add yours beside it.
- `prediction.txt`, for step 2, `decisions.txt`, for step 5, and `Check.java`, the check.
- `pom.xml` declares JUnit 5, and Jackson 3, the JSON library of "Finished early?" item 2 (group `tools.jackson.core`, package `tools.jackson.databind`).
- Today's reading, sections 10 to 17, from "10. Follow an exception up the calls" to "17. Read a file of returns", and sections 18 and 19 for "Finished early?". "Section" below means the reading's numbering.

**What you need to know first:**

From COBOL, in one line each:

- A try-with-resources is your OPEN and CLOSE around a read loop, except that Java writes the CLOSE for you, and runs it even when a line fails.
- `new BigDecimal(text)` is a numeric edit on a field, such as `IF WS-INCOME IS NUMERIC`, built into the conversion: text that is not a number is refused at once, with an exception, instead of being moved into the field.
- An exception is like an abend (Tuesday's bridge), except that a method that called the failing one can catch it, and choose to stop, skip the record or report it.
- A unit test is one case of a test deck, kept with the program and run on every build.

In Java:

- `Files.lines(file, StandardCharsets.UTF_8)` gives the file's lines as a `Stream<String>`. It holds the file open until the stream is closed: "This method must be used within a try-with-resources statement" (section 17). The second argument names the encoding (section 16).
- `try (Stream<String> lines = ...) { ... }` is a try-with-resources: Java closes `lines` when the block ends, also when a line in it throws (section 14).
- `lines.map(ReturnFile::fromLine).toList()` calls `fromLine` on each line and gives back the returns as a list, in the file's order (section 17).
- `try { ... } catch (NumberFormatException e) { ... }` runs the `catch` block when the `try` block throws that type (section 10). `throw new SomeException(...)` throws one.
- An exception class of your own extends `RuntimeException` and keeps its parts in `private final` fields (section 12). The class that a class extends is its **superclass**: here, `RuntimeException` is the superclass of your exception, and your exception gets all of its methods, such as `getMessage()` and `getCause()`. `super(message, cause)` in its constructor calls the superclass's constructor: it gives `RuntimeException` the message and the exception that caused it; `getCause()` gives the cause back, and a stack trace prints it after `Caused by:` (section 13's `BatchFailedException`).
- `assertThrows(SomeException.class, () -> call)` runs the call. It passes when the call throws that type or a subtype of it. A **subtype** is a class that extends the type, directly or through other classes: `MalformedLineException` is a subtype of `RuntimeException`, so `assertThrows(RuntimeException.class, ...)` also passes on it. It returns the exception, so you can check its parts with `assertEquals` (section 15).
- Test first, from Wednesday's reading, section 1: write the test for the next behaviour, and see it fail before the code for it exists.
- `./mvnw -q compile` builds the project (`-q`: print only errors). `java -cp target/classes returns.Main` runs `Main` from `target/classes`, where Maven puts the built classes. `./mvnw test` builds the project and runs the tests.

**Done when:** `java Check.java` prints a line that starts `Done:`.

The check calls your code on `returns.txt`, on three files you are not shown (four good lines, a line with a balance due that is not a number, and a line with a blank income), and on a file that does not exist. Step 5's method refuses the blank income too: `new BigDecimal("")` also throws `NumberFormatException`. It sees whether `read` closes the file, and reads `ReturnFile.java` for the try-with-resources and the encoding. It reads `decisions.txt` (step 5). It runs `./mvnw test`: the given test and yours must pass. Then it runs your tests again against three wrong versions of `fromLine`, and one of your tests must fail on each. Keep these names and parameters:

| Class | What the check calls |
|---|---|
| `ReturnFile` | `public static List<TaxReturn> read(Path file) throws IOException` and `public static TaxReturn fromLine(String line)` |
| `MalformedLineException` | `public MalformedLineException(String field, String value, Throwable cause)`, `public String getField()`, `public String getValue()` and `getCause()`; the class extends `RuntimeException` |

The field is named as the record names it: `income` or `balanceDue`. The value is the field's text as the line holds it, such as `52,400.00`. Do not catch `IOException` in `read`: a file that does not exist must give its `IOException` to the caller of `read`.

### Before step 1.

Terminal:

```sh
java Check.java
```

The first run downloads Maven and the project's libraries (about a minute). You should see `Not yet: 8 left.` and one line for each thing left.

### Step 1. See what Main reads now

Why: you see the empty read and the one passing test before you change anything.

Terminal:

```sh
./mvnw -q compile
java -cp target/classes returns.Main
./mvnw test
```

They build the project, run `Main`, and run the given test.

You should see `Returns read: 0` and `First: none`. Then `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

### Step 2. Predict, then read the file inside try-with-resources

Why: `read` must give one return for each line of the file. `Files.lines` holds the file open, so it goes in a try-with-resources, which closes the file even when a line throws. Line 27 is broken, and this step shows what the given `fromLine` does with it.

First, in **File:** `prediction.txt`, write after `predicted:` what you expect `Main` to do once `read` reads every line: `50` (it reads 50 returns), `49` (it skips the broken line) or `stops`. Any of the three is accepted.

Then, in **File:** `src/main/java/returns/ReturnFile.java`, in `read`, in place of the comment `// Step 2: ...` and the line `return List.of();`, open the file's lines in a try-with-resources, in UTF-8, and return one return for each line, in the file's order. The imports are already at the top of the file.

<details><summary>Hint</summary>

The resource in the parentheses after `try` is a `Stream<String>` from `Files.lines`, with the encoding as its second argument. Inside the block, `map` each line with `ReturnFile::fromLine` and end with `toList()`.

</details>

<details><summary>Still stuck? One way to write it</summary>

```java
try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
    return lines.map(ReturnFile::fromLine).toList();
}
```

</details>

Terminal:

```sh
./mvnw -q compile
java -cp target/classes returns.Main
```

You should see a stack trace and no `Returns read` line: the read stopped. Your line numbers may differ:

```text
Exception in thread "main" java.lang.NumberFormatException: Character , is neither a decimal digit number, decimal point, nor "e" notation exponential mark.
	at java.base/java.math.BigDecimal.<init>(BigDecimal.java:608)
	at java.base/java.math.BigDecimal.<init>(BigDecimal.java:497)
	at java.base/java.math.BigDecimal.<init>(BigDecimal.java:903)
	at returns.ReturnFile.fromLine(ReturnFile.java:41)
	at java.base/java.util.stream.ReferencePipeline$3$1.accept(ReferencePipeline.java:197)
	... (8 more java.base lines: the stream and java.nio)
	at returns.ReturnFile.read(ReturnFile.java:29)
	at returns.Main.main(Main.java:13)
```

The `java.base` lines are Java's own calls, inside `BigDecimal` and the stream: you can skip them. Read the lines that start `at returns.`, top down. The numbers after `ReturnFile.java:` are lines of the code, not of `returns.txt`. The message names no line and no field.

Then:

1. Open `src/main/resources/returns.txt`.
2. Find line 27. `R-3027`'s income is `52,400.00`, with a comma.
3. In `prediction.txt`, write after `seen:` the exception's name from the first line: `java.lang.NumberFormatException`.
4. Leave `predicted:` as you wrote it. A wrong prediction is fine.

### Step 3. Make MalformedLineException an exception that keeps its cause

Why: the person who reads the log needs the field and the value that broke the line, and a caller or test reads them from the exception's fields without parsing the message (section 12). It is unchecked: the code that reads the line cannot repair it (section 11). It keeps the `NumberFormatException` as its cause, so the stack trace still shows what `new BigDecimal` said. The constructor and the methods are `public` because `Check.java` is in no package and calls them from outside package `returns`.

File: `src/main/java/returns/MalformedLineException.java`. The fields and the two methods are already written. Make the class an unchecked exception, and write the constructor's body so it passes a message holding the field and the value, and the cause, to its superclass, then sets both fields. Delete the `// Step 3` comments as you go.

<details><summary>Hint</summary>

Unchecked means it extends `RuntimeException` (section 11). In the constructor, `super(message, cause)` must come first; the two `this.... = ...;` lines replace the two that set `null`.

</details>

<details><summary>Still stuck? One way to write it</summary>

```java
public class MalformedLineException extends RuntimeException {
```

```java
    public MalformedLineException(String field, String value, Throwable cause) {
        super(field + " is not a number: " + value, cause);
        this.field = field;
        this.value = value;
    }
```

</details>

Terminal:

```sh
./mvnw -q compile
```

You should see no output: the project built.

### Step 4. Choose a second broken amount, and write a test that fails

Why: line 27 broke the income. The balance due goes through the same `new BigDecimal`, and no test covers it yet. You write its test first, and see it fail before the code exists: it fails now because `fromLine` lets `NumberFormatException` out, and step 5 makes it pass. `assertThrows` passes on the type alone, so two `assertEquals` lines pin the field and the value. The check runs your test against wrong versions of `fromLine`, and your test must fail on each.

First choose a balance due that `new BigDecimal` cannot read, such as `1,250.00` (a comma) or `1O0.00` (a letter O in place of a zero). Do not choose a negative number such as `-5.00`: that is a number, and `TaxReturn` refuses it with another exception. Do not put a `|` in it.

File: `src/test/java/returns/ReturnFileTest.java`. In place of the comment `// Step 4: write your test here.`, write one `@Test` method, laid out as arrange, act, assert: it makes a line whose balance due is yours, expects `fromLine` to throw `MalformedLineException`, and checks that the exception names the field `balanceDue` and your value. Start from this line, with your balance due in place of `BALANCE`:

```java
String line = "R-3998|Sky Example|S|9100.00|BALANCE|2027-04-17";
```

`assertThrows` and `assertEquals` are already imported at the top of the file.

<details><summary>Hint</summary>

`assertThrows(MalformedLineException.class, () -> ReturnFile.fromLine(line))` runs the call and returns the exception; keep it in a variable. Then two `assertEquals`, expected first: one on `e.getField()`, one on `e.getValue()`. Name the method after the case and the outcome, such as `fromLine_refusesABalanceDueThatIsNotANumber`.

</details>

<details><summary>Still stuck? One way to write it, with the balance due 1,250.00</summary>

```java
@Test
void fromLine_refusesABalanceDueThatIsNotANumber() {
    String line = "R-3998|Sky Example|S|9100.00|1,250.00|2027-04-17";

    MalformedLineException e = assertThrows(MalformedLineException.class,
            () -> ReturnFile.fromLine(line));

    assertEquals("balanceDue", e.getField());
    assertEquals("1,250.00", e.getValue());
}
```

</details>

Terminal:

```sh
./mvnw test
```

You should see `Tests run: 2, Failures: 1, Errors: 0, Skipped: 0` and `BUILD FAILURE`. Above them, your test's name and `Unexpected exception type thrown, expected: <returns.MalformedLineException> but was: <java.lang.NumberFormatException>`. Above the counts is the `NumberFormatException`'s own trace, and below `BUILD FAILURE` are `[ERROR]` lines such as `Failed to execute goal ... There are test failures.` and a `[Help 1]` link: that is how Maven reports a failed test. This failure is the one you want: the test can see the fault.

### Step 5. Choose where to catch, and refuse the line

Why: the `NumberFormatException` can be caught in three places: in `Main`, around the call to `read`; in `read`, around the stream; or in `fromLine`, where each amount is made. Your exception must name the field and its text.

First decide where the catch goes. For each of the three places, ask: when the `NumberFormatException` reaches it, what does the code there have in hand? Look at step 2's stack trace for the order of the calls. In **File:** `decisions.txt`, write after `catch is in:` the method you chose, and after `why:` one sentence on why that place, and not the other two. Open the hint only after you write it: the hint shows one choice.

Then, in **File:** `src/main/java/returns/ReturnFile.java`, catch the `NumberFormatException` there and throw your `MalformedLineException` with the field's name as the record names it (`income` or `balanceDue`), its text, and the caught exception as the cause. Both amounts must be refused.

<details><summary>Hint</summary>

A small method inside the class, `private static BigDecimal amount(String field, String text)`, can hold the `try` and the `catch` once. `fromLine` then calls it for `f[3]` and `f[4]` in place of `new BigDecimal(...)`.

</details>

<details><summary>Still stuck? One way to write it</summary>

```java
private static BigDecimal amount(String field, String text) {
    try {
        return new BigDecimal(text);
    } catch (NumberFormatException e) {
        throw new MalformedLineException(field, text, e);
    }
}
```

and in `fromLine`, `amount("income", f[3])` and `amount("balanceDue", f[4])` in place of the two `new BigDecimal(...)`.

</details>

Terminal:

```sh
./mvnw test
java -cp target/classes returns.Main
```

You should see `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`: step 4's test passes now. `./mvnw test` also built the classes, so `Main` runs with no separate compile. It prints a stack trace whose first line is `Exception in thread "main" returns.MalformedLineException:` and your message, such as `income is not a number: 52,400.00`. Lower down is `Caused by: java.lang.NumberFormatException: Character , is neither ...`, the cause. Its last line, `... 12 more`, means the rest of the cause's trace is the same as the lines above it. The batch still stops on line 27, as the scenario asks, and now the message names the field and the value.

### Step 6. Run the check

Why: it runs your reader on files you did not see, and your tests against wrong versions of `fromLine`.

Terminal:

```sh
java Check.java
```

You should see a line that starts `Done:`. It takes about 10 seconds, as it runs the tests four times.

### Finished early?

1. Put the catch where the batch can still read the other lines, and hold one line at a time.
   1. Make a new file `src/main/java/returns/Batch.java`, in package `returns`, with a class `public final class Batch`. Its imports are those of `ReturnFile.java`, with `java.io.BufferedReader` and `java.util.ArrayList` added.
   2. In the class, write `public static List<TaxReturn> readGood(Path file) throws IOException`. It makes an empty `ArrayList<TaxReturn>` for the good returns.
   3. It opens the file in a try-with-resources: `BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)`. A `BufferedReader` gives the file one line at a time, so the program holds one line, not the whole file.
   4. Inside, `String line = in.readLine();` reads the first line. `readLine` gives the next line, "or null if the end of the stream has been reached" (Java 21's `BufferedReader` page).
   5. Then a `while (line != null)` loop. In it, call `ReturnFile.fromLine(line)` inside a `try` block and add the return to the list. Its `catch (MalformedLineException e)` block prints `"set aside: " + e.getMessage()`. The loop's last line is `line = in.readLine();`.
   6. After the try-with-resources, it returns the list.
   7. In `Main`, call `Batch.readGood(file)` in place of `ReturnFile.read(file)`. Build and run `Main`.

   You should see `set aside: income is not a number: 52,400.00` (your message), then `Returns read: 49` and `First: R-3001 Avery Eastwood, income 117478.05, balance due 0.00`. Be ready to say in "Afterwards, together" why the catch sits around one line, and not around the call in `Main`.
2. Write one return as JSON, and read it back.

   Another system takes these returns as JSON, a text file of names and values. Money goes as a string, such as `"0.00"`, because a JSON reader may turn a number into a `double` and lose a digit or a trailing zero (section 18). A test proves one return goes out and comes back the same.

   Jackson is the JSON library `pom.xml` declares. `new ObjectMapper()` makes Jackson's mapper. `writeValueAsString(value)` turns a record into JSON text, one `"name":value` pair for each of its parts, and `readValue(text, SomeRecord.class)` turns the text back into a record (section 19). A record equals another when all its parts are equal.

   First, in **File:** `src/main/java/returns/ReturnJson.java` (a new file, package `returns`), write a `public record ReturnJson` of six `String` parts: `id`, `name`, `status`, `income`, `balanceDue`, `received`. Give it `public static ReturnJson of(TaxReturn r)`, which makes one from a return: each amount as plain digits, the status's name, and the date as text.

   Then, in **File:** `src/test/java/returns/ReturnJsonTest.java` (a new file, package `returns`), write one `@Test` that:

   1. Reads the line `R-3001|Avery Eastwood|S|117478.05|0.00|2027-05-01` with `ReturnFile.fromLine`, and makes its `ReturnJson`.
   2. Writes it as JSON text with an `ObjectMapper`, and checks that the text holds `"balanceDue":"0.00"`, the money as a string.
   3. Reads the text back into a `ReturnJson`, and checks it equals the one written.

   <details><summary>Hint</summary>

   For the amounts, `BigDecimal`'s `toPlainString()` gives plain digits. `r.status().name()` and `r.received().toString()` give the other two. In the test, import `tools.jackson.databind.ObjectMapper`; `writeValueAsString` and `readValue` throw no checked exception in Jackson 3. `assertTrue(json.contains(...))` checks the text; write the quote marks inside a Java string as `\"`.

   </details>

   <details><summary>Still stuck? One way to write it</summary>

   ```java
   package returns;

   public record ReturnJson(String id, String name, String status, String income, String balanceDue, String received) {

       public static ReturnJson of(TaxReturn r) {
           return new ReturnJson(r.id(), r.name(), r.status().name(), r.income().toPlainString(),
                   r.balanceDue().toPlainString(), r.received().toString());
       }
   }
   ```

   ```java
   package returns;

   import static org.junit.jupiter.api.Assertions.assertEquals;
   import static org.junit.jupiter.api.Assertions.assertTrue;

   import org.junit.jupiter.api.Test;
   import tools.jackson.databind.ObjectMapper;

   class ReturnJsonTest {

       @Test
       void aReturn_survivesJson() {
           ReturnJson written = ReturnJson.of(ReturnFile.fromLine("R-3001|Avery Eastwood|S|117478.05|0.00|2027-05-01"));
           ObjectMapper mapper = new ObjectMapper();

           String json = mapper.writeValueAsString(written);
           ReturnJson back = mapper.readValue(json, ReturnJson.class);

           assertTrue(json.contains("\"balanceDue\":\"0.00\""), json);
           assertEquals(written, back);
       }
   }
   ```

   </details>

   Terminal:

   ```sh
   ./mvnw test
   ```

   You should see `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`. Once `ReturnJson.java` exists, `java Check.java` also checks it, on a return you were not shown.

3. Write the good returns to a JSON file with Jackson, and read the file back. It uses item 1's `Batch.readGood` and item 2's `ReturnJson`, so do items 1 and 2 first. This course uses Jackson 3. If you look something up, older examples are often for Jackson 2, which uses the package `com.fasterxml.jackson.databind` and a checked `JsonProcessingException`, as section 19 says.
   1. You have `ReturnJson` and `ReturnJsonTest` from item 2. In `ReturnJsonTest`, add a field `private static final ObjectMapper MAPPER = new ObjectMapper();`, and the imports `java.io.IOException`, `java.nio.charset.StandardCharsets`, `java.nio.file.Files`, `java.nio.file.Path` and `java.util.List`.
   2. Write a second `@Test` method that declares `throws IOException`. In it, read the good returns with `Batch.readGood`, and turn them into a `List<ReturnJson>` named `written` with `.stream().map(ReturnJson::of).toList()`.
   3. Turn the list into JSON text: `String json = MAPPER.writeValueAsString(written);` (section 19).
   4. Save the text to a file: `Path saved = Path.of("target", "good-returns.json");` and `Files.write(saved, List.of(json), StandardCharsets.UTF_8);` (section 17).
   5. Read the file back, not the text in memory, so the test checks what is on disk: `String fromFile = Files.readString(saved, StandardCharsets.UTF_8);` (it reads the whole file into one `String`), then `ReturnJson[] back = MAPPER.readValue(fromFile, ReturnJson[].class);`. That gives an array, not a list.
   6. Check `assertEquals(49, back.length);`. Then compare with `assertEquals(written, List.of(back));`: `List.of(back)` makes a list of the array's elements, and two lists are equal when their elements are equal, in order.
   7. Run `./mvnw test`.

   You should see `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`, and `target/good-returns.json` starts `[{"id":"R-3001","name":"Avery Eastwood","status":"S","income":"117478.05","balanceDue":"0.00","received":"2027-05-01"}`.

4. Research: when would you make `MalformedLineException` checked instead? Make a copy of the project folder, change `extends RuntimeException` to `extends Exception` in the copy, and run `./mvnw -q compile` there. Write down where javac stops and why. Nothing here is checked, and your exercise folder stays as it is.

After any of these, `java Check.java` still prints `Done:`.

### Afterwards, together

1. Steps 2 and 5 both stopped the read. What does step 5's `MalformedLineException` tell the log's reader, and what does its `Caused by:` line keep?
2. The reading keeps a missing file's `IOException` checked, and your broken line is unchecked. When would you make a broken line checked instead?
3. Where did you put the catch, and what did your sentence in `decisions.txt` say? Compare with someone who chose another place: when the exception reached each place, what did the code there know, and what would the log show?
