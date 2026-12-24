# What we found

One part for each complaint. Write your ideas before you change anything. An idea that turns out wrong stays in the table.

## Complaint 1

| What it could be | Where I looked to find out | What I saw. Does the idea stand or fall? |
|---|---|---|
| The service does not search | `curl` with `issue=late` | six cases, all late. Falls: the service searches well |
| The screen asks for something else | F12, Network, the request after Find | `/api/cases?text=late`, and `openapi.yaml` calls it `issue`. Stands |

- The cause, in one sentence: the screen sends the text under a name that the service does not know, so the service answers with every case
- The file and the line: `screen/src/api.ts`, line 60
- After my fix, I saw: six cases for `late`, and one for `math`

## Complaint 2

| What it could be | Where I looked to find out | What I saw. Does the idea stand or fall? |
|---|---|---|
| The case has too many payments | case 1046, which has one | the same alert. Falls |
| A payment without a posting date | the service's log, then `psql` | `NullPointerException`, and `posted_on` is empty in 1042 and 1046. Stands |

- The cause, in one sentence: the newest posting date is looked for among dates of which some are empty
- The file and the line: `PaymentService.java`, line 37, called from line 27
- After my fix, I saw (only if you fixed it): 3 payments, 900.00, the last posted on 2026-07-03
