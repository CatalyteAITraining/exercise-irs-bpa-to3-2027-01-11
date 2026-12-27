# Exercise 1: Write the image file

**Goal:** After this exercise, you can write an image file in two stages for a Spring Boot service, and find in a build's log the line that says why the build stopped.

**Scenario:** From this week on, the case desk runs on a platform, and a platform runs images. The service has no image file yet. You write it. A colleague tried it before you: one build worked, and one stopped. You read both logs. The desk, its people and its data are made up.

**Where you work:** the folder `week-06/day-01/exercise-01-write-the-image-file` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied service, version 2.4.0. It has no `Containerfile`. Nothing is built here: you write a file, and you read.

**What you have:**

- `pom.xml` and `src/`: the service.
- `.dockerignore`: names what a build must not take from this folder, such as `target/` and `local.properties`.
- `./read-containerfile`: reads your file and says what it understood. It does not judge it.
- `build-logs/`: what two builds printed. **They show a finished image file, so open them only in step 3.**
- `on-a-cluster.txt`: what a real cluster printed. **It shows a finished image file too, and why a build stopped. Open it only after step 5.**
- `build-log.md`: a form about the two logs. You fill it in.
- `check.py`: the check. It reads your two files.

**What you need to know first:**

- Each instruction stands on a line of its own: `FROM`, `USER`, `WORKDIR`, `COPY`, `RUN`, `EXPOSE`, `ENTRYPOINT`.
- `FROM ... AS name` starts a stage and names it. `COPY --from=name` takes a file out of that stage. The path after `--from=name` is read from `/`, the top of that stage.
- Your trainer's file in `practice/README.md`, under "Write the two stages", has the same form for another service.

Six facts that a real build would show you:

| Fact | |
|---|---|
| The image that builds | `registry.access.redhat.com/ubi9/openjdk-21:1.23`. It has Java, the compiler and Maven. |
| The image that runs | `registry.access.redhat.com/ubi9/openjdk-21-runtime:1.23`. It has Java, and no Maven. |
| Who works in both | user 185, starting in the folder `/home/default`, which this user may write in |
| A folder that `WORKDIR` makes | belongs to root, so user 185 can't write in it |
| Where Maven puts the jar | `target/case-desk-2.4.0.jar`, in the folder where Maven runs |
| What the second image starts | the one jar in `/deployments`, unless you name a command yourself |

**Done when:** `python3 check.py` prints a line that starts `Done:`.

It looks for these rules in your `Containerfile`:

- One stage builds the jar, and a second stage runs it.
- Both stages start from Red Hat's two images, named above.
- The image that runs takes the jar from the first stage, and nothing from your folder.
- Its user is a number, and not 0.
- `EXPOSE` names the port 8080.
- `pom.xml` and `src` are in the folder where Maven runs. Whatever the first stage copies is in your folder.
- The build skips the tests, because a build has no database.
- The build can write in the folder where it works.

And in `build-log.md`, every cell and every line is filled in.

### Step 1. Write the stage that builds

Why: Maven and the source are needed to make the jar, and only for that.

1. Look at `pom.xml`: find the name and the version that make the jar's name.
2. In VS Code, make a new file named `Containerfile` in the exercise folder, with a capital C and no ending.
3. Write the first stage. It starts from the image that builds, and gets a name. It takes `pom.xml` and `src` from your folder, and runs Maven without the tests.
4. Choose the folder where Maven works. Can the user of this stage write there?

In the terminal:

```sh
./read-containerfile
```

You should see one stage, with its files and its command. The program calls it the image that will run, because it is the last stage so far.

### Step 2. Write the stage that runs

Why: the image that goes to the platform should hold what the service needs, and no more.

1. Below the first stage, write the second one, from the image that runs.
2. Take the jar out of the first stage. Write its whole path, from `/`.
3. Say which user runs the service, which port it listens on (8080), and which command starts it.

In the terminal:

```sh
./read-containerfile
python3 check.py
```

You should see two stages, with `last USER line:` and a number in the second. The check still says `Not yet:`. Mend each line that starts with `Containerfile`. The lines that start with `build-log.md` come next.

### Step 3. Read the build that worked

Why: a log is easy to read when you know what each part belongs to.

Open `build-logs/build-1.txt`. Docker printed it on a workstation, for a colleague's file. That file may differ from yours in some lines, and both can be right. Fill in the table in `build-log.md`: for each of the three events, the number of its line in the log, and the number of the line of **your** `Containerfile` that asks for it. The number is the one that VS Code shows at the left edge.

You should see each `Step` of the log start with an instruction that you know.

### Step 4. Read the build that stopped

Why: most of a failed log is not the reason. You look for the one line that is.

In VS Code, not in the terminal, open `build-logs/build-2.txt`. Start at the end, and go up. In `build-log.md`, write the number of the line that says why the build stopped, what the build could not do, why it could not, and two ways to mend it.

You should see that the last line of the log names the command that failed, and not the reason.

### Step 5. Check it

Why: the check compares your numbers with both logs, and your file with the rules.

In the terminal, in the exercise folder:

```sh
python3 check.py
```

You should see a line that starts `Done:` at once. After `Not yet:`, each line says what is missing. The check doesn't read the sense of your sentences. Your trainer does.

### If your workstation runs containers

Build your own file. It takes about half a minute, and longer the first time, when the two images are downloaded:

```sh
docker build -f Containerfile -t case-desk:2.4.0 .
```

### What a real cluster prints

Open `on-a-cluster.txt` only when your check says `Done:`. We gave a real cluster both files on 2026-12-24. Three things to look for:

1. The build that worked. Its steps are numbered for each stage, such as `[1/2] STEP 3/6`. Which of your lines do you find again?
2. The build that stopped. It stopped at the same step as `build-2.txt`, with the same reason.
3. The user's number. The file says `USER 185`, and the service ran as 1008750000. That is the first number of the project's range.

It is one run on one cluster. Another project has another range.

### If you are stuck

- **You don't know how to begin**: look at your practice file, `practice/letters/Containerfile`, or at `practice/README.md`. The names differ, and the form is the same.
- **`... is not an instruction`**: the first word of that line has a spelling mistake.
- **`the last stage looks for the jar at ...`**: compare that path with the folder where Maven works, and `target/` under it.
- **`this build would stop. Maven runs in ...`**: who made that folder, and which user does the stage work as? Row 4 of the six facts says who owns a folder that `WORKDIR` makes.
- **`belongs to another step`**: count from the `Step` line above. Each step starts with its instruction, and its output stands below it.
- **`line ... of your Containerfile asks for something else`**: you changed your file after you filled in the form. Look at the numbers again.
- **`Permission denied` for `./read-containerfile`**: type `sh read-containerfile`.
- **Don't use the Run button (▶)**, not for `check.py` either. Type the command in the terminal.
- **You want to start again.** In the exercise folder, run `python3 ../../../reset.py week-06/day-01/exercise-01-write-the-image-file`. It removes your changes, your `Containerfile` too.

### Finished early? Go further. Nothing here is checked

1. `.dockerignore` names `target/`. A colleague deletes that line and writes `COPY . .` in the first stage. What does a `target` folder from the workstation do to the build? Write down what you expect.
2. Research: put a line that starts with `#` above each stage, and say in it why the stage is there. What does a good comment in an image file say that the instruction doesn't?
3. Research: a tag can move, and a digest can't. How would the `FROM` line look with a digest?

### Afterwards, together

1. Which lines of the first stage are still in the image that runs?
2. The second build stopped at the Maven step. Which line of the file was the cause?
3. Your file says user 185. The platform picks another number. What in your image could fail then?
