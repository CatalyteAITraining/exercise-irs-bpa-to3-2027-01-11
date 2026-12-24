# Exercise 2: The contract, and one call to another service: the answer

The answer is five files, in the places where the exercise has them. `commands.sh` puts them over the supplied start in a temporary folder and runs the tests and the check. `stretch/openapi.yaml` also describes the last-day request.

## Each part, and why

| Part | Reason, in plain words | The reading's section |
|---|---|---|
| The path, `post`, and the look-up's own `parameters` | The case's number is described once, and pointed at | § Point at a block you already have |
| `PenaltyRequest` with all five fields under `required` | A field left out of `required` tells the caller that it may be missing | § Write the request in OpenAPI |
| `^W[0-9]{2}$` | Without `^` and `$`, a pattern fits any text that holds the three characters | the README's own line |
| Four refusals that point at one block | All the desk's errors have one form | § Point at a block you already have |
| `amount` changed back in Java, not in the contract | Callers rely on the contract | § Keep the service to its contract |
| Both limits in the settings | A slower calendar needs a new number, and not new code | § Give up after a while |
| 502 for an error, 504 for no answer | The caller learns that the trouble lies further back | § Plan for three outcomes |

## What else the check accepts

- A schema written in place under `requestBody`, in place of a `$ref`.
- Any descriptions. It asks only that `unpaidTax`, `paidOn` and `note` have one, and cannot judge the words.
- `minimum: 1` or `minimum: 1.00`; a largest amount, or none.
- `1000ms` in place of `1s`.
- It cannot see a limit to connect at work, because no address on a workstation stays silent when asked to connect. It looks for the setting and for `setConnectTimeout`.

## Each requirement, and the clause that checks it

| What the README asks | Clause of `Check.java` |
|---|---|
| Steps 2 and 3: the contract fits the service | `./mvnw test`, with the supplied `ContractTests` unchanged |
| Step 2: the request half, which `ContractTests` does not judge | a good body fits; 4 values at the edges fit; 5 bodies with a field left out and 9 with one bad value do not; `format: date`; three descriptions; `required: true`; `caseId` |
| Step 3: four refusals, `Penalty`, quoted statuses | each `$ref`; the `required` list; no status without quotation marks |
| Step 4: changed back | the tests, which fail on `penalty` |
| Steps 5 and 6: three outcomes and two limits | a calendar of the check's own: a success, an error, silence and nothing there; the wait is about two seconds; another `read-timeout` changes it |

## The answer set, with what the check printed

Run on 2026-12-23 on the writer's machine. The supplied start prints `Not yet: 4 left.` After step 3 it prints `Not yet: 2 left.` Each row is the answer with one change.

| Change | Printed |
|---|---|
| `note` not under `required` | `Step 2: the schema lets a request leave out note. The page says every field must be there.` |
| no `minimum` | `Step 2: the schema accepts a value of unpaidTax below the page's smallest amount.` |
| pattern without `^` and `$` | `Step 2: the schema accepts a value of workerNo with too many digits.` |
| no 422 | `Step 3: ./mvnw test has 1 failing test(s), the first answers422WhenThePaymentWasNotLate. ...` |
| `201:` without quotation marks | `Step 3: a status in openapi.yaml stands without its quotation marks. ...` |
| one space too many before `requestBody` | `Step 2: openapi.yaml can't be read yet. ...` and 6 failing tests |
| `penalty` left in Java | `Step 3: ./mvnw test has 1 failing test(s), the first answers201WhenThePenaltyIsRecorded. ...` |
| two seconds written in Java | `Step 5: with another read-timeout in the settings, the wait does not change. Take the limit from CalendarSettings.` |
| no `setConnectTimeout` | `Step 5: the limit of one second to connect is not in application.yml, or RestCalendarClient does not use it.` |
| limits of 60 seconds | `Step 5: with a calendar that says nothing, the service waited 10 seconds. ...` |
| 502 for silence | `Step 5: a calendar that says nothing got 502 CALENDAR_TIMEOUT. The page says 504 CALENDAR_TIMEOUT.` |

## The second stretch step

`POST /api/cases` can't be asked again without harm: sent twice, it opens two cases. The caller could send a number of its own, the same one each time. The desk would keep it, and for a number it has seen it would repeat its first answer. A second penalty is refused with 409 already, so asking again records nothing twice.

## Trainer gaps

- Not run on a course workstation yet. It needs the Maven libraries there, and ports 8080 and 8090 free.
- The calendar knows weekends and one holiday, April 17, 2023. Any other holiday counts as a business day.
