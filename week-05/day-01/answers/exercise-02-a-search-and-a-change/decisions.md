# Exercise 2: A search, and a colleague's change: the answer

The answer is in `finished/`: `CaseSearch.java`, the new test in `CaseApiTests.java`, and `review.md`. `commands.sh` puts them into a copy of the starter and runs the check. `stretch/` holds a search that takes `%` and `_` as ordinary text. The reading is the day's (week 5, day 1).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| A named parameter for the pattern | the database gets the statement and the text apart, so no text can change the statement | § Keep what a person types out of the statement |
| The `%` signs stand in the value | inside quotes, `:pattern` would be ordinary text, and the search would find nothing | the same |
| `lower(...)` on one side and `toLowerCase()` on the other | the search must still find `PAY`; `ILIKE` would do as well | the same |
| The test sends a text that made every row come back | `pay` is green before the repair and after it | the same |
| The test looks for 0 cases, and not only for 200 | the old search answered 200 too, with all 12 | the same |
| `CaseController` is as supplied | the weakness is where the statement is built | the same |

## What the steps show

Run on 2026-12-24 on the writer's machine, with Java 21 and PostgreSQL 15.

| Step | What was sent or run | What came back |
|---|---|---|
| 1 | `pay` | 200 and three cases |
| 2 | one quote | 500, and `bad SQL grammar` in the log |
| 2 | `zzz%' or 'a' like 'a` | 200 and all 12 cases |
| 3 | the new test on the old search | `JSON path "$.length()" expected:<0> but was:<12>` |
| 4 | the same text after the repair | 200 and `[]` |
| Finished early, 1 | `%`, and then `_` | 12 cases each time; with the stretch, none |

## What the check said

| Work handed in | The check |
|---|---|
| the starter | `Not yet: 4 left.` |
| the answer; two other right repairs, among them `?` in the statement; the stretch | `Done:` |
| quotes doubled by hand, or taken out; `%` signs inside the quotes, or none; the lowercase lost; no new test; a test that is red for another reason; an empty line in the review | `Not yet:`, with the line that says why |

The check reads the review only for being there. Whether the decision is right is for the talk afterwards.

## The change

`finished/review.md` refuses it. `BalanceService` compares the lead of the case with `change.workerNo()`, a number that comes from the body. The sender types that number. So anybody who is signed in can write the lead's number, and set the balance to 0.00. It is A01, Broken Access Control: the service knows who is asking, from the token, and asks the sender instead.

The two new tests are honest and green. Each sends a number and gets what fits the number. None sends the number of one person as another, so none can notice.

It would be acceptable when the service takes the person from the token, and a test shows that another person with the lead's number in the body gets 403.

Other remarks are right too, such as that nobody writes down who changed a balance. They are not the reason for the refusal.

## The debrief questions

1. Refuse, because of `if (!leads(change.workerNo(), caseId)) {`.
2. It tells you that what somebody thought of works. It says nothing about what nobody thought of, here a typed quote and a typed number.
3. It would stop this text, and it would refuse an issue such as `driver's license`. It would also have to stand in front of every other search that is built in this way. The parameter closes the weakness itself.
