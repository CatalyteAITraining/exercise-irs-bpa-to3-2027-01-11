# Week 3, day 2: lines for the "Your turn" slides

You type these with your trainer. You work in the two exercise folders, and what you change there may stay: neither exercise's check looks at it. In VS Code, open `week-03/day-02` with **File** > **Open Folder**. Then open a new terminal (**Terminal** > **New Terminal**).

## Check two fields, and see a request refused

```sh
cd exercise-01-one-penalty-end-to-end
```

| File, in `src/main/java/casedesk/cases` | What you add | Its import, among the others |
|---|---|---|
| `NewCase.java` | the slide's checks in front of `String returnNo` and `String issue` | `import jakarta.validation.constraints.*;` |
| `CaseController.java` | `@Valid` in front of `@RequestBody` | `import jakarta.validation.Valid;` |

Start the service, and leave it running:

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

In a second terminal:

```sh
cd exercise-01-one-penalty-end-to-end
curl -i -H 'Content-Type: application/json' -d @../practice/bad-new-case.json http://localhost:8080/api/cases
```

You should see `400`, and `"fields":["issue","returnNo"]` at the end. Stop the service with **Ctrl+C**.

## Write the log line, and find it

In `CaseService.java`, in the same folder, add the logger and the three statements from the slide. The imports are `import org.slf4j.Logger;` and `import org.slf4j.LoggerFactory;`. Start the service again with the command above. In the second terminal:

```sh
curl -i -H 'Content-Type: application/json' -d @../practice/new-case.json http://localhost:8080/api/cases
```

You should see `201` here, and in the first terminal a line that ends in `Case opened caseId=1053 returnNo=R-1005`. Stop the service.

## Describe the new case's three fields

```sh
cd ../exercise-02-the-contract-and-the-calendar
```

In `openapi.yaml`, type the slide's lines just above `PenaltyRequest:`. Add the two other fields. Then:

```sh
./mvnw test
```

You should see `Tests run: 20, Failures: 6`. Each failure says that `openapi.yaml does not describe POST /api/cases/{caseId}/penalties`. That is the exercise, and it means that your YAML can be read. If you see `is not good YAML near line`, look at that line and the one above it.

## Ask a calendar that is slow on purpose

You need three terminals, all in `exercise-02-the-contract-and-the-calendar`. You change no file. First terminal, the calendar. Leave it running:

```sh
java calendar-stub/CalendarStub.java
```

Second terminal, the service. Leave it running:

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Third terminal, one line at a time. Count the seconds after the second one:

```sh
curl -i http://localhost:8080/api/last-days/2023-04-15
curl -i http://localhost:8080/api/last-days/2020-04-15
```

You should see `200` with `"lastDay":"2023-04-18"` at once, and `200` again after about ten seconds. Stop the calendar and the service with **Ctrl+C**.

## If you are stuck

- **`Port 8080 was already in use`, or `Address already in use`**: a service or a calendar still runs in another terminal. Stop it there with **Ctrl+C**.
- **`cannot find symbol`**: the line under it names what Java does not know. An import is missing, or a name is mistyped.
- **You get `201` for the bad request**: `@Valid` is missing, or the service still runs your old code. Stop it and start it again.
- **`500` from `/api/last-days`**: the calendar is not running. Start it in the first terminal.
- **`curl` says `Failed to connect`**: the service is not running. Look at the first terminal.
