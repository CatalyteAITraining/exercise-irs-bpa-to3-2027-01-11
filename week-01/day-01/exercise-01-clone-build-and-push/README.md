# Exercise 1: Clone, change, save and push

**Goal:** After this exercise, you can clone a project, save a change to it with Git, push that change, and read what `git status` and the build tell you. Checked by: the check in step 6, and the three questions under "Afterwards, together".

**Scenario:** You join a small project about an invented tax return. Its file `notes.txt` asks for your name and one thing you want to build. You fill it in, save it with Git, send it back, and then build the project to see that it still passes its test. You change no Java code. The course made up every name and number.

**Where you work:** the folder `week-01/day-01/exercise-01-clone-build-and-push` in the course folder. Step 1 opens your clone, `practice`, in a second VS Code window. Steps 2 to 6 all happen there. AI tools: none.

**Start from:** the supplied folder. To start again later, see "If you are stuck".

**What you have:**

- `start.py`: makes the repository you clone, `practice.git`. It stands in for your own practice repository on GitHub.
- `Check.java`: the check. You do not need `history` now.

**What you need to know first** (all from today's slides). Each line ends with the nearest mainframe idea, and what differs:

- A terminal is always in one folder. `pwd` prints which one, and `cd` moves you to another. *From the mainframe:* like the data set level you type in ISPF option 3.4, it sets which files you see; unlike data sets, folders sit inside other folders.
- `git status` tells you what Git sees. Run it before and after each Git command. *From the mainframe:* if your shop uses a library manager such as Endevor or ChangeMan, it is like listing the members you have changed and not yet signed back in; here it covers every file of the project at once.
- `git add` chooses a change, and `git commit` saves it as a version on your machine. `git push` sends your commits to the repository you cloned from. *From the mainframe:* a commit is like signing a member back in with a comment, so it gets a level you can go back to, and a push is like promoting it to the shared stage; unlike a member's level, a commit records the whole project, and your clone keeps all its history on your machine.
- `./mvnw test` compiles the project and runs its tests in one command. *From the mainframe:* like submitting a compile job with a test step and reading its return code; `BUILD SUCCESS` plays the part of return code 0, and you read the result in the terminal, not in the job's output.

**Done when:** `java ../Check.java`, run in the folder `practice`, prints a line that starts `Done:`.

**Errors are part of it.** You will probably make a few on the way. That is expected. Read the first line of each error before you ask: reading errors is the skill this exercise practises.

Copy each command below and paste it into the terminal, one line at a time. Press Enter after each.

### Step 1. Make the practice repository and clone it

**Why:** You work in a copy of the project, with its history. That copy is called a clone.

Your trainer says before you start which repository the class uses. If it is one on GitHub, go to "If your practice repository is on GitHub" now.

Open the course folder, `irs-bpa-to3-2027-01-11-exercises`, in VS Code. Select **Terminal** > **New Terminal**. Run `pwd` first:

```sh
pwd
```

It must end in `irs-bpa-to3-2027-01-11-exercises`. If not, read "If you are stuck". Then run these:

```sh
cd week-01/day-01/exercise-01-clone-build-and-push
python3 start.py
git clone practice.git
```

`cd` prints nothing when it works. Then you should see `The practice repository is ready: practice.git, main at f093120.`, `Cloning into 'practice'...` and `done.`

Now open your clone. This window only keeps these instructions open.

1. Select **File** > **New Window**.
2. In the new window, select **File** > **Open Folder...** and choose the folder `practice` inside `exercise-01-clone-build-and-push`. Not the `practice` folder one level up, beside the exercise folder: that one is for the slides. If it asks whether you trust the authors, select **Yes**.
3. In the new window, select **Terminal** > **New Terminal**. It starts in `practice`.

You should see `notes.txt`, `pom.xml` and `src` in the list on the left.

### Step 2. Add your lines to notes.txt

**Why:** A change to save. It is text, so nothing in it can break the build.

Terminal, in `practice`:

```sh
git status
```

You should see `On branch main`, `Your branch is up to date with 'origin/main'.` and `nothing to commit, working tree clean`. You have changed nothing yet.

Open `notes.txt` from the list on the left. Write your name after `My name:`, and one thing you want to build after `One thing I want to build:`. Save the file with Ctrl+S.

You should see:

```text
My notes for week 1

My name: <your name>
One thing I want to build: <your goal>
```

Change only `notes.txt`.

### Step 3. Save your change in a commit

**Why:** A commit saves this version of the whole project with a message, so you can always come back to it. Like a save point in a game.

Terminal, in `practice`. `git add` prints nothing when it works:

```sh
git status
git add notes.txt
git status
git commit -m "Add my name and goal to the notes"
git status
```

You should see, in order:

1. `modified:   notes.txt` in red, under `Changes not staged for commit`. Git sees the change, and it is not chosen yet.
2. `modified:   notes.txt` in green, under `Changes to be committed`. `git add` chose it.
3. The commit ends with `1 file changed, 2 insertions(+), 2 deletions(-)`.
4. `Your branch is ahead of 'origin/main' by 1 commit.` The commit is saved on this machine only.

### Step 4. Push the commit

**Why:** Until you push, the commit is only in your clone, and nobody else can get it.

Terminal, in `practice`:

```sh
git push
git status
```

You should see a line that ends `main -> main`. Then `git status` says `Your branch is up to date with 'origin/main'.` and `nothing to commit, working tree clean`.

### Step 5. Build and test the project

**Why:** The build tells you the project still compiles and passes its test. Your colleagues run the same command.

Terminal, in `practice`. Change no code:

```sh
./mvnw test
```

The first run downloads Maven, which can take a minute or more. Skip every line until `T E S T S`. Then find the line that starts `Tests run:`, and only then the last lines.

You should see two lines that hold `Tests run: 1`. The first is for one test class and says more. The second is the total:

```text
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Run `git status` once more. It still says `nothing to commit, working tree clean`: the build's output is in the folder `target`, which the project tells Git to leave alone.

### Step 6. Run the check

**Why:** The check looks at what you pushed, and builds a fresh copy of it, as a colleague would.

Terminal, in `practice`:

```sh
java ../Check.java
```

Type it in the terminal. Do not use a **Run** button (▶) or the **Run | Debug** links in the editor: they run the check from another folder, where it cannot see your work and prints `Not yet:`.

`..` means the folder above this one. You should see, after some seconds, a line that starts `Done:`. If you see `Not yet:`, each line below it says what is left and which step fixes it. `Almost:` means that the check could not see your push: do what the line below it says.

<details><summary>What the check looks at</summary>

It changes nothing, and looks at what you pushed:

- `main` holds a commit of yours on top of the supplied one. Your last commit is pushed, and `git status` lists no change to a file that Git tracks. A new file that is in no commit gets a note, and does not count against you.
- `notes.txt` in your commit holds lines of yours. A line left empty after `My name:` or `One thing I want to build:` gets a note.
- Your commits change no file but `notes.txt`.
- A fresh copy of your commit builds and passes its test with `./mvnw test`, and `ShowReturn` still prints its line.
- No compiled file is in the commit: no `.class` file and no `target` folder.

</details>

### If you are stuck

- **`cd: practice: No such file or directory`.** You have not made your clone yet. Do step 1 from `python3 start.py`.
- **`No such file or directory`, `file not found`, or `Could not find or load main class ...Check.java`.** Look at two things, in this order:
  1. The folder. Run `pwd`.
     - In step 1, before `cd`, it must end in `irs-bpa-to3-2027-01-11-exercises`. If not, open the course folder with **File** > **Open Folder...**, open a new terminal, and start step 1 again.
     - In steps 2 to 6, it must end in `exercise-01-clone-build-and-push/practice`. If it ends in `day-01/practice`, you are in the slides' practice folder: open the clone inside the exercise folder as step 1 says. Otherwise, go to the window that has the clone open, and open a new terminal there.
  2. The spelling. Compare your line with the one here, letter by letter.
- **`destination path 'practice' already exists`.** You have your clone already. Go on with step 1's new window.
- **`nothing to commit` or `no changes added to commit`.** Git does not see your change yet. Save `notes.txt` with Ctrl+S, then run `git status`. You should see `modified:   notes.txt`. Then `git add notes.txt` and commit again.
- **`git status` lists a file other than `notes.txt`.** You changed it by mistake. Put it back with `git restore <file>`, using the name `git status` shows, and do not type `<` or `>`.
- **Git asks who you are: `Please tell me who you are`.** Run the two lines it shows, with your own name and email in the quotation marks, then the commit again.
- **The terminal shows only `>` and waits.** A quotation mark is missing. Press Ctrl+C, and paste the command again.
- **An editor opens in the terminal after `git commit`.** The `-m "..."` part or a quotation mark was missing. Press Escape, type `:q` and press Enter. Then run the commit again with `-m`.
- **`command not found`.** Compare your line with the one here, letter by letter. If they are the same, tell your trainer.
- **`Permission denied` from `./mvnw`.** Run `chmod +x mvnw`, then the command again. If it fails again, tell your trainer.
- **`BUILD FAILURE`.** You may have changed a Java file. Run `git status`, and put back each file it lists other than `notes.txt` with `git restore <file>`. If `git status` shows only `notes.txt`, or nothing, and the build still fails, tell your trainer: Maven may not have reached its download site.
- **You want to start again.** Close the window that has `practice` open. In a new terminal in the first window, run the command below. It removes your clone, `practice`, and also `practice.git`, the stand-in for GitHub, with all that you pushed to it. First copy what you want to keep to a folder outside the exercise folder. The command also runs `start.py` for you. Then do step 1 again, without `python3 start.py`.

  ```sh
  python3 reset.py week-01/day-01/exercise-01-clone-build-and-push
  ```

### If your practice repository is on GitHub

Your trainer gives you the address of an empty repository, and shows you how to sign in. Run `pwd` as step 1 says. In place of step 1's other commands, run these. Put your address in place of `<address>`, and do not type `<` or `>`:

```sh
cd week-01/day-01/exercise-01-clone-build-and-push
python3 start.py <address>
git clone <address> practice
```

The `ready` line shows your address in place of `practice.git`. Git may ask who you are here and again at `git push`. Nothing shows while you type or paste a password or a token. Then open your clone as step 1 says.

To start again, you need a new empty repository. Run the reset under "If you are stuck", then the lines above with the new address.

### Stretch goals, if you finish early

None of these is checked, and `Done:` does not need them. Do them in `practice`, in any order. They go a little further than the slides, or ask you to find something out and explain it. Write your answers in `notes.txt` if you like, and commit and push them: the check still passes, as long as `notes.txt` is the only file you change.

1. **See the history.** Run `git log --oneline`. You should see two lines: your commit and the supplied one. Which is newer, and how can you tell? Each line starts with a short id. Find out what that id is, and why two people's commits never get the same one.
2. **See a change before you save it.** Add one more line to `notes.txt` and save it. Run `git diff`, then `git add notes.txt`, then `git diff` again, then `git diff --staged`. What do the lines that start with `+` and `-` mean? Why does the plain `git diff` show nothing the second time? Commit and push the change.
3. **Find out what Git ignores.** Open the file `.gitignore` in `practice`. After `./mvnw test`, the folder `target` exists, yet `git status` never lists it. Which line in `.gitignore` is the reason? Why would a team not want compiled files in its commits? Then find out what `git add .` does, and say when it could add a file you did not mean to.
4. **Read the test report.** After `./mvnw test`, open `target/surefire-reports` in the list on the left, and open the `.txt` file. What does it record that the terminal also showed? Find out what the `.xml` file beside it is for. Hint: the check reads it.
5. **Ask why the project carries its own Maven.** The project runs `./mvnw`, not `mvn`. Open `.mvn/wrapper/maven-wrapper.properties`, and find which Maven version its `distributionUrl` line names. Why might a team want every colleague's build to use exactly that version?

### Afterwards, together

1. After your commit and before your push, which command told you the commit was only in your clone, `practice`, and not yet in the repository you cloned from? What did it say?
2. In the build's last lines, how many tests ran, and how do you know they passed?
3. Suppose your practice repository is on GitHub and your workstation is lost. What do you still have if it happens after the commit but before the push, and what if it happens after the push?
