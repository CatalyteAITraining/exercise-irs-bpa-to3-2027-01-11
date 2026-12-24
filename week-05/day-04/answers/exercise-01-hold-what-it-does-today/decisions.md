# Exercise 1: Hold what it does today: the answer

Supplied: the Java names, one example test, the samples, the assistant's Java. The tests and the notes are the learner's.

The answer is in `finished/`: `PaymentPlanRuleTests.java` and `what-failed.md`. `commands.sh` puts them into a copy of the starter and runs the check. The reading is the day's (week 5, day 4).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| One test reads all 26 rows | every trusted case is used, and a new sample needs no new code | § Take the expected value from a trusted run |
| The expected values come from the file only | nobody ran another case, so nobody knows its answer | § Take the expected value from a trusted run |
| Each odd result has a test of its own | a name says that the result is kept on purpose | § Know when the capture is complete |
| `assertEquals` on `BigDecimal`, decimals too | the routine always writes two, and the record's readers expect them | § Take the expected value from a trusted run |
| The tests are committed before any Java rule | the tests then can't be shaped by the new code | § Know when the capture is complete |

## The odd results in this answer

Three are enough. This answer has five.

| Test | Case | What is odd |
|---|---|---|
| `odd_theChargeIsCutOffAfterTheCent` | 500103 | 12.50625 becomes 12.50, and not 12.51 |
| `odd_exactlyTenThousandGetsTheShorterPlan` | 500109 | the longer plan starts one cent above 10,000.00 |
| `odd_office14GetsElevenMonthsForTwelve` | 500116 | one office gets another plan, and the reason is lost |
| `odd_theSmallestPaymentCanShortenThePlan` | 500126 | 18 months asked, 17 given |
| `odd_theLastPaymentCanBeOneCent` | 500124 | the last payment is 0.01, and a comment in the routine says otherwise |

## What the run shows

Run on 2026-12-24 on the writer's machine, with Java 21: 32 tests, 32 errors with the empty rule. With the assistant's Java, 12 of the 32 fail: 8 rows of the file, and 4 of the 5 odd results. Office 14 passes, because the assistant kept it. Another set of tests gives another count.

## What it refuses

All samples with no test for an odd result, or with two, a few easy samples, an odd result "repaired", a case that is not in the file, and a missing row in `what-failed.md`.

## Finished early

A fourth odd result: any row of the table above that you don't have yet. Three questions that a rule list gives. A balance of exactly 50.00 has a case, and 0.01 has none. Office 14 has no case with a balance over 10,000.00. `PL-MONTHS-REQ` has two digits, so 99 is possible, and no case asks for more than 37. These answers belong to the person who can run the routine.

## The debrief questions

1. The owner of the rule, not the developer. They need the case, both values, the line of the routine, and who is touched by a change.
2. "Rounded to the nearest cent", "10,000.00 and up" and "As the comment in the routine says". Each names a decision that the code makes otherwise.
3. That the result is odd, that somebody saw it, and that it is kept until its owner decides.
