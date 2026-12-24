# Week 5, day 2: lines for the "Your turn" slides

You type these with your trainer. There are two small services, one for the morning and one for the afternoon. The exercises use neither of them, so what you change here may stay. In VS Code, open the folder `week-05/day-02` with **File** > **Open Folder**. All names, keys and numbers are made up.

# Morning

## 2.1 Find the secrets

Open `practice/settings.txt`. It holds eight settings of a made-up program. On paper:

1. Which of them would let a stranger in somewhere? Write their numbers.
2. Choose one of those. Who has a copy of it, when the file is in a Git repository?

## 2.1 Find a deleted key

Open a terminal (**Terminal** > **New Terminal**). The first command builds a small repository with a history:

```sh
cd practice
python3 make-old-desk.py
cd old-desk
cat mail.properties
```

You should see `mail.key=${MAIL_KEY}`. The key is no longer in the file. Now look at the older versions:

```sh
git log --oneline
git show bc24f07
```

You should see four commits, and then what the commit `bc24f07` changed. Read the line that starts with `-`. Press **q** if the terminal waits at a `:`.

The person who wrote that commit thought the key was gone. Who can still read it?

## 2.1 Stop a key before you push

You are still in `practice/old-desk`. This time the mistake is yours. Copy the lines. The first adds a line with a key to the settings: `>>` means at the end of the file. The second commits it: `-a` takes every changed file that Git knows, and `-m` gives the message.

```sh
echo 'report.key=heron-report-2044' >> mail.properties
git commit -am "Send the report"
git log --all --oneline -S"heron-report"
```

You should see one commit, `Send the report`. With `-S`, Git lists the commits in which a text came or went. With `--all`, it looks in every branch.

Nobody else has this commit, because you haven't pushed it. In VS Code's list of files, open `practice`, then `old-desk`, then `mail.properties`. In the last line, write `${REPORT_KEY}` in place of `heron-report-2044`, and save. Then:

```sh
git add mail.properties
git commit --amend --no-edit
git log --all --oneline -S"heron-report"
```

`--amend` writes the newest commit again, with your change in it. You should see no commit after the last line. The history is clean, and now a push would be safe. Don't push here: `old-desk` is on your machine only.
This works for the newest commit, before a push. Once a key is pushed, somebody may have it: it needs a new key first, as on the slide.

## 2.2 Watch a filter stop a request

Start the morning's service in the same terminal, and leave it running:

```sh
cd ../morning
./mvnw spring-boot:run
```

You should see `Started HelpDeskApplication` near the end. Open `src/main/java/helpdesk/CallerFilter.java`, and find the line that lets a request on. Then open a second terminal with **+**, and send two requests:

```sh
cd practice/morning
curl -i http://localhost:8080/api/help-line
curl -i -H "X-Caller: robin" http://localhost:8080/api/help-line
```

You should see `400` and `Say who you are.`, and then `200` and `Call extension 4410.` Look in the first terminal. `The controller was called` stands there once. The filter stopped the first request before the controller.

## 2.2 Move a setting out of the code

The help line's number is written in `HelpLineController.java`. When it changes, somebody must change the program. Move it out, in five steps.

**1. The class asks for the value.** In `src/main/java/helpdesk/HelpLineController.java`, take out the line with `HELP_LINE = "extension 4410"`. In its place, write:

```java
    private final String helpLine;

    public HelpLineController(@Value("${helpdesk.line}") String helpLine) {
        this.helpLine = helpLine;
    }
```

`@Value` needs an import. Write it with the others:

```java
import org.springframework.beans.factory.annotation.Value;
```

In the last method, write `helpLine` in place of `HELP_LINE`.

**2. The settings name it.** At the end of `src/main/resources/application.yml`, write:

```yaml
helpdesk:
  line: ${HELP_DESK_LINE}
```

**3. Start without the value.** In the first terminal, stop the service with **Ctrl+C**, and start it again. You should see that it does not start. The last lines are Maven's, and they don't say why. Scroll up to the line that starts with `Caused by:`. It names the setting that is missing:

```text
Could not resolve placeholder 'HELP_DESK_LINE' in value "${HELP_DESK_LINE}"
```

**4. Give the value in a file of your own.** Make a new file, `practice/morning/local.properties`, with one line:

```properties
HELP_DESK_LINE=extension 5521
```

Tell Spring to read that file. In `application.yml`, write these two lines under `spring:`, at the same depth as `application:`

```yaml
  config:
    import: "optional:file:./local.properties"
```

Start the service again, and send the second request again. You should see `Call extension 5521.`

Now take the value out, and leave `HELP_DESK_LINE=` in the file. Would the service start? It would, and it would say `Call .` An empty value is not a missing one. Stop it in the constructor. Write this line above `this.helpLine = helpLine;`

```java
        if (helpLine.isBlank()) { throw new IllegalStateException("the help line is empty"); }
```

Start the service again. You should see that it does not start. The last `Caused by:` says `the help line is empty`. Put `extension 5521` back into the file. You need not start the service again: nothing after this needs it.

**5. Keep the file out of Git.** In the second terminal:

```sh
git status
```

You should see `local.properties` in the list under `Untracked files`. The next `git add .` would take it. Write one line at the end of the file `practice/morning/.gitignore`:

```text
local.properties
```

Ask `git status` again. You should no longer see `local.properties`. The files that you changed still stand there, because Git knows them already.

## 2.2 Make a key

People choose bad keys. Let the machine choose one. In the second terminal:

```sh
openssl rand -hex 16
```

You should see 32 digits and letters that nobody can guess. You don't need them again.

## 2.2 Give a test its own value

In the second terminal:

```sh
./mvnw test
```

You should see one failure: the test expects `extension 4410`, and your file says something else. A test must not depend on a file that only you have. In `src/test/java/helpdesk/HelpLineTests.java`, change the line `@SpringBootTest`:

```java
@SpringBootTest(properties = "HELP_DESK_LINE=extension 4410")
```

Run the test again. You should see `Tests run: 1, Failures: 0`.

## 2.3 Name the ways in

On paper, with the person beside you: write down every place where a request, or a person, can reach the case desk's service or its data. Two minutes. Then compare with the room.

Do you have the database's port, `5432`? You use it each time you type `psql`. Whoever reaches it with the database's password meets no check of the service. If it isn't on your list, add it.

## 2.3 Write one threat

Open `practice/one-threat.md`. The first two lines are from the class. Write the third:

1. Choose a way in that is not in the table yet.
2. Ask there: could somebody pretend (Spoofing), change (Tampering), deny (Repudiation), read (Information disclosure), stop (Denial of service), or get more rights (Elevation of privilege)?
3. Write who could do what, and what is harmed.
4. Write the STRIDE name, and what stops it today. If you don't know a line of code that stops it, write `nothing`.

# Afternoon

Exercise 1 has its own folder open in VS Code. So first open the folder `week-05/day-02` again, with **File** > **Open Folder**, and then a new terminal, with **Terminal** > **New Terminal**. Make the practice database new, and start the afternoon's service:

```sh
source ../../week-02/connect.sh
dropdb --if-exists practice
createdb practice
cd practice/afternoon
./mvnw spring-boot:run
```

You should see `The page: http://localhost:8080/` at the end. Hold **Ctrl** and click that link. You should see the page `Meeting rooms`.

## 2.4 Write two ideas

A colleague says: "The page says that the office has 0 rooms. I can see four of them in the table."

Open `practice/two-ideas.md`. Before you look anywhere else, write two ideas about the cause. For each, write where you would look to find out.

## 2.4 Read one request

In your browser, open its tools with **F12**, and choose **Network**. The list is empty, because it shows only what happens while it is open. Reload the page.

1. Find the line `rooms?office=1`. What is its status?
2. Click it, and choose **Headers**. What is the whole address, after `Request URL`? What stands after the question mark?
3. Choose **Response**. How does the answer name the number of rooms, and what does it say?
4. Open `practice/afternoon/openapi.yaml`, and look at `/api/rooms`. Did the page ask as the document says? Compare what stands after the question mark with the name under `parameters`.
5. Did the service answer as the document says? Compare the names in the answer with the names under `properties`.

Now finish `two-ideas.md`. The page's code is `practice/afternoon/src/main/resources/static/page.js`. You need not change it.

## 2.4 Read the console

On the page, press `Show the largest room`. Nothing happens. In the browser's tools, choose **Console**. You should see one red message, with a file and a line number at its right end. Click them. The line looks for a name. Find the correct name in `index.html`.

## 2.5 Read a stack trace

On the page, press `Average` for room 1, and then for room 3. Room 3 could not be loaded. In **Network**, its status is `500`, and the answer says no more than `Something went wrong in the service.`

Go to the terminal where the service runs.

1. Find `Unexpected failure`. At what time was it written?
2. Read the line under it. What went wrong, in its own words?
3. Go down the lines that start with `at`. Stop at the first one that starts with `at rooms.` Which file and which line does it name?
4. Hold **Ctrl** and click the name of the file, or open it yourself. What does that line do?

The line tells you where the program stopped. It does not yet tell you why.

## 2.5 Look at the row

Open a second terminal with **+**. Ask the database for the room that failed, and for one that worked:

```sh
source ../../week-02/connect.sh
psql -d practice -c "SELECT * FROM room WHERE room_id = 3"
psql -d practice -c "SELECT * FROM room WHERE room_id = 1"
```

What is different? Say the cause in one sentence. Then stop the service in the first terminal with **Ctrl+C**, because the exercise uses the same port.

## If you are stuck

- **`Port 8080 was already in use`**: another service still runs. Stop it in its terminal with **Ctrl+C**.
- **`Could not resolve placeholder` after step 4**: the file is not in `practice/morning`, its name is different, or the two lines with `config:` are not directly under `spring:`. YAML counts the spaces at the start of a line.
- **`cannot find symbol` and `Value`**: the line with `import` is missing.
- **`git show` does not know `bc24f07`**: the terminal is not in `practice/old-desk`. `pwd` shows where it is.
- **`command not found: psql`, or `connection refused`**: type the line with `connect.sh` first, in the same terminal.
- **The page does not open**: the service must run. Look for the line `The page:` in its terminal, and click the link there.
- **You want to start again.** In the folder `practice`, type `python3 ../../../reset.py week-05/day-02/practice`. It removes your changes.
