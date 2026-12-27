# Exercise 2: Ready, and alive

**Goal:** After this exercise, you can let a Spring Boot service say when it may get requests, show that a lost database does not look like a broken service, and run one jar with two sets of settings.

**Scenario:** The case desk will run on a platform, in two places: dev and test. The platform will ask each copy two questions: are you ready, and are you alive? Today the service says that it is ready even when its database is away. You change that. Then you run the same jar as dev and as test. The desk, its people and its data are made up.

**Where you work:** the folder `week-06/day-01/exercise-02-ready-and-alive` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied service, version 2.4.0, with a finished `Containerfile`. You don't need your file from the morning.

**What you have:**

- `src/main/resources/application.yml`: the settings in the jar.
- `settings/dev.env`: the settings for dev. It has one line. There is no `test.env` yet.
- `send-payment.sh`: sends one payment, as the nightly import does.
- `./database`: takes the case desk's database away, and brings it back. No row is lost.
- `check.py`: the check. It starts your service with a database of its own.
- `on-a-cluster.txt`: what a real cluster printed. Read it after step 6.

**What you need to know first:**

- Readiness: may this copy get requests now? Liveness: is this copy still well? If not, the platform starts it again.
- `/actuator/health/readiness` and `/actuator/health/liveness` answer the two questions. `200` is a yes, and `503` is a no.
- `application.yml` has `endpoints:` and `endpoint:`. The health group stands under `endpoint:`, without an `s`.
- For a database, Spring Boot brings a health part itself. Its name is `db`.
- `env $(cat FILE) COMMAND` starts one command with the settings of a file. The environment wins over `application.yml`, and over `local.properties` too.
- `logging.level.casedesk` is the setting for the service's own log lines. You know how to make a variable's name from it.
- The import is a program and can't sign in, so it sends a key and no token. That is why `send-payment.sh` needs no sign-in server.

**Done when:** `python3 check.py` prints a line that starts `Done:`.

It looks for these:

- With the database away, readiness answers `503` within 3 seconds, and liveness still answers `200`.
- With the database back, readiness answers `200` again, without a new start.
- `settings/dev.env` and `settings/test.env` give the two services these settings:

| | dev | test |
|---|---|---|
| Port | 8080 | 8081 |
| The service's own log lines (`casedesk`) | `DEBUG` | `INFO` |

- Both files hold `NAME=value` lines only: no space, no quotes, no comment, no password and no key.

Leave the line `connection-timeout: 2000` in `application.yml` as it is. It says how long a request waits for a connection: 2 seconds. Without it, readiness would wait 30 seconds before it says no.

### Step 1. Start the service

Why: you see first what the service answers today.

If the practice's service still runs, stop it with **Ctrl+C**. In the first terminal, read in where the database server is, and make the database:

```sh
source ../../../week-02/connect.sh
createdb casedesk
cp local.properties.example local.properties
```

`already exists` is fine: the database is there, and the service uses it. If your server asks for a password, type `export PGPASSWORD=` with the password **before** the `source` line.

In VS Code, open `local.properties`. After `CASEDESK_IMPORT_KEY=`, write a key that you make up now, of 12 letters and digits or more. Git ignores this file. Then:

```sh
./mvnw -q -DskipTests package
env $(cat settings/dev.env) java -jar target/case-desk-2.4.0.jar
```

You should see `Started CaseDeskApplication` near the end. Leave it running.

### Step 2. Ask both questions, and send a payment

Why: these are the addresses that the platform will ask.

Open a second terminal with **+**:

```sh
curl -i http://localhost:8080/actuator/health/readiness
curl -i http://localhost:8080/actuator/health/liveness
sh send-payment.sh
```

You should see `200` twice, and `201` for the payment.

### Step 3. Let readiness ask the database

Why: a copy without its database can't answer a request about a case, so it should get none.

1. In `application.yml`, put the database into the health group `readiness`. Keep the part that is there without you, `readinessState`.
2. Leave liveness as it is.
3. In `settings/dev.env`, add the line for dev's log level: the service's own log lines (`casedesk`) at `DEBUG`.
4. In the first terminal, stop the service with **Ctrl+C**. Build the jar and start it again, with the last two commands of step 1. This start also reads the new line in `dev.env`.

In the second terminal:

```sh
curl -i http://localhost:8080/actuator/health/readiness
```

You should see `200`, and now the answer names `db`. If it doesn't, look at the word above `health:` in your file.

### Step 4. Take the database away, and bring it back

Why: you want to see the fault here, and not on the day when it happens.

In the second terminal:

```sh
./database away
curl -i http://localhost:8080/actuator/health/readiness
curl -i http://localhost:8080/actuator/health/liveness
sh send-payment.sh night-2
```

You should see `503` for readiness, `200` for liveness, and `500` for the payment. The answers can take 2 seconds. Now bring the database back, and ask once more:

```sh
./database back
curl -i http://localhost:8080/actuator/health/readiness
```

You should see `200`. You did not start the service again. **Don't forget `./database back`**: without it, the next start fails.

### Step 5. Run the same jar as test

Why: test must run what dev ran. Only the settings differ.

The first terminal still runs the service as dev.

1. Make `settings/test.env` with the two lines for test.
2. In the second terminal, start the same jar with this file. Don't build it: the jar has not changed.

```sh
source ../../../week-02/connect.sh
env $(cat settings/test.env) java -jar target/case-desk-2.4.0.jar
```

Open a third terminal with **+**, and send a payment to each:

```sh
sh send-payment.sh night-3
sh send-payment.sh night-4 1049 http://localhost:8081
```

You should see `201` twice. The first terminal has a line with `DEBUG` and `Import key accepted`. The second terminal has none.

### Step 6. Check it

Why: the check takes a database of its own away, and starts your jar with both files.

Stop both services with **Ctrl+C**. In the second terminal, which already knows the database server:

```sh
python3 check.py
```

You should see a line that starts `Done:` in less than a minute. After `Not yet:`, each line says what is missing.

### What a real cluster prints

`on-a-cluster.txt` shows the same questions, asked by a real cluster on 2026-12-24. A pod is one running copy there. Read the file when your check says `Done:`, and look for these:

1. Part 2, with the database away: `READY` goes from `1/1` to `0/1`, `STATUS` stays `Running`, and `RESTARTS` stays 0. The pod stays on the platform's list, with `ready: false` beside its name. It gets no requests. The page with `Application is not available` comes from the platform, and not from the case desk.
2. The database comes back, and the pod is `1/1` again. Nobody started it.
3. Part 3, with the database wrongly in liveness: 4 restarts in less than 4 minutes, and the database is still away. The case desk also can't start without its database, so some of these restarts came from the program itself, which ended.

It is one run on one cluster.

### If you are stuck

- **`database "casedesk" is not currently accepting connections`**: the database is still away. Type `./database back`.
- **`password authentication failed`, or `no password was provided`**: `connect.sh` puts an empty password into the environment when it knows none, and the environment wins over `local.properties`. Type `export PGPASSWORD=` with the password, then the `source` line again, in the same terminal.
- **Readiness still answers `200` with the database away**: the group stands under `endpoints:`, or you did not build the jar again after your change.
- **`Health contributor ... does not exist`**: the word after `include:` is wrong. The database's part is named `db`.
- **The payment answers `401`**: the key in `local.properties` is empty, or you changed it after the start. Stop the service and start it again.
- **`Port 8080 was already in use`**, or `Port 8081`: another service still runs. Stop it in its terminal.
- **`env: ...: No such file or directory`**: a line of the settings file has a space in it.
- **`command not found: psql`**, or `psql: not found`: `createdb`, `./database` and the check need PostgreSQL's own programs. Tell your trainer.
- **Don't use the Run button (▶).** It doesn't read your settings file. Start the jar in the terminal.
- **You want to start again.** Stop the services, and type `./database back`. Then, in the exercise folder, run `python3 ../../../reset.py week-06/day-01/exercise-02-ready-and-alive`. It removes your changes. If `local.properties` is gone, make it again as in step 1.

### Finished early? Go further. Nothing here is checked

1. Put the database into liveness too, on purpose. Take the database away, and ask both questions. What would the platform do with every copy, and would that bring the database back? Take your change out again.
2. Research: `spring.datasource.hikari.maximum-pool-size` says how many connections one copy may open. Give it another value for test, from outside. What is the variable's name?
3. Read the `Containerfile` in this folder. Which of its lines would you change to run the image as test?

### Afterwards, together

1. With the database away, which answer keeps users from an error, and which one prevents a needless restart?
2. Which of your changes went into the jar, and which didn't?
3. What would you never write into `test.env`, and where does it go?
