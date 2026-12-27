# Exercise 1: Cases that stay, and one report

**Goal:** After this exercise, you can keep the service's cases in database tables, and answer a question over many rows with SQL of your own.

**Scenario:** The case desk's service answers well, but it forgets every new case when it stops. You move its cases into last week's tables. Then the head of the desk asks for a report on each office's open cases. The desk and its data are made up.

**Where you work:** the folder `week-03/day-03/exercise-01-cases-that-stay` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project. It is yesterday's service, finished, so you need nothing of your own. In a terminal, type:

```sh
source ../../../week-02/connect.sh
java Check.java
```

The first line tells the terminal where the database server is. Type it once in each new terminal. Don't use VS Code's run button for the check. You should see `Not yet: 4 left.` after about half a minute. The first run on a machine takes longer.

Errors are part of this exercise. Reading them is the skill.

**What you have:**

- `db/tables.sql` and `db/rows.sql`: the desk's tables and rows. Don't change them.
- In `src/main/java/casedesk/cases`: `TaxReturn`, a class mapped to `tax_return`, as your model, with its repository. `TaxCase` is begun: you add its annotations, its key and its link. `CaseStore` is the interface, and `InMemoryCaseStore` is the store you replace.
- In `src/main/java/casedesk/reports`: the report's controller and its record, `OfficeRow`, both ready. `OfficeReport` is ready too, but its SQL is blank.
- `ErrorHandler` has two new methods since yesterday: one for a return the desk does not have, one for a row that the database's own rules refuse (409, `DATABASE_RULE`).
- `requests/`: two requests to send. `expected/report.csv`: the report's right rows. `decisions.md`: three sentences for you to finish.
- `Check.java`: the check. It works on a copy, in a database of its own, `casedesk_check`.

**What you need to know first:**

- `@Entity` and `@Table` connect a class to a table. `@Id` marks the key, and `@GeneratedValue(strategy = GenerationType.IDENTITY)` says that the database makes it. JPA needs a constructor with no arguments, which can be `protected`.
- `@ManyToOne(fetch = FetchType.LAZY)` with `@JoinColumn(name = "...")` goes on the side that holds the foreign key.
- A repository is an interface that extends `JpaRepository<the class, the type of its key>`. Spring makes a query from a method's name, such as `findByCity`. `@Query` with `JOIN FETCH` reads an object and the one it points at in one query.
- A lazy object can be read only while the persistence context is open. In this service, it closes when the repository's method returns.
- `jdbc.sql(...).query(SomeRecord.class).list()` runs your SQL and gives one record for each row. A column `open_cases` goes to `openCases`.
- `"""` starts and ends a text of several lines.

**Done when:** `java Check.java` prints a line that starts `Done:`.

It looks for these:

- The service reads its cases from the table `tax_case`, and a case you open is there after a restart.
- A case for a return that the desk does not have is refused, with 404 and `RETURN_NOT_FOUND`.
- `TaxCase` points at its return with a lazy link.
- The report is right on the supplied rows, and on rows the check changes. `OfficeReport` sends it through `JdbcClient`.
- The three sentences in `decisions.md` are finished. The check cannot judge your reasons.

### Step 1. Watch a case disappear

Why: you see the problem before you solve it.

The class does this step together at the day's opening. If you did it then, go to step 2.

First terminal, in the exercise folder. Start the service on the database `casedesk`, and leave it running:

```sh
source ../../../week-02/connect.sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

You should see `Started CaseDeskApplication` near the end. If you see `database "casedesk" does not exist` instead, build it, and start the service again:

```sh
dropdb --if-exists casedesk
createdb casedesk
psql -d casedesk -v ON_ERROR_STOP=1 -f db/tables.sql -f db/rows.sql
```

Open a second terminal with **+**, also in the exercise folder, and open a new case:

```sh
source ../../../week-02/connect.sh
curl -i -H 'Content-Type: application/json' -d @requests/new-case.json http://localhost:8080/api/cases
```

You should see `201` and `"caseId":1053`. In the first terminal, stop the service with **Ctrl+C**, and start it again with its last command. Then ask for the case in the second terminal:

```sh
curl -i http://localhost:8080/api/cases/1053
psql -d casedesk -c "SELECT case_id, return_id, issue FROM tax_case ORDER BY case_id"
```

You should see `404` and `CASE_NOT_FOUND`: the new case is gone. The table has 12 rows, and never had the new one. Stop the service.

### Step 2. Map the case to its table

Why: the class says once which column stands behind each field, and Hibernate does the rest.

File: `src/main/java/casedesk/cases/TaxCase.java`. Its five plain fields, its constructor for a new case and its get methods are there. Use `TaxReturn.java` as the model, and `db/tables.sql` for the columns.

- Connect the class to its table, with the annotations that `TaxReturn` has. Copy its imports too: Spring has another `@Id`, which doesn't work here.
- Write the field for the key, `caseId`. The database makes it.
- Write the link: a field `taxReturn` of type `TaxReturn`, for the column `return_id`. The link needs three more imports: `jakarta.persistence.FetchType`, `jakarta.persistence.JoinColumn` and `jakarta.persistence.ManyToOne`.
- Then delete the line with `/*` and the line with `*/`, so that the constructor and the last two get methods count.

First terminal: start the service, as in step 1. You should see `Started CaseDeskApplication`: Hibernate compared your class with the table, and they agree. That counts only when `@Entity` stands above the class; without it, Hibernate never looks. If you see `Schema validation: missing column`, the name in the square brackets is the one to correct. If you never wrote that name, `@JoinColumn` is missing.

### Step 3. Write the case's repository

Why: Spring writes the everyday SQL from it, so you write only what is special.

File: `src/main/java/casedesk/cases/TaxCaseRepository.java`, a new file. It is an interface, as `TaxReturnRepository` is. It finds one case by its number, and brings the case's return in the same query. `findById` does not do that. To write it yourself, use `@Query`, and import it from `org.springframework.data.jpa.repository.Query`: VS Code may offer others. Before you write it, answer for yourself: what would go wrong later, when the store asks the case for its return number?

You should see no red marks in the file.

### Step 4. Write the new store, and take the old one away

Why: the service knows only the interface, so nothing else has to change.

File: `src/main/java/casedesk/cases/JpaCaseStore.java`, a new file. Mark it `@Repository`, as the old store is. It implements `CaseStore`, and takes in both repositories through its constructor.

- `find` turns the `TaxCase` it finds into a `CaseView`. `Optional` has `map` for that.
- `open` first finds the return by its number, or throws the given `ReturnNotFoundException`. Then it saves a new `TaxCase`, and gives back its `CaseView`.

Then delete `src/main/java/casedesk/cases/InMemoryCaseStore.java`. Its sample rows, `SampleCases`, may stay: nothing uses them now. Keep starting the service with the same command.

You should see no red marks in the file.

### Step 5. Open a case, stop the service, and find the case

Why: this is the proof that the cases stay.

First terminal: stop the service and start it again. Second terminal:

```sh
source ../../../week-02/connect.sh
curl -i -H 'Content-Type: application/json' -d @requests/new-case.json http://localhost:8080/api/cases
```

You should see `201` and `"caseId":1053`. Stop the service and start it again. Now look in both places:

```sh
curl -i http://localhost:8080/api/cases/1053
psql -d casedesk -c "SELECT case_id, return_id, issue, status, opened_on FROM tax_case WHERE case_id = 1053"
curl -i -H 'Content-Type: application/json' -d @requests/unknown-return.json http://localhost:8080/api/cases
```

You should see the case in the service and in the table, then `404` and `RETURN_NOT_FOUND`.

### Step 6. Write the report in SQL

Why: a report counts over many rows, which is what SQL is for.

> **Question.** For each office: how many open cases does it have, what do they owe together, and what is its place when the largest amount comes first?

- An office is a case worker's `office`. Show every office that has a case worker, also one with no open case: it has 0 cases and owes 0.
- A case belongs to the office of its lead, the worker whose `role` is `lead`. Count each case once.
- Only cases with the status `open` count. Offices that owe the same share a place, as with last week's `RANK()`. You may number the next one with or without a gap.
- What a case owes is its `balance_due`, as it stands. Leave the payments out.
- Columns: `office`, `open_cases`, `balance_due`, `place`. Order: `place`, then `office`.

File: `report.sql`, a new file. Second terminal:

```sh
psql -d casedesk --csv -f report.sql > my-report.csv
diff my-report.csv expected/report.csv
```

You should see nothing from `diff`: the files match. A `<` line is yours, and a `>` line is expected. The case you opened isn't in the report, because it has no lead yet.

File: `src/main/java/casedesk/reports/OfficeReport.java`. Put your SQL, without its semicolon, between the two `"""`. Read the last method: it sends the SQL, and makes one `OfficeRow` for each row.

First terminal: stop the service and start it again. In the second, ask for the report:

```sh
curl http://localhost:8080/api/reports/open-cases-by-office
```

You should see the same three offices. In step 7, the check closes Akron's only open case in a database of its own, and Akron must still be in the report.

### Step 7. Say why, and run the check

Why: the next person needs the reason, not only the result.

File: `decisions.md`. Finish the three sentences. The third is about a job nobody has written yet, so you choose: JPA or your own SQL, and why. Then, in the second terminal:

```sh
java Check.java
```

You should see a line that starts `Done:`. After `Not yet:`, each line names the step to go back to.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet: run this check in the exercise folder` or `Not yet: the check cannot reach the database server`.** The button can run the check from another folder, or in a terminal that has not loaded the connection. Type `java Check.java` in your own terminal, in this folder, after `source ../../../week-02/connect.sh`.
- **This exercise's whole folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-03/day-03/exercise-01-cases-that-stay` there. If only a supplied file is gone, start again with the last item in this list.
- **`cannot find symbol`**: the name below it has no import, or has a typing mistake. Step 2 names the imports for the link.
- **`required a single bean, but 2 were found`**: the old store is still there. Delete `InMemoryCaseStore.java`.
- **`500`, and `no session` in the first terminal**: the store asked for the return after the persistence context closed. Look at the query in `TaxCaseRepository`.
- **The check says that the office Akron is missing**: look at your joins, and at where you test the status.
- **The report gives `409` and `DATABASE_RULE`**: the service still runs an `OfficeReport` with blank SQL. Save your file, stop the service and start it again.
- **The service does not start, and many lines are red**: look for the first `Caused by` or `FATAL`. `database "casedesk" does not exist` means that it was never built: step 1 has the three commands.
- **`Port 8080 was already in use`**: a service still runs in another terminal. Stop it there with **Ctrl+C**.
- **`409` and `DATABASE_RULE`**: the new case is in the table already. The desk takes one case for each return and issue.
- **`dropdb` says the database is being accessed by other users**: the service or a `psql` is still connected. Stop it first.
- **You want to start again.** Stop the service. In the exercise folder, run `python3 ../../../reset.py week-03/day-03/exercise-01-cases-that-stay`. It removes your changes. Then build the database again with step 1's three commands.

### Finished early?

1. Add a request, `GET /api/cases`, that lists the cases that are not closed, each with its return number. Find them with a repository method made from its name, such as `findByStatusNot`. Put `@Transactional` on the store's new method, which keeps the persistence context open until it returns; this afternoon says more. Start the service with `-Dspring-boot.run.arguments=--logging.level.org.hibernate.SQL=debug` at the end of the usual command, and count the `select` lines for one request. Then bring them down to one.
2. A second case for `R-1003` with the same issue is refused. Send `requests/new-case.json` once more, and read the log. Who refused it, and what does the caller learn?

### Afterwards, together

1. Suppose the return number were the key of `tax_return`, and somebody saved a return with a number already used. What would the table hold?
2. If you wrote the report with JPA, which class would you have to add, and where would the counting happen?
3. Which of the service's classes did you not have to touch, and what made that possible?
