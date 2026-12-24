# Exercise 2: Two complaints: the answer

The answer is in `finished/`: a filled-in `findings.md`, `api.ts` with the first fix, and `PaymentService.java` with the second. `commands.sh` puts them into a copy of the starter and runs the check. The reading is the day's (week 5, day 2).

## The two faults

| | Complaint 1 | Complaint 2 |
|---|---|---|
| What the person saw | the list stays as it is | the payments of case 1042 could not be loaded |
| The evidence | Network: the request is `/api/cases?text=late`, status 200, with all 12 cases. `openapi.yaml` calls the parameter `issue` | Network: status 500. Log: `Unexpected failure`, a `NullPointerException`, and as the first line of our own `PaymentService.lastPostedOn(PaymentService.java:37)`. Rows: two of the three payments have an empty `posted_on` |
| The cause | the screen sends the text under a name that the service does not know, and the service ignores it | the newest posting date is looked for among dates of which some are empty |
| The file and the line | `screen/src/api.ts`, line 60 | `service/src/main/java/casedesk/payments/PaymentService.java`, line 37 |
| The fix | `issue` in place of `text` | leave out the empty dates before the newest is chosen |

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| Change the screen, not the service | `openapi.yaml` is the agreement, and the service keeps it | § Read what the browser asked, and what it got |
| Try case 1046 too | it has one payment and fails, so the number of payments is not the cause | § Turn a complaint into two ideas and two places to look |
| Leave the empty dates out, and don't write a date into the rows | an empty date is true: the bank has not confirmed the payment yet | § Get from the line to the cause |

## What the steps show

Run on 2026-12-24 on the writer's machine, with Java 21, PostgreSQL 15 in a container, and a browser without a window.

| Step | What was done | What was seen |
|---|---|---|
| 1 | signed in as `robin` | 12 cases |
| 2 | `late` and Find | still 12 cases |
| 3 | the same, after the fix | 6 cases |
| 4 | Payments for 1045, then for 1042 | 1 payment, 300.00; then the alert, and `500` in Network |
| Finished early, 1 | the same, after the second fix | the check says `The second fault is mended too.` |
| 5 | the check on the starter, then with the first fix and the findings | `Not yet: 8 left.`, then `Done:` and `The second fault is still there.` |

## What the check said

| Work handed in | The check |
|---|---|
| the starter | `Not yet: 8 left.` |
| the answer; a second right answer; the first fix only | `Done:` |
| another wrong name; the whole list fetched and nothing asked; an empty search that finds nothing; one idea only; no line for the second | `Not yet:`, each with a line that names it |

The check reads the form of `findings.md`, and not its sense. Read the cause sentences yourself.

## The debrief questions

1. Any idea that fell with evidence is a good answer. An idea that nobody looked at did not fall.
2. The browser: which request failed, and when. The log: where the program stopped. The rows: which data makes it stop.
3. The screen could show what was searched for, and how many cases were found. "12 of 12 cases" beside `late` would have looked wrong at once.
