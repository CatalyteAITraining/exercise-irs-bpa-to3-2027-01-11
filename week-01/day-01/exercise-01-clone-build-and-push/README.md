# Exercise 1: Clone, build and push

**Goal:** After this exercise, you can build and test a Java project from a fresh clone, and push your commit of a one-line fix. Checked by: the check in step 7, and the three questions under "Afterwards, together".

**Scenario:** A small Java project about an invented tax return does not build. One line holds text where a whole number belongs. You find the line, fix it, and send the result back. The course made up every name and number.

**Where you work:** the folder `week-01/day-01/exercise-01-clone-build-and-push` in the course folder. Step 1 opens your clone, `practice`, in a second VS Code window. Steps 2 to 7 all happen there. AI tools: none.

**Start from:** the supplied folder. To start again later, see "If you are stuck".

**What you have:**

- `start.py`: makes the repository you clone, `practice.git`. It stands in for your own practice repository on GitHub.
- `Check.java`: the check. You do not need `given` or `history` now.

**What you need to know first:**

- A terminal is always in one folder. `pwd` prints which one, and `cd` moves you to another.
- A commit saves a snapshot on your machine. A push sends it to the repository you cloned from.

**Done when:** `java ../Check.java`, run in the folder `practice`, prints a line that starts `Done:`.

**Errors are part of it.** The project starts with one error on purpose, and you will probably make a few of your own on the way. That is expected. Read the first line of each error before you ask: reading errors is the skill this exercise practises.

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

`cd` prints nothing when it works. Then you should see `The practice repository is ready: practice.git, main at d515ebf.`, `Cloning into 'practice'...` and `done.`

Now open your clone. This window only keeps these instructions open.

1. Select **File** > **New Window**.
2. In the new window, select **File** > **Open Folder...** and choose the folder `practice`, inside the exercise folder. If it asks whether you trust the authors, select **Yes**.
3. In the new window, select **Terminal** > **New Terminal**. It starts in `practice`.

You should see `pom.xml` and `src` in the list on the left.

### Step 2. Compile and run the program

**Why:** You see the two steps apart: the compiler writes a class file, and then the JVM runs it.

Terminal, in `practice`. `javac` prints nothing when it works:

```sh
javac src/main/java/ShowReturn.java
ls src/main/java
java -cp src/main/java ShowReturn
```

`-cp` tells `java` which folder holds the class.

You should see the new file `ShowReturn.class` in the list. Then the program prints its line:

```text
Return SYN-0042: tax 6584.25, payments 5350.00
```

The project still has an error, and this step printed none.

### Step 3. Find the marked line and fix it

**Why:** The editor reads the whole project, so it finds an error in a file you have not compiled.

1. Select **View** > **Problems** to open the **PROBLEMS** panel. VS Code may need a minute to read the project.
2. Select the error under `PenaltyRule.java`. Its words may differ from the reading's: look for `String` and `int`. It takes you to this line:

   ```java
       static int daysPerPeriod = "30";
   ```

3. `"30"` in quotation marks is text. Change it to the whole number 30. Keep the word `int`.
4. Save the file with Ctrl+S.

<details><summary>Stuck? The fixed line</summary>

```java
    static int daysPerPeriod = 30;
```

</details>

You should see the error go away. If VS Code marks nothing, or many lines, open the file from the list on the left, under `src/main/java`. Fix the line there. Step 4's answer is the one that counts.

### Step 3b. Choose how to check your fix

**Why:** At work you choose which check proves a change. Here you make that choice and say why.

You could check the fix by running step 2's `javac` again on `ShowReturn.java`, or with `./mvnw test`. Pick one, and write one sentence on why. You put that sentence in your commit message in step 5. Step 4 runs `./mvnw test` either way, so either choice is fine. The reason is what counts.

You should see: one sentence written down, such as `Checked with ./mvnw test, because it compiles every class and runs the test.`

### Step 4. Build and test the project

**Why:** One command compiles every class and runs the test. Your colleagues can run the same one.

Terminal, in `practice`:

```sh
./mvnw test
```

The first run downloads Maven, which can take a minute or more. Skip every line until `T E S T S`. If `BUILD FAILURE` comes first, go to that line in "If you are stuck".

You should see two lines that hold `Tests run: 1`. The first is for one test class and says more. The second is the total:

```text
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Step 5. Commit the fixed file

**Why:** A commit saves this working state with a message, so you can always come back to it.

Terminal, in `practice`. `git add` prints nothing when it works:

```sh
git status
git add src/main/java/PenaltyRule.java
git commit -m "Hold the penalty period as a number" -m "<your sentence from step 3b>"
```

Put your own sentence from step 3b in place of `<your sentence from step 3b>`, inside the quotation marks, and do not type `<` or `>`. A second `-m` adds a second paragraph to the commit message.

You should see one changed file: `modified:   src/main/java/PenaltyRule.java`. `no changes added to commit` is normal before `git add`. The project's `.gitignore` keeps the class files out of the list. The commit ends with:

```text
 1 file changed, 1 insertion(+), 1 deletion(-)
```

### Step 6. Push the commit

**Why:** Until you push, the commit is only in your clone, and nobody else can get it.

Terminal, in `practice`:

```sh
git push
git status
```

You should see a line that ends `main -> main`. Then `git status` says `Your branch is up to date with 'origin/main'.` and `nothing to commit, working tree clean`.

### Step 7. Run the check

**Why:** The check builds a fresh copy of what you pushed, as a colleague would.

Terminal, in `practice`:

```sh
java ../Check.java
```

`..` means the folder above this one. You should see, after some seconds, a line that starts `Done:`. If you see `Not yet:`, each line below it says what is left and which step fixes it. `Almost:` means that the check could not see your push: do what the line below it says.

<details><summary>What the check looks at</summary>

It changes nothing, and looks at what you pushed:

- `main` holds a commit of yours on top of the supplied one. Your last commit is pushed, and `git status` lists no change to a file that Git tracks. A new file that is in no commit gets a note, and does not count against you.
- `daysPerPeriod` in `PenaltyRule` is an `int` and holds 30.
- The supplied test is as it was, and a fresh copy of your commit builds and passes its tests with `./mvnw`.
- `ShowReturn` still prints its line.
- No compiled file is in the commit: no `.class` file and no `target` folder.

</details>

### If you are stuck

- **`No such file or directory`, `file not found`, or `Could not find or load main class`.** Look at three things, in this order:
  1. The folder. Run `pwd`.
     - In step 1, before `cd`, it must end in `irs-bpa-to3-2027-01-11-exercises`. If not, open the course folder with **File** > **Open Folder...**, open a new terminal, and start step 1 again.
     - In steps 2 to 7, it must end in `/practice`. If not, go to the window that has `practice` open, and open a new terminal there.
  2. The spelling. Compare your line with the one here, letter by letter.
  3. The compile. If `java` cannot find `ShowReturn`, run step 2's `javac` line again. It must print nothing.
- **`destination path 'practice' already exists`.** You have your clone already. Go on with step 1's new window.
- **The terminal shows only `>` and waits.** A quotation mark is missing. Press Ctrl+C, and paste the command again.
- **`Could not find or load main class`, and the folder is right.** Java names are case-sensitive: `ShowReturn`, not `showreturn`. Compare the capital letters too.
- **`command not found`.** Compare your line with the one here, letter by letter. If they are the same, tell your trainer.
- **`Permission denied` from `./mvnw`.** Run `chmod +x mvnw`, then the command again. If it fails again, tell your trainer.
- **`BUILD FAILURE`.** Run `./mvnw clean test`. Read the first line that names a `.java` file. For the error of step 3 it ends in `PenaltyRule.java:[3,32] incompatible types: java.lang.String cannot be converted to int`. That means line 3, character 32. If no line names a `.java` file, tell your trainer: Maven may not have reached its download site.
- **You want to start again.** Close the window that has `practice` open. In a new terminal in the first window, run the command below. It removes your clone, `practice`, and also `practice.git`, the stand-in for GitHub, with all that you pushed to it. First copy what you want to keep to a folder outside the exercise folder. The command also runs `start.py` for you. Then do step 1 again, without `python3 start.py`.

  ```sh
  python3 reset.py exercise-01-clone-build-and-push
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

### Finished early?

`Done:` does not need these steps. Work in `practice`. They preview two ideas the week teaches properly: packages on Tuesday and libraries (dependencies) on Thursday. Each new word is explained where it first appears.

1. Declare a library for tests. A library is finished code that others wrote, and a **dependency** is a library your project declares in `pom.xml`, the file that describes the project, so that Maven downloads it. With the Hamcrest library, a test reads like a sentence: `assertThat(PenaltyRule.daysPerPeriod, is(30));`.
   1. `cp` copies a file. Copy in a test that holds that line, and build:

      ```sh
      cp ../given/PeriodReadsWellTest.java src/test/java/
      ./mvnw test
      ```

      You should see `BUILD FAILURE` and `package org.hamcrest does not exist`.
   2. In `pom.xml`, copy JUnit's `<dependency>` block, and paste it after JUnit's closing `</dependency>`. A dependency is named by three coordinates: its **group** (who publishes it), its **artifact** (its name) and its **version**. Its **scope** says when it is needed: `test` means only for the tests. In the copy, the group is `org.hamcrest`, the artifact `hamcrest`, the version `3.0` and the scope `test`.
   3. Run `./mvnw test`. You should see `Tests run: 2`.
   4. Run `./mvnw dependency:tree`, which lists every library the project uses. You should see `org.hamcrest:hamcrest:jar:3.0:test`.
   5. Commit and push:

      ```sh
      git add pom.xml src
      git commit -m "Add hamcrest for tests"
      git push
      ```

2. Move `PenaltyRule` into the package `gov.example.penalty`, with its tests. A **package** is a named group of classes, and its name matches the folders it sits in: `gov.example.penalty` lives in `gov/example/penalty`. `ShowReturn` stays behind: it is no part of the rule.
   1. Make the folders and move the files. `mkdir -p` makes a folder and those above it, `git mv` moves a file and tells Git, and `*.java` means every Java file there:

      ```sh
      mkdir -p src/main/java/gov/example/penalty src/test/java/gov/example/penalty
      git mv src/main/java/PenaltyRule.java src/main/java/gov/example/penalty/
      git mv src/test/java/*.java src/test/java/gov/example/penalty/
      ```

   2. Write `package gov.example.penalty;` as the first line of each moved file, and save it. There are three files, or two if you skipped the first stretch.
   3. Run `./mvnw clean package`. You should see `BUILD SUCCESS`.
   4. Run `ls target`. You should see `practice-1.0.jar`. A jar is one file that holds the project's compiled classes; `package` is the build step that makes it.
   5. Commit and push:

      ```sh
      git add src
      git commit -m "Move the penalty rule into its package"
      git push
      ```

Then run the check again. It prints a line for each.

### Afterwards, together

1. In step 2, `javac` said nothing about the error in `PenaltyRule`. Why not, and which two tools do report it?
2. Suppose `PenaltyRule` also held the rule's rate, and someone typed the wrong number for it. What would `./mvnw test` say, and why?
3. Suppose your practice repository is on GitHub and your workstation is lost. What do you still have if it happens after the commit but before the push, and what if it happens after the push?
