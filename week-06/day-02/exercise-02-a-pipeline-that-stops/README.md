# Exercise 2: A pipeline that stops

**Goal:** After this exercise, you can stop a release when a test fails or a key is in a file, and you can find three lines that hide a failure.

**Scenario:** The case desk has a pipeline. It runs the tests and it builds the release. Last week it released a build with a failing test, because the two jobs don't wait for each other. The team also has a script that looks for keys, and nothing runs it. You repair both. The desk, its people and its data are made up.

**Where you work:** the folder `week-06/day-02/exercise-02-a-pipeline-that-stops` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in one VS Code terminal (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied files. The pipeline passes, and it does not stop what it should.

**What you have:**

- `.github/workflows/release.yml`: the pipeline file, with the jobs `tests` and `release`. This is the file that you change.
- `pipeline`: `./pipeline` runs that file on your workstation. `./pipeline --list` shows which job needs which.
- `ci/`: the scripts that the jobs call. They work. `ci/scan-secrets.sh` is the one that nothing runs.
- `dependency-scan.txt`: what a scan of the libraries printed for a colleague's branch. You read it together, after the exercise.
- `gates.md`: a form for what you see. Your trainer reads it. The last part waits for the scan above.
- `check.py`: the check. It runs your pipeline three times, on copies.

**What is GitHub's, and what is ours.** The file is a real GitHub Actions file: its form and its rules are GitHub's. `./pipeline` is a script made for this course. It reads the same file and follows the same rules, but it runs the jobs one after another, in this folder, with this machine's programs. On GitHub, each job gets a new machine and a fresh copy of the files, and jobs that don't wait run at the same time. A step with `uses:` runs only on GitHub.

**What you need to know first:**

- A command ends with a code. 0 means that it went well. Any other code fails its step, and the step fails its job.
- `needs: [a, b]` under a job makes it wait for both. When one of them fails, the job is skipped.
- A job needs `runs-on:` and `steps:`. On GitHub it also needs the step `- uses: actions/checkout@v7`, which puts the repository's files on the machine.
- `git restore` and a file's name brings a supplied file back.
- `./mvnw clean` removes `target/`, where Maven puts what it builds.

**Done when:** `python3 check.py` prints a line that starts `Done:`.

It looks for these:

- Your own work is still released.
- With a failing test in the work, the run fails, and no release is made.
- With a key in a file, the run fails, and no release is made.
- `gates.md` is filled in, down to the secret scan.

### Step 1. Run the pipeline as it is

Why: first see it pass, so that you know what a good run looks like.

In the terminal, in the exercise folder:

```sh
source ../../../week-02/connect.sh
createdb casedesk_test
cp local.properties.example local.properties
./pipeline
```

If `createdb` says `already exists`, that is fine. You should see `The run PASSED.` at the end, and a line with `RELEASED:` above it. The release is a jar in the folder `release/`.

### Step 2. Let a failing test stop the release

Why: this is the fault that let a bad build out.

1. In `src/test/java/casedesk/closing/ClosingRuleTests.java`, change `"5.01, false"` to `"5.01, true"`, and save. Now one test fails, on purpose.
2. In the terminal, run `./pipeline`. You should see `tests` with the word `failed`, and `release` with `passed`. The jar is made in spite of the test.
3. In `release.yml`, make `release` wait for `tests`.
4. Run `./pipeline` again.

You should see `release  skipped  it needs tests, and tests failed`. Read RESULT, and not the folder: the jar of the earlier runs is still in `release/`.

### Step 3. Give the secret scan a job

Why: a check that nobody runs stops nothing.

Put the test back first, so that only one thing is new. In the terminal:

```sh
git restore src/test/java/casedesk/closing/ClosingRuleTests.java
```

File: `.github/workflows/release.yml`.

1. Write a job of your own between `tests` and `release`. Name it `secrets`. It checks out the files and runs `./ci/scan-secrets.sh`. It needs no Java and no database.
2. Make `release` wait for this job too.
3. Run `./pipeline --list`, and then `./pipeline`.

You should see `release: needs tests, secrets`, and then three jobs that passed.

Now plant a key. The command makes one up, and it opens nothing. Never use a real key:

```sh
python3 -c "import secrets; print('desk.reports.token=ghp_' + secrets.token_hex(18))" > src/main/resources/import-notes.properties
./pipeline
```

You should see that `secrets` failed and `release` was skipped. Write what the scan named in `gates.md`: the file and the line. Don't copy the key itself. Then try a weak password in the same file:

```sh
echo 'password: casedesk2027' > src/main/resources/import-notes.properties
sh ci/scan-secrets.sh
```

Write down what the scan says. Then take the file away. The tests also copied it into `target/`, where the scan does not look:

```sh
rm src/main/resources/import-notes.properties
./mvnw -q clean
```

### Step 4. Try three ways to hide a failure

Why: each of these lines looks harmless in a change, and each one opens the gate again.

Put the failing test back in, as in step 2. File: `.github/workflows/release.yml`. Try the three, one at a time. Each time: change `release.yml`, run `./pipeline`, write down in `gates.md` what RESULT says, and take the change out again.

1. In the job `tests`, write `|| true` after the command: `run: ./ci/test.sh || true`
2. In the job `tests`, write `continue-on-error: true` under `run:`, at the same depth.
3. In the job `release`, write `if: always()` under `needs:`, at the same depth.

You should see the word `release` with `passed` all three times. The other words differ, and so does the last line. Write them down.

If your trainer says so, share the work: three neighbors try one each, and tell the others what they saw. Everybody fills in all three parts.

At the end, put the test back with `git restore`, as in step 3. In `release.yml`, none of the three lines may stay.

### Step 5. Check it

Why: the check plants its own failing test and its own key, on copies of your work.

In the terminal:

```sh
python3 check.py
```

It takes about half a minute. You should see a line that starts `Done:`. After `Not yet:`, each line says what is missing.

### If you are stuck

- **`NOT RUN:`**: the pipeline file can't be read. The message names the job and what is wrong. Most often a line starts at the wrong depth. Compare it with the same line in another job.
- **`tests` fails and you have changed no test**: read the lines above RESULT. `Connection refused` or `does not exist` means the database: run the first two lines of step 1 again, in this terminal. If your trainer gave you another server, its name must stand in `local.properties` too.
- **`connect.sh` was run in another terminal**: a new terminal does not know it. Run it again there.
- **`secrets` fails and you have planted nothing**: the scan names the file. Is `import-notes.properties` still there?
- **`gitleaks is not installed on this machine`**: tell your trainer. Write the job in any case, and look at a neighbor's screen for the results.
- **`with a key in a file, a release is made`**: `release` does not wait for `secrets`. Look at `needs:`.
- **`with a failing test in the work, a release is made`**: one of the three lines of step 4 is still in the file, or `needs:` does not name `tests`.
- **You pressed the Run button (▶)**: it runs the file from another folder. Use the terminal.
- **You want to start again.** In the exercise folder, run `python3 ../../../reset.py week-06/day-02/exercise-02-a-pipeline-that-stops`. It removes your changes.

### Finished early? Go further. Nothing here is checked

1. Make the dependency scan a job of its own that calls `./ci/scan-dependencies.sh`. Should `release` wait for it? What happens on the day a weakness is found in a library that you have used for a year? Without `osv-scanner` on your workstation the job fails: write it, read it with `./pipeline --list`, and take it out before the check.
2. Write a fourth way to hide a failing test, one that leaves `release.yml` as it is. Who in your team would see it?
3. **If you have a repository on GitHub:** put a copy of this folder's files into it, push to `main`, and open the tab **Actions**. What does GitHub show that `./pipeline` does not? No real key, and no planted one, goes into a push.

### Afterwards, together

1. Read `dependency-scan.txt` together, and fill in the last part of `gates.md`: which library, and which version mends it? The file is from a colleague's branch that adds one library. You should see one row in the table, with a score of 9.8. Look also at the number of packages: a scan that found none looked at nothing.
2. With `if: always()`, the run was red and the jar was there. Who in your team would look at the color, and who at the folder?
3. The scan found a made-up key and passed a real-looking password. What does a person still have to do?
4. Which of the three lines would you find most quickly when you review a change? Which one last?
