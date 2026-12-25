# Exercise 2: A service that shows its work

**Goal:** After this exercise, you can add a counter and a JSON log line to a service, alone, and go from a request's name to what happened to it.

**Scenario:** Every night a program sends the day's payments to the case desk. In the morning somebody asks: how many came in? And what happened to this one? Today nobody can say it without a look into the database. You let the service answer both. The desk, its people and its data are made up.

**Where you work:** the folder `week-06/day-03/exercise-02-a-service-that-shows-its-work` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). You work alone, because in the capstone your team needs both lines from you. AI tools: none.

**Start from:** the supplied service. It works, and it says nothing about payments. You need no sign-in and no screen.

**What you have:**

- `src/main/java/casedesk/payments/PaymentImportController.java`: takes a payment and saves it. The counter and the log line go here.
- `src/main/java/casedesk/payments/ImportedPayment.java`: one payment, as it arrives. `payment.caseId()` gives its case number, as `call.extension()` gave the extension.
- `src/main/resources/application.yml`: the settings. The log's form goes here.
- `src/main/java/casedesk/web/RequestIdFilter.java`: supplied, and finished. It gives each request its name.
- `send-payment.sh`: sends one payment, as the nightly import does.
- `on-a-cluster.txt`: what a real cluster printed for such payments. You read it under "Finished early?".
- `check.py`: the check. It starts a copy of your service with a database of its own.

**What you need to know first:**

- A constructor that asks for a `MeterRegistry` gets one from Spring.
- The counter's name in the code is `casedesk.payments.imported`. The metrics page shows it as `casedesk_payments_imported_total`.
- `payments.add(payment);` throws an exception when the payment is refused. The lines below it don't run then.
- An ordinary log line does not show the request's name. A JSON line does.
- Your own files of this afternoon show the same two things on other names. This folder doesn't show them, so open each with **File** > **Open File**: `CallController.java` and `application.yml`, under `week-06/day-03/practice/helpdesk/src/main/`.

**Done when:** `python3 check.py` prints a line that starts `Done:`.

It looks for these:

- `/actuator/prometheus` shows `casedesk_payments_imported_total`. Each saved payment adds one. A refused payment adds nothing.
- The service's log is JSON, one object on each line.
- For each saved payment there is one line that holds the request's name and the case number. A refused payment gets no such line.

It does not look for this, and your trainer does: no amount and no person's name in your line.

### Step 1. Start the service, and send a payment

Why: see what the service tells you today.

If the practice's service still runs, stop it with **Ctrl+C**. Then, in a terminal:

```sh
cp local.properties.example local.properties
openssl rand -hex 16
```

Open `local.properties`. Write the long word that you got right after `CASEDESK_IMPORT_KEY=`. If your trainer gave you a password for the database, write it after `CASEDESK_DB_PASSWORD=`. Git ignores this file. This exercise needs no `connect.sh`: the address and the password come from this file.

```sh
./mvnw spring-boot:run | tee service.log
```

You should see `Started CaseDeskApplication` near the end. Open a second terminal with **+**:

```sh
sh send-payment.sh
grep night-1 service.log
```

You should see `201`, and then nothing. The payment is saved, its request was called `night-1`, and the log has no line about it.

### Step 2. Count the saved payments

Why: "how many came in?" is a question about a number.

In `PaymentImportController.java`, copy two imports to the others:

```java
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
```

Then add a counter with the name `casedesk.payments.imported`. Give it a description that says what it counts. Then decide: on which line does it go up, so that a refused payment is not counted?

Stop the service in the first terminal with **Ctrl+C**, and start it again with the same line. In the second terminal:

```sh
curl -s http://localhost:8080/actuator/prometheus | grep payments_imported
sh send-payment.sh
sh send-payment.sh night-3 9999
curl -s http://localhost:8080/actuator/prometheus | grep payments_imported
```

The second payment is for case 9999, which the desk doesn't have. You should see `201`, `409`, and a counter that went from `0.0` to `1.0`.

### Step 3. Write one line for each saved payment

Why: "what happened to this one?" is a question about one request. A number can't answer it.

In the same class, copy two more imports:

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
```

Then write one log line for each saved payment. Its message says that a payment was imported, and for which case. Leave out the amount: whoever reads the log doesn't need it, and a log is read by many.

### Step 4. Let the log be JSON

Why: a program must find the line again among thousands, by the request's name.

In `application.yml`, let the console write one JSON object for each line, in the form `ecs`. The file has a part `logging:` already. Write your lines into that part. Don't write a second `logging:`.

### Step 5. Follow one request

Why: this is what you will do when somebody asks at eight in the morning.

Start the service again. Then:

```sh
sh send-payment.sh night-1
sh send-payment.sh night-3 9999
grep night-1 service.log
grep night-3 service.log
```

You should see one line with `night-1`, your message and the case number 1049. For `night-3` you should see another line: it says why the database refused the payment.

### Step 6. Check it

```sh
python3 check.py
```

You should see a line that starts `Done:` in less than a minute. After `Not yet:`, each line says what is missing. At the end, stop the service with **Ctrl+C**.

### If you are stuck

- **`psql: command not found`, or `createdb: command not found`**: the program is missing on this workstation. Tell your trainer. The check needs `psql`.
- **`database "casedesk" does not exist`**: open a new terminal, type `source ../../../week-02/connect.sh`, then `createdb casedesk` and `createdb casedesk_test`, and close that terminal.
- **`password authentication failed`, and the password in `local.properties` is right**: this terminal has read `connect.sh`, which puts an empty password into the environment when it knows none, and the environment wins over the file. Open a new terminal. Or do as on Tuesday: type `export PGPASSWORD=` with the password, and then the `source` line again.
- **`send-payment.sh` gets 401**: is there a key after `CASEDESK_IMPORT_KEY=`? Did you start the service again after you wrote it?
- **`cannot find symbol`**: read the name after `symbol:`. A class such as `Counter`, `MeterRegistry`, `Logger` or `LoggerFactory`: its import is missing. The first two come from `io.micrometer.core.instrument`, the other two from `org.slf4j`. A method such as `getCaseId()`: the case number is `payment.caseId()`.
- **The counter goes up for a refused payment too**: look at the line above it. Was the payment saved by then?
- **The service does not start, and the message says `duplicate key logging`**: `application.yml` has two parts `logging:`. Put them together.
- **The log is still not JSON**: `structured:` must stand under `logging:`, at the same depth as `level:`.
- **`Port 8080 was already in use`**: the practice's service still runs. Stop it in its terminal.
- **You pressed the Run button (▶)**: it starts the program in another folder, where your `local.properties` is not. Use the terminal.
- **You want to start again.** In the exercise folder, run `python3 ../../../reset.py week-06/day-03/exercise-02-a-service-that-shows-its-work`. It removes your changes.

### Finished early? Go further. Nothing here is checked

1. Read what a real platform printed, in `on-a-cluster.txt`. Part 1: which of the two copies wrote the lines for `night-2`? Part 2: which payment moved the counter?
2. Send ten payments for one case, and start the service again. What do the counter and the database show? Which one goes into a report?
3. Count the refused payments too, with a counter of its own. Which file knows about a refusal?
4. Write an alert in three sentences, for a colleague and not for a program: which question, which limit, and how long it waits.

### Afterwards, together

1. Your counter stands below the line that saves. What would it say if it stood above?
2. The desk runs two copies. Where do you look for the line of one payment, and what do the two counters show?
3. The import got `409` for one payment. Read its line aloud. What do you know, and what do you still have to look up?
