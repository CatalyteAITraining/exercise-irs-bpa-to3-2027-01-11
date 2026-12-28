# Practice: today's "Your turn" slides

Not an exercise, and nothing checks it. The slides tell you what to type, and when. Every return,
amount, code and date here is made up for the course.

It is a Maven project, like Monday's practice-project. Its classes are in package `returns`, under
`src/main/java/returns`; its tests are under `src/test/java/returns`.

| Section | Files |
|---|---|
| 3.1 Write the test first | `TaxReturn.java`; you write `LateFilingFlagTest.java` and `LateFilingFlag.java`. Then `FilingThreshold.java` and `FilingThresholdTest.java` |
| 3.2 Extend a class, or share methods | `AmendedReturn.java`, `AmendedDemo.java`, `TaxRule.java` |
| 3.3 Call every rule through one type | `StandardDeduction.java`, `FlatCredit.java`, `LatePenalty.java`, `LateFilingPenalty.java`, `RuleReport.java` |
| 3.4 Choose forms for rules and data | `IncomeKind.java`, `IncomeReview.java`, `Payment.java`, `PaymentDemo.java` |
| 3.5 Store returns for lookup | `ReturnIndex.java` |
| 3.6 Make keys a map can find | `EmployerYear.java`, `WageLookup.java` |

## 3.1 Your turn: the late-filing flag's two files

Make `src/test/java/returns/LateFilingFlagTest.java` with this, before `LateFilingFlag.java` exists:

```java
package returns;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LateFilingFlagTest {
    private static final LocalDate DUE = LocalDate.of(2027, 5, 3);

    private static TaxReturn receivedOn(LocalDate received) {
        return new TaxReturn("R-1001", "S", new BigDecimal("48250.00"),
                new BigDecimal("6120.00"), new BigDecimal("5100.00"), DUE, received);
    }

    @Test void lateTheDayAfter() {
      assertTrue(LateFilingFlag.isLate(
        receivedOn(DUE.plusDays(1))));
    }
    @Test void notLateOnTheDay() {
      assertFalse(LateFilingFlag.isLate(
        receivedOn(DUE)));
    }
}
```

Run `./mvnw test`. You should see `cannot find symbol`, because the class does not exist yet. Then make
`src/main/java/returns/LateFilingFlag.java` with this:

```java
package returns;

public class LateFilingFlag {
    public static boolean isLate(TaxReturn taxReturn) {
        return false;
    }
}
```

Run the tests again: one of the two new tests fails. The slide's last step gives the line that makes both pass.

Run the tests with `./mvnw test`. Build with `./mvnw -q compile`, then run one class's `main` with
`java -cp target/classes returns.<ClassName>`, for example `java -cp target/classes returns.RuleReport`.

To put a file back as it was: `git restore <file>` in this folder (`git restore .` for all of them). Files you added yourself, such as `LateFilingFlag.java`, stay until you delete them.
