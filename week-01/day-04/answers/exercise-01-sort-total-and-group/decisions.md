# Exercise 1, Sort, total and group the returns with streams: the answer's decisions

For the trainer, and for a learner after trying. The quotes are from the day's reading, day 4's
`curated.md`, by section and line. Every name, amount and date is made up for the course; none is a real
taxpayer, figure, date or rule.


## What changed after the Week 1 exercises review (2026-12-18)

- Step 2's "You should see" no longer prints the order of the three returns that owe 1875.00 right
  after the prediction prompt; learners read the order from their own run. The order is below.
- "What you need to know first" defines a default method (`reversed()`, `thenComparing`) beside the
  static `Comparator.comparing`, and opens with four one-line COBOL bridges: a two-key sort, record
  selection, a running total, a control break.
- The reset line gives the whole path, `week-01/day-04/exercise-01-sort-total-and-group`, for
  Day 1's `reset.py`.

## Run it

In a terminal in the exercise folder, `week-01/day-04/exercise-01-sort-total-and-group`:

```sh
sh ../answers/exercise-01-sort-total-and-group/commands.sh
```

It works in any clone. It copies the supplied start into a temporary folder, puts this answer over it, runs
the commands the steps give (`./mvnw -q compile`, `java -cp target/classes returns.Main`), and ends with the
check's `Done:` line. Your own folder is not touched.

Last passed: 2026-12-14, on the course team's Linux machine (OpenJDK 21.0.13, Maven 3.9.12 through the
wrapper), outside a workstation. **Trainer gap:** the run on the Google Cloud Workstation, where the
learners work, has not been done. Run `java Check.java` once there before the day, and try two wrong answers
of the set below there (the sort with `reversed()` after `thenComparing`, and the total that starts its
`reduce` at `BigDecimal.ONE`).

## What the starting files do

- `TaxReturn` and `FilingStatus` are the reading's anchor (lines 31 to 56), made public in package `returns`.
- `GivenReturns.all()` gives 20 returns, `R-2001` to `R-2020`, by `List.of`, so the list cannot be changed;
  `DUE` is 2027-05-03, the anchor's due date ("the due date, 2027-05-03, after which a return is late",
  line 27). The data is built so that each likely mistake gives a different result:
  - three returns owe 1875.00, arriving as `R-2001` Morgan Hale, `R-2006` Casey Nolan, `R-2010` Skyler Ruiz;
    by name they go Casey, Morgan, Skyler; by date received Morgan, Skyler, Casey. Two pairs owe 2950.00
    (`R-2012` Rowan Ellis before `R-2014` Harper Quist) and 1120.00 (`R-2016` Sage Whitford before `R-2019`
    Robin Castell), each arriving Z before A; six owe 0.00, not arriving by name;
  - `R-2004` (J, 2210.00) arrived on the due date, so it is on time; `R-2016` (H) arrived the day after.
- `ReturnStreams`: `byBalanceDueThenName` returns `List.of()`; `lateTotal` is a working `for` loop, which the
  plan's "the given loop and its expected total" asks for, so the learner sees the total before and after;
  `countByStatus` returns `Map.of()`. Its imports (`Comparator`, `Collectors`) are given.
- `Main` prints the first 8 of the work queue, the late total of S, J and H, and the count of each status in
  the order S, J, H (it reads the map by key, so a map's own order never shows), with how many were counted.
- `prediction.txt`: `predicted:` and `seen:`, for step 2.

What `Main` printed on each run of the steps (2026-12-14), from a fresh copy of the folder:

| After | Work queue | Late balance due S, J, H | Count by status |
|---|---|---|---|
| The start (step 1) | `Work queue: 0 returns. The first 8:` | 2330.60, 10925.75, 1855.25 (the given loop) | `S 0, J 0, H 0, 0 of 20 counted` |
| Step 2, the sort | `Work queue: 20 returns. The first 8:`, `R-2008  4980.75  Parker Doyle` first; `R-2006`, `R-2001`, `R-2010` fifth to seventh | the same | the same |
| Step 3, the pipeline total | the same | 2330.60, 10925.75, 1855.25 | the same |
| Step 4, the count | the same | the same | `S 7, J 8, H 5, 20 of 20 counted` |

The first 8 of the queue: `R-2008` 4980.75 Parker Doyle, `R-2014` 2950.00 Harper Quist, `R-2012` 2950.00
Rowan Ellis, `R-2004` 2210.00 Riley Chen, `R-2006` 1875.00 Casey Nolan, `R-2001` 1875.00 Morgan Hale, `R-2010`
1875.00 Skyler Ruiz, `R-2019` 1120.00 Robin Castell.

`prediction.txt`: `predicted:` takes any of the three ids (a prediction is not wrong); `seen:` is `R-2006`.
Most learners predict `R-2001`, the first to arrive; the recap can start there.

## Each change, its reason, and the line it rests on

| Change | Reason | Reading |
|---|---|---|
| `byBalanceDueThenName`: `returns.stream().sorted(Comparator.comparing(TaxReturn::balanceDue).reversed().thenComparing(TaxReturn::name)).toList()` | Largest balance first; ties by name. `reversed()` sits on the balance key, before `thenComparing`, so it does not reverse the names. The stream leaves the given list as it was, and `toList()` makes a new one | § 5, lines 230 to 232: "`Comparator.comparing(TaxReturn::balanceDue)` orders by one key"; `reversed()` "Returns a comparator that imposes the reverse ordering of this comparator."; `thenComparing` "If this `Comparator` considers two elements equal ... `other` is used to determine the order." § 6, line 260: "An operation on a stream produces a result, but does not modify its source." § 8, line 314, `toList()` |
| `lateTotal`: `filter` on the status, `filter` on `received().isAfter(GivenReturns.DUE)`, `map(TaxReturn::balanceDue)`, `reduce(BigDecimal.ZERO, BigDecimal::add)` | Two small tests in place of the loop's `if`; only the balance is added; zero is the identity for add, so no returns gives 0 | § 4, line 195: "build them from small named tests, not one long condition"; § 7, lines 287 to 293: the `lateTotal` sketch, and "The `identity` value must be an identity for the accumulator function." The anchor, line 27, for the due date; § 3, line 178, `isAfter` |
| `countByStatus`: `collect(Collectors.groupingBy(TaxReturn::status, Collectors.counting()))` | The status is the classification function; `counting()` is the downstream collector | § 8, line 316: "`Collectors.counting()` counts" |
| No loop and no `forEach` in the three methods | The model exercise's rule, and the day's rule on side effects | MOOC.fi Part 10.1, "Weighting": "The final product should not have any `while (...)` or `for (...)`-loops."; § 9, line 347: "never pass as parameters lambda expressions that have side effects in operations such as `filter` and `map`." |

The condition of the total (the late returns of one status) is not a sentence of the reading: § 7 totals the
late returns of every status, and § 7's `headOwing` finds, not totals, an H return that owes.

## What else the check accepts

- A sort that copies the list (`new ArrayList<>(returns)`), sorts the copy with `List.sort` and returns it,
  with no stream: no loop, the given list unchanged (passed). The README asks for a pipeline; the check reads
  for loops only, as the model exercise does.
- `collect(Collectors.toList())` in place of `toList()` (passed).
- One `filter` with both tests joined by `&&`, and `reduce(BigDecimal::add).orElse(BigDecimal.ZERO)` (passed).
- `toMap(TaxReturn::status, r -> 1L, Long::sum)` for the count (passed).
- **A status with no returns:** the README's table says it "may have no entry, or `0`". `groupingBy` gives no
  entry; a stream over `FilingStatus.values()` gives `H=0` for the 6 unseen returns, which hold no H return.
  Both pass. The README does not ask for either, so the check refuses neither.
- `for (`, `while (` or `forEach(` inside a comment or quotes (passed: the check takes out comments and quoted
  text before it reads).
- Any id in either case after `predicted:` or `seen:` (`r-2010` passed).
- The stretch: any of it, or none. `Done:` comes from the core.

## Each requirement and the clause that checks it

| What the README asks | Clause in `Check.java` |
|---|---|
| Step 2: `predicted:`, one of the three ids | `checkPrediction`: blank, and an id not of the three, each get their own line; any of the three passes |
| Step 2: `seen:`, the id `Main` prints first of the three | `checkPrediction`: blank, not one of the three, and one of the three but not `R-2006`, each get their own line |
| No `for`, `while` or `forEach` in the three methods | `methodBodies` and `noLoop`: finds each method in `ReturnStreams.java` by name, takes out comments and quoted text, and looks for `for (`, `while (`, `do {` and `.forEach(` / `.forEachOrdered(`; one line per method, naming which it found |
| Step 2: a new list, the given list unchanged | `sorts`: the 20 given returns go in as an `ArrayList`, and after the call their order, then each return in full, is compared with what went in; the 6 unseen go in as an unchangeable list, so a sort in place stops with `UnsupportedOperationException`, which gets its own line |
| Step 2: largest balance due first, ties by name A to Z | `sorts`: the returns in order, each compared in full (id, name, status, income, balance due, date received), on the given and the unseen returns; right ids with other values get their own line. Smallest first, names Z to A, ties left in arrival order, ties by date received, a dropped return and a wrong place each get their own line |
| Step 3: the late total of a status, `0` when there are none | `checkTotal`: first on no returns (must be 0: a non-identity start shows here); then S, J and H on the given and on the unseen returns, by `compareTo`. Every return of the status, the due date counted as late, the late returns of every status, every return, and `null` each get their own line |
| Step 4: each status's count; a status with no returns absent or `0` | `checkCount`: on the given (S 7, J 8, H 5) and the unseen (S 3, J 3, H none) returns, entry by entry; each key must be a `FilingStatus` and each value a `Long`, as the method's `Map<FilingStatus, Long>` says (a raw map of `Integer` or of `String` keys compiles, then fails a caller that reads a `Long`); an empty map, `null` and more than three entries get their own lines |
| The project builds; `GivenReturns`, `TaxReturn` and `FilingStatus` as given | `build`, `setUp`: the compiler's `[ERROR]` lines; a changed `GivenReturns` (its 20 returns compared field by field) or a changed record each get their own line |

The check deletes `target/` before it builds, so it reads only what this build makes. It compares money with
`compareTo`, never `equals`, and maps entry by entry, never by printed order. What it does not catch: a
method that calls a helper method holding the loop (the check reads the three methods' bodies only).

## The answer set

Each case is a fresh copy of the exercise folder with the change named, run with `java Check.java`
(2026-12-14). The line is the check's summary line, then the lines it listed. Cases marked (right) are other
right answers.

| Case | What the check printed |
|---|---|
| The start | `Not yet: 5 left.`: prediction.txt, "predicted": type the id you expect first of R-2001, R-2006 and R-2010, before you run Main in step 2. Any of the three is accepted (step 2). prediction.txt, "seen": type the id Main prints first of R-2001, R-2006 and R-2010, once your sort is right (step 2). ReturnStreams.byBalanceDueThenName returns an empty list for the 20 given returns. Return every return, sorted (step 2). ReturnStreams.lateTotal has a for loop. Write the method as one stream pipeline, with no for or while loop: that is what the exercise practises (step 3). ReturnStreams.countByStatus returns an empty map for the 20 given returns. Group the returns by status and count each group (step 4). |
| The answer | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| Sort by balance due only (one key) | `Not yet: 1 left.`: ReturnStreams.byBalanceDueThenName on the 20 given returns puts returns with the same balance due in the order they arrived, which is also the order of their ids. Break ties by name, A to Z, with thenComparing(TaxReturn::name) (step 2). |
| Sort smallest balance first (wrong direction) | `Not yet: 1 left.`: ReturnStreams.byBalanceDueThenName on the 20 given returns puts the smallest balance due first. The largest comes first: reverse the balance key with reversed(), as section 5's work queue does (step 2). |
| Sort with reversed() after thenComparing (names Z to A) | `Not yet: 1 left.`: ReturnStreams.byBalanceDueThenName on the 20 given returns puts returns with the same balance due by name Z to A. A reversed() after thenComparing reverses both keys: call reversed() on the balance key, then thenComparing(TaxReturn::name) (step 2). |
| Sort ties by id, not name | `Not yet: 1 left.`: ReturnStreams.byBalanceDueThenName on the 20 given returns puts returns with the same balance due in the order they arrived, which is also the order of their ids. Break ties by name, A to Z, with thenComparing(TaxReturn::name) (step 2). |
| Sort the input in place and return it | `Not yet: 1 left.`: ReturnStreams.byBalanceDueThenName changed the order of the list it was given. Leave it as it is and return a new list: a stream "does not modify its source" (step 2). |
| Sort a copy in place, no stream (right) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| Sort ending in collect(Collectors.toList()) (right) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| Sort that drops returns with no balance due | `Not yet: 1 left.`: ReturnStreams.byBalanceDueThenName returns 14 returns for the 20 given returns, not the 20 it was given. Sort them all, and drop none (step 2). |
| Total of every return of the status (unselected included) | `Not yet: 1 left.`: ReturnStreams.lateTotal on the 20 given returns, status S, gives 4516.00, not 2330.60: it adds every return of status S, late or not. Keep only those received after GivenReturns.DUE (step 3). |
| Total counts the due date as late (!isBefore) | `Not yet: 1 left.`: ReturnStreams.lateTotal on the 20 given returns, status J, gives 13135.75, not 10925.75: it counts a return received on the due date. A return received on the due date is on time: keep r.received().isAfter(GivenReturns.DUE) (step 3). |
| Total of the late returns of every status | `Not yet: 1 left.`: ReturnStreams.lateTotal on the 20 given returns, status S, gives 15111.60, not 2330.60: it adds the late returns of every status. Keep only those of the status given (step 3). |
| Total whose reduce starts at BigDecimal.ONE (not an identity) | `Not yet: 1 left.`: ReturnStreams.lateTotal on no returns gives 1, not 0. The starting value of reduce is the total of no returns, so it must be the identity for add, BigDecimal.ZERO (step 3). |
| Total with the given for loop kept, the rest done | `Not yet: 1 left.`: ReturnStreams.lateTotal has a for loop. Write the method as one stream pipeline, with no for or while loop: that is what the exercise practises (step 3). |
| Total with a while loop over an iterator | `Not yet: 1 left.`: ReturnStreams.lateTotal has a while loop. Write the method as one stream pipeline, with no for or while loop: that is what the exercise practises (step 3). |
| Total by reduce(BigDecimal::add).orElse(BigDecimal.ZERO) (right) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| Total with a comment that says for (...) (right) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| Count from a for loop | `Not yet: 1 left.`: ReturnStreams.countByStatus has a for loop. Write the method as one stream pipeline, with no for or while loop: that is what the exercise practises (step 4). |
| Count with forEach adding to an outside map | `Not yet: 1 left.`: ReturnStreams.countByStatus has a forEach. A forEach that adds to a list or a map outside the stream is the side effect section 9 says to avoid: let the stream build and return the result (step 4). |
| Count only the returns that owe something | `Not yet: 1 left.`: ReturnStreams.countByStatus on the 20 given returns: S is 4, not 7; J is 6, not 8; H is 4, not 5. Each status's entry is how many returns have it (step 4). |
| Count with a 0 entry for a status with no returns (right) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| Count by toMap(status, 1L, Long::sum) (right) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| Stretch only (stretch methods added, core as given) | `Not yet: 5 left.`: prediction.txt, "predicted": type the id you expect first of R-2001, R-2006 and R-2010, before you run Main in step 2. Any of the three is accepted (step 2). prediction.txt, "seen": type the id Main prints first of R-2001, R-2006 and R-2010, once your sort is right (step 2). ReturnStreams.byBalanceDueThenName returns an empty list for the 20 given returns. Return every return, sorted (step 2). ReturnStreams.lateTotal has a for loop. Write the method as one stream pipeline, with no for or while loop: that is what the exercise practises (step 3). ReturnStreams.countByStatus returns an empty map for the 20 given returns. Group the returns by status and count each group (step 4). |
| The answer with the stretch over it (right) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| prediction.txt as given | `Not yet: 2 left.`: prediction.txt, "predicted": type the id you expect first of R-2001, R-2006 and R-2010, before you run Main in step 2. Any of the three is accepted (step 2). prediction.txt, "seen": type the id Main prints first of R-2001, R-2006 and R-2010, once your sort is right (step 2). |
| predicted: R-2099, seen: R-2001 | `Not yet: 2 left.`: prediction.txt, "predicted": "R-2099" is not one of R-2001, R-2006 and R-2010. Type one of the three ids (step 2). prediction.txt, "seen": R-2001 is not first of the three in a queue sorted by name among equal balances. Fix the sort, run Main again, and type the id it prints first of the three (step 2). |
| predicted: r-2010 in lower case (right) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| A missing ; in the sort | `Not yet: the project does not build. Each [ERROR] line above names a file, then [line,column]: the line number, then the place in the line. Fix the first one. Then run java Check.java again.`, after `[ERROR] src/main/java/returns/ReturnStreams.java:[20,26] ';' expected` |
| `lateTotal` with two `Predicate` variables joined by `and` (right; after the cold read) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| The sort with a lambda, `Comparator.comparing(r -> r.balanceDue()).reversed()` (after the cold read) | The build stops: `[ERROR] .../ReturnStreams.java:[19,52] cannot find symbol`, `symbol:   method balanceDue()`, `location: variable r of type java.lang.Object`. The README's What you need to know first now says to use the method reference there, and why |
| Sort with the right ids, each name made `X` and each balance due `1` (an outside Java reviewer's case, 2026-12-15; passed before) | `Not yet: 1 left.`: ReturnStreams.byBalanceDueThenName on the 20 given returns returns R-2008 with other values than it was given: R-2008, X, J, 142800.00, 1, 2027-05-19, not R-2008, Parker Doyle, J, 142800.00, 4980.75, 2027-05-19. Return the same returns, only in a new order (step 2). |
| Sort right, then `replaceAll` on the given list with each name made `X` (order kept) | `Not yet: 1 left.`: ReturnStreams.byBalanceDueThenName changed a return in the list it was given. Leave each return as it is and return a new list of the same returns (step 2). |
| Count as a raw map of `Integer`, `groupingBy(..., summingInt(r -> 1))` (the reviewer's case; passed before, then a `Long` caller stopped with `ClassCastException`) | `Not yet: 1 left.`: ReturnStreams.countByStatus on the 20 given returns: S is the Integer 7, not the Long 7; J is the Integer 8, not the Long 8; H is the Integer 5, not the Long 5; each count is a Long, as the method's Map<FilingStatus, Long> says and Collectors.counting() gives. Each status's entry is how many returns have it (step 4). |
| Count as a raw map keyed by the status's name, a `String` | `Not yet: 1 left.`: ReturnStreams.countByStatus on the 20 given returns: the key S is a String, not a FilingStatus; the key H is a String, not a FilingStatus; the key J is a String, not a FilingStatus. Group by TaxReturn::status, so each key is a status (step 4). |
| Count over `FilingStatus.values()` with `toMap`, a `0L` entry for a status with no returns (right; rerun 2026-12-15) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| Sort a copy in place, no stream (right; rerun 2026-12-15) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |
| Count by toMap(status, 1L, Long::sum) (right; rerun 2026-12-15) | `Done: the 20 given returns and 6 you were not shown sort with the largest balance due first and then by name, each status's late total and count match, and none of the three methods has a loop.` |

After the commit, from a fresh clone tagged `start`: the check printed `Not yet: 5 left.`; `commands.sh`
ended with `Done:`; the answer copied in gave `Done:`; then `python3 ../../../reset.py
exercise-01-sort-total-and-group` printed `exercise-01-sort-total-and-group is back as it was supplied.` and
the check printed `Not yet: 5 left.` again. With `start` moved to the commit before this exercise (a clone
made before the day, given it by `git pull`), the answer's `ReturnStreams.java` alone gave `Not yet: 2
left.` (the two `prediction.txt` lines), and the reset restored the folder from `HEAD`: `Not yet: 5 left.`

## The stretch, in `stretch/`

Not needed for `Done:`. Copied over the answer, it still prints `Done:` (the row above). Its `Main` printed,
after the core's lines (2026-12-14):

- `totalByStatus`, `groupingBy` with `Collectors.reducing(BigDecimal.ZERO, TaxReturn::balanceDue,
  BigDecimal::add)` (§ 8, line 316): `Total by status: S 4516.00, J 13915.75, H 4805.25`, which add up to
  23237.00, the whole batch.
- `largestLate`, two `filter`s and `max(Comparator.comparing(TaxReturn::balanceDue))`, an `Optional` (§ 7,
  lines 295 to 306): `R-2010`, `R-2008`, `R-2016`, and `none` on `List.of()`.
- `Largest<T>(T value, int outOf)`, a generic record (§ 2, line 147: "generic record declarations are
  supported").
- `largestOf`, `<T extends Comparable<T>>`, `max(Comparator.naturalOrder())` mapped into a `Largest` (§ 2,
  line 151, the bounded type parameter): `Optional[Largest[value=4980.75, outOf=20]]`,
  `Optional[Largest[value=Taylor Brooks, outOf=20]]` and `Optional.empty` for an empty `List<String>`. The
  empty list is a typed local (`List<String> none = List.of();`): a bare `largestOf(List.of())` did not
  compile (`method largestOf in class returns.ReturnStreams cannot be applied to given types`).

## Not done here

- The run on the workstation (trainer gap, above), with two wrong answers of the set tried there.
- The asd-ste100 linter (`ste-lint.py`) is not installed on this machine, so the learner texts are not
  linted.
- The cold read (step 8): a fresh reader does it next, and times the core against 45 minutes.
