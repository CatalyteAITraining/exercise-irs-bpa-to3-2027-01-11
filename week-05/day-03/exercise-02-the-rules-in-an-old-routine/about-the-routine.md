# The payment plan routine, CDPLN100

A made-up routine for a made-up case desk. It is not an IRS rule.

The desk calls it once for each case. It takes a balance and splits it into monthly payments. Nobody at the desk can explain all of it today.

You don't need a COBOL compiler. The routine was run for you, and its answers were saved.

## What you have

| File | What it is |
|---|---|
| `CDPLN100.cbl` | The routine, 140 lines. Its numbers in columns 1 to 6 are the line number times 100. |
| `CDPLNREC.cpy` | Its copybook: what goes in, and what comes out. |
| `samples/a-trusted.csv` | 26 cases, one on each line: what went in, then what the routine answered. |
| `samples/a-trusted-in.txt`, `samples/a-trusted-out.txt` | The same 26 cases as flat records. |

## The columns of the CSV file

| Column | From the copybook | Notes |
|---|---|---|
| `caseNo` | `PL-CASE-NO` | |
| `office` | `PL-OFFICE-CD` | Text. `07` keeps its zero. |
| `balance` | `PL-BALANCE` | |
| `monthsAsked` | `PL-MONTHS-REQ` | `0` means that nobody asked for a number of months. |
| `status` | `PL-STATUS-CD` | Text. The copybook names the three codes. |
| `months` | `PL-MONTHS` | |
| `charge` | `PL-CHARGE` | |
| `payment` | `PL-PAYMENT` | Each payment except the last one. |
| `lastPayment` | `PL-LAST-PAYMENT` | |

## COBOL words in this routine

What each word does here. Somebody who reads COBOL can tell you more.

| What you see | Line | What it does here |
|---|---|---|
| `IF PL-PLAN-MADE`, a name from a line with 88 | 54, 84 | It asks whether the field above that name holds the name's value. The copybook has three such names, and line 42 has one. |
| `SET PL-NO-BALANCE TO TRUE` | 66, 68, 72 | It puts the name's value into the field. Here `PL-STATUS-CD` becomes `10`. |
| `GO TO 1000-EXIT` | 69 | It goes on at that name, and leaves out the lines between. |
| `DIVIDE a BY b GIVING c REMAINDER d` | 115-116 | It divides `a` by `b`. The result goes into `c`, and what is left over goes into `d`. Here `c` holds whole numbers only. |
| `INITIALIZE` | 65 | It empties the fields: numbers become zero, and text becomes spaces. |
| `COPY CDPLNREC` | 49 | The text of the copybook stands here when the routine is compiled. |
| `REQ0731`, at the right edge | 88-90 and others | No statement. It is the number of a request in the change log, lines 15 to 24: the line was added or changed for that request. |

## The flat records

A small program read the first file, called the routine, and wrote the second file. Amounts have a sign first, and no decimal point: `+000120000` is 1200.00.

- In, 20 characters: case number 6, office 2, balance 10, months asked for 2.
- Out, 44 characters: case number 6, status 2, months 2, charge 10, payment 12, last payment 12.
