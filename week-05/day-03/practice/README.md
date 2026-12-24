# Week 5, day 3: lines for the "Your turn" slides

You type these with your trainer. The morning has a small service of its own, and the afternoon has a short COBOL routine. The exercises use neither of them, so what you change here may stay. In VS Code, open the folder `week-05/day-03` with **File** > **Open Folder**. All names, numbers and rules are made up.

# Morning

The service keeps who answers the desk's phone on each day, and at which extension. A day has one duty at most.

**The complaint:** "On Friday the 12th, W12 answers the phone at extension 4115. I typed that in, and the service said yes. But everybody still calls 4107."

## See the statement that ran

Open a terminal (**Terminal** > **New Terminal**). Make an empty database, and start the service with its SQL trace on:

```sh
cd practice/phone-duty
source ../../../../week-02/connect.sh
dropdb --if-exists practice
createdb practice
./mvnw spring-boot:run -Dspring-boot.run.arguments=--logging.level.org.springframework.jdbc.core=TRACE
```

You should see `Started PhoneDutyApplication` near the end. Leave it running. Open a second terminal with **+**, and do what the person did:

```sh
cd practice/phone-duty
source ../../../../week-02/connect.sh
curl -i -X PUT -H "Content-Type: application/json" -d '{"workerNo": "W12", "extension": "4115"}' http://localhost:8080/api/duties/2027-02-12
```

You should see `200` and `{"workerNo":"W12","extension":"4115"}`. Now look at the end of the first terminal. Find these four things, and write down what each one says:

1. The statement: `Executing prepared SQL statement`. Each `?` is a place for a value.
2. The values: `column index 1` is the first `?`, and `column index 2` is the second.
3. The count: `SQL update affected 1 rows`.
4. The service's own line: `Duty saved`.

You sent three values: the day, the worker and the extension. How many are in the statement?

Last, ask the table. In the second terminal:

```sh
psql -d practice -c "SELECT * FROM phone_duty ORDER BY duty_day"
```

You should see `2027-02-12 | W12       | 4107`. The service answered with what you typed. The row says something else.

Now give a day that has no duty yet, and read the trace again:

```sh
curl -i -X PUT -H "Content-Type: application/json" -d '{"workerNo": "W15", "extension": "4120"}' http://localhost:8080/api/duties/2027-02-16
```

You should see two statements this time. The `UPDATE` ends with `affected 0 rows`, and then comes an `INSERT` with `affected 1 rows`. That is no fault: there was no row to change, so the program added one.

## Change a row, or add one

Do by hand what the program does. In the second terminal, type `psql -d practice`, and then these, one at a time:

```sql
UPDATE phone_duty SET worker_no = 'W07', extension = '4107' WHERE duty_day = '2027-02-17';
INSERT INTO phone_duty (duty_day, worker_no, extension) VALUES ('2027-02-17', 'W07', '4107');
UPDATE phone_duty SET worker_no = 'W12', extension = '4115' WHERE duty_day = '2027-02-17';
```

You should see `UPDATE 0`, `INSERT 0 1` and `UPDATE 1`. The first number after `INSERT` is always 0. The second one counts the rows.

Now type the `INSERT` line again. Press the **up arrow** until it comes back, then **Enter**. You should see `duplicate key value violates unique constraint "phone_duty_pkey"`.

One statement can do both. `EXCLUDED` is the row that you tried to add:

```sql
INSERT INTO phone_duty (duty_day, worker_no, extension) VALUES ('2027-02-17', 'W15', '4120')
ON CONFLICT (duty_day) DO UPDATE SET worker_no = EXCLUDED.worker_no, extension = EXCLUDED.extension;
SELECT * FROM phone_duty WHERE duty_day = '2027-02-17';
\q
```

You should see `INSERT 0 1`, and one row for that day, with `W15` and `4120`.

## Works in one project, stops in the other

No program is needed here. The case desk runs in the project `desk-test`. In `desk-live`, the same version stops at every start. Open the folder `practice/deployment` in the file list. `about-these-files.md` says where each file comes from.

1. Open `events.txt`, and read the column `REASON` from top to bottom. What did the cluster do, and what happened then?
2. Open `case-desk.log`. Which name did the service use to sign in to the database?
3. Compare the settings. In the second terminal:

```sh
cd ../deployment
diff settings-test.txt settings-live.txt
```

You should see three lines of each file. `<` is the test project, and `>` is the live one. Two of the three differences are as they should be. Which one is the cause, and which line in the log proves it?

## Write the test before the fix

Back to the phone. The fault is still there. Open `practice/phone-duty/src/test/java/phoneduty/DutyApiTests.java`. At `Your turn`, write what the person did, and what the table should hold:

```java
    @Test
    void givesADutyToAnotherWorker() throws Exception {
        set("2027-02-12", "W07", "4107");
        set("2027-02-12", "W12", "4115");

        assertEquals(List.of("2027-02-12 W12 4115"), rows());
    }
```

Run the tests, in the second terminal. The service may keep running:

```sh
cd ../phone-duty
./mvnw test
```

You should see `Tests run: 2, Failures: 1`, and the reason: `expected: <[2027-02-12 W12 4115]> but was: <[2027-02-12 W12 4107]>`. That is the complaint, as a test.

Now mend it. In `src/main/java/phoneduty/DutyStore.java`, the `UPDATE` gets the column that it forgot, and its value:

```java
        int changed = jdbc.sql("""
                UPDATE phone_duty SET worker_no = :workerNo, extension = :extension
                WHERE duty_day = :day
                """)
                .param("workerNo", duty.workerNo())
                .param("extension", duty.extension())
                .param("day", day)
                .update();
```

Run one test class alone this time, with `./mvnw test -Dtest=DutyApiTests`. You should see `Tests run: 2, Failures: 0` and `BUILD SUCCESS`. The test stays in the project.

Last, stop the service with **Ctrl+C** in the first terminal, because the exercise uses the same port.

# Afternoon

For the exercise you opened another folder. Now open `week-05/day-03` again with **File** > **Open Folder**, and open a new terminal. Nothing has to run this afternoon.

## Find where the rules sit

Open `practice/old-routine/CDTRP030.cbl`: what the desk pays a worker for a trip by car. It was written for this training. In pairs, write the line number for each question. Use the number that VS Code shows beside the text, not the one in columns 1 to 6.

1. Which line says how many miles are not paid?
2. Which line says which cars pay nothing?
3. Which paragraphs does the `PERFORM` in line 37 run?
4. For trip 600103, the exact amount would be 0.375. The desk pays 0.37. Which line decides that?
5. Which comment is now wrong?

The answers of a real run are in `practice/old-routine/trips.csv`.

## Find the line behind each sentence

Open `practice/old-routine/explanation.md`: four sentences from an assistant. For each one, find the line that proves it, or a trip in `trips.csv` that shows it is not so. Which sentences do you keep?

If your class has an approved assistant, ask it again with the question in `better-question.md`. Then check its lines in the same way.

## Write a rule that somebody can check

Open `practice/old-routine/rules.md`. The first rule is filled in. Write one more: when something happens, what comes out, the lines, and a trip that shows it. Then write what never runs, and how you know. Last, write one question that only the owner of the rule can answer.

# If you are stuck

- **`Port 8080 was already in use`**: another service still runs. Stop it in its terminal with **Ctrl+C**.
- **`cd` says `No such file or directory`**: the terminal is in another folder. Open a new terminal: it starts in `week-05/day-03`.
- **`database "practice" is being accessed by other users`**: the service or a `psql` still uses it. Stop the service with **Ctrl+C**, or type `\q` in `psql`.
- **You don't see `Executing prepared SQL statement`**: the service was started without the long argument. Stop it, and copy the whole last line of the start.
- **`psql` shows `practice-#` and waits**: the statement has no `;` yet. Type `;` and press **Enter**.
- **The tests speak of Docker, and have no database**: containers do not run on your workstation. In the same terminal, type `source ../../../../week-03/day-04/ordinary-database.sh`, and run the tests again.
- **`(END)` at the bottom of the terminal**: press **q**.
