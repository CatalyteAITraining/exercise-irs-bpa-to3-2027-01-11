# Practice: today's demos and "Your turn" slides

Not an exercise, and nothing checks it. The slides tell you what to type, and when.

It uses two databases. `desk` is yesterday's case desk, with two more returns, one more case and one more payment. `filings` has the same tables with 100,000 made-up returns. In a terminal in the course folder:

```sh
source week-02/connect.sh
cd week-02/day-04/practice
dropdb --if-exists desk
createdb desk
psql -d desk -f setup.sql
dropdb --if-exists filings
createdb filings
psql -d filings -f filings.sql
```

You should see `The case desk is ready: 7 tables, 9 cases.` and `The filings are ready: 25000 taxpayers, 100000 returns.`

| Part of the morning | Run, in this order |
|---|---|
| A chain back to its first row | `psql -d desk -f chain.sql` |
| Every row, with a total beside it | `psql -d desk -f beside.sql` |
| Places, and a tie | `psql -d desk -f places.sql`, then `psql -d desk -f last-filed.sql`, then your own file: see "A place for each payment" below |
| Back along the rows, to read later | `psql -d desk -f running.sql` |
| Read a plan | `psql -d filings -f by-city.sql` |
| What a step does | `psql -d filings -f estimate.sql` |
| Ask once | `psql -d filings -f count-each.sql`, then `psql -d filings -f count-once.sql` |
| One index | `psql -d filings -f one-filer.sql`, then `psql -d filings -f index-1.sql`, then `one-filer.sql` again |
| Two columns | `psql -d filings -f index-2.sql`, then `one-filer.sql` and `one-day.sql` the same way |

### A place for each payment

Which payment of each case is the largest? In this folder, make a new file named `my-places.sql`, and type:

```sql
SELECT case_id, amount,
  rank() OVER (PARTITION BY case_id
    ORDER BY amount DESC) AS place
FROM payment
ORDER BY case_id, place;
```

Save it, then run `psql -d desk -f my-places.sql`. You should see 6 rows. Case 1042 has the places 1, 2 and 2, because two of its payments are equal.

### The files for `filings`

The query files for `filings` start with `EXPLAIN ANALYZE`, so they print a plan and not the rows. The costs and times on your screen differ a little from the slides. To start again with no index, run the last three commands of the first block again.
