# Week 6, day 3: lines for the "Your turn" slides

You type these with your trainer. The morning has a small repository, `board`, and three files about access rights. The afternoon has a small service, `helpdesk`. The exercises use none of them, so what you change here may stay. In VS Code, open the folder `week-06/day-03` with **File** > **Open Folder**. All names and numbers are made up.

# Morning

## 3.1 Say who may do what

Open the folder `practice/access`. It holds three files: `access.yaml`, `network.yaml`, and `on-a-cluster.txt`, which you need for question 8. Nobody here can apply them, so you are the platform. Open `practice/who-may.md` and answer its eight questions.

For questions 1 to 5:

1. Find the account in a `RoleBinding`, under `subjects:`. No binding, no right.
2. Read which `Role` the binding names, under `roleRef:`.
3. In that role, look for the thing (`resources:`) and the act (`verbs:`). If one of them is missing, the answer is no.

For questions 6 and 7, open `network.yaml`. Which pods does it protect, and which label may call them? Answer as if it were the only policy.

Then question 8. Open `practice/access/on-a-cluster.txt`: that is what a real cluster printed. Part 2 shows that the test can say no: a test that can't say no proves nothing. Read part 3 from `oc apply` on. Did the stranger reach the database? Look for the line that let it in. `{}` after `podSelector` means: every pod of the project.

Part 1 of the same file answers questions 1 to 4: `yes` or `no`, from the cluster.

## 3.2 Say what follows

On paper, one line for each. Argo CD watches the branch `main` of a repository, and it syncs automatically. What does it do?

1. Somebody commits to `main`: test's version goes from 2.3.0 to 2.4.0.
2. Somebody types a command on the cluster, and test runs four copies. Git says three.
3. Somebody commits the new version to another branch, and nobody has merged it yet.

Then: which of the three would look different if Argo CD synced only when somebody presses a button?

## 3.3 Read what a commit holds

Open a terminal (**Terminal** > **New Terminal**). The first command builds a small repository with a history:

```sh
cd practice
python3 make-board.py
cd board
git log --oneline
```

You should see five commits. The newest is `6230fdf Promote 1.3.0 to dev, and more notices there`. Now ask what the newest three hold. `--stat` gives the files, and not each line:

```sh
git show --stat 14bcbc6
git show --stat f696f91
git show 6230fdf
```

Press **q** if the terminal waits at a `:`. For each of the three, say what would go away if somebody took it back.

## 3.3 Promote, and take it back

You are still in `practice/board`. Dev runs 1.3.0, and test runs 1.2.0. Which version would test get?

```sh
./render test | grep image:
```

You should see `image: registry.example.com/board/notice-board:1.2.0`. Promote 1.3.0 to test: open `practice/board/deploy/overlays/test/kustomization.yaml`, write `1.3.0` in place of `1.2.0` after `newTag:`, and save. Then:

```sh
git diff
git commit -am "Promote 1.3.0 to test"
./render test | grep image:
```

You should see one changed line, then `1 file changed`, then `notice-board:1.3.0`. The testers want the old version back:

```sh
git revert --no-edit HEAD
git log --oneline
git show
./render test | grep image:
```

`HEAD` is the newest commit. `--no-edit` takes the message that Git writes. You should see a new commit on top, `Revert "Promote 1.3.0 to test"`, and your promotion still under it. `git show` prints `This reverts commit` and a long number. Test is at `1.2.0` again.

## 3.3 See a revert refuse

Change test's `newTag:` to `1.3.0` again, save, and don't commit. Then ask for a revert:

```sh
git revert --no-edit HEAD
```

You should see that Git refuses:

```text
error: Your local changes to the following files would be overwritten by merge:
	deploy/overlays/test/kustomization.yaml
Please commit your changes or stash them before you merge.
Aborting
fatal: revert failed
```

Nothing was lost. Commit your change, or throw it away. Here, throw it away:

```sh
git restore .
git status
```

You should see `nothing to commit, working tree clean`. Now a revert would work again.

# Afternoon

Exercise 1 has its own folder open in VS Code. So first open the folder `week-06/day-03` again, with **File** > **Open Folder**, and then a new terminal, with **Terminal** > **New Terminal**.

## 3.4 See what an ordinary log line leaves out

Start the help desk's service. It writes down the calls that the help desk takes:

```sh
cd practice/helpdesk
./mvnw spring-boot:run | tee service.log
```

`| tee service.log` writes everything on the screen and into the file `service.log` too. You should see `Started HelpDeskApplication` near the end. Open a second terminal with **+**, and send one call. The request gets a name, `call-1`:

```sh
cd practice/helpdesk
curl -i -H "X-Request-Id: call-1" -H "Content-Type: application/json" -d '{"extension": 4410}' http://localhost:8080/api/calls
grep call-1 service.log
```

You should see `201`, and then nothing: `grep` finds no line with `call-1`. The service knows the name, because the supplied `RequestIdFilter.java` keeps it. An ordinary line doesn't show it.

## 3.4 Switch the log to JSON

At the end of `practice/helpdesk/src/main/resources/application.yml`, write four lines. `logging:` starts at the left edge:

```yaml
logging:
  structured:
    format:
      console: ecs
```

Stop the service in the first terminal with **Ctrl+C**, and start it again with the same line. In the second terminal:

```sh
curl -i -H "X-Request-Id: call-2" -H "Content-Type: application/json" -d '{"extension": 4410}' http://localhost:8080/api/calls
grep call-2 service.log
```

You should see `201`, and three lines. Each is one JSON object, and each has `"requestId":"call-2"`.

## 3.4 Write one line of your own

In `practice/helpdesk/src/main/java/helpdesk/CallController.java`, write two imports with the others:

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
```

Then a field, right above `private final CallBook book;`

```java
    private static final Logger log = LoggerFactory.getLogger(CallController.class);
```

And one line in the method `take`, below `book.add(call);`

```java
        log.info("Call taken extension={}", call.extension());
```

Start the service again. Send a call for an extension that the desk has, and one for an extension that it doesn't have:

```sh
curl -i -H "X-Request-Id: call-3" -H "Content-Type: application/json" -d '{"extension": 5521}' http://localhost:8080/api/calls
curl -i -H "X-Request-Id: call-4" -H "Content-Type: application/json" -d '{"extension": 9999}' http://localhost:8080/api/calls
grep "Call taken" service.log
```

You should see `201`, `409`, and one line, with `call-3`. Why is there none for `call-4`? Look at where your line stands.

## 3.4 Find one request

Open `practice/two-calls.log`. It holds eight lines from a run of this service. Two calls came at almost the same time. Find the lines of one of them:

```sh
grep call-8 ../two-calls.log
```

1. What happened to `call-8`? Which line says it?
2. Which line belongs to neither call?

## 3.5 Look at the metrics page

The service still runs. In the second terminal:

```sh
curl -s http://localhost:8080/actuator/prometheus | grep requests_seconds_count
```

You should see a line for each kind of request, with a number at the end. Spring counts these by itself. None of them says how many calls the desk has taken.

## 3.5 Count the calls

In `CallController.java`, write two imports:

```java
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
```

A field, below `private final CallBook book;`

```java
    private final Counter taken;
```

The constructor gets a second parameter, and makes the counter. Change it to this:

```java
    public CallController(CallBook book, MeterRegistry metrics) {
        this.book = book;
        this.taken = Counter.builder("helpdesk.calls.taken")
                .description("Calls that the help desk has taken since the service started")
                .register(metrics);
    }
```

And one line in the method `take`, between `book.add(call);` and your log line:

```java
        taken.increment();
```

Start the service again. Read the counter before a call, after one, and after one that is refused:

```sh
curl -s http://localhost:8080/actuator/prometheus | grep calls_taken
curl -i -H "X-Request-Id: call-5" -H "Content-Type: application/json" -d '{"extension": 6632}' http://localhost:8080/api/calls
curl -s http://localhost:8080/actuator/prometheus | grep calls_taken
curl -i -H "X-Request-Id: call-6" -H "Content-Type: application/json" -d '{"extension": 9999}' http://localhost:8080/api/calls
curl -s http://localhost:8080/actuator/prometheus | grep calls_taken
```

You should see `helpdesk_calls_taken_total 0.0`, then `1.0`, then `1.0` again. In the code the name is `helpdesk.calls.taken`. On the page the dots are underscores, and the name ends in `_total`.

Stop the service with **Ctrl+C**, because the exercise uses the same port.

## If you are stuck

- **`./render` says that none of kustomize, oc and kubectl is installed**: tell your trainer. You need one of them for exercise 1 too.
- **`python3 make-board.py` says that it can't find a file**: the folder `exercise-01-one-commit-for-a-release` must stand beside `practice`.
- **`git commit` says `Please tell me who you are`**: Git doesn't know your name yet. Type the two lines with `git config --global` from the course's first README.
- **`CONFLICT` after `git revert`**: you took back an older commit, and a newer one changed the same line. `git revert --abort` puts everything back as it was. Take back the newest first.
- **`Port 8080 was already in use`**: another service still runs. Stop it in its terminal with **Ctrl+C**.
- **The log is still not JSON**: `logging:` must start at the left edge, and each line below it two spaces further in. Did you start the service again?
- **`cannot find symbol`**: an import is missing. Read the name after `symbol:`.
- **You want to start again.** In the folder `practice`, type `python3 ../../../reset.py week-06/day-03/practice`. It removes your changes. `python3 make-board.py` makes the folder `board` new.
