# The case desk's page: the penalty request, and the calendar

The desk, its cases and its calendar service are made up.

## The penalty request, for its callers

`POST /api/cases/{caseId}/penalties` records the late-payment penalty of one case. The body is JSON. Every field must be there.

| Field | Type | Its rule |
|---|---|---|
| `unpaidTax` | number | dollars and cents; at least 1; at most 10 digits before the point and 2 after |
| `dueOn` | string, a date | |
| `paidOn` | string, a date | not in the future |
| `workerNo` | string | `W` and two digits, such as `W15` |
| `note` | string | 1 to 200 characters; not only spaces |

Three of these are easier to say in words than in a schema: the digits, "not in the future" and "not only spaces". Say each in its field's `description`.

| Status | When | Body |
|---|---|---|
| 201 | the penalty and its note are recorded | `penaltyId`, `caseId`, `months` (whole numbers) and `amount` (a number). All four are always there. |
| 400 | a field breaks its rule, or the request cannot be read | the desk's error form |
| 404 | the desk has no such case | the desk's error form |
| 409 | the case is closed, or already has its penalty | the desk's error form |
| 422 | the payment was not late | the desk's error form |

## The last day to pay

`GET /api/last-days/{date}` answers with the last day to pay a tax due on that date. It asks the calendar service, which knows the days off.

| The calendar | The desk's service answers |
|---|---|
| Answers | 200, with the last day to pay |
| Answers with an error | 502, code `CALENDAR_ERROR` |
| Does not answer in time, or can't be reached | 504, code `CALENDAR_TIMEOUT`, detail `The calendar service did not answer in time.` |

The desk tries for one second to connect, and waits two seconds for the answer. Both limits stand in the settings.
