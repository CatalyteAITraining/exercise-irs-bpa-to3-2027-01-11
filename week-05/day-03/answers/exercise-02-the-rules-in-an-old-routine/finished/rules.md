# What CDPLN100 does

A line is the line number that VS Code shows beside the routine. A case is a case number from `samples/a-trusted.csv`.

## Rules

| The rule, in my own words | Lines | A case that shows it |
|---|---|---|
| Nothing owed, no plan: status 10, and every number is zero | 67-70 | 500104 |
| Under 50.00: one payment, no charge, status 20 | 71-76 | 500106 |
| Nobody asked for a number of months: the routine starts from 12 | 84-86 | 500115 |
| At most 24 months, or 36 when the balance is over 10,000.00 | 87-93 | 500113 |
| Office 14: a plan of 12 months gets 11 | 95-97 | 500116 |
| 1.25 percent is added. What comes after the cent is cut off | 104-105 | 500103 |
| Each payment is the total by the months, cut off after the cent | 112 | 500102 |
| A payment under 25.00 becomes 25.00, and the months are counted again | 113-120 | 500126 |
| The last payment is what is left. It can be very small | 136-138 | 500124 |

## Edge cases

| What goes in | What comes out | Case |
|---|---|---|
| A balance of exactly 50.00 | a plan of 3 payments, the last one 0.62 | 500107 |
| A balance of exactly 10,000.00, 36 months | 24 months. One cent more gives 36 | 500109 |
| 400.00 for 18 months | 17 months, and nothing says why | 500126 |

## What never runs

- Lines, and how I know:

Your trainer has this part, until the recap.

## Wrong in the explanation

| The number of its point | What is true | The lines or the case that show it |
|---|---|---|
| | Your trainer has this part, until the recap. | |

## Open questions for the owner of the rule

- Why does office 14 get 11 months?
- Is the charge cut off on purpose, or did somebody forget to round it?
- The comment in line 109 says that every payment is 10.00 or more. Is a last payment of 0.01 what you want?
- Should a balance of exactly 10,000.00 get 36 months?
