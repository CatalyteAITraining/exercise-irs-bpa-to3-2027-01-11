# Exercise 1: Who may do what

**Goal:** After this exercise, you can limit a request to a role in the service, and write tests that show who is refused.

**Scenario:** The case desk's service answers everybody who can reach it. The desk wants three kinds of people treated in three ways. You write its rules in the service, and then the tests that would notice if somebody changed a rule. The desk, its people and its data are made up.

**Where you work:** the folder `week-04/day-04/exercise-01-who-may-do-what` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied service. It is yesterday's, finished, with the library that reads tokens. In the terminal, type:

```sh
node check.mjs
```

You should see `Not yet: 3 left.` in less than a minute. More lines can come when these are done. If containers do not run on your workstation, type `source ../../../week-03/day-04/ordinary-database.sh` first, in this same terminal. If you see `Not yet: the packages of the week are not here`, type `npm --prefix ../.. ci`, and run the check again.

**What you have:**

- `service/src/main/java/casedesk/web/AccessRules.java`: your first file. One line in it lets everybody in.
- `service/src/test/java/casedesk/web/AccessTests.java`: your second file. The imports, a good penalty request and the clean-up are ready. There is no test yet.
- `service/src/main/resources/application.yml`: ready. It says which tokens the service takes, and turns `WORKER` in a token into `ROLE_WORKER`.
- `../../sign-in`: the sign-in server, with `token.mjs`, which prints a token for `robin` or `dana`.
- `check.mjs`: the check. It works on a copy, with a database of its own.

**The desk's rules.** `robin` is a worker, and `dana` is a supervisor.

| Request | Not signed in | `WORKER` | `SUPERVISOR` |
|---|---|---|---|
| `GET /api/cases` and `GET /api/cases/1050`: list, look up | no | yes | yes |
| `POST /api/cases`: open a case | no | yes | yes |
| `POST /api/cases/1050/penalties`: record a penalty | no | no | yes |
| `GET /api/reports/open-cases-by-office`: the office report | no | no | yes |

For every other request, a person must be signed in, and any role will do.

**What you need to know first:**

- `.requestMatchers("/api/notes/**").hasRole("WORKER")` is a rule for every path that starts with `/api/notes`. `.requestMatchers(HttpMethod.PUT, "/api/notes/*/text")` is for one method only. One `*` stands for one part between two slashes.
- Spring reads the rules from the top, and takes the first that fits. `.anyRequest()` is for the rest, and comes last. `.authenticated()` asks only for a sign-in.
- 401: we don't know who you are. 403: we know, and the answer is no.
- In a test, `.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER")))` says who asks. It goes inside `perform(...)`, after the request. Without it, nobody is signed in.
- `isUnauthorized()` is 401, `isForbidden()` is 403, and `isCreated()` is 201.
- `hasRole` adds `ROLE_` by itself. `SimpleGrantedAuthority` does not.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- The service follows the table above, for every row and every kind of person.
- Your tests pass with your rules.
- Your tests notice other rules: when somebody without a sign-in may record a penalty, when a worker may, and when not even a supervisor may.

### Step 1. Write the rules

Why: a rule in the service holds for everybody, whatever screen or tool sends the request.

File: `service/src/main/java/casedesk/web/AccessRules.java`. Put the desk's rules in place of `.anyRequest().permitAll())`.

1. Find the rows of the table where a worker gets a "no". Each needs a rule of its own. For the penalty, name the method too.
2. Close the rest with one last line.

Keep the `)` that ends `.authorizeHttpRequests(`. Two rows of the table need no rule of their own. Why?

In the terminal, look for typing mistakes:

```sh
cd service
./mvnw -q compile
cd ..
```

You should see no line with `ERROR`. Whether the rules are right, step 2 shows.

### Step 2. Send three requests by hand

Why: a real token shows that the service reads the role from it. The tests in step 3 can't show that.

Behind at minute 30? Leave this step for the recap, and go on with step 3. The check does not need it.

If the practice service still runs, stop it with **Ctrl+C**. The sign-in server must run. If it does not, start it in a terminal of its own, and leave it running:

```sh
cd ../../sign-in
./mvnw spring-boot:run
```

Open another terminal with **+**. Make a new, empty database, start the service, and leave it running:

```sh
cd service
source ../../../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run
```

You should see `Started CaseDeskApplication` near the end. Open one more terminal with **+**. Write down three statuses first, and then send the office report's request as nobody, as robin and as dana:

```sh
ROBIN=$(node ../../sign-in/token.mjs robin)
DANA=$(node ../../sign-in/token.mjs dana)
curl -i http://localhost:8080/api/reports/open-cases-by-office
curl -i http://localhost:8080/api/reports/open-cases-by-office -H "Authorization: Bearer $ROBIN"
curl -i http://localhost:8080/api/reports/open-cases-by-office -H "Authorization: Bearer $DANA"
```

You should see `401`, then `403`, then `200` with the report's lines. Try robin once more with `/api/cases`: that request is let in. Stop the service with **Ctrl+C**.

### Step 3. Write the three tests

Why: nobody sends these requests by hand before each release. A test does.

File: `service/src/test/java/casedesk/web/AccessTests.java`. Write three tests of the same request, `post("/api/cases/1050/penalties")`:

1. Nobody is signed in.
2. A worker asks.
3. A supervisor asks.

The request needs its body each time: `.contentType(MediaType.APPLICATION_JSON).content(PENALTY)`. Give each test a name that says who asks and what happens. Work out the three statuses from the table, before you run them.

Run only this class today. Ten of the older tests, written before the desk had a sign-in, now fail with 401, and that is meant: they send their requests with nobody signed in, and the new rules refuse them. This afternoon's copy has them repaired.

If containers do not run on your workstation, type first, in this same terminal: `source ../../../week-03/day-04/ordinary-database.sh`. Then:

```sh
cd service
./mvnw test -Dtest=AccessTests
```

You should see `Tests run: 3, Failures: 0`.

### Step 4. Let everybody in, on purpose

Why: perhaps a test that has never failed can't fail at all.

File: `AccessRules.java`. Put the one line `.anyRequest().permitAll())` back in place of all your rules. Copy your rules first, or put `//` in front of them. Which of your three tests will notice, and why those? Write it down, and run the same command.

You should see `Tests run: 3, Failures: 2`. The third test is still green. What is it good for? Put your rules back, run once more, and see green.

### Step 5. Check it

Why: the check also tries rules that you did not think of.

In the terminal, go back to the exercise folder:

```sh
cd ..
node check.mjs
```

You should see a line that starts `Done:` in less than a minute. After `Not yet:`, each line says what is missing. The sign-in server may run on, for the afternoon.

### If you are stuck

- **The service does not start, and the message has `anyRequest`**: a rule stands after `.anyRequest()`. Spring would never read it, so it stops. Move the last line down.
- **A supervisor gets 403**: look for `hasRole("ROLE_SUPERVISOR")`. Take `ROLE_` out. In a test, look for `"SUPERVISOR"` without `ROLE_`.
- **A worker gets 201 for a penalty**: compare the path in your rule with the one in the table, part by part. The number of the case is one part.
- **Every token gets 401**: the sign-in server was started again since you got the token, and has new keys. Get both tokens again.
- **`The sign-in server does not answer. Start it first.`**: it has stopped, or is still starting.
- **`Port 8080 was already in use`**: another service still runs. Stop it in its terminal with **Ctrl+C**.
- **`Migration checksum mismatch`**: the database is yesterday's. Do `dropdb` and `createdb` from step 2 again.
- **`Could not find a valid Docker environment`**: containers do not run here. In this terminal, type the `source` line from "Start from", with `../../../../` in place of `../../../` when you are in `service`.
- **`Status expected:<201> but was:<400>`** in the third test: the body or its content type is missing.
- **`COMPILATION ERROR`**: the first line with `[ERROR]` names the file and the line. Count the `)` at the end of your request, and of the rules.
- **You pressed a Run button (▶), and the check did not work.** In this folder's terminal, type `node check.mjs`.
- **You want to start again.** In the exercise folder, run `python3 ../../../reset.py week-04/day-04/exercise-01-who-may-do-what`. It removes your changes.

### Finished early? Go further. Nothing here is checked

1. Write two tests of the office report: one for a worker, and one for a supervisor. They use `get`, so add its import beside the one of `post`. Then take the report's rule out. Which of the two notices?
2. Put `.anyRequest().denyAll()` in place of your last line, and run `AccessTests`. Do they notice? Start the service again, and send robin's request for the cases by hand. Which rules must you add, so that the table holds again? What would happen to an address that somebody adds next month?
3. Run all tests with `./mvnw test`, and find one of the ten that fail. Repair it: one line says who asks, and `AccessTests` has the imports for it.

### Afterwards, together

1. In step 4 one test stayed green. Which mistake would that one notice, and the other two not?
2. Your tests say who asks with `jwt()`. What did step 2 show that they can't?
3. Next month the desk gets a new report, `/api/reports/late-cases`. Who may read it with your rules, and which of your tests would notice a mistake there?
