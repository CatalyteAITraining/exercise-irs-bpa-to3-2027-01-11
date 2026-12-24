# Exercise 1: Cases that stay, and one report: the answer

The answer is in `finished/`: `TaxCase`, `TaxCaseRepository`, `JpaCaseStore`, `OfficeReport`, `report.sql` and the three sentences. `InMemoryCaseStore` is deleted. `commands.sh` puts the answer into a copy of the starter, builds the database, compares the report and runs the check. The reading is the day's (week 3, day 3).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| `caseId` is made by the database | the column is `GENERATED ALWAYS`: nobody types it, so `save` can never replace another case | § Write a class for a table |
| `TaxCase` holds a `TaxReturn`, lazily | `return_id` is on this side, and most uses of a case do not need the whole return | § Point one class at another |
| `findWithReturn` uses `JOIN FETCH` | the store needs the return number after the repository's method has returned, when a lazy object can no longer be read | § Point one class at another |
| The store asks for the return with `findByReturnNo`, which is given | there may be no such return, and the store must say so with `ReturnNotFoundException` | § Let Spring write the repository |
| `JpaCaseStore` implements `CaseStore` | the service knows only the interface, so it does not change | § Let Spring write the repository |
| The third sentence can go either way | JPA with a `JOIN FETCH`: the classes are there, and it is one query. Our own SQL: nothing is changed afterwards, and `LIMIT 10` is plain to read. Listen for the reason | § Choose JPA or your own SQL |
| The report is SQL through `JdbcClient` | it counts over many rows and ranks them; nothing is loaded in order to be changed | § Send your own SQL; § Choose JPA or your own SQL |

## The report

| What the question asks | What answers it |
|---|---|
| Every office that has a case worker, also with none open | `FROM case_worker`, then two `LEFT JOIN`s |
| A case belongs to its lead's office, and is counted once | `a.role = 'lead'` in the first join's `ON` |
| Only open cases count | `c.status = 'open'` in the second join's `ON`; in `WHERE` it would drop the office |
| An office with none has 0 cases and owes 0 | `COUNT(c.case_id)`, and `COALESCE` round the sum |
| Offices that owe the same share a place | `RANK()`. `DENSE_RANK()` is accepted too, because the question does not say what follows a shared place |

## The answer set

Each was run on 2026-12-23 on the writer's machine, with PostgreSQL 15 and Java 21, through `java Check.java`.

| Work handed in | What the check said |
|---|---|
| the starter | `Not yet: 4 left.` |
| the answer; the answer with `DENSE_RANK` | `Done:` |
| `findById`, or `JOIN` without `FETCH` | step 4: the return is asked for after the context closed, `no session` |
| the link left eager | step 2: the link is not lazy |
| both stores kept | the service does not start: 2 beans were found |
| every role counted, not only the lead | step 6: Toledo has 3 |
| the status tested in `WHERE`; inner joins | step 6: Akron is missing |
| cases on hold counted | step 6: Dayton has 3 |
| `ROW_NUMBER` | step 6: offices that owe the same do not share a place |
| no `COALESCE` | step 6: Akron owes null |
| `COUNT(*)`; the wrong order | step 6: the count, or the order |
| the return not looked up first | step 5: 409 instead of 404 |
| the SQL still blank | step 6: the SQL in OfficeReport is still blank |
| the get methods still in the comment | the project does not build, and the check says so |
| a field with no column; the join column not named | steps 2 to 4: the service does not start, with the missing column |
| no reasons written | step 7 |

## If time runs short

Whoever has no store at minute 40 copies all three classes, because `JpaCaseStore` does not compile without the other two, and deletes the old store. In the exercise folder:

```sh
A=../answers/exercise-01-cases-that-stay/finished/src/main/java/casedesk/cases
cp $A/TaxCase.java $A/TaxCaseRepository.java $A/JpaCaseStore.java src/main/java/casedesk/cases/
rm src/main/java/casedesk/cases/InMemoryCaseStore.java
```

Then go on with step 5. Whoever has no report at minute 55 copies that too, starts the service again, asks for the report, and goes on with step 7:

```sh
A=../answers/exercise-01-cases-that-stay/finished
cp $A/report.sql .
cp $A/src/main/java/casedesk/reports/OfficeReport.java src/main/java/casedesk/reports/
```

## Finished early

1. `findByStatusNot("closed")` in a store method with `@Transactional`: 7 `select` lines for 9 cases, one for the cases and one for each of the 6 returns. With `@Query("SELECT c FROM TaxCase c JOIN FETCH c.taxReturn WHERE c.status <> :status ORDER BY c.caseId")` it is 1. Run on 2026-12-23.
2. The database refused it, by the rule `tax_case_one_per_issue`, which the log names. The caller learns `409` and `DATABASE_RULE` only. A code of its own, as `PENALTY_EXISTS` is, would tell the caller more.

## Afterwards, together

To show an office with no open case, close Akron's only one in one learner's database, and ask for the report again. The second line opens it again:

```sh
psql -d casedesk -c "UPDATE tax_case SET status = 'closed', closed_on = CURRENT_DATE WHERE case_id = 1050"
psql -d casedesk -c "UPDATE tax_case SET status = 'open', closed_on = NULL WHERE case_id = 1050"
```

1. One return, with the new values: `save` finds the key and changes the row. The old return is gone, and every case that pointed at it now points at the new one, with no error.
2. It would have to stop counting over many rows, or start changing what it reads. Loading every case to add it up in Java is possible, and it moves far more data than the one query.
3. `CaseService`, `CaseController` and the whole penalties package. They know `CaseStore`, not the class behind it.

## Trainer gaps

- Not run on a course workstation yet. Test there: Maven can reach its libraries, port 8080 is free, and each learner may create a database.
- The check cannot judge the three sentences. Read them in the recap.
