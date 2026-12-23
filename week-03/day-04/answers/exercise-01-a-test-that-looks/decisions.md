# Exercise 1: A test that looks in the database: the answer

The answer is in `finished/`: `PenaltyApiTests.java` with two tests and two small methods for the looks, and `what-i-saw.md`. `commands.sh` puts it into a copy of the starter and runs the check. The reading is the day's (week 3, day 4).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| The amount is worked out by hand: 1480.00 × 0.005 × 3 = 22.20 | a value copied from the answer only shows that the service agrees with itself | § Look in the tables |
| `List.of(new BigDecimal("22.20"))` against the whole list | one comparison says that there is one row, and what it holds | § Look in the tables |
| The line that deletes the penalties, in the method under `@BeforeEach` | without it, the penalty of one test is still there for the next: the request is refused with `409`, or the look finds an old row | § Begin from known rows |
| Two looks, one for each table | two saves, so two things to lose | § Look in the tables |
| The refused request looks in both tables as well | a refusal can leave a row behind | § Look in the tables |
| No `@Transactional` on the tests | the test would share the service's transaction, and could not see where it ends | § Look in the tables |

## What the walk shows

Run on 2026-12-23 on the writer's machine, with Java 21: in a container (`postgres:15-alpine`), and on an ordinary PostgreSQL 15 through `CASEDESK_TEST_DB`.

| Step | What is taken out | The answer | The test prints |
|---|---|---|---|
| 3 | `notes.add(...)` | `201`, with a `penaltyId` | `the notes saved for case 1050 ==> expected: <[Paid in full by check.]> but was: <[]>` |
| 4 | `penalties.save(penalty)` | `201`, and `"penaltyId":null` | `the penalties saved for case 1050 ==> expected: <[22.20]> but was: <[]>` |

## The answer set

| Work handed in | What the check said |
|---|---|
| the starter | `Not yet: 9 left.` |
| the answer; the answer with an empty note in place of spaces | `Done:` |
| a test that reads only the answers | steps 2 and 5: a row was taken away, or left behind, and the tests still passed |
| a look in one table only | step 2 and step 5, naming `case_note` |
| rows counted, and values not compared | step 2: another amount, or another text, was saved |
| the refusal without the looks | step 5, both tables |
| `is4xxClientError()`, or no code | step 5: say which status, which code |
| `@Transactional` on the tests | step 2: take it off |
| `@BeforeEach` taken off | step 5: both lines belong in that method |
| the line that deletes the penalties not written | step 2: write it; steps 2 and 5 are not checked further |
| `TRUNCATE`, or a `DELETE` with `WHERE case_id = 1050` | `Done:` |
| `22.2` for the amount; the wrong case number | step 2, with the test's own message |
| a save still taken out | step 3 or 4: put it back |
| 1 row written down for step 3 or 4 | that step: take the save out once more |

## Finished early

1. `409`, `DATABASE_RULE` and no penalty. With `@Transactional` taken out of `PenaltyService`: `expected: <[]> but was: <[22.20]>`. Run on 2026-12-23.
2. The look fails with `current transaction is aborted`. The test's transaction is also the service's, and the refused note has spoiled it, so PostgreSQL takes no more statements in it. Run on 2026-12-23.

## Afterwards, together

1. Before step 3: that the service and the test agree. After step 4: that the test notices when either save is lost.
2. `penaltyId` was `null`. A caller that never reads it learns nothing.
3. The learners' own examples.

## Trainer gaps

- Not run on a course workstation yet. Find out there whether containers run. Before class, pull `postgres:15-alpine` and `testcontainers/ryuk:0.14.0`.
- The first part of "Finished early?" is the only time a look after a refusal goes red on screen. If nobody gets there, show it in the recap: it takes two runs.
- The check cannot judge the two sentences. Read them in the recap. For the clean-up: the note goes first, because it points to the case.
