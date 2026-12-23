# The case desk's page: the late-payment penalty

The desk, its cases and its workers are made up. The penalty is United States tax law.

## The rule

A taxpayer filed on time and showed the tax on the return, but paid it late, in one payment. The penalty is 0.5 percent of the unpaid tax for each month, or part of a month, from the date the tax was due to the date it was paid. It is never more than 25 percent of the unpaid tax. A month runs from the due date to the same day of the next month. Work the penalty out on the whole amount, and round once, at the end, to the cent. Half a cent goes up.

Two worked answers:

| Unpaid tax | Due | Paid | Months | Penalty |
|---|---|---|---|---|
| 1480.00 | 2026-04-15 | 2026-07-02 | 3 | 22.20 |
| 1480.00 | 2026-04-15 | 2026-04-16 | 1 | 7.40 |

**Where the rule comes from.** Both pages were opened on 2026-12-23.

- IRS, [Failure to pay penalty](https://www.irs.gov/payments/failure-to-pay-penalty): "The failure to pay penalty is 0.5% of the unpaid taxes for each month or part of a month the tax remains unpaid. The penalty won’t exceed 25% of your unpaid taxes."
- 26 CFR 301.6651-1(b)(2), [on the Cornell Law School site](https://www.law.cornell.edu/cfr/text/26/301.6651-1), on what a month is: "the period which terminates with the date numerically corresponding thereto in the succeeding calendar month and each such successive period shall constitute a month". Under (b)(3), a due date on a weekend is "immaterial in determining the number of months".

Rounding half a cent up is the desk's own choice, not the law's.

**This is not week 1's penalty.** That one was invented: 2 percent for each full 30 days. Here part of a month counts.

## What the rule leaves out

The service does not refuse these. It would answer with a number, and the number could be wrong. The desk keeps them away from it.

- Reasonable cause, or relief. The desk has already looked.
- An installment agreement (0.25 percent for a month, for an individual who filed on time), and tax still unpaid 10 days after a notice of intent to levy (1 percent).
- Tax paid in several parts, and tax the return did not show.
- Interest, which is worked out apart.
- A due date that is the last day of a month, which has a rule of its own. The desk's due dates are the 15th.
- A due date on a day off. A payment on the next business day is on time, so the desk does not send it here. For a later payment, months still count from the due date itself.

## The request

`POST /api/cases/{caseId}/penalties`, with these fields. `requests/good.json` is one.

| Field | Its rule |
|---|---|
| `unpaidTax` | must be there; at least 1.00; at most 10 digits before the point and 2 after |
| `dueOn` | must be there; a date |
| `paidOn` | must be there; a date, not in the future |
| `workerNo` | must be there; `W` and two digits |
| `note` | must be there; not only spaces; 200 characters at most |

The service does not add the penalty to the case's balance. The desk's nightly job does that.

## The answers

A good request is answered 201, with `penaltyId`, `caseId`, `months` and `amount`. The refusals are decided in this order:

| Status | Code | When |
|---|---|---|
| 400 | `CHECK_THE_FIELDS` | a field breaks its rule, or the request cannot be read |
| 404 | `CASE_NOT_FOUND` | the desk has no such case |
| 409 | `CASE_CLOSED` | the case is closed |
| 409 | `PENALTY_EXISTS` | the case already has its penalty |
| 422 | `NOT_LATE` | the payment was not late |

## The log

One line at `INFO` for each penalty recorded. It holds `caseId=` with the case's number and `penaltyId=` with the penalty's number. The note is never in the log.
