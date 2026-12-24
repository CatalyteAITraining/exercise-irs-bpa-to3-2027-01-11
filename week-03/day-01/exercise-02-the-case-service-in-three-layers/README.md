# Exercise 2: The case service in three layers

**Goal:** After this exercise, you can write the three classes behind a request, and let Spring make and connect them.

**Scenario:** The case desk wants other programs to look up its cases and open new ones. A starter runs, but it answers nothing yet. You write the store, the service and the controller. All the data is made up.

**Where you work:** the folder `week-03/day-01/exercise-02-the-case-service-in-three-layers` in the course folder. In VS Code, keep the day's folder, `week-03/day-01`, open (**File** > **Open Folder**). Your examples, the classes of `practice/worker-service`, then stay in the list of files beside your exercise. You need two terminals (**Terminal** > **New Terminal**): one for the service, and one for requests. A new one starts in the day's folder. AI tools: none.

**Start from:** the supplied folder. In each new terminal, first go there. If a terminal is already in this folder, leave out the `cd` line. Then run the check in one of them:

```sh
cd exercise-02-the-case-service-in-three-layers
java Check.java
```

You should see `Not yet: 5 left.` Type the check's command in the terminal. Don't use the editor's run button.

**What you have:**

- `contract.md`, what the service must answer. It is what the check goes by.
- `notes.md`, which you write in as you go.
- In `src/main/java/casedesk/cases/`: the records `CaseView` and `NewCase`, the interface `CaseStore`, the exception `CaseNotFoundException`, the settings record `CaseDeskSettings`, and `SampleCases`. You change none of them.
- `src/main/resources/application.yml`, the settings of every start. You don't change it either.

**What you need to know first:**

- A class that Spring should make carries a mark: `@Repository` for the store, `@Service` for the service, `@RestController` for the controller. It says in its constructor what it needs, and Spring passes it in.
- Every request uses the same store object. Write `synchronized` after `public` on each method of the store. Then only one request at a time can be in them.
- `Optional.ofNullable(<value>)` makes an `Optional`, and an empty one when the value is `null`. `LocalDate.now()` is today's date.
- `.orElseThrow(() -> new CaseNotFoundException(caseId))`, after an `Optional`, gives the value, or throws when there is none.
- The new classes go in the package `casedesk.cases`, so each file begins with `package casedesk.cases;`. These are the imports. Take the ones that a class uses (`RequestParam` is only for "Finished early?"):

  ```java
  import java.time.LocalDate;
  import java.util.HashMap;
  import java.util.Map;
  import java.util.Optional;

  import org.springframework.http.HttpStatus;
  import org.springframework.stereotype.Repository;
  import org.springframework.stereotype.Service;
  import org.springframework.web.bind.annotation.GetMapping;
  import org.springframework.web.bind.annotation.PathVariable;
  import org.springframework.web.bind.annotation.PostMapping;
  import org.springframework.web.bind.annotation.RequestBody;
  import org.springframework.web.bind.annotation.RequestMapping;
  import org.springframework.web.bind.annotation.RequestParam;
  import org.springframework.web.bind.annotation.ResponseStatus;
  import org.springframework.web.bind.annotation.RestController;
  ```

**Done when:** `java Check.java`, typed in the terminal in the exercise's folder, prints a line with `Done:` at its start.

It looks for these:

- `InMemoryCaseStore`, `CaseService` and `CaseController` are there. The service and the controller ask for what they need in their constructors, and neither makes it with `new`.
- The service answers as `contract.md` says. The check starts it twice, without a profile and with `dev`, on a port of its own.
- The controller keeps no cases of its own, and the store's methods let one request in at a time.
- `notes.md` holds what you expected at each start, what you saw, and which class holds what. The check does not mind a wrong expectation, and it cannot judge your reasons.

Errors are part of this exercise. One start should fail when your work is right. Read the message first.

### Step 1. Start what you have, and ask it for a case

Why: you see that the service runs before any code of yours is in it.

Read `contract.md`. File: `notes.md`, after `Start 1`. Then, in the first terminal:

```sh
./mvnw spring-boot:run
```

You should see a line with `Started CaseDeskApplication` in it. In the second terminal:

```sh
curl -i http://localhost:8080/api/cases/1042
```

You should see `HTTP/1.1 404` in the first line. The server is there, and no method answers this path yet. Stop the service with **Ctrl+C** in the first terminal.

### Step 2. Write the service, and start it without a store

Why: you see what Spring says when a class asks for something that nobody provides.

File: a new file, `src/main/java/casedesk/cases/CaseService.java`. It needs a `CaseStore`. It has two methods. One finds a case by its number, or throws `CaseNotFoundException`. The other opens a `NewCase` and gives back the `CaseView`.

File: `notes.md`, after `Start 2`. Then, in the first terminal:

```sh
./mvnw spring-boot:run
```

You should see `APPLICATION FAILED TO START`, and `BUILD FAILURE` further down. Between them, find the line under `Description:`. Write the type that Spring could not find in `notes.md`.

### Step 3. Write the store

Why: the service asked for something that keeps cases. This is it.

File: a new file, `src/main/java/casedesk/cases/InMemoryCaseStore.java`. It implements `CaseStore` and keeps the cases in a map. Two decisions are yours, and `contract.md` gives the rules for them:

- which number, status and date a new case gets. The store gives them, because only the class that keeps the cases knows which numbers are taken. A field of the store can hold the next number, and `new CaseView(...)` takes the six values in the record's order
- when the store takes the cases of `SampleCases.all()`. The settings record `CaseDeskSettings` tells it, so the store asks for that record in its constructor. Each sample case has its number already: put it in the map under that number. `open` is only for new cases

File: `notes.md`, after `Start 3`. Then, in the first terminal:

```sh
./mvnw spring-boot:run
```

You should see the line with `Started CaseDeskApplication` again. If you don't, read the line under `Description:`. Stop the service with **Ctrl+C**.

### Step 4. Write the controller, and look up a case

Why: now a request can reach your service class.

File: a new file, `src/main/java/casedesk/cases/CaseController.java`. It joins the two requests of `contract.md` to two methods. A case number is an `int`, and Spring turns the text in the path into one. It decides nothing about cases. It passes the work on.

File: `notes.md`, after `Start 4`. Then start the service in the first terminal. This time it stays on until the end of step 5:

```sh
./mvnw spring-boot:run
```

In the second terminal:

```sh
curl -i http://localhost:8080/api/cases/1042
```

You should see `HTTP/1.1 404` again. If your code was reached, the reason is another one now: the desk has no such case. The two answers look the same, and step 5 shows which one this is. Write the status in `notes.md`.

### Step 5. Open a case

Why: this answer passes through all three of your classes.

Terminal, the second one:

```sh
curl -i -X POST http://localhost:8080/api/cases \
  -H "Content-Type: application/json" \
  -d '{"returnNo": "R-1006", "issue": "math error", "balanceDue": 45.00}'
curl -i http://localhost:8080/api/cases/1053
```

You should see `HTTP/1.1 201` and a case with the number 1053, then `HTTP/1.1 200` and the same case. Stop the service.

File: `notes.md`, the three lines that begin with `The class that`. For each, find the line in your code. Which class holds it, and what would make it change?

### Step 6. Give one start its sample cases

Why: a profile changes a setting for one start, and the code stays as it is.

File: a new file, `src/main/resources/application-dev.yml`. Look at the last two lines of `application.yml`. Write only what is different for `dev`: the name `casedesk:` and, two spaces in, the setting under it.

File: `notes.md`, after `Start 5`. Then, in the first terminal:

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

You should see a line with `The following 1 profile is active: "dev"` in it. In the second terminal:

```sh
curl -i http://localhost:8080/api/cases/1042
```

You should see `HTTP/1.1 200` and case 1042. File: `notes.md`, the last two lines. Then stop the service with **Ctrl+C**.

### Step 7. Run the check

Why: it asks for more cases than you did.

Terminal, the second one:

```sh
java Check.java
```

You should see a line with `Done:` at its start. If not, each line says what is left.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet: run this check in the exercise folder`.** The button runs the check from another folder. In the terminal, in this folder, type `java Check.java`.
- **A supplied file is missing**, such as `contract.md` or `CaseStore.java`. Copy your own classes to another place, then use the last command in this list. It puts every file back as supplied.
- **This exercise's whole folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-03/day-01/exercise-02-the-case-service-in-three-layers` there.
- **`Port 8080 was already in use`**: a service still runs in another terminal. Press **Ctrl+C** there.
- **`curl` says `Failed to connect`**, or `Couldn't connect`: the service is not running, or has not finished its start.
- **`required a bean of type`, and `could not be found`**: look for the class that should have been it. Does it carry its annotation?
- **Start 2 does not stop**: `CaseService` has no `@Service`. For Spring, the class is not there, so nothing is missing.
- **`404` for a case that should be there**: compare the path in your controller with the path in the request, letter by letter. Then look whether the class carries `@RestController`.
- **`500` for a case number**: does the parameter carry `@PathVariable`, and is its name the one in the braces?
- **The answer shows `null` where you sent a value**: does the parameter carry `@RequestBody`?
- **`415`**: the `-H` line of the request is missing.
- **The answer is still the old one**: stop the service, and start it again.
- **With `dev`, still `404`**: look for the line that names the profile. Then look at the spaces in `application-dev.yml`.
- **With `dev`, the start stops and says `cannot start any token`**: there is a tab in `application-dev.yml`. Use spaces.
- **`invalid method reference`**: a line like `this::save` calls a method that takes a whole `CaseView`. `worker-service` has one, and your store does not: `open` takes a `NewCase`. Go through the sample cases one by one, and put each in the map under its own number.
- **`No such file or directory`**, or `Could not find or load main class`: the terminal is in another folder. Open a new one, and type the `cd` line at the top of this page.
- **`cannot find symbol`**: an import is missing, or a name has a typing mistake.
- **You want to start again**: run `cd ../../..`, then `python3 reset.py week-03/day-01/exercise-02-the-case-service-in-three-layers`. First copy the classes that you want to keep.

### Finished early?

1. Answer `GET /api/cases?status=open` with a list of the cases that have this status. A parameter marked `@RequestParam` takes the value after `status=`. Which of the three classes need a new method, and which supplied file does too? For this step, you may change that file.
2. Write a second class that implements `CaseStore`, with `@Repository`, and start the service. What does Spring say when it finds two? Take the annotation off it again.

### Afterwards, together

1. Which start did not go as you expected, and which line of the output told you why?
2. In start 1 and in start 4, the answer for case 1042 was `404`. How can you tell the two apart?
3. The desk wants to keep its cases in a file. Which of your classes change, and which don't?
