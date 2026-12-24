# What we found

Write your ideas before you change anything. An idea that turns out wrong stays in the table.

| What it could be | Where I looked to find out | What I saw. Does the idea stand or fall? |
|---|---|---|
| The save failed, and nobody was told | the service's log | no error, and "Callback saved". Falls |
| It was saved to another case | the statement with its values, then `psql` | the row of 1042 has the date and the note for 1043. Stands |

- What the service answered, and what its log said: `200` with the plan for 1043, and `Callback saved caseId=1043`
- The statement that ran, its values, and how many rows it changed: `UPDATE callback ... WHERE worker_no = :workerNo`, with `W07`. It changed 1 row, so nothing was added
- The row in the table afterwards: only case 1042, and it has 2027-02-18 and the note for 1043
- The cause, with the file and the line: `CallbackStore.java`, line 28: it changes the row of the worker, and not the row of the case
- My test, and the line that said why it failed before the fix: `oneWorkerPlansCallsForTwoCases`: `expected: <[1042 2027-02-16, 1043 2027-02-18]> but was: <[1042 2027-02-18]>`
- The row in the table after the fix: two rows, each with its own date
