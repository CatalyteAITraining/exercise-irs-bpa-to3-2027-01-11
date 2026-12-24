# What the case desk needs

The desk keeps its cases in a spreadsheet. Last month one return had two open cases for the same issue, and a payment was recorded on a case that nobody could find. The desk wants a database that refuses such rows. The course made up this desk and all its data.

## What the desk told us

1. A taxpayer may file many returns. Each return belongs to one taxpayer. *These two tables are given.*
2. Each case is about one return. A return may have several cases over time, or none.
3. A return never has two cases for the same issue.
4. Each case has an issue, the date it was opened, a balance due, and a status. The status is `open`, `on hold` or `closed`, and nothing else.
5. A closed case has the date it was closed. Any other case has no closing date.
6. Each payment is made on one case. A case may have several payments, or none yet.
7. The amount of a payment is always more than zero.
8. Several case workers may work on one case, and one case worker may work on several cases. *The table of case workers is given.* The desk keeps the date of each assignment, and the role. A worker is assigned to the same case only once.
9. A return may be selected for examination, at most once. The desk keeps the date and the reason. Most returns are never selected.
10. History is kept: a return that has cases cannot be removed.
11. Every detail above must be present, except the two dates that can be empty: a closing date (sentence 5), and the date a payment was posted. A payment that has just arrived is not posted yet.

## The names to use

Everyone who works on these tables uses the same names. The table below gives each table's own facts. It leaves out keys and the columns that link one table to another: those are yours to decide.

| Table | Its own facts |
|---|---|
| `tax_case` | `issue`, `status`, `opened_on`, `closed_on`, `balance_due` |
| `payment` | `paid_on`, `posted_on`, `amount` |
| `case_worker` | `worker_no`, such as `W07`; `worker_name`; `office` |
| `case_assignment` | `assigned_on`, `role` |
| `examination_selection` | `selected_on`, `reason` |

- **A generated key** is named for its thing: `case_id` for a case, `payment_id` for a payment. Only cases and payments need one: a case worker already has a number, which never changes. For the last two tables, decide what identifies a row.
- **Money** is `numeric(12,2)`. Every `_on` column is a `date`. The rest are `text`, except the linking columns: each has the type of the key it refers to.
- **A linking column** has the same name as the key it refers to. In `tax_return`, `taxpayer_id` refers to `taxpayer_id` in `taxpayer`.
- The table of cases is `tax_case`, because SQL keeps the word `case` for itself.
