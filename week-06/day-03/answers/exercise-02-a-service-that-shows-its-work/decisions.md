# Exercise 2: A service that shows its work: the answer

The answer is in `finished/`: `PaymentImportController.java` and `application.yml`. `commands.sh` puts them into a copy of the starter and runs the check. The reading is the day's (week 6, day 3).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| `increment()` stands below `payments.add(payment);` | a refused payment throws an exception, so the line is not reached | § Count one thing that people care about |
| The log line stands there too | "imported" must be true when the line says it | § Write one line that a program can search |
| The case number, and not the amount | the number is enough to find the row, and the log is read by many | § Keep people out of the log |
| `structured:` goes into the `logging:` part that is there | a file can hold each name once | § Write one line that a program can search |
| The request's name is not in the message | the supplied filter gives it to every line of the request, and JSON shows it | § Follow one request through the service |

## What the steps show

Run on 2026-12-24 on the writer's machine, with Java 21 and PostgreSQL 15 in a container.

| Step | What was done | What was printed |
|---|---|---|
| 1 | one payment | `201`, and no line with `night-1` |
| 2 | the page, a payment, a refused one, the page | `0.0`, `201`, `409`, `1.0` |
| 3 | a payment, before the log is JSON | `Payment imported caseId=1049`, with no request's name |
| 5 | `night-1` and `night-3` | one JSON line for each; the second is a `WARN` that names the broken rule, `payment_is_on_a_case` |
| 6 | the check | `Done:`, in about 10 seconds |

A payment with a wrong key gets `401`, and the log says `Import refused: no key, or a wrong one`.

## What the check said

| Work handed in | The check |
|---|---|
| the starter | `Not yet: 3 left.` |
| the answer; a second right answer, with `addKeyValue` for the case number and a tag on the counter | `Done:` |
| the counter only | `Not yet: 2 left.` |
| counted before the save; logged before the save; no counter; no case number in the line; no JSON | `Not yet:`, each with a line that names it |

The check can't see an amount or a name in the line. Read each learner's line yourself.

## Finished early

1. From `on-a-cluster.txt`: both lines for `night-2` come from the copy whose name ends in `xk74x`. The counter went from `0.0` to `1.0` with `night-1`, and `night-3`, which was refused, left it there.
2. After the new start the counter shows `0.0`, and the database still has the ten payments. A report takes the rows. The counter is for seeing that something moves, and how fast.
3. `ErrorHandler.java` answers for the database's refusals, and `ImportKeyFilter.java` for a wrong key. A good answer says which refusals it counts.
4. For example: Has the import saved a payment in the last hour? If not, and it stays so for ten minutes, write to the person on duty. By day nobody is woken, because the import runs at night.

## The debrief questions

1. It would count every payment that arrived, the refused ones too. On a night when all are refused, it would look like a good night.
2. In the log of the copy that took the request. A tool that collects both logs helps. Each copy has its own counter, so the sum is what counts.
3. You know which request, when, and that the case doesn't exist. You still have to look up who sent case 9999, and why.
