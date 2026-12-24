# Exercise 2: A search, and a colleague's change

**Goal:** After this exercise, you can find a weakness in a statement, show it with a harmless request, close it with a test beside it, and decide on a change with your reasons.

**Scenario:** Two things wait for you. The desk has a new search by issue, and it is in use. A colleague has written a change that corrects the balance of a case, and asks you for a review. All tests are green, in both. The desk, its people and its data are made up.

**Where you work:** the folder `week-05/day-01/exercise-02-a-search-and-a-change` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied service, with this morning's tests in it. There is no screen this afternoon: you send your requests with `curl`.

**What you have:**

- `service/src/main/java/casedesk/cases/CaseSearch.java`: the search. `GET /api/cases` with a value for `issue` uses it.
- `service/src/test/java/casedesk/cases/CaseApiTests.java`: the tests of the list and the search. Yours goes there.
- `proposed-change.diff`: the colleague's change. It is not in the service. You read it, and don't build it in.
- `review.md`: your answers, for both parts.
- `check.mjs`: the check. It also runs your tests on the search as it was.

**What you need to know first:**

- `-G` puts the text into the address, `--data-urlencode` writes spaces and quotes as an address needs them, and `-H` adds a header.
- In a statement, `:pattern` keeps a place for a value, and `.param("pattern", ...)` gives it.
- `.param("issue", "...")` puts the text into a test's request. `jsonPath("$.length()")` is the number of cases in the answer.
- In the diff, a line that starts with `+` is new.
- The ten categories of the OWASP Top 10, in its edition of 2025: A01 Broken Access Control, A02 Security Misconfiguration, A03 Software Supply Chain Failures, A04 Cryptographic Failures, A05 Injection, A06 Insecure Design, A07 Authentication Failures, A08 Software or Data Integrity Failures, A09 Security Logging and Alerting Failures, A10 Mishandling of Exceptional Conditions.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- The class `CaseSearch` and its method `byIssue` are still there. The search still finds a part of an issue, anywhere in it, in uppercase and lowercase letters alike.
- What a person types never becomes a part of the statement. Doubling the quotes by hand does not count.
- At least one test of the service fails on the search as it was, and all pass on yours.
- Every line of `review.md` is filled in. A decision or a category may be short; the reasons are sentences.

### Step 1. Start the service

Why: you want to see the weakness work before you close it.

If the practice's service still runs, stop it with **Ctrl+C** before you open this folder. The sign-in server must run. If its terminal is gone, start it again in a terminal of its own:

```sh
cd ../../sign-in
./mvnw spring-boot:run
```

Second terminal. Make a new, empty database, and start the service. Leave it running:

```sh
cd service
source ../../../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run
```

You should see `Started CaseDeskApplication` near the end. Third terminal, in the exercise folder:

```sh
ROBIN=$(node ../../sign-in/token.mjs robin)
curl -i -G http://localhost:8080/api/cases -H "Authorization: Bearer $ROBIN" --data-urlencode "issue=pay"
```

You should see `200` and three cases.

### Step 2. Find the weakness, and show it

Why: a request that shows the weakness explains it better than many words.

File: `CaseSearch.java`. Which line makes a statement out of what a person typed? Write the file, the line and its category into `review.md`, part 1.

Then send the request again with one quote in place of `pay`. You should see `500`, and in the service's log `bad SQL grammar` with the whole statement.

Now find a text with a quote in it for which the search gives back every case, although no issue holds that text. Start from the practice's text, `x' or 'a' = 'a`, and write on paper what the database gets: your text stands between `'%` and `%'`. The `%'` is now a part of your last comparison. Change one word or sign so that the comparison is true again. Your request must only read. Write it into `review.md`, with what came back.

You should see `200` and all 12 cases.

### Step 3. Write the test, and see it fail

Why: if you write the test after the repair, you never see it fail. Then you don't know whether it can.

File: `CaseApiTests.java`. Write one test that sends your text as `issue`, and says how many cases must come back. `findsCasesByAPartOfTheirIssue` in the same file is a model. In the third terminal:

```sh
cd service
./mvnw -q test -Dtest=CaseApiTests
```

You should see `Failures: 1`, and below it a line with `expected:` and `but was:`. Copy it into `review.md`.

### Step 4. Close the weakness

Why: the database must know which part is the statement and which part is only text.

In `CaseSearch.java`, write the statement so that the text goes to the database apart from it. The search must still find `PAY` in `late payment`. Run the test again.

You should see no `ERROR`. Then stop the service in the second terminal with **Ctrl+C**, start it again there with `./mvnw spring-boot:run`, and send your request from step 2 once more, in the exercise folder (`cd ..`). You should see `200` with `[]`.

### Step 5. Read the colleague's change, and decide

Why: the tests can't decide for you. Somebody has to read.

File: `proposed-change.diff`. Read it from top to bottom, first the text and then the code. For each file, ask: what does it do, and what does it rely on? For each value that the code compares, ask where it came from: the token, the database, or what the sender typed.

Then fill in `review.md`, part 2. Write it for the colleague: about the code, and one sentence for each reason. If you accept, write in the last lines what you looked at, and why it is right.

You should see an answer after each colon, in both parts.

### Step 6. Check it

Why: the check runs your test on the search as it was, too. It must fail there.

In the third terminal, in the exercise folder:

```sh
node check.mjs
```

You should see a line that starts `Done:` in less than a minute. After `Not yet:`, each line says what is missing. The check can't tell whether your decision is right. You compare that together. At the end, stop the service and the sign-in server with **Ctrl+C**.

### If you are stuck

- **`401`**: the token is missing, or the sign-in server was started again since. Type the line that starts with `ROBIN=` again, in the exercise folder.
- **`The sign-in server does not answer. Start it first.`**: do the first part of step 1.
- **`Port 8080 was already in use`**: the practice's service still runs. Stop it in its terminal, in the VS Code window where you started it.
- **`Migration checksum mismatch`**, or `relation "tax_case" already exists`: do `dropdb` and `createdb` from step 1 again.
- **Your text gives `500` again**: the quotes don't match. Write the whole statement on paper, with your text in it. A quote of yours closes the first one, and the `%'` at the end needs an opening quote.
- **Your text gives `200` and `[]`**: the service writes `%'` after it. So the last thing that you compare gets a `%` too. With which word does a `%` count as a wildcard?
- **After the repair, the search finds nothing at all**: `:pattern` stands between quotes. Then it is only text. The `%` signs belong in the value.
- **`PAY` finds nothing**: one side is in lowercase letters and the other is not.
- **You can't decide on the change**: take one file at a time, and answer step 5's questions for it on paper.
- **`Could not find a valid Docker environment`**: containers do not run on your workstation. In the terminal that shows it, in the folder `service`, type `source ../../../../week-03/day-04/ordinary-database.sh`. Then run the test or the check again there. For the check, go back with `cd ..` first. The setting lasts for one terminal, so type the line once in each new one.
- **You want to start again.** In the exercise folder, type `python3 ../../../reset.py week-05/day-01/exercise-02-a-search-and-a-change`. It removes your changes.

### Finished early? Go further. Nothing here is checked

1. Search for `%`, and then for `_`. How many cases come back, and why? Is that a weakness, or only a surprise? Research how `LIKE` takes such a sign as ordinary text, and try it.
2. Write one more test for the colleague's change, in words. Which request do you send, and what must come back?
3. Look through the other classes under `service/src/main/java` that send a statement. Does another one build it from what a person typed?

### Afterwards, together

1. What did you decide, and because of which line? Read the line aloud.
2. Both the search and the change had green tests. What does a green test tell you, and what not?
3. Would a check of the text, such as "only letters and spaces", have closed the weakness in the search?
