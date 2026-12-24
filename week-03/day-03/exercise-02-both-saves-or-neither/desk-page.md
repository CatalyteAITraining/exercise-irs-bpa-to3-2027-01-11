# The case desk's page: a table for late-payment penalties

The desk wants its late-payment penalties kept in a table of their own, `late_payment_penalty`. One row is one penalty.

## The columns

The service uses these names, so keep them exactly.

| Column | Holds |
|---|---|
| `penalty_id` | the penalty's own number, which the database gives |
| `case_id` | the case the penalty is on |
| `unpaid_tax` | the tax that was not paid on time, in dollars and cents |
| `due_on` | the day the tax was due |
| `paid_on` | the day it was paid |
| `months` | how many months late, a whole number |
| `amount` | the penalty, in dollars and cents |

## The rules

1. Each penalty has a number of its own. Nobody types it.
2. A penalty is always on a case that the desk has.
3. A case has at most one late-payment penalty.
4. Every column has a value in every row.
5. The tax was paid after the day it was due.
6. A penalty is more than zero.

Give every rule except the fourth a name that says what it protects. When a row is refused, the desk reads that name in the log.
