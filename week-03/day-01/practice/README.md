# Practice: today's demos and "Your turn" slides

Not an exercise, and nothing checks it. The slides tell you what to type, and when.

## Morning: two databases

`desk` is week 2's case desk, with one more case worker and three more cases. `filings` has the same tables with 100,000 made-up returns, and a case on each. In a terminal in the course folder:

```sh
source week-02/connect.sh
cd week-03/day-01/practice
dropdb --if-exists desk
createdb desk
psql -d desk -f setup.sql
dropdb --if-exists filings
createdb filings
psql -d filings -f filings.sql
```

You should see `The case desk is ready: 7 tables, 12 cases.` and `The filings are ready: 25000 taxpayers, 100000 returns, 100000 cases, and two indexes.`

| Part of the morning | Run, in this order |
|---|---|
| Most rows, and few rows | `psql -d filings -f open.sql`, then `psql -d filings -f on-hold.sql` |
| A function on the column | `psql -d filings -f by-name.sql`, then `psql -d filings -f index-on-lower.sql`, then `by-name.sql` again |
| What each index costs | `psql -d filings -f write-cost.sql` |
| A query with a name | `psql -d desk -f view.sql`, then `psql -d desk -c "SELECT * FROM open_case ORDER BY case_id"` |
| A procedure | `psql -d desk -f hold.sql`, then `psql -d desk -c "CALL put_on_hold(1044)"` |
| Two calls that fail, as they should | `psql -d desk -c "CALL put_on_hold(1099)"`, then `psql -d desk -c "CALL put_on_hold(1052)"` |

The costs and times on your screen differ a little from the slides. To start again, type `source ../../../week-02/connect.sh` in this folder, then the first block from the first `dropdb` on. A new terminal starts in `week-03/day-01`, so first type `cd practice` there.

## Afternoon: two small services

Each is a Maven project. Type its commands in its own folder. In VS Code, keep `week-03/day-01` open. A new terminal starts there, so type `cd practice/empty-service`, and later `cd ../worker-service`. Start a service in one terminal, and send requests from a second one. Press **Ctrl+C** in the first terminal to stop it. Only one service can use port 8080 at a time.

| Part of the afternoon | Folder | Command |
|---|---|---|
| Start a service, and read what it says | `empty-service` | `./mvnw spring-boot:run` |
| Ask it something | any folder | `curl -i http://localhost:8080/api/workers/W07` |
| Three layers | `worker-service` | `./mvnw spring-boot:run` |
| With the sample workers | `worker-service` | `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` |

This sends a new worker to `worker-service`:

```sh
curl -i -X POST http://localhost:8080/api/workers \
  -H "Content-Type: application/json" \
  -d '{"workerNo": "W12", "workerName": "Kim Doyle", "office": "Toledo"}'
```
