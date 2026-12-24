# Exercise 2: The contract, and one call to another service

**Goal:** After this exercise, you can describe a request in OpenAPI, and call another service without waiting forever.

**Scenario:** Another team will call the case desk's penalty request, and it needs a contract to build on. The desk also asks a calendar service which days are off, and one silent calendar can now keep a worker waiting. You write the contract, and you put a limit on the wait. The desk and the calendar service are made up.

**Where you work:** the folder `week-03/day-02/exercise-02-the-contract-and-the-calendar` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project. It is this morning's service, finished, with the contract and the calendar added, so you need nothing of your own. If a service from this morning still runs, stop it with **Ctrl+C**. Then, in the terminal, type:

```sh
java Check.java
```

Don't use VS Code's run button for it. You should see `Not yet: 4 left.` after about half a minute. The schema `NewCase`, if you typed it before, may stay.

Errors are part of this exercise. Reading them is the skill.

**What you have:**

- `desk-page.md`: the desk's page, with the fields, the answers and the time limits.
- `openapi.yaml`: the contract. It describes how a case is looked up, two of the penalty request's fields, and one error form for every refusal.
- `src/test/java/casedesk/ContractTests.java`: sends six fixed requests, and compares each answer with your words.
- In `src/main/java/casedesk/calendar`: the call to the calendar. It handles a success and an error. `CalendarTimeoutException` is there, and nothing throws it yet.
- `calendar-stub/CalendarStub.java`: a stand-in for the calendar service. Beside it is the calendar's own contract.

**What you need to know first:**

- In YAML, the spaces at the start of a line say what belongs to what. Copy the spacing of the block above. Inside `{ }`, put double quotes round a pattern, and round any text with a comma in it, because `[`, `{` and `,` have a meaning there.
- A `POST` has a `requestBody`. It holds `required: true` and `content`, and `content` is written as in an answer.
- `$ref` points at a block that is written once. The names after `#/` are the way down to it.
- In a schema, `minimum`, `minLength`, `maxLength` and `pattern` state a field's rule. `format: date` says that a string is a date. A pattern for a whole value starts with `^` and ends with `$`.
- Week 1's `try` and `catch`: the call goes into `try`, and `catch` holds what to do when it throws the exception you name.
- A timeout is a limit on waiting. The connect timeout is for reaching the other machine. The read timeout is for its answer.

**Done when:** `java Check.java` prints a line that starts `Done:`.

It looks for these:

- The six contract tests pass, and so do the 14 others.
- The contract describes the request as the page does: a good body fits it, and a body that breaks a rule the schema can state does not. The other rules stand in descriptions.
- The four refusals point at the shared error block.
- A silent calendar and a missing one both give 504, in time. A success and an error still answer as before.

### Step 1. See the contract fail

Why: the check's words tell you what the contract lacks.

Terminal:

```sh
./mvnw test
```

You should see `Tests run: 20, Failures: 6, Errors: 0, Skipped: 0`, and higher up, six times:

```text
openapi.yaml does not describe POST /api/cases/{caseId}/penalties. Add that path under paths, with post under it.
```

### Step 2. Describe the request

Why: the caller has to know what to send before any answer matters.

File: `openapi.yaml`. Under `paths`, after the look-up, add the path `/api/cases/{caseId}/penalties` with `post` under it. Give it:

- a `summary`, and the same `parameters` as the look-up;
- this `requestBody`, under `post` and in the same column as `summary`:

```yaml
      requestBody:
        required: true
        content:
          application/json:
            schema: { $ref: "#/components/schemas/PenaltyRequest" }
```

Then finish the schema `PenaltyRequest`, under `components` and `schemas`. `dueOn` and `workerNo` are there as the model. Add the three other fields with the page's rules. Then complete the `required` list.

You should see five fields under `properties`, all in one column.

### Step 3. Describe the answers

Why: a caller writes code for each refusal, so each one needs its place.

File: `openapi.yaml`. Under your `post`, add `responses`:

- `"201"`, with a description, and a schema that points at `#/components/schemas/Penalty`;
- the four refusals of the page's table. Each points at `#/components/responses/Error`.

Then add the schema `Penalty` under `schemas`, with its fields and its `required` list. Terminal:

```sh
./mvnw test
```

You should see `Tests run: 20, Failures: 0, Errors: 0, Skipped: 0`. If not, read the first line under a failed test. It names the answer and the field, or the line in the file.

These tests never look at your `requestBody`. `java Check.java` does, and it works on a copy of your files. Run it now. You should see `Not yet: 2 left.`, and both lines begin with step 5.

### Step 4. Rename a field, and see the check catch it

Why: every rule and every number stays right here, and a caller would still break.

File: `src/main/java/casedesk/penalties/PenaltyView.java`. Change the name `amount` to `penalty`. Before you run anything, write down how many of the 20 tests will fail, and why. Then run `./mvnw test`, and compare.

You should see one failure, with these two lines in it:

```text
  - required property 'amount' not found
  - the answer has the field 'penalty', and the schema does not name it
```

Undo it: change `penalty` back to `amount`. Run `./mvnw test` again. You should see no failures.

### Step 5. Put a limit on the wait

Why: a service that waits forever takes its callers down with it.

You need three terminals. Open them with **+**. First terminal, the calendar. Leave it running:

```sh
java calendar-stub/CalendarStub.java
```

Second terminal, the service. Leave it running:

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Third terminal, one line at a time:

```sh
curl -i http://localhost:8080/api/last-days/2023-04-15
curl -i http://localhost:8080/api/last-days/2031-04-15
curl -i http://localhost:8080/api/last-days/2020-04-15
```

You should see `200` with `"lastDay":"2023-04-18"`, then `502` with `CALENDAR_ERROR`. The third says nothing for ten seconds, then answers `200`, as it did when you asked with your trainer. That wait is what you now stop:

1. File: `src/main/resources/application.yml`. Under `calendar`, beside `url`, add `connect-timeout: 1s` and `read-timeout: 2s`.
2. File: `src/main/java/casedesk/calendar/CalendarSettings.java`. Add `Duration connectTimeout` and `Duration readTimeout` to the record. The import is `java.time.Duration`. Spring turns `1s` into one.
3. File: `src/main/java/casedesk/calendar/RestCalendarClient.java`. `connections` is the object that opens the connections for `RestClient`. Give it both limits, with `setConnectTimeout` and `setReadTimeout`. Then put the call in a `try`. When no answer comes, `RestClient` throws `ResourceAccessException`, from `org.springframework.web.client`. Catch it. Throw a `CalendarTimeoutException` in its place.
4. File: `src/main/java/casedesk/web/ErrorHandler.java`. Add a method for that exception, like `calendarError`. Its import is `casedesk.calendar.CalendarTimeoutException`. The page gives the code and the detail. `HttpStatus` has `GATEWAY_TIMEOUT` for 504.

You should see no red marks in the three Java files.

### Step 6. See all three outcomes

Why: a time limit that nobody has seen work is only a hope.

Second terminal: stop the service with **Ctrl+C**. Start it again. Third terminal: send the three requests of step 5 again. You should see `200`, `502`, and then, after two seconds, `504` with `CALENDAR_TIMEOUT`.

First terminal: stop the calendar with **Ctrl+C**. Third terminal: ask for `2023-04-15` again. You should see `504` at once, because nothing is there to connect to. Then run the check. The service may keep running, because the check starts its own:

```sh
java Check.java
```

You should see a line that starts `Done:`. After `Not yet:`, each line names the step to go back to. At the end, stop the service.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet: run this check in the exercise folder`.** The button can run the check from another folder. In this folder's terminal, type `java Check.java`.
- **A supplied file or folder is missing**, such as `calendar-stub`. Copy your own files to another place, then use the `git restore` command below. It puts every file back as it was last committed, yours too.
- **This exercise's whole folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-03/day-02/exercise-02-the-contract-and-the-calendar` there.
- **`openapi.yaml is not good YAML near line ...`**: look at that line and the one above it. A wrong number of spaces, a missing `:` or a missing quote does this.
- **`$ref points at ..., and nothing is there`**: the name after `$ref` and the name of the block differ, or the block stands under the wrong parent.
- **`describes only [...]`**: that status is missing under `responses`, or stands in the wrong column.
- **`Address already in use`, or `Port 8080 was already in use`**: a calendar or a service still runs in another terminal. Stop it there with **Ctrl+C**.
- **The answer has not changed**: the running service holds your old code. Stop it and start it again.
- **`500` where you expected 504**: look in the second terminal for `Unexpected failure`. The next lines name the exception that nothing handled.
- **The check still says it must run in the exercise folder**: `pwd` prints where the terminal is. Close that terminal. Open this exercise's folder with **File** > **Open Folder**. Then open a new terminal.
- **You want to start again.** Stop the service and the calendar. In the exercise folder, run `python3 ../../../reset.py week-03/day-02/exercise-02-the-contract-and-the-calendar`. It removes your changes.

### Finished early?

1. Describe `GET /api/last-days/{date}` in `openapi.yaml` too, with its 200, 400, 502 and 504. The calendar's own contract shows how a date in a path is described.
2. A silent call that only looks something up can be asked again. Which of the desk's requests can't be, and what could the caller send so that it could?

### Afterwards, together

1. The check found the renamed field. Which side was wrong, the Java or the contract, and who decides?
2. Why does the desk answer 502 and not pass on the calendar's own 404?
3. After a 504, does the caller know whether the calendar did the work?
