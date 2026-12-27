# Practice: today's demos and "Your turn" slides

Not an exercise, and nothing checks it. The slides tell you what to type, and when.

It holds yesterday's seven tables, finished, with a few more rows. In a terminal in the course folder:

```sh
source week-02/connect.sh
cd week-02/day-03/practice
dropdb --if-exists casework
createdb casework
psql -d casework -v ON_ERROR_STOP=1 -f setup.sql
```

You should see `The case desk is ready: 7 tables, 8 cases.`

| File | What it is |
|---|---|
| `schema.sql` | The seven tables and their rules |
| `rows.sql` | The rows |
| `setup.sql` | Runs both |
| `sheets.sql` | Two plain tables with no rules, `return_sheet` and `payment_sheet`, for the slides on loading. Run it after `setup.sql` |

To type queries, open `psql -d casework`. End each query with a semicolon, and leave with `\q`. The slides change rows, too. To get the first rows back, leave `psql` with `\q`, then run the last three commands above again.
