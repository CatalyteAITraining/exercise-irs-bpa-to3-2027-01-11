# Exercise 1: Three tests for closing a case: the answer

The answer is in `finished/`: the plan, the two Java test classes, and `screen/e2e/close-a-case.spec.ts`. `commands.sh` puts them into a copy of the starter and runs the check; the sign-in server must run. `stretch/` adds the tests of a case on hold and of a case that is closed already. No supplied code changes. The reading is the day's (week 5, day 1).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| The limit is tested at the rule | one class decides it, so the lowest level sees it | § Put each fault at the lowest level that sees it |
| 5.00 and 5.01, beside 0.00 and 4.99 | the two at the limit notice a comparison that moved by a cent; the others only show that the rule works at all | § Test the limit, and one cent more |
| `new BigDecimal("5.00")` by way of the row's text | a `double` could not hold most amounts exactly | week 1 |
| The request test reads the row | the answer says what the service thinks, the row what it did | § Break the code, and look at what was kept |
| It looks at the closing date too | the request asks for it, and the screen does not show it | the change request |
| The browser test tries no amounts | the rule's test does that, in no time | § Leave the browser one question |
| It opens a case of its own | a case can be closed only once, so a fixed case passes once | § Leave the browser one question |
| It looks before the reload and after it | the first shows the screen's memory, the second the database | week 4, day 4 |

## What the steps show

Run on 2026-12-24 on the writer's machine, with Java 21, PostgreSQL 15 and Playwright's own Chromium.

| Step | What was broken | What was printed |
|---|---|---|
| 2 | `<` in place of `<=` | `expected: <true> but was: <false>` |
| 3 | no `cases.save(found);` | `expected: <closed> but was: <open>` |
| 5 | no `onClick` | `Expected substring: "closed"`, and a received text that ends in `Close` |
| Finished early, 1 and 2 | no look at the status in `ClosingService` | `JSON path "$.code" expected:<CASE_NOT_OPEN> but was:<BALANCE_TOO_HIGH>` |

The last row has a trap. Case 1048 is on hold, and it owes 560.00 as well. Without the look at the status, the service still refuses with 409, for the other reason. So a test that looks only for 409 stays green. The answer's test looks at `code`.

## What the check said

| Work handed in | The check |
|---|---|
| the starter | `Not yet: 4 left.` |
| the answer; a second right answer; the stretch | `Done:` |
| only 5.00, or amounts far from the limit; a request test that reads the answer only; a browser test without the reload; the code left broken; a row that does not say how it was broken; Spring for the rule | `Not yet: 1 left.` |
| a browser test that never clicks `Close` | `Not yet: 2 left.` |

## The debrief questions

1. Only the browser test. The other two never see the screen, so they stay green over a button that does nothing.
2. Yes, with two more cases, two more clicks and two more reloads. It would be slower, and a red test would not say which part is wrong.
3. Several answers are right. A case on hold that is closed all the same; two supervisors who click at the same moment; a button that Robin sees, although the service refuses the click.
