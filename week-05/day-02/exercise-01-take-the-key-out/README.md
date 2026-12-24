# Exercise 1: Take the key out, and ask what could go wrong

**Goal:** After this exercise, you can move a key out of the source, replace it, show that the old one is refused, and write down what else could go wrong and what stops it.

**Scenario:** Every night a program sends the day's payments to the case desk. It can't sign in as a person does, so it sends a key. Somebody wrote that key in the Java source a year ago. Everybody with a copy of the repository has it. You take it out and replace it. Then you look at the whole desk, and ask what else could go wrong. The desk, its people and its data are made up.

**Where you work:** the folder `week-05/day-02/exercise-01-take-the-key-out` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied service, with its key in the source. There is no screen, and you need no sign-in.

**What you have:**

- `service/src/main/java/casedesk/web/ImportKeyFilter.java`: the filter that looks at the key. The key stands in it.
- `service/src/test/java/casedesk/payments/PaymentImportTests.java`: two tests of the import. The key stands here too.
- `service/src/main/resources/application.yml`: the service's settings. They don't know the key yet.
- `threat-model.md`: a form of one page, with one way in and one threat filled in as the example.
- `check.mjs`: the check. It starts copies of your service with keys of its own. It never prints your key.

**What you need to know first:**

- `${NAME}` in `application.yml` stands for a value from outside. When nobody gives it, the service does not start.
- `spring.config.import: "optional:file:./local.properties"` reads a file beside `pom.xml`. With `optional:`, the file may be missing.
- `@Value("${casedesk.import-key}") String importKey` in a constructor asks for one setting.
- `@SpringBootTest(properties = "NAME=value")` gives a test a value of its own.
- In a filter, `next.doFilter(request, response)` lets a request on. Without it, no controller sees the request.
- `if (importKey.isBlank()) { throw new IllegalStateException("the import key is empty"); }` in a constructor stops the program at its start.
- The six STRIDE questions:

| Letter | Could somebody... |
|---|---|
| Spoofing | pretend to be somebody else? |
| Tampering | change what they must not change? |
| Repudiation | do something, and later say that they did not? |
| Information disclosure | read what they must not read? |
| Denial of service | stop others from working? |
| Elevation of privilege | do what only somebody with more rights may do? |

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- The old key is in none of your files, tests and notes too.
- The new key is in `service/local.properties` alone, as `CASEDESK_IMPORT_KEY`, with 12 characters or more. Git ignores that file, and the key is in no commit.
- An import with the new key is taken. With the old key, a wrong one or none, it gets 401.
- Without a key in the settings, or with an empty one, the service does not start, or it refuses every import.
- All tests of the service pass, and the other requests still ask for a sign-in.
- `threat-model.md` has its two lines about the key, two more ways in, and two threats of your own. One names the file that stops it, and one says `nothing`.

### Step 1. Start the service, and use the old key

Why: first see what a stranger with the repository can do today.

If the practice's service still runs, stop it with **Ctrl+C**. Then, in a terminal:

```sh
cd service
source ../../../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run
```

You should see `Started CaseDeskApplication` near the end. Find the key in `ImportKeyFilter.java`. Open a second terminal with **+**. Type this line yourself, with the key between the quotation marks:

```sh
OLD=""
```

Then copy these lines:

```sh
PAYMENT='{"caseId": 1049, "paidOn": "2027-02-08", "amount": 80.00}'
curl -i -H "X-Import-Key: $OLD" -H "Content-Type: application/json" -d "$PAYMENT" http://localhost:8080/api/imports/payments
```

You should see `201`. A payment stands in the database, and nobody paid anything.

### Step 2. Make a new key, in a file that Git ignores

Why: the old key is known. A key that is only moved is still known.

1. At the end of `service/.gitignore`, write a line `local.properties`. Do this first, before there is a file to lose.
2. In the second terminal, make a key: `openssl rand -hex 16`.
3. Make the file `service/local.properties`, with one line: `CASEDESK_IMPORT_KEY=` and your key right after the `=`.

```sh
git status
```

You should see `service/.gitignore` in the list, and no `local.properties`. If it is there, the line in `.gitignore` is wrong. Don't put the key anywhere else, and don't commit it.

### Step 3. Let the filter ask for its key

Why: the code can now be read by everybody, because it holds nothing that opens a door.

1. In `application.yml`, write two lines under `spring:`, at the same depth as the lines below it:

```yaml
  config:
    import: "optional:file:./local.properties"
```

2. In the same file, write one line under `casedesk:`

```yaml
  import-key: ${CASEDESK_IMPORT_KEY}
```

3. In `ImportKeyFilter.java`, take the line with the old key out. Give the class a field, and a constructor that gets the setting with `@Value`. Use the field where the old name stood.
4. An empty value is not a missing one: with `CASEDESK_IMPORT_KEY=` and nothing after it, the service would start, and an empty key would open the door. Stop that in the constructor, with an `if`.

Don't write a value of your own after the setting's name. A key in `application.yml` is in the source again.

### Step 4. Give the tests a key of their own

Why: a test must run on every machine, also where nobody has your file.

In `PaymentImportTests.java`, change two lines. The first gives the test's service a key, and the second sends the same one:

```java
@SpringBootTest(properties = "CASEDESK_IMPORT_KEY=a-key-for-these-tests-only")
```

```java
    private static final String KEY = "a-key-for-these-tests-only";
```

This key opens nothing outside the test, so it may stand here.

### Step 5. Try three keys

Why: the work is done when the old key is refused, not when it is gone from a file.

Stop the service in the first terminal with **Ctrl+C**, and start it again with `./mvnw spring-boot:run`. In the second terminal, type this line yourself, with your new key between the quotation marks:

```sh
NEW=""
```

Then copy these lines. They send three imports: with the new key, with the old one, and with none.

```sh
curl -i -H "X-Import-Key: $NEW" -H "Content-Type: application/json" -d "$PAYMENT" http://localhost:8080/api/imports/payments
curl -i -H "X-Import-Key: $OLD" -H "Content-Type: application/json" -d "$PAYMENT" http://localhost:8080/api/imports/payments
curl -i -H "Content-Type: application/json" -d "$PAYMENT" http://localhost:8080/api/imports/payments
```

You should see `201`, `401` and `401`.

### Step 6. Write the threat model

Why: the key was one way in. There are more, and somebody else will ask about them if you don't.

File: `threat-model.md`. Start this step 20 minutes before the end at the latest. If the Java does not work by then, ask your trainer, and write this page first. You may think in pairs. Everybody writes in their own file.

1. Fill in the two lines about the import key. Never write a key there. For the second, write what comes first, next and last after a leak. Who else needs the new key?
2. Under **Ways in**, write two more. Look in `AccessRules.java`, in `openapi.yaml` and at the address of the database in `application.yml`.
3. Under **What could go wrong**, write two threats of your own. The one that you wrote in class can be the first. Leave out the three that everybody knows: the example in the form, and the two from class.
4. For one, find what stops it today: the file with its ending, such as `AccessRules.java`, and the line.
5. For the other, write `nothing`, and what would stop it.

A good threat names a person and what they do. "Hackers" is not a threat. "A colleague with an old copy of the repository" is the start of one.

### Step 7. Check it

In the second terminal, in the exercise folder. If containers do not run on your workstation, type `source ../../../week-03/day-04/ordinary-database.sh` first, in this same terminal:

```sh
node check.mjs
```

You should see a line that starts `Done:` in less than a minute. After `Not yet:`, each line says what is missing. At the end, stop the service with **Ctrl+C**.

### If you are stuck

- **`Could not resolve placeholder 'CASEDESK_IMPORT_KEY'`**: the service found no value. The file must be `service/local.properties`, and the two lines `config:` and `import:` must stand under `spring:`. Scroll up to `Caused by:` to see the message.
- **`cannot find symbol` and `Value`**: the import is missing: `import org.springframework.beans.factory.annotation.Value;`.
- **The new key gets 401**: did you start the service again? Is there a space, or a quotation mark, in `local.properties`?
- **`Without a key in the settings, or with an empty one`**: look at step 3, point 4.
- **`Could not find a valid Docker environment`**: containers do not run here. See step 7.
- **The check says that the old key still stands in a file**: it names the file. Look in tests and notes too.
- **`Your new key is in a commit already`**: that key is no longer a secret. Make another one, and write it in `local.properties`.
- **`Port 8080 was already in use`**: the practice's service still runs. Stop it in its terminal.
- **You used `export` for the key**: open a new terminal. A value from `export` wins over the file, and over what a test gives.
- **You pressed the Run button (▶)**: it starts the program in another folder, where your file is not. Use the terminal.
- **You want to start again.** In the exercise folder, run `python3 ../../../reset.py week-05/day-02/exercise-01-take-the-key-out`. It removes your changes.

### Finished early? Go further. Nothing here is checked

1. Add a third way in and a third threat, at a place where you have not looked yet.
2. Take the threat for which you wrote `nothing`. What is the smallest change that would stop it? Name the file and the line. Don't build it.
3. Suppose that a second program sends the same key. What would you change, so that the log could tell the two apart?
4. In `old-desk`, list the commits in which `mail.key=otter` came or went. Why can't `git commit --amend` clean this one? Who must do something if your team rewrites the history?

### Afterwards, together

1. The old key is in none of your files now. Who can still read it, and why does that no longer matter?
2. Read one of your threats aloud. Can the others say which file you would open?
3. Which of the threats with `nothing` would you fix first, and why that one?
