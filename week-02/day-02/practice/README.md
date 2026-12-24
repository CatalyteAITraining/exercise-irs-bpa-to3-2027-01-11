# Practice: today's demos and "Your turn" slides

Not an exercise, and nothing checks it. The slides tell you what to type, and when.

## tables/

The small tables of today's teaching. In a terminal in the course folder:

```sh
source week-02/connect.sh
cd week-02/day-02/practice/tables
```

Each part starts from an empty database: `dropdb casework`, then `createdb casework`. If `dropdb` says that the database does not exist, go on.

| Part of the day | Run, in this order |
|---|---|
| Your first table | `taxpayer.sql` |
| Rules on a table | `notice.sql`, then `row-1.sql` to `row-5.sql`: one is accepted, and four are refused on purpose |
| A child and its parent | `returns.sql`, then `delete-taxpayer.sql`: refused on purpose |
| Many-to-many and one-to-one | `returns.sql`, `relationships.sql`, then `second-extension.sql`: refused on purpose |

### Your own rule

In `notice.sql`, add this line under the line that holds `notice_amount_not_negative`:

```sql
    CONSTRAINT notice_kind_is_known CHECK (kind IN ('balance due', 'late filing')),
```

`IN` allows only the words in its list. Text goes in single quotes, and the comma is there because another rule follows. Save the file. Does row 1 still get in? Say what you expect, then run these in `practice/tables`:

```sh
dropdb casework
createdb casework
psql -d casework -v ON_ERROR_STOP=1 -f notice.sql
psql -d casework -v ON_ERROR_STOP=1 -f row-1.sql
```

You should see `CREATE TABLE`, `INSERT 0 1`, then an `ERROR`, on purpose. Which rule does it name?

### Any file

Run a file with `psql -d casework -v ON_ERROR_STOP=1 -f <file>`. The tables `notice`, `representative`, `representation` and `filing_extension` are used only here.

## http/

`CaseServer.java` is a small stand-in for the case service, for the trainer's demo. It knows case 1042 only, and sends nothing back to a request about another case. Its rows are in memory. In one terminal, in the folder `http`: `java CaseServer.java`. In another terminal:

```sh
curl -i -H 'Authorization: Bearer token-of-W07' http://localhost:8080/cases/1042
curl -i -H 'Authorization: Bearer token-of-W07' -H 'Content-Type: application/json' -d '{"amount": "250.00"}' http://localhost:8080/cases/1042/payments
curl -i -H 'Authorization: Bearer token-of-W07' -H 'Content-Type: application/json' -d '{"amount": "two hundred"}' http://localhost:8080/cases/1042/payments
```

`curl` sends a request from the terminal, and `-i` shows the response's status line and headers. The stand-in does not check who is asking. Stop it with Ctrl+C. If port 8080 is taken, run `java CaseServer.java 8090` and use 8090 in the addresses.
