# Where the assistant was wrong

One row for each mistake that you find in `assistant/PaymentPlanRule.java`. Take more rows if you need them. A line is the line number that VS Code shows beside the routine.

| What its Java does | What the routine does, with the line | The test or the case that showed it |
|---|---|---|
| It rounds the charge to the nearest cent | It cuts off what comes after the cent: line 104 has no `ROUNDED` | `odd_theChargeIsCutOffAfterTheCent` |
| It gives 36 months from exactly 10,000.00 | Only over 10,000.00: line 88 | `odd_exactlyTenThousandGetsTheShorterPlan` |
| It joins a small last payment to the one before | The last payment has no smallest amount: lines 136-138 | case 500124 |

- What I kept from the assistant's Java, and how I checked it: the two early returns, the months and office 14, each compared with its paragraph and then with the tests
