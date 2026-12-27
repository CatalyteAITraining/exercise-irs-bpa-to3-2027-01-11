# Week 5, day 4: lines for the "Your turn" slides

You type these with your trainer. The files here are only for practice, and what you change in them may stay.

The routine is `practice/CDCPY040.cbl`: what a person pays for copies of case papers. It was written for this training, and its rule is made up. `samples/copies-trusted.csv` holds nine cases and what the routine answered when it ran.

# Morning

In VS Code, open `week-05/day-04` with **File** > **Open Folder**. Then open a new terminal (**Terminal** > **New Terminal**):

```sh
cd practice/morning
./mvnw test
```

You should see `BUILD FAILURE`, and above it `Tests run: 1, Failures: 0, Errors: 1`. The reason stands under `Errors:`: `The rule is not written yet`. That is right this morning. We write the tests first.

## Read a file of samples, one row for each test

File: `practice/morning/src/test/java/casedesk/copies/CopyFeeRuleTests.java`. Add this below the first test, before the last `}`:

```java
@ParameterizedTest(name = "case {0}")
@CsvFileSource(files = "samples/copies-trusted.csv", numLinesToSkip = 1)
void givesWhatTheRoutineGives(String caseNo, int pages, BigDecimal deposit,
        BigDecimal fee, BigDecimal due, int coupons) {
    CopyFee answer = rule.feeFor(pages, deposit);

    assertEquals(fee, answer.fee());
    assertEquals(due, answer.due());
    assertEquals(coupons, answer.coupons());
}
```

`{0}` in the name is the first column, for tools that show the names. The parameters stand in the order of the file's columns. `numLinesToSkip = 1` goes past the heading. Save, and run `./mvnw test` again. You should see `Tests run: 10, Failures: 0, Errors: 10`: nine rows, and the test that was there.

## Compare two whole files

```sh
diff compare/old-routine.txt compare/colleague-java.txt
```

One line is one case: number, pages, deposit, fee, due, coupons. A line with `<` comes from the first file, and a line with `>` from the second. You should see five cases that differ. In which column?

## Give an odd result a name of its own

One cent more to pay, and the person needs one more coupon. Add a test whose name says so:

```java
/** Cases 600105 and 600106. */
@Test
void odd_oneCentMoreNeedsAnotherCoupon() {
    assertEquals(2, rule.feeFor(120, new BigDecimal("0.20")).coupons());
    assertEquals(3, rule.feeFor(120, new BigDecimal("0.19")).coupons());
}
```

Run `./mvnw test`. You should see `Tests run: 11, Failures: 0, Errors: 11`.

## Run a colleague's Java against your tests

A colleague has already written the rule. Put it in place of the empty one, and run your tests:

```sh
cp colleague/CopyFeeRule.java src/main/java/casedesk/copies/
./mvnw test -DtrimStackTrace=true
```

`-DtrimStackTrace=true` leaves out most of the long lists. You should see `Tests run: 11, Failures: 7, Errors: 0`. Scroll up to `Results:`. Each line there names a test, its line in the file, and both values. One of them has `odd_oneCentMoreNeedsAnotherCoupon`, a line number, and `expected: <3> but was: <2>`.

Put the empty rule back:

```sh
git restore src/main/java/casedesk/copies/CopyFeeRule.java
```

# Afternoon

The exercise had a folder of its own, so open `week-05/day-04` again with **File** > **Open Folder**. Then open a new terminal:

```sh
cd practice/afternoon
```

## Give five COBOL fields a Java type

`CDREQREC.cpy` describes one request for copies. Its five fields go into the record `CopyRequest`, in `practice/afternoon/src/main/java/casedesk/copies/CopyRequest.java`. The record is empty now. Write a type and a name for each field, in the same order. `RequestStatus` is there already. `BigDecimal` needs its import, below the line with `package`: `import java.math.BigDecimal;`.

```sh
./mvnw compile
```

You should see `BUILD SUCCESS`. Compare your types with your neighbor's.

## Cut an amount off, then round it

File: `practice/afternoon/Numbers.java`. Add two lines at `Your lines go here.`:

```java
System.out.println(raw.setScale(2, RoundingMode.DOWN));
System.out.println(raw.setScale(2, RoundingMode.HALF_UP));
```

```sh
java Numbers.java
```

You should see `8.585`, `8.58` and `8.59`. Case 600103 has 101 pages. Which of the two did the routine give?

## Divide, and compare with a limit

Add these lines below the others, and run the file again:

```java
BigDecimal total = new BigDecimal("50.00");
System.out.println(total.divide(BigDecimal.valueOf(7), 2, RoundingMode.DOWN));

BigDecimal box = new BigDecimal("15.00");
System.out.println(total.divide(box, 0, RoundingMode.DOWN).intValue());
System.out.println(total.remainder(box));
System.out.println(total.remainder(box).signum() > 0);

System.out.println(total.compareTo(new BigDecimal("50.00")) > 0);
System.out.println(total.compareTo(new BigDecimal("50.00")) >= 0);

System.out.println(1204 % 1000);
```

You should see `7.14`, then `3`, `5.00` and `true`, then `false` and `true`, and at the end `204`. That last line is for a field that is too short: 1204 goes into `PIC 9(03)`, and the field keeps 204.

## Move one paragraph, and run the tests

File: `practice/afternoon/src/main/java/casedesk/copies/CopyFeeRule.java`. The tests are written: 12, and all of them fail. Move `1000-FEE` first. Put these three constants at the top of the class, and change `feeFor`:

```java
private static final BigDecimal PAGE_RATE = new BigDecimal("0.085");
private static final BigDecimal PACKING = new BigDecimal("4.00");
private static final BigDecimal ZERO = new BigDecimal("0.00");

public CopyFee feeFor(int pages, BigDecimal deposit) {
    BigDecimal fee = fee(pages);
    return new CopyFee(fee, ZERO, 0);
}

/** 1000-FEE */
private BigDecimal fee(int pages) {
    BigDecimal fee = PAGE_RATE.multiply(BigDecimal.valueOf(pages)).setScale(2, RoundingMode.DOWN);
    if (pages > 200) {
        fee = fee.add(PACKING);
    }
    return fee;
}
```

`RoundingMode` needs its import: `import java.math.RoundingMode;`. What is not moved yet gives a zero. Run `./mvnw test`. You should see `Tests run: 12, Failures: 7, Errors: 0`.

## Move the next one

Now move `2000-DUE` in the same way, into a method `due(fee, deposit)`. `fee.subtract(deposit)` takes one amount from the other. The last line of `feeFor` becomes:

```java
return new CopyFee(fee, due(fee, deposit), 0);
```

Run the tests. You should see 7 failures again, and yet you are further. Look under `Results:` at the line numbers. Before, the file test stopped at line 23, where it compares `due`. Now it stops at line 24, at the coupons.

Move `3000-COUPONS` if there is time. Then all 12 pass.

### Compare when you have run it

`2000-DUE`:

```java
/** 2000-DUE */
private BigDecimal due(BigDecimal fee, BigDecimal deposit) {
    BigDecimal due = fee.subtract(deposit);
    if (due.signum() <= 0) {
        due = ZERO;
    }
    return due;
}
```

`3000-COUPONS`, with a fourth constant at the top of the class. The last lines of `feeFor` change too:

```java
private static final BigDecimal COUPON = new BigDecimal("5.00");

public CopyFee feeFor(int pages, BigDecimal deposit) {
    BigDecimal fee = fee(pages);
    BigDecimal due = due(fee, deposit);
    return new CopyFee(fee, due, coupons(due));
}

/** 3000-COUPONS */
private int coupons(BigDecimal due) {
    int coupons = due.divide(COUPON, 0, RoundingMode.DOWN).intValue();
    if (due.remainder(COUPON).signum() > 0) {
        coupons = coupons + 1;
    }
    return coupons;
}
```

# If a line fails

- **`The rule is not written yet` in the last steps of the morning**: the colleague's Java is not in place. Type the `cp` line again, in the folder `practice/morning`.
- **`File [...] could not be read`**: look at the name in `files = "..."`. It starts at the folder `practice/morning`.
- **`Failed to convert String "pages" to type int`**: the test read the heading. `numLinesToSkip = 1` is missing.
- **`expected: <0.00> but was: <0>`**: `BigDecimal.ZERO` has no decimals. Write `new BigDecimal("0.00")`.
- **`Non-terminating decimal expansion`**: `divide` got no scale and no rounding mode.
- **`cannot find symbol`**: look at the name below it. For `BigDecimal` or `RoundingMode`, the import is missing: `import java.math.BigDecimal;` or `import java.math.RoundingMode;`. Another name is misspelled.
- **`int cannot be converted to BigDecimal`**: wrap the whole number: `BigDecimal.valueOf(pages)`.
- **`No such file or directory`**: the terminal is in another folder. Type `pwd` to see which one.
- **You want to start the practice again.** In the folder `week-05/day-04`, type `git restore practice`. It puts back every practice file as it was supplied.
