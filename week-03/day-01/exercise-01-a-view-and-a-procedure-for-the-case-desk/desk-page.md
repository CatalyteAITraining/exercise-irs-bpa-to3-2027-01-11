# What the desk asks for

Two requests from the head of the case desk. The desk and its data are made up.

## 1. One place to look up the money

"Every morning, three of us write the same query, and we get three different answers. Give us one thing to read, called `case_money`. One line for each case, whatever its status:

| Column | What it shows |
|---|---|
| `case_id` | the case |
| `status` | its status |
| `balance_due` | what the case still owes. The nightly job takes a payment off when it is posted, so show this column as it is |
| `payments` | how many payments the case has had, posted or not |
| `paid` | what those payments add up to |

Many cases have had no payment. They must be there too, with 0 in both columns."

## 2. One safe way to close a case

"People close cases by hand, and it goes wrong. Case 1047 is closed, and it still owes 120.00. Give us a procedure called `close_case`. We tell it the case number and the closing date, in that order.

- It closes the case only when the case is open and owes nothing. A case on hold is waiting for somebody, so it stays on hold.
- A closed case has the status `closed`, and the date that we gave.
- For anything else, it changes nothing, and it stops with an error. Its message names the case number, and it is true for every case that it refuses."
