# Exercise 1: Sort, total and group the returns with streams

**Goal:** After this exercise, you can sort, total and count a batch of returns with stream pipelines, with no loop.

**Scenario:** A batch of 20 returns waits for work. The team needs a work queue with the largest balance due first, the late balance due of each filing status, and a count of each status as a control total. One total is a loop now. The course made up every name, amount and date.

**Errors are part of it.** You'll see build errors and wrong orders on the way. Reading what they say is the skill this exercise practices, so read each message before you change anything.

**Where you work:** the folder `week-01/day-04/exercise-01-sort-total-and-group` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project: `java Check.java` prints `Not yet: 6 left.` To get the files again, run this in the terminal in the exercise folder: `python3 ../../../reset.py week-01/day-04/exercise-01-sort-total-and-group`. It removes your changes here.

**What you have:**

- In `src/main/java/returns`, package `returns`:
  - `TaxReturn`: the record of today's reading, "The anchor": `id`, `name`, `status`, `income`, `balanceDue` and `received`.
  - `FilingStatus`: the enum `S`, `J`, `H`.
  - `GivenReturns`: `all()`, the 20 returns, `R-2001` to `R-2020`, in a list that cannot be changed; and `DUE`, the due date, 2027-05-03. Do not change it.
  - `ReturnStreams`: the three methods you write. `lateTotal` is a loop now.
  - `Main`: runs the three methods and prints what they give.
- `prediction.txt`, for step 2, and `Check.java`, the check.
- Today's reading, sections 5 to 9, from "5. Sort by more than one key" to "9. Keep each stream step free of side effects". "Section" below means the reading's numbering.

**What you need to know first:**

From COBOL, in one line each:

- A sort by two keys is a sort step with two keys, such as DFSORT's `SORT FIELDS` with the balance descending, then the name ascending. In Java the comparator says the keys, and the sort runs inside the program.
- `filter` is a record selection, like DFSORT's `INCLUDE COND`: it keeps the records that pass a test.
- `reduce` is the running total you keep in a WORKING-STORAGE field and ADD to for each record, written as one step with a starting value.
- `groupingBy` with `counting` is a control break on the filing status that counts each group, except that the records need not be sorted by status first.

In Java:

- `TaxReturn::balanceDue` is a method reference: the same as `r -> r.balanceDue()` (section 4).
- `Comparator.comparing(TaxReturn::balanceDue)` orders by one key, smallest first. `reversed()` "Returns a comparator that imposes the reverse ordering of this comparator." `thenComparing` breaks ties (section 5). `comparing` is a static method of the interface `Comparator`, so you call it on the name `Comparator`. `reversed()` and `thenComparing` are **default methods** of `Comparator`: methods that an interface gives with their code written, so every comparator has them and you call them on a comparator you already have.
- `returns.stream()` starts a pipeline. `filter` keeps the records a test accepts, `map` turns each into something else, and `reduce` folds what is left into one value. A stream "does not modify its source" (sections 6 and 7).
- `reduce(BigDecimal.ZERO, BigDecimal::add)` adds `BigDecimal` values. The starting value "must be an identity for the accumulator function" (section 7).
- `toList()` gathers a stream into a list you cannot change. `Collectors.groupingBy(KEY, Collectors.counting())`, where KEY gives each record's key, gives a map from each key to how many records have it (section 8). A key that no record has gets no entry.
- "never pass as parameters lambda expressions that have side effects in operations such as `filter` and `map`" (section 9).
- `a.isAfter(b)` is true when the date `a` is after the date `b`. A return received on the due date is on time.
- `./mvnw -q compile` builds the project (`-q`: print only errors). `java -cp target/classes returns.Main` runs `Main` of package `returns`.

**Done when:** `java Check.java` prints a line that starts `Done:`.

The check reads `prediction.txt` and your three methods: none may hold a `for` or `while` loop or a `forEach`. It then calls them on the 20 given returns and on 6 returns you are not shown. Keep these names and parameters:

| Method of `ReturnStreams` | What it gives |
|---|---|
| `public static List<TaxReturn> byBalanceDueThenName(List<TaxReturn> returns)` | A new list: the largest balance due first; returns with the same balance due by name, A to Z. The list given stays as it was |
| `public static BigDecimal lateTotal(List<TaxReturn> returns, FilingStatus status)` | The balance due, added, of the returns of `status` received after `GivenReturns.DUE`; `0` when there are none |
| `public static Map<FilingStatus, Long> countByStatus(List<TaxReturn> returns)` | How many returns have each status. A status with no returns may have no entry, or `0` |

### Before step 1.

Terminal:

```sh
java Check.java
```

The first run downloads Maven (about a minute). You should see `Not yet: 6 left.` and one line for each thing left.

### Step 1. See what the methods give now

Why: you see what `Main` prints before you change anything, so you can tell what each step changes.

Terminal:

```sh
./mvnw -q compile
java -cp target/classes returns.Main
```

You should see `Returns given: 20`, `Work queue: 0 returns. The first 8:`, then `Late balance due, S: 2330.60`, `Late balance due, J: 10925.75`, `Late balance due, H: 1855.25` from the given loop, and `Count by status: S 0, J 0, H 0, 0 of 20 counted`.

### Step 2. Predict, then sort the work queue

Why: the team works the largest balance due first. Several returns owe the same amount: three owe 1875.00, two 2950.00 and two 1120.00. Among returns that owe the same, a second key, the name, decides the order.

First, in **File:** `prediction.txt`, write after `predicted:` the id you expect first of `R-2001`, `R-2006` and `R-2010`. Any of the three is accepted.

Then, in **File:** `src/main/java/returns/ReturnStreams.java`, in `byBalanceDueThenName`, replace `return List.of();` with one pipeline that starts from `returns.stream()`, sorts largest balance due first and then by name, A to Z, and ends in a new list.

<details><summary>Hint</summary>

`sorted(...)` takes a comparator. Build it from `Comparator.comparing`, `reversed()` and `thenComparing`. Think about which keys `reversed()` reverses when you put it before or after `thenComparing`. `toList()` ends the pipeline.

</details>

<details><summary>Still stuck? One way to write it</summary>

```java
return returns.stream()
        .sorted(Comparator.comparing(TaxReturn::balanceDue).reversed()
                .thenComparing(TaxReturn::name))
        .toList();
```

</details>

Terminal:

```sh
./mvnw -q compile
java -cp target/classes returns.Main
```

You should see `Work queue: 20 returns. The first 8:`, then `R-2008  4980.75  Parker Doyle` first. Find the three that owe 1875.00 in the list, and compare their order with your prediction.

If the build stops with `cannot find symbol`, `symbol:   method balanceDue()`, `location: variable r of type java.lang.Object`, read the last line: Java took `r` as an `Object`. That happens when a lambda, `r -> r.balanceDue()`, sits inside `Comparator.comparing(...)` with `.reversed()` after it: Java cannot tell the lambda's type. Write the method reference `TaxReturn::balanceDue` there instead.

Then, in **File:** `prediction.txt`, write the first of the three after `seen:`. Leave `predicted:` as you wrote it: a wrong prediction is fine.

### Step 3. Replace the loop with a pipeline that totals

Why: the loop keeps a running total in a variable. A pipeline says the same as named steps: keep these returns, take each balance, add them up. The total must not change.

File: `src/main/java/returns/ReturnStreams.java`. In `lateTotal`, replace the loop and its `total` variable with one pipeline that keeps the returns of `status` received after `GivenReturns.DUE`, takes each balance due, and adds them up. No returns must give 0.

<details><summary>Hint</summary>

Two `filter` steps, one condition each, then `map` to the balance due, then `reduce` with a starting value. Which starting value gives 0 when nothing is left?

</details>

<details><summary>Still stuck? One way to write it</summary>

```java
return returns.stream()
        .filter(r -> r.status() == status)
        .filter(r -> r.received().isAfter(GivenReturns.DUE))
        .map(TaxReturn::balanceDue)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
```

</details>

Terminal:

```sh
./mvnw -q compile
java -cp target/classes returns.Main
```

You should see the same three totals as in step 1: `2330.60`, `10925.75` and `1855.25`.

### Step 4. Count each filing status

Why: a count of each status is a control total. The counts must add up to the 20 returns of the batch, or a return was lost.

File: `src/main/java/returns/ReturnStreams.java`. In `countByStatus`, replace `return Map.of();` with one pipeline that groups the returns by status and counts each group.

<details><summary>Hint</summary>

`collect` with `Collectors.groupingBy`: its first argument gives each return's key, and a second collector, `Collectors.counting()`, counts each group.

</details>

Then decide one thing, because the check accepts either answer. A batch with no `H` return gives a map with no `H` entry. `Main` prints `H 0` anyway, because it asks the map with `getOrDefault(status, 0L)`. Should `countByStatus` itself hold `H` with `0`, or is it the report's job, as `Main` does it? In `prediction.txt`, after `why:`, write your choice and one sentence on why. Either choice is fine; the reason is what counts.

Terminal:

```sh
./mvnw -q compile
java -cp target/classes returns.Main
```

You should see `Count by status: S 7, J 8, H 5, 20 of 20 counted`, and `why:` in `prediction.txt` holds your sentence.

### Step 5. Run the check

Why: it reads your three methods for loops. It also runs them on 6 returns you did not see, none of which has the status `H`.

Terminal:

```sh
java Check.java
```

You should see a line that starts `Done:`.

### Finished early?

Write each in `ReturnStreams` or a new file in `src/main/java/returns`. Print its result from `Main`.

1. `totalByStatus`, a `Map<FilingStatus, BigDecimal>` of each status's balance due, added: `groupingBy` with `Collectors.reducing(BigDecimal.ZERO, TaxReturn::balanceDue, BigDecimal::add)` (section 8). You should see `S 4516.00`, `J 13915.75`, `H 4805.25`, which add up to 23237.00.
2. `largestLate(List<TaxReturn> returns, FilingStatus status)`, an `Optional<TaxReturn>`: the late return of `status` with the largest balance due (`max`, section 7). Print `.map(TaxReturn::id).orElse("none")` for each status. Print it also for `List.of()`. You should see `R-2010`, `R-2008`, `R-2016` and `none`.
3. A generic record `Largest<T>(T value, int outOf)` in a new file: the largest item, and how many it was picked from (section 2's `BatchResult<T>`).
4. `static <T extends Comparable<T>> Optional<Largest<T>> largestOf(List<T> items)`: the largest item of any list, by its natural order (section 2's `countAbove`). `max(Comparator.naturalOrder())` picks it: `Comparator.naturalOrder()` is a comparator that uses each item's own `compareTo`. Call `largestOf` on the 20 balances (`List<BigDecimal>`) and on the 20 names. Then declare an empty list as `List<String> none = List.of();` and call it on that. You should see `Optional[Largest[value=4980.75, outOf=20]]`, `Optional[Largest[value=Taylor Brooks, outOf=20]]` and `Optional.empty`.

After any of these, `java Check.java` still prints `Done:`.

### Afterwards, together

1. The work queue breaks a tie in balance due by name. In a work queue you know, which second key would you choose, and why?
2. `lateTotal` gives 0 for a status with no late returns. Why does the starting value of `reduce` decide that, and what would a report show if it were 1.00?
3. The counts reconcile with the 20 returns. Which batch in your own work would you prove with a count by group, and which key would you group by?
