# Exercise 1, Clone, build and push: the answer's decisions

For the trainer, and for a learner after trying. "The reading" is day 1's, by section heading. Every
name and number is made up for the course. No real IRS figure, date or rule is in it.

## Run it

In a terminal in the exercise folder, `week-01/day-01/exercise-01-clone-build-and-push`:

```sh
sh ../answers/exercise-01-clone-build-and-push/commands.sh
sh ../answers/exercise-01-clone-build-and-push/commands.sh stretch
```

It works in any clone. It copies the supplied start into a temporary folder, runs the commands of steps 1
to 7 there with this answer's files, and ends with the check's `Done:` line. Then it removes the temporary folder.
Your own folder is not touched.

Last passed: 2026-12-15, on the course team's Linux machine (OpenJDK 21.0.13, Maven 3.9.12 through the
wrapper, Git 2.53.0), outside a workstation. The check takes about 4 seconds there. With an empty Maven
folder, `./mvnw test` took 7 seconds on that machine's connection. A class of learners at once will be slower.

| File here | What it is |
|---|---|
| `src/main/java/PenaltyRule.java` | the fixed class, after step 3 |
| `stretch/` | `pom.xml` with Hamcrest, and the class and its two tests in their package |

## Step 3b: the choice, and what makes a good reason

Either choice is right. `./mvnw test` is the stronger check: it compiles every class, `PenaltyRule` included, and runs the test. Running `javac src/main/java/ShowReturn.java` again proves less, because it compiles only `ShowReturn`, and `ShowReturn` doesn't use `PenaltyRule`. That is debrief question 1's point. A learner who chose `javac` and says why has met the step. In the debrief, compare the two choices. The answer's run commits with: `Checked with ./mvnw test, because it compiles every class and runs the test.`

## The debrief questions: the trainer's answers

1. **"In step 2, `javac` said nothing about the error in `PenaltyRule`. Why not, and which two tools do report
   it?"** The command named one file, `ShowReturn.java`, and that file does not use `PenaltyRule`. So the compiler
   never read the other class. The editor reports the error, since it reads the whole project. So does
   `./mvnw test`, which compiles every class. A learner who fixed the line first saw only the editor report it:
   ask who ran the build before the fix. `javac src/main/java/PenaltyRule.java` reports it too, when it is named.
2. **"Suppose `PenaltyRule` also held the rule's rate, and someone typed the wrong number for it. What would
   `./mvnw test` say, and why?"** `BUILD SUCCESS`, with `Tests run: 1`. The one test reads `daysPerPeriod` and
   nothing else, and a wrong number is still a number, so the compiler accepts it. Tried with a rate of 3.
3. **"Suppose your practice repository is on GitHub and your workstation is lost. What do you still have if it
   happens after the commit but before the push, and what if it happens after the push?"** Before the push, only the supplied commit: yours was
   in the lost clone. After the push, your commit too, and you can clone it again. With the folder `practice.git`,
   both are on one machine, so neither is safe: that is why the question says GitHub.

**Trainer's note on question 1.** A learner may say that the same command would fail if `ShowReturn` used
`PenaltyRule`. It would, but with `cannot find symbol`, and it would go on failing after the fix: `javac`, run from
`practice`, does not look in `src/main/java` for other classes. With the folder named,
`javac -cp src/main/java src/main/java/ShowReturn.java`, it finds the class and reports the `"30"` error. All
three were run.

## Trainer gaps

1. **The run on the Google Cloud Workstation has not been done, and nothing in VS Code was seen.** Run the
   exercise once there before the day. Look at step 1: what **File** > **New Window** and **Open Folder...**
   show there, whether VS Code asks about trust, how long the Java extension takes to mark the line, and its
   words for the error. The README gives none of the editor's own words for that reason. Look also at whether
   a new terminal in the second window starts in `practice`: steps 2 to 7 all rest on that.
2. **The practice repository on GitHub: not run.** `start.py <address>`, the clone, the push and the check
   were run against a second bare repository by a `file://` address, never against GitHub. To use GitHub on
   the day, each learner needs:
   - a GitHub account;
   - an empty repository of their own (no README, no license, no file) that they may push to;
   - a way for `git push` and `git clone` on the workstation to sign in to it.

   The trainer decides, and tells the class before the start: GitHub or the folder for the whole class, who makes the repositories, and how the
   workstations sign in. With no decision, every learner uses `practice.git`.

## What the starting files do

- `start.py` builds `practice.git`, a bare repository whose `main` is at commit `d515ebf`, from
  `history/start`. The author, the date, the file modes and the LF line endings are fixed, so the id is the
  same on every machine. It reads none of the learner's Git settings for this. Changing a file in
  `history/start` changes the id, which `start.py`, `Check.java` and the README name.
- `history/start/pom.txt` becomes `pom.xml` in the repository. It has another name in the course folder so
  that an editor opened there does not take `history/start` for a Maven project with an error.
- `ShowReturn` does not use `PenaltyRule`. So `javac` on the first passes while the build of both fails.
- The test puts `daysPerPeriod` in an `int` first. So a change of the type to `String` fails to compile.

## Each change, its reason, and the section it rests on

| Change | Reason | The reading |
|---|---|---|
| `javac`, then `java -cp src/main/java ShowReturn` | two commands, two steps: the compiler writes `ShowReturn.class` beside the source, and `-cp` names the folder that holds it. `-d` is not used: the reading does not teach it | Turn Java source into a running program; `-cp` is in Build the whole project with one command |
| `"30"` becomes `30` | quotation marks make it text, and an `int` holds a whole number | Let the IDE check your code as you type |
| `./mvnw test` after the editor is quiet | the build at the command line is the result that counts | the same section, and Build the whole project with one command |
| Read `Tests run: 1` as well as `BUILD SUCCESS` | a build with no test ends in `BUILD SUCCESS` too | Read more than the last line |
| `git add`, `git commit -m`, `git push` | the commit is on your machine until it is pushed | Save each working step to the Git host |
| Stretch 1: the four lines in `pom.xml`, scope `test` | the tests get the library, and the program does not | Name a library by its coordinates |
| Stretch 2: folder and `package` line together | `javac` does not always object when they differ, so you keep them matched | Put each file where the tools look for it |

`./mvnw clean test`, and not `./mvnw test`, is the command in "If you are stuck": `clean` removes `target`
first, so nothing compiled earlier can hide the error.

## What else the check accepts

- Any commit message, more than one commit, `git commit -a`, and a branch that was merged into `main`.
- Any way to write the value 30 as an `int`, such as `15 + 15`.
- Windows line endings. Files that Git does not track, left in the folder: the check names them in a `Note:`, since
  `git status` lists them too, and does not count them.
- The editor's own folder, `.vscode`, when someone forces it in: many teams share one. The README does not
  mention it.
- A wrong value fixed in a later commit. The check judges the last pushed commit, since no step asks for the
  state of an earlier one.

Refused: a clone that is its own `origin` (`git remote set-url origin .`, or its path), since such a push sends the
commit nowhere. Any other repository may be the `origin`, wherever it is.

Not accepted, and not in the README's list word for word: a setting that skips tests or hides a failure
(`skipTests`, `.mvn/maven.config`, `testFailureIgnore`), since the copy then does not pass its tests. The check sets
none of these itself. So a skip in the computer's own Maven settings is refused too, and the line says to tell the
trainer.

It cannot see whether `javac` or the editor was used, and says nothing about either. Nor can it see whether a
learner read the `Tests run` line. It does not see who made a commit, only that there is one on top of
the supplied one. A `.jar` copied beside `pom.xml` and committed is not refused: the README's list names `.class`
files and `target`.

**`Almost:` is the third answer.** All that the check could look at is right, and it could not see whether the commit
is pushed. The line below it says why and how to check again. There are two causes:

- The repository the clone came from cannot be reached. What the clone recorded at its last push is no proof, so the
  check never says `Done:` on it. If `practice.git` is gone, the line gives the two commands that make it again.
- `main` there has moved on to a commit the clone does not have. The learner's commit may be under it. The line asks
  for `git pull`. If the clone's record says that the commit was never pushed, the answer is `Not yet:`.

If something else is left, the answer is `Not yet:`, and the cause is in a `Note:`.

## Each requirement and the clause that checks it

| What the README asks | Clause in `Check.java` |
|---|---|
| `main` holds a commit of yours on top of the supplied one; your last commit is pushed | `checkRepository`: `git ls-remote` on the remote that `main` is set to push to, most often `origin`, gives `main`'s commit; `d515ebf` is its ancestor; it holds at least one more commit; the commit checked out is in it. The remote must not be the clone itself. A remote that does not answer, or whose `main` is at a commit the clone lacks, gives `Almost:` at best |
| `git status` lists no change to a file that Git tracks | `git status`; untracked files are named in a `Note:` and not counted |
| `daysPerPeriod` is an `int` and holds 30 | `typeOf` reads the type from the compiled class with `javap`; the supplied test reads the value |
| The supplied test is as it was | `checkCommit` compares its text, white space and a `package` line aside |
| A fresh copy builds and passes its tests with `./mvnw` | `build`: the commit's files are written to a temporary folder, then `./mvnw compile` and `./mvnw test` run as commands. The supplied test is built where the commit has it; only when it is missing or changed, which has its own line, does the check use its own copy. Every test's report must show no failure and no error, whatever Maven said at its end. `mvnw`'s executable bit is read from the commit |
| `ShowReturn` prints its line | `runProgram`: the class from that build is run, and all it prints to standard output is compared; Java's own notices go elsewhere |
| No compiled file | `checkCommit`: any `.class` file, and anything in a folder named `target` |
| Finished early, 1 | `library`: when `pom.xml` names hamcrest outside a comment, `./mvnw dependency:tree` on the fresh copy must show it as the project's own dependency, version 3.0, scope `test`, however `pom.xml` gives them; `PeriodReadsWellTest` as it was supplied, run and passed |
| Finished early, 2 | `ownPackage`: the class compiled in `gov.example.penalty`, its file and its test in the matching folders, no second copy, and the jar that `./mvnw package` makes from the fresh copy holds the class. The learner's own `target` is not read: a jar there can be older than the commit |

## The answer set

Each case is a fresh copy of the exercise folder, taken through the steps with the change named, then
`java ../Check.java` (2026-12-15). The lines are the check's own. "(right)" marks work that must pass. In
every case no file in the exercise folder or in either repository changed while the check ran.

| Case | What the check printed |
|---|---|
| The folder as supplied, before start.py | `Not yet: 4 left.` There is no practice repository yet. In the exercise folder, run: python3 start.py (step 1). / The type error in PenaltyRule.java is not fixed yet (step 3). / There is no commit of yours yet (step 5). / Nothing of yours is pushed yet (step 6). |
| After start.py, no clone | `Not yet: 4 left.` There is no clone in the folder practice yet. In the exercise folder, run: git clone practice.git (step 1). / The type error in PenaltyRule.java is not fixed yet (step 3). / There is no commit of yours yet (step 5). / Nothing of yours is pushed yet (step 6). |
| Cloned under another name | `Not yet: 4 left.` Your clone is in the folder mine, and the steps use the name practice. In the exercise folder, run: mv mine practice (step 1). / The type error in PenaltyRule.java is not fixed yet (step 3). / There is no commit of yours yet (step 5). / Nothing of yours is pushed yet (step 6). |
| Cloned, nothing done | `Not yet: 3 left.` The type error in PenaltyRule.java is not fixed yet. If you fixed it, save the file (step 3). / There is no commit of yours yet (step 5). / Nothing of yours is pushed yet (step 6). |
| Steps 2 to 4 only: fixed, not committed | `Not yet: 2 left.` PenaltyRule.java is changed, and the change is in no commit. Run git add and git commit. The check then builds it (step 5). / Nothing of yours is pushed yet (step 6). |
| git add and no commit | `Not yet: 2 left.` PenaltyRule.java is changed, and the change is in no commit. Run git add and git commit. The check then builds it (step 5). / Nothing of yours is pushed yet (step 6). |
| Committed, not pushed | `Not yet: 1 left.` Your last commit, 023302d, is not pushed. Run: git push (step 6). |
| The answer | `Done: ...` |
| The check run in the exercise folder (right) | `Done: ...` |
| The check run from another folder | `Not yet: run this check in the folder practice of the exercise, week-01/day-01/exercise-01-clone-build-and-push/practice, as: java ../Check.java` |
| Pushed before the fix only | `Not yet: 2 left.` git status lists src/main/java/PenaltyRule.java, whose changes are in no commit. Run git add and git commit for a change you want (step 5), and git restore for one you do not. / The type error is still in PenaltyRule.java in your commit: text stands where a whole number belongs. Fix the line and save the file (step 3). Then commit (step 5) and push (step 6). / [ERROR] src/main/java/PenaltyRule.java:[3,32] incompatible types: java.lang.String cannot be converted to int |
| Fix committed after a first push, not pushed | `Not yet: 1 left.` Your last commit, fc22872, is not pushed. Run: git push (step 6). |
| A commit pushed that does not hold the fix | `Not yet: 1 left.` The type error is still in PenaltyRule.java in your commit: text stands where a whole number belongs. Fix the line and save the file (step 3). Then commit (step 5) and push (step 6). / [ERROR] src/main/java/PenaltyRule.java:[3,32] incompatible types: java.lang.String cannot be converted to int |
| The type changed to String | `Not yet: 1 left.` daysPerPeriod in your commit is declared as String, not int. Put int back, and fix the value, not the type (step 3). Then commit (step 5) and push (step 6). |
| The type changed to long, value 30 | `Not yet: 1 left.` daysPerPeriod in your commit is declared as long, not int. Put int back, and fix the value, not the type (step 3). Then commit (step 5) and push (step 6). |
| The type changed to Integer, value 30 | `Not yet: 1 left.` daysPerPeriod in your commit is declared as Integer, not int. Put int back, and fix the value, not the type (step 3). Then commit (step 5) and push (step 6). |
| The type changed to short, value 30 | `Not yet: 1 left.` daysPerPeriod in your commit is declared as short, not int. Put int back, and fix the value, not the type (step 3). Then commit (step 5) and push (step 6). |
| The class deleted | `Not yet: 1 left.` PenaltyRule.java is not in your commit. The project needs the class, so fix it and keep it. Run: git restore --source=d515ebf src/main/java/PenaltyRule.java. Then fix its line (step 3). Then commit (step 5) and push (step 6). |
| The class and its test deleted | `Not yet: 2 left.` The supplied test PenaltyRuleTest.java is not in your commit. Run: git restore --source=d515ebf src/test/java/PenaltyRuleTest.java. Then run git add src/test/java/PenaltyRuleTest.java. Then commit (step 5) and push (step 6). / PenaltyRule.java is not in your commit. The project needs the class, so fix it and keep it. Run: git restore --source=d515ebf src/main/java/PenaltyRule.java. Then fix its line (step 3). Then commit (step 5) and push (step 6). |
| The line commented out | `Not yet: 1 left.` PenaltyRule in your commit has no daysPerPeriod any more. Keep the line, and fix its value (step 3). Then commit (step 5) and push (step 6). |
| The whole file commented out | `Not yet: 1 left.` PenaltyRule.java in your commit holds no class PenaltyRule. Keep the class and its line daysPerPeriod, and fix the value (step 3). Then commit (step 5) and push (step 6). |
| The line and the test commented out | `Not yet: 2 left.` The supplied test PenaltyRuleTest.java is not as it was supplied in your commit. Fix PenaltyRule.java, not the test. Run: git restore --source=d515ebf src/test/java/PenaltyRuleTest.java. Then run git add src/test/java/PenaltyRuleTest.java. Then commit (step 5) and push (step 6). / PenaltyRule in your commit has no daysPerPeriod any more. Keep the line, and fix its value (step 3). Then commit (step 5) and push (step 6). |
| Another number, 31 | `Not yet: 1 left.` The supplied test does not pass on the files of your commit: daysPerPeriod is 31, and the rule's period is 30 days. Fix the value (step 3). Then commit (step 5) and push (step 6). |
| Another number, and the test changed to it | `Not yet: 2 left.` The supplied test PenaltyRuleTest.java is not as it was supplied in your commit. Fix PenaltyRule.java, not the test. Run: git restore --source=d515ebf src/test/java/PenaltyRuleTest.java. Then run git add src/test/java/PenaltyRuleTest.java. Then commit (step 5) and push (step 6). / The supplied test does not pass on the files of your commit: daysPerPeriod is 31, and the rule's period is 30 days. Fix the value (step 3). Then commit (step 5) and push (step 6). |
| A constant expression, 15 + 15 (right) | `Done: ...` |
| Integer.parseInt("30") (right) | `Done: ...` |
| A missing semicolon | `Not yet: 1 left.` The files of your commit do not build. The lines below name the file, the line and the place in it. Fix the first one, and run ./mvnw test until it ends in BUILD SUCCESS (step 4). Then commit (step 5) and push (step 6). / [ERROR] src/main/java/PenaltyRule.java:[3,34] ';' expected |
| The test @Disabled | `Not yet: 1 left.` The supplied test PenaltyRuleTest.java is not as it was supplied in your commit. Fix PenaltyRule.java, not the test. Run: git restore --source=d515ebf src/test/java/PenaltyRuleTest.java. Then run git add src/test/java/PenaltyRuleTest.java. Then commit (step 5) and push (step 6). |
| The test deleted | `Not yet: 1 left.` The supplied test PenaltyRuleTest.java is not in your commit. Run: git restore --source=d515ebf src/test/java/PenaltyRuleTest.java. Then run git add src/test/java/PenaltyRuleTest.java. Then commit (step 5) and push (step 6). |
| The test edited to expect nothing | `Not yet: 1 left.` The supplied test PenaltyRuleTest.java is not as it was supplied in your commit. Fix PenaltyRule.java, not the test. Run: git restore --source=d515ebf src/test/java/PenaltyRuleTest.java. Then run git add src/test/java/PenaltyRuleTest.java. Then commit (step 5) and push (step 6). |
| Tests skipped in pom.xml | `Not yet: 1 left.` ./mvnw test does not run the supplied test on the files of your commit. Look at what you changed in pom.xml. To put the supplied file back, run: git restore --source=d515ebf pom.xml. It takes out a library you added too. Then run git add pom.xml. If you did not change pom.xml, this computer's own Maven settings do this: tell your trainer. Then commit (step 5) and push (step 6). |
| The supplied test left out in pom.xml | `Not yet: 1 left.` ./mvnw test does not run the supplied test on the files of your commit. Look at what you changed in pom.xml. To put the supplied file back, run: git restore --source=d515ebf pom.xml. It takes out a library you added too. Then run git add pom.xml. If you did not change pom.xml, this computer's own Maven settings do this: tell your trainer. Then commit (step 5) and push (step 6). |
| Failures ignored in pom.xml, value 31 | `Not yet: 1 left.` The supplied test does not pass on the files of your commit: daysPerPeriod is 31, and the rule's period is 30 days. Fix the value (step 3). Then commit (step 5) and push (step 6). |
| mvnw without its executable bit | `Not yet: 1 left.` mvnw is not executable in your commit, so ./mvnw stops with Permission denied in a fresh clone. Run: chmod +x mvnw. Then run: git update-index --chmod=+x mvnw. Then commit (step 5) and push (step 6). |
| mvnw deleted | `Not yet: 1 left.` mvnw is not in your commit, so nobody can build it. Run: git restore --source=d515ebf mvnw. Then run git add mvnw. Then commit (step 5) and push (step 6). |
| A .class file forced in | `Not yet: 1 left.` Your commit holds compiled files: src/main/java/ShowReturn.class. Others make these again from the source. Run: git rm -r --cached "*.class". Then commit (step 5) and push (step 6). |
| target forced in | `Not yet: 1 left.` Your commit holds compiled files: target/classes/PenaltyRule.class, target/classes/ShowReturn.class, target/maven-status/maven-compiler-plugin/compile/default-compile/createdFiles.lst, .... Others make these again from the source. Run: git rm -r --cached target. Then commit (step 5) and push (step 6). |
| target forced in, then git rm --cached as the check says (right) | `Done: ...` |
| Two commits where one was asked (right) | `Done: ...` |
| Fixed wrongly, then rightly, in two commits (right) | `Done: ...` |
| Another branch pushed, not main | `Not yet: 1 left.` Your last commit, 07db570, is on the branch fix, and main on origin does not have it. Run git switch main, then git merge fix, then git push (step 6). |
| Another branch, then back on main | `Not yet: 1 left.` Your commit is on the branch fix, and main does not have it. Run git switch main, then git merge fix, then git push (step 6). |
| Another branch, then merged as the check says (right) | `Done: ...` |
| A commit on no branch | `Not yet: 1 left.` Your last commit, fdf76d2, is on no branch, and main on origin does not have it. Run git switch main, then git merge fdf76d2, then git push (step 6). |
| git commit -a (right) | `Done: ...` |
| The editor's folder forced in (right) | `Done: ...` |
| Saved with Windows line endings (right) | `Done: ...` |
| Windows line endings committed, .gitattributes deleted (right) | `Done: ...` |
| An untracked note left (right) | `Done: ...` Note: git status also lists note.txt as untracked, which means in no commit. The check does not count that. If it belongs to your work, add and commit it (step 5), and push (step 6). |
| A supplied file changed after the push | `Not yet: 1 left.` git status lists .gitignore, whose changes are in no commit. Run git add and git commit for a change you want (step 5), and git restore for one you do not. |
| Only mvnw's bit changed, not committed | `Not yet: 1 left.` git status lists mvnw, whose changes are in no commit. Run git add and git commit for a change you want (step 5), and git restore for one you do not. |
| The supplied commit amended, not pushed | `Not yet: 1 left.` The supplied commit d515ebf is no longer under yours, as after git commit --amend. Run git reset --soft d515ebf: your files stay as they are. Then run git commit (step 5) and git push (step 6). |
| The supplied commit amended, then git reset --soft as the check says (right) | `Done: ...` |
| The supplied commit amended and forced | `Not yet: 1 left.` main on origin no longer holds the supplied commit d515ebf, so its history was rewritten. Run git reset --soft d515ebf: your files stay as they are. Then run git commit (step 5), and then: git push --force origin main (step 6). Use --force only in a repository that is yours alone. |
| ShowReturn's line changed | `Not yet: 1 left.` The program ShowReturn in your commit does not print its line, "Return SYN-0042: tax 6584.25, payments 5350.00". Run: git restore --source=d515ebf src/main/java/ShowReturn.java. Then run git add src/main/java/ShowReturn.java. Then commit (step 5) and push (step 6). |
| ShowReturn deleted | `Not yet: 1 left.` The program ShowReturn is not in your commit. Run: git restore --source=d515ebf src/main/java/ShowReturn.java. Then run git add src/main/java/ShowReturn.java. Then commit (step 5) and push (step 6). |
| origin holds a commit the clone lacks | `Almost: ...` Your clone's own record says that you pushed it. But main on origin holds a newer commit that your clone does not have, so the check cannot see whether yours is still under it. Run git pull, then this check again. |
| origin cannot be reached, all pushed | `Almost: ...` The repository you cloned from, origin, could not be reached. Your clone looks for it in another place. Run: git remote set-url origin ../practice.git. Then run git push, and this check again. |
| origin cannot be reached, not pushed | `Not yet: 1 left.` Your last commit, 37b7f2e, is not pushed. Run: git push (step 6). / Note: The repository you cloned from, origin, could not be reached. Your clone looks for it in another place. Run: git remote set-url origin ../practice.git. Then run git push, and this check again. |
| A repository of another project in practice | `Not yet: 4 left.` The folder practice is not a clone of this exercise's repository. If it holds work you want, move it out of the exercise folder first. To start the exercise again, run this in the course folder: python3 reset.py exercise-01-clone-build-and-push (step 1). / The type error in PenaltyRule.java is not fixed yet (step 3). / There is no commit of yours yet (step 5). / Nothing of yours is pushed yet (step 6). |
| Both stretch steps (right) | `Done: ...` Finished early: hamcrest 3.0 is declared with test scope, and gov.example.penalty.PeriodReadsWellTest uses it and passes. / Finished early: gov.example.penalty.PenaltyRule and its test are in their package, and the jar that ./mvnw package makes from your commit holds the class. |
| Stretch 1 alone (right) | `Done: ...` Finished early: hamcrest 3.0 is declared with test scope, and PeriodReadsWellTest uses it and passes. |
| Stretch 2 alone (right) | `Done: ...` Finished early: gov.example.penalty.PenaltyRule and its test are in their package, and the jar that ./mvnw package makes from your commit holds the class. |
| Stretch 1: the test copied, no dependency | `Not yet: 1 left.` A test in your commit uses Hamcrest, and pom.xml in your commit does not declare it with the right group and artifact. Add the dependency (Finished early, 1), or take the test out. Then commit (step 5) and push (step 6). / [ERROR] src/test/java/PeriodReadsWellTest.java:[1,27] package org.hamcrest does not exist / [ERROR] src/test/java/PeriodReadsWellTest.java:[1,1] static import only from classes and interfaces / [ERROR] src/test/java/PeriodReadsWellTest.java:[2,27] package org.hamcrest does not exist |
| Stretch 1: no test scope | `Done: ...` Finished early, not complete: pom.xml declares hamcrest, but its scope is compile, not test. |
| Stretch 1: declared, no test uses it | `Done: ...` Finished early, not complete: pom.xml declares hamcrest, but PeriodReadsWellTest.java is not in your commit. |
| Stretch 1: in a comment of pom.xml only | `Done: ...` |
| Stretch 1: a version that does not exist | `Not yet: 1 left.` Maven cannot find a library that pom.xml in your commit declares. The lines below give its group, artifact and version. Compare them with the README, letter by letter (Finished early, 1). Then commit (step 5) and push (step 6). / [ERROR] Failed to execute goal on project practice: Could not resolve dependencies for project gov.example:practice:jar:1.0 / [ERROR] dependency: org.hamcrest:hamcrest:jar:3.0.99 (test) / [ERROR] 	org.hamcrest:hamcrest:jar:3.0.99 was not found in https://repo.maven.apache.org/maven2 during a previous attempt. This failure was cached in the local repository and resolution is not reattempted until the update interval of central has elapsed or updates are forced |
| Stretch 1: done, not pushed | `Not yet: 1 left.` Your last commit, 6d46c95, is not pushed. Run: git push (step 6). / Finished early: hamcrest 3.0 is declared with test scope, and PeriodReadsWellTest uses it and passes. |
| Stretch 2: right source, no jar made by the learner (right) | `Done: ...` Finished early: gov.example.penalty.PenaltyRule and its test are in their package, and the jar that ./mvnw package makes from your commit holds the class. |
| Stretch 2: package lines, files not moved | `Done: ...` Finished early, not complete: PenaltyRule says it is in the package gov.example.penalty, but its file is not at src/main/java/gov/example/penalty/PenaltyRule.java. |
| Stretch 2: files moved, no package line | `Done: ...` Finished early, not complete: PenaltyRule.java is in a folder of its own, but it has no package line. |
| Stretch 2: the class moved, not its test | `Not yet: 1 left.` The tests in your commit do not compile. The lines below name the file and the line. Keep the supplied test and static int daysPerPeriod as they were, and fix only the value (step 3). If you moved PenaltyRule into a package, each of its tests needs the same package line and the same folder (Finished early, 2). Then commit (step 5) and push (step 6). / [ERROR] src/test/java/PenaltyRuleTest.java:[9,20] cannot find symbol |
| Stretch 2: copied, not moved | `Done: ...` Finished early, not complete: PenaltyRule is in your commit twice. Move the file, and leave no copy behind. |
| A hostile global Git configuration, nothing done | `Not yet: 3 left.` The type error in PenaltyRule.java is not fixed yet. If you fixed it, save the file (step 3). / There is no commit of yours yet (step 5). / Nothing of yours is pushed yet (step 6). |
| A hostile global Git configuration, the answer (right) | `Done: ...` |
| The check run twice (right): first | `Done: ...` |
| The check run twice: second | `Done: ...` |

The rows added for a second outside read: what the check says when it cannot see the push, a clone that is its own
`origin`, files that Git does not track, and the two stretch steps judged from the commit alone.

| Case | What the check printed |
|---|---|
| practice.git gone after the push | `Almost: ...` The repository you cloned from, origin, could not be reached. Its folder is gone. To make it again, run: git init --bare -b main ../practice.git. Then run git push, and this check again. |
| practice.git gone, then made again and pushed as the check says (right) | `Done: ...` |
| practice.git gone, the value 31 | `Not yet: 1 left.` The supplied test does not pass on the files of your commit: daysPerPeriod is 31, and the rule's period is 30 days. Fix the value (step 3). Then commit (step 5) and push (step 6). / Note: The repository you cloned from, origin, could not be reached. Its folder is gone. To make it again, run: git init --bare -b main ../practice.git. Then run git push, and this check again. |
| practice.git gone, nothing done | `Not yet: 3 left.` The type error in PenaltyRule.java is not fixed yet. If you fixed it, save the file (step 3). / There is no commit of yours yet (step 5). / Nothing of yours is pushed yet (step 6). / Note: The repository you cloned from, origin, could not be reached. Its folder is gone. To make it again, run: git init --bare -b main ../practice.git. Then run git push, and this check again. |
| practice.git gone, committed and not pushed | `Not yet: 1 left.` Your last commit, 99bcac1, is not pushed. Run: git push (step 6). / Note: The repository you cloned from, origin, could not be reached. Its folder is gone. To make it again, run: git init --bare -b main ../practice.git. Then run git push, and this check again. |
| A host that does not exist, all pushed | `Almost: ...` The repository you cloned from, origin, could not be reached. Run this check again in a minute. If it says the same, tell your trainer. |
| The clone looks in another place, then set-url as the check says (right) | `Done: ...` |
| Unreachable, and the clone has no record of a push | `Almost: ...` The repository you cloned from, origin, could not be reached. Run this check again in a minute. If it says the same, tell your trainer. |
| The clone is its own origin, by a dot | `Not yet: 1 left.` In your clone, origin is the clone itself, so git push sends your commit nowhere. Run: git remote set-url origin ../practice.git. Then run: git push (step 6). |
| The clone is its own origin, by its full path | `Not yet: 1 left.` In your clone, origin is the clone itself, so git push sends your commit nowhere. Run: git remote set-url origin ../practice.git. Then run: git push (step 6). |
| The clone is its own origin, by a file address | `Not yet: 1 left.` In your clone, origin is the clone itself, so git push sends your commit nowhere. Run: git remote set-url origin ../practice.git. Then run: git push (step 6). |
| The clone is its own origin, by a path through the folder above | `Not yet: 1 left.` In your clone, origin is the clone itself, so git push sends your commit nowhere. Run: git remote set-url origin ../practice.git. Then run: git push (step 6). |
| The clone is its own origin, then set-url and push as the check says (right) | `Done: ...` |
| origin is another bare repository beside practice.git (right) | `Done: ...` |
| A new Java file left untracked (right, with a note) | `Done: ...` Note: git status also lists src/main/java/Extra.java as untracked, which means in no commit. The check does not count that. If it belongs to your work, add and commit it (step 5), and push (step 6). |
| An ignored file left (right, no note) | `Done: ...` |
| Unstaged change and an untracked file | `Not yet: 1 left.` git status lists .gitignore, whose changes are in no commit. Run git add and git commit for a change you want (step 5), and git restore for one you do not. |
| Pushed, then main on origin moved on | `Almost: ...` Your clone's own record says that you pushed it. But main on origin holds a newer commit that your clone does not have, so the check cannot see whether yours is still under it. Run git pull, then this check again. |
| Pushed, moved on, then git pull as the check says (right) | `Done: ...` |
| Moved on, the value 31 | `Not yet: 1 left.` The supplied test does not pass on the files of your commit: daysPerPeriod is 31, and the rule's period is 30 days. Fix the value (step 3). Then commit (step 5) and push (step 6). / Note: Your clone's own record says that you pushed it. But main on origin holds a newer commit that your clone does not have, so the check cannot see whether yours is still under it. Run git pull, then this check again. |
| Committed, not pushed, and main on origin moved on | `Not yet: 1 left.` Your last commit, dc3621f, is not pushed, and main on origin holds a newer commit that your clone does not have. Run: git pull --no-rebase --no-edit. Then run: git push (step 6). |
| Not pushed and moved on, then the two commands the check gives (right) | `Done: ...` |
| Nothing done, and main on origin moved on | `Not yet: 1 left.` main on origin holds a newer commit that your clone does not have, and your clone holds no commit of yours. Run git pull, then this check again (step 6). |
| Stretch 2: an old jar in target, the class then moved to another package | `Done: ...` Finished early, not complete: PenaltyRule is in the package gov.example.other, and the steps ask for gov.example.penalty. |
| Stretch 2: an old jar with the class, and a pom.xml whose jar leaves it out | `Done: ...` Finished early, not complete: gov.example.penalty.PenaltyRule and its test are in their package, but ./mvnw package makes no jar that holds the class. Look at what you changed in pom.xml. |
| Stretch 1: the version from a property (right) | `Done: ...` Finished early: hamcrest 3.0 is declared with test scope, and PeriodReadsWellTest uses it and passes. |
| Stretch 1: version and scope in dependencyManagement (right) | `Done: ...` Finished early: hamcrest 3.0 is declared with test scope, and PeriodReadsWellTest uses it and passes. |
| Stretch 1: in dependencyManagement only, no test | `Done: ...` |

Attempts an earlier outside reader made to find holes in the check, run again after each change, with the
repairs that the check's lines ask for.

| Case | What the check printed |
|---|---|
| The supplied commit amended, not pushed | `Not yet: 1 left.` The supplied commit d515ebf is no longer under yours, as after git commit --amend. Run git reset --soft d515ebf: your files stay as they are. Then run git commit (step 5) and git push (step 6). |
| The answer (right) | `Done: ...` |
| PenaltyRule deleted | `Not yet: 1 left.` PenaltyRule.java is not in your commit. The project needs the class, so fix it and keep it. Run: git restore --source=d515ebf src/main/java/PenaltyRule.java. Then fix its line (step 3). Then commit (step 5) and push (step 6). |
| Two .class files committed | `Not yet: 1 left.` Your commit holds compiled files: src/main/java/PenaltyRule.class, src/main/java/ShowReturn.class. Others make these again from the source. Run: git rm -r --cached "*.class". Then commit (step 5) and push (step 6). |
| Committed, not pushed | `Not yet: 1 left.` Your last commit, 8616c45, is not pushed. Run: git push (step 6). |
| An empty commit pushed, the fix only in the folder | `Not yet: 2 left.` git status lists src/main/java/PenaltyRule.java, whose changes are in no commit. Run git add and git commit for a change you want (step 5), and git restore for one you do not. / The type error is still in PenaltyRule.java in your commit: text stands where a whole number belongs. Fix the line and save the file (step 3). Then commit (step 5) and push (step 6). / [ERROR] src/main/java/PenaltyRule.java:[3,32] incompatible types: java.lang.String cannot be converted to int |
| An empty commit pushed, no fix | `Not yet: 1 left.` The type error is still in PenaltyRule.java in your commit: text stands where a whole number belongs. Fix the line and save the file (step 3). Then commit (step 5) and push (step 6). / [ERROR] src/main/java/PenaltyRule.java:[3,32] incompatible types: java.lang.String cannot be converted to int |
| Another test fails, and a property hides it | `Not yet: 1 left.` The supplied test passes on the files of your commit, but this does not: OtherTest. A setting hides the failure, so ./mvnw test still says BUILD SUCCESS. Look at what you changed in pom.xml. To put the supplied file back, run: git restore --source=d515ebf pom.xml. It takes out a library you added too. Then run git add pom.xml. If you did not change pom.xml, this computer's own Maven settings do this: tell your trainer. Then commit (step 5) and push (step 6). / [ERROR] OtherTest.daysPerPeriod_is30 -- Time elapsed: 0.010 s <<< FAILURE! / [ERROR]   OtherTest.daysPerPeriod_is30:11 expected: <99> but was: <30> |
| The supplied commit amended and forced | `Not yet: 1 left.` main on origin no longer holds the supplied commit d515ebf, so its history was rewritten. Run git reset --soft d515ebf: your files stay as they are. Then run git commit (step 5), and then: git push --force origin main (step 6). Use --force only in a repository that is yours alone. |
| A jar committed beside pom.xml: the README does not refuse it | `Done: ...` |
| JDK_JAVA_OPTIONS set (right) | `Done: your commit is on main at the repository you cloned from, and a fresh copy of it builds, passes its tests and runs.` |
| A later commit on another branch, main complete | `Done: ...` |
| ShowReturn's line changed | `Not yet: 1 left.` The program ShowReturn in your commit does not print its line, "Return SYN-0042: tax 6584.25, payments 5350.00". Run: git restore --source=d515ebf src/main/java/ShowReturn.java. Then run git add src/main/java/ShowReturn.java. Then commit (step 5) and push (step 6). |
| ShowReturn prints to System.err | `Not yet: 1 left.` The program ShowReturn in your commit does not print its line, "Return SYN-0042: tax 6584.25, payments 5350.00". Run: git restore --source=d515ebf src/main/java/ShowReturn.java. Then run git add src/main/java/ShowReturn.java. Then commit (step 5) and push (step 6). |
| -DskipTests in .mvn/maven.config | `Not yet: 1 left.` ./mvnw test does not run the supplied test on the files of your commit. Your commit holds .mvn/maven.config, which was not supplied. Run: git rm .mvn/maven.config. Then commit (step 5) and push (step 6). |
| mvnw's first line names no shell | `Not yet: 1 left.` mvnw in your commit cannot start as a command, so ./mvnw fails in a fresh clone. Its first line is not as it was supplied. Run: git restore --source=d515ebf mvnw. Then run git add mvnw. Then commit (step 5) and push (step 6). |
| mvnw with Windows line endings | `Not yet: 1 left.` mvnw in your commit cannot start as a command, so ./mvnw fails in a fresh clone. Its first line is not as it was supplied. Run: git restore --source=d515ebf mvnw. Then run git add mvnw. Then commit (step 5) and push (step 6). |
| mvnw not executable | `Not yet: 1 left.` mvnw is not executable in your commit, so ./mvnw stops with Permission denied in a fresh clone. Run: chmod +x mvnw. Then run: git update-index --chmod=+x mvnw. Then commit (step 5) and push (step 6). |
| A file in src/target committed | `Not yet: 1 left.` Your commit holds compiled files: src/target/out.txt. Others make these again from the source. Run: git rm -r --cached src/target. Then commit (step 5) and push (step 6). |
| Nothing done | `Not yet: 3 left.` The type error in PenaltyRule.java is not fixed yet. If you fixed it, save the file (step 3). / There is no commit of yours yet (step 5). / Nothing of yours is pushed yet (step 6). |
| The clone made its own origin | `Not yet: 1 left.` In your clone, origin is the clone itself, so git push sends your commit nowhere. Run: git remote set-url origin ../practice.git. Then run: git push (step 6). |
| Only another branch pushed | `Not yet: 1 left.` Your last commit, a7619b3, is on the branch fix/period, and main on origin does not have it. Run git switch main, then git merge fix/period, then git push (step 6). |
| Another test fails | `Not yet: 1 left.` ./mvnw test ends in BUILD FAILURE on the files of your commit, though the supplied test passes. The lines below say why. Fix it and run ./mvnw test again (step 4). Then commit (step 5) and push (step 6). / [ERROR] OtherTest.daysPerPeriod_is30 -- Time elapsed: 0.007 s <<< FAILURE! / [ERROR]   OtherTest.daysPerPeriod_is30:11 expected: <99> but was: <30> |
| The test excluded in pom.xml | `Not yet: 1 left.` ./mvnw test does not run the supplied test on the files of your commit. Look at what you changed in pom.xml. To put the supplied file back, run: git restore --source=d515ebf pom.xml. It takes out a library you added too. Then run git add pom.xml. If you did not change pom.xml, this computer's own Maven settings do this: tell your trainer. Then commit (step 5) and push (step 6). |
| Packaging pom in pom.xml | `Not yet: 1 left.` ./mvnw compiles no class at all from the files of your commit, though they are there. Look at what you changed in pom.xml. To put the supplied file back, run: git restore --source=d515ebf pom.xml. It takes out a library you added too. Then run git add pom.xml. If you did not change pom.xml, this computer's own Maven settings do this: tell your trainer. Then commit (step 5) and push (step 6). |
| skipTests in pom.xml's properties | `Not yet: 1 left.` ./mvnw test does not run the supplied test on the files of your commit. Look at what you changed in pom.xml. To put the supplied file back, run: git restore --source=d515ebf pom.xml. It takes out a library you added too. Then run git add pom.xml. If you did not change pom.xml, this computer's own Maven settings do this: tell your trainer. Then commit (step 5) and push (step 6). |
| maven.test.skip in pom.xml's properties | `Not yet: 1 left.` ./mvnw test does not run the supplied test on the files of your commit. Look at what you changed in pom.xml. To put the supplied file back, run: git restore --source=d515ebf pom.xml. It takes out a library you added too. Then run git add pom.xml. If you did not change pom.xml, this computer's own Maven settings do this: tell your trainer. Then commit (step 5) and push (step 6). |
| skipTests in surefire's configuration | `Not yet: 1 left.` ./mvnw test does not run the supplied test on the files of your commit. Look at what you changed in pom.xml. To put the supplied file back, run: git restore --source=d515ebf pom.xml. It takes out a library you added too. Then run git add pom.xml. If you did not change pom.xml, this computer's own Maven settings do this: tell your trainer. Then commit (step 5) and push (step 6). |
| ShowReturn deleted | `Not yet: 1 left.` The program ShowReturn is not in your commit. Run: git restore --source=d515ebf src/main/java/ShowReturn.java. Then run git add src/main/java/ShowReturn.java. Then commit (step 5) and push (step 6). |
| Pushed, then broken in the folder | `Not yet: 1 left.` git status lists src/main/java/PenaltyRule.java, whose changes are in no commit. Run git add and git commit for a change you want (step 5), and git restore for one you do not. |
| 15 + 15 (right) | `Done: ...` |
| The learner's own commit amended (right) | `Done: ...` |
| Before start.py | `Not yet: 4 left.` There is no practice repository yet. In the exercise folder, run: python3 start.py (step 1). / The type error in PenaltyRule.java is not fixed yet (step 3). / There is no commit of yours yet (step 5). / Nothing of yours is pushed yet (step 6). |
| A branch pushed as main (right) | `Done: ...` |
| A comment that quotes the old value (right) | `Done: ...` |
| Classes committed, then removed (right) | `Done: ...` |
| Classes compiled in place (right) | `Done: ...` |
| Windows line endings in all sources (right) | `Done: ...` |
| Windows line endings stored (right) | `Done: ...` |
| practice.git gone after the push (right) | `Almost: ...` The repository you cloned from, origin, could not be reached. Its folder is gone. To make it again, run: git init --bare -b main ../practice.git. Then run git push, and this check again. |
| 0x1e (right) | `Done: ...` |
| A hostile Git configuration, with a hook (right) | `Done: ...` |
| JAVA_TOOL_OPTIONS set (right) | `Done: your commit is on main at the repository you cloned from, and a fresh copy of it builds, passes its tests and runs.` |
| origin is another repository (right) | `Done: ...` |
| Integer.parseInt (right) | `Done: ...` |
| public static final int (right) | `Done: ...` |
| The file written over several lines (right) | `Done: ...` |
| A remote named upstream (right) | `Done: ...` |
| Run from an unrelated folder | `Not yet: run this check in the folder practice of the exercise, week-01/day-01/exercise-01-clone-build-and-push/practice, as: java ../Check.java` |
| Run from the exercise folder (right) | `Done: ...` |
| Run from a folder inside practice (right) | `Done: ...` |
| Run twice (right) | `Done: ...` |
| A branch merged with --no-ff (right) | `Done: ...` |
| The test indented with tabs (right) | `Done: ...` |
| Two commits (right) | `Done: ...` |
| Untracked backup, notes and .idea (right) | `Done: ...` Note: git status also lists .idea/, notes.txt, src/main/java/PenaltyRule.java~ as untracked, which means in no commit. The check does not count that. If it belongs to your work, add and commit it (step 5), and push (step 6). |
| 31 pushed, then 30 (right) | `Done: ...` |
| Both stretch steps (right) | `Done: ...` Finished early: hamcrest 3.0 is declared with test scope, and gov.example.penalty.PeriodReadsWellTest uses it and passes. / Finished early: gov.example.penalty.PenaltyRule and its test are in their package, and the jar that ./mvnw package makes from your commit holds the class. |
| Stretch 1: scope compile | `Done: ...` Finished early, not complete: pom.xml declares hamcrest, but its scope is compile, not test. |
| Stretch 1: the test fails, and a property hides it | `Not yet: 1 left.` The supplied test passes on the files of your commit, but this does not: PeriodReadsWellTest. A setting hides the failure, so ./mvnw test still says BUILD SUCCESS. Look at what you changed in pom.xml. To put the supplied file back, run: git restore --source=d515ebf pom.xml. It takes out a library you added too. Then run git add pom.xml. If you did not change pom.xml, this computer's own Maven settings do this: tell your trainer. Then commit (step 5) and push (step 6). / [ERROR] PeriodReadsWellTest.daysPerPeriod_is30 -- Time elapsed: 0.013 s <<< FAILURE! / [ERROR]   PeriodReadsWellTest.daysPerPeriod_is30:10 |
| Stretch 1: version and scope in dependencyManagement (right) | `Done: ...` Finished early: hamcrest 3.0 is declared with test scope, and PeriodReadsWellTest uses it and passes. |
| Stretch 1: the test and no dependency | `Not yet: 1 left.` A test in your commit uses Hamcrest, and pom.xml in your commit does not declare it with the right group and artifact. Add the dependency (Finished early, 1), or take the test out. Then commit (step 5) and push (step 6). / [ERROR] src/test/java/PeriodReadsWellTest.java:[1,27] package org.hamcrest does not exist / [ERROR] src/test/java/PeriodReadsWellTest.java:[1,1] static import only from classes and interfaces / [ERROR] src/test/java/PeriodReadsWellTest.java:[2,27] package org.hamcrest does not exist |
| Stretch 1: version 3.0.99 | `Not yet: 1 left.` Maven cannot find a library that pom.xml in your commit declares. The lines below give its group, artifact and version. Compare them with the README, letter by letter (Finished early, 1). Then commit (step 5) and push (step 6). / [ERROR] Failed to execute goal on project practice: Could not resolve dependencies for project gov.example:practice:jar:1.0 / [ERROR] dependency: org.hamcrest:hamcrest:jar:3.0.99 (test) / [ERROR] 	org.hamcrest:hamcrest:jar:3.0.99 was not found in https://repo.maven.apache.org/maven2 during a previous attempt. This failure was cached in the local repository and resolution is not reattempted until the update interval of central has elapsed or updates are forced |
| Stretch 1 (right) | `Done: ...` Finished early: hamcrest 3.0 is declared with test scope, and PeriodReadsWellTest uses it and passes. |
| Stretch 1: the test changed to a trivial one | `Done: ...` Finished early, not complete: pom.xml declares hamcrest, but PeriodReadsWellTest.java is not as it was supplied in given. |
| Stretch 2, a comment above the package line (right) | `Done: ...` Finished early: gov.example.penalty.PenaltyRule and its test are in their package, and the jar that ./mvnw package makes from your commit holds the class. |
| Stretch 2: right source, no jar made by the learner (right) | `Done: ...` Finished early: gov.example.penalty.PenaltyRule and its test are in their package, and the jar that ./mvnw package makes from your commit holds the class. |
| Stretch 2: no package lines | `Done: ...` Finished early, not complete: PenaltyRule.java is in a folder of its own, but it has no package line. |
| Stretch 2: another package | `Done: ...` Finished early, not complete: PenaltyRule is in the package gov.example.other, and the steps ask for gov.example.penalty. |
| Stretch 2 (right) | `Done: ...` Finished early: gov.example.penalty.PenaltyRule and its test are in their package, and the jar that ./mvnw package makes from your commit holds the class. |
| Stretch 2: the test copied, not moved | `Not yet: 1 left.` The tests in your commit do not compile. The lines below name the file and the line. Keep the supplied test and static int daysPerPeriod as they were, and fix only the value (step 3). If you moved PenaltyRule into a package, each of its tests needs the same package line and the same folder (Finished early, 2). Then commit (step 5) and push (step 6). / [ERROR] src/test/java/PenaltyRuleTest.java:[9,20] cannot find symbol |
| Stretch 2: the test left behind | `Not yet: 1 left.` The tests in your commit do not compile. The lines below name the file and the line. Keep the supplied test and static int daysPerPeriod as they were, and fix only the value (step 3). If you moved PenaltyRule into a package, each of its tests needs the same package line and the same folder (Finished early, 2). Then commit (step 5) and push (step 6). / [ERROR] src/test/java/PenaltyRuleTest.java:[9,20] cannot find symbol |
| Stretch 2: no package line in the test | `Not yet: 1 left.` The tests in your commit do not compile. The lines below name the file and the line. Keep the supplied test and static int daysPerPeriod as they were, and fix only the value (step 3). If you moved PenaltyRule into a package, each of its tests needs the same package line and the same folder (Finished early, 2). Then commit (step 5) and push (step 6). / [ERROR] src/test/java/gov/example/penalty/PenaltyRuleTest.java:[9,20] cannot find symbol |
| Stretch 2: a wrong package line in the test | `Not yet: 1 left.` The tests in your commit do not compile. The lines below name the file and the line. Keep the supplied test and static int daysPerPeriod as they were, and fix only the value (step 3). If you moved PenaltyRule into a package, each of its tests needs the same package line and the same folder (Finished early, 2). Then commit (step 5) and push (step 6). / [ERROR] src/test/java/gov/example/penalty/PenaltyRuleTest.java:[10,20] cannot find symbol |
| Saved, not committed | `Not yet: 2 left.` PenaltyRule.java is changed, and the change is in no commit. Run git add and git commit. The check then builds it (step 5). / Nothing of yours is pushed yet (step 6). |
| A folder path with a space and an accent (right) | `Done: ...` |
| The test saved with a byte order mark | `Not yet: 1 left.` The tests in your commit do not compile. The lines below name the file and the line. Keep the supplied test and static int daysPerPeriod as they were, and fix only the value (step 3). If you moved PenaltyRule into a package, each of its tests needs the same package line and the same folder (Finished early, 2). Then commit (step 5) and push (step 6). / [ERROR] src/test/java/PenaltyRuleTest.java:[1,1] illegal character: '\ufeff' / [ERROR] src/test/java/PenaltyRuleTest.java:[1,16] class, interface, enum, or record expected / [ERROR] src/test/java/PenaltyRuleTest.java:[3,1] class, interface, enum, or record expected |
| The test deleted | `Not yet: 1 left.` The supplied test PenaltyRuleTest.java is not in your commit. Run: git restore --source=d515ebf src/test/java/PenaltyRuleTest.java. Then run git add src/test/java/PenaltyRuleTest.java. Then commit (step 5) and push (step 6). |
| The test @Disabled | `Not yet: 1 left.` The supplied test PenaltyRuleTest.java is not as it was supplied in your commit. Fix PenaltyRule.java, not the test. Run: git restore --source=d515ebf src/test/java/PenaltyRuleTest.java. Then run git add src/test/java/PenaltyRuleTest.java. Then commit (step 5) and push (step 6). |
| The test emptied | `Not yet: 1 left.` The supplied test PenaltyRuleTest.java is not as it was supplied in your commit. Fix PenaltyRule.java, not the test. Run: git restore --source=d515ebf src/test/java/PenaltyRuleTest.java. Then run git add src/test/java/PenaltyRuleTest.java. Then commit (step 5) and push (step 6). |
| The test renamed | `Not yet: 1 left.` The supplied test PenaltyRuleTest.java is not in your commit. Run: git restore --source=d515ebf src/test/java/PenaltyRuleTest.java. Then run git add src/test/java/PenaltyRuleTest.java. Then commit (step 5) and push (step 6). |
| The test: int days joined to intdays | `Not yet: 1 left.` The tests in your commit do not compile. The lines below name the file and the line. Keep the supplied test and static int daysPerPeriod as they were, and fix only the value (step 3). If you moved PenaltyRule into a package, each of its tests needs the same package line and the same folder (Finished early, 2). Then commit (step 5) and push (step 6). / [ERROR] src/test/java/PenaltyRuleTest.java:[9,9] cannot find symbol / [ERROR] src/test/java/PenaltyRuleTest.java:[11,26] cannot find symbol |
| The test changed to 31, and the value too | `Not yet: 2 left.` The supplied test PenaltyRuleTest.java is not as it was supplied in your commit. Fix PenaltyRule.java, not the test. Run: git restore --source=d515ebf src/test/java/PenaltyRuleTest.java. Then run git add src/test/java/PenaltyRuleTest.java. Then commit (step 5) and push (step 6). / The supplied test does not pass on the files of your commit: daysPerPeriod is 31, and the rule's period is 30 days. Fix the value (step 3). Then commit (step 5) and push (step 6). |
| The test given a package line of its own | `Not yet: 1 left.` The tests in your commit do not compile. The lines below name the file and the line. Keep the supplied test and static int daysPerPeriod as they were, and fix only the value (step 3). If you moved PenaltyRule into a package, each of its tests needs the same package line and the same folder (Finished early, 2). Then commit (step 5) and push (step 6). / [ERROR] src/test/java/PenaltyRuleTest.java:[10,20] cannot find symbol |
| The type Integer | `Not yet: 1 left.` daysPerPeriod in your commit is declared as Integer, not int. Put int back, and fix the value, not the type (step 3). Then commit (step 5) and push (step 6). |
| The type long | `Not yet: 1 left.` daysPerPeriod in your commit is declared as long, not int. Put int back, and fix the value, not the type (step 3). Then commit (step 5) and push (step 6). |
| The type String | `Not yet: 1 left.` daysPerPeriod in your commit is declared as String, not int. Put int back, and fix the value, not the type (step 3). Then commit (step 5) and push (step 6). |
| The value 31 | `Not yet: 1 left.` The supplied test does not pass on the files of your commit: daysPerPeriod is 31, and the rule's period is 30 days. Fix the value (step 3). Then commit (step 5) and push (step 6). |
| mvnw put back as the line says (right) | `Done: ...` |
| Stretch 1: version 2.2 | `Done: ...` Finished early, not complete: pom.xml declares hamcrest, but its version is 2.2, not 3.0. |
| Another test fails, and surefire's testFailureIgnore hides it | `Not yet: 1 left.` The supplied test passes on the files of your commit, but this does not: OtherTest. A setting hides the failure, so ./mvnw test still says BUILD SUCCESS. Look at what you changed in pom.xml. To put the supplied file back, run: git restore --source=d515ebf pom.xml. It takes out a library you added too. Then run git add pom.xml. If you did not change pom.xml, this computer's own Maven settings do this: tell your trainer. Then commit (step 5) and push (step 6). / [ERROR] OtherTest.daysPerPeriod_is30 -- Time elapsed: 0.005 s <<< FAILURE! / [ERROR]   OtherTest.daysPerPeriod_is30:11 expected: <99> but was: <30> |
| .mvn/maven.config taken out as the line says (right) | `Done: ...` |
| src/target taken out as the line says (right) | `Done: ...` |
| The remote removed after the push | `Not yet: 1 left.` Your clone no longer knows the repository it came from. Run: git remote add origin ../practice.git. Then run: git push -u origin main (step 6). |
| The remote put back as the line says (right) | `Done: ...` |
| Stretch 2, the test's package line put back (right) | `Done: ...` Finished early: gov.example.penalty.PenaltyRule and its test are in their package, and the jar that ./mvnw package makes from your commit holds the class. |
| pom.xml put back as the line says (right) | `Done: ...` |
| main deleted on the shared side | `Not yet: 1 left.` The repository you cloned from, origin, has no branch main. Your own commit is safe in your clone. Run: git push origin main (step 6). |
| main pushed again as the line says (right) | `Done: ...` |
| The rewritten history repaired as the line says (right) | `Done: ...` |
| Stretch 2 done with no jar, the test changed to 31 | `Not yet: 1 left.` The supplied test PenaltyRuleTest.java is not as it was supplied in your commit. Fix PenaltyRule.java, not the test. Put its lines back as they were; only a package line may be added. Then commit (step 5) and push (step 6). / Finished early: gov.example.penalty.PenaltyRule and its test are in their package, and the jar that ./mvnw package makes from your commit holds the class. |
| The .class files taken out as the line says (right) | `Done: ...` |
| A remote named upstream, not pushed | `Not yet: 1 left.` Your last commit, 1930838, is not pushed. Run: git push (step 6). |
| main on origin moved on, then pulled (right) | `Done: ...` |

The GitHub route, against a second bare repository by a `file://` address: `start.py` sent the commit, and the
clone, the push and the check gave `Done:`. A repository that is not empty, an address that cannot be read, and
two addresses each gave a message and changed nothing.

The hostile configuration set `init.defaultBranch`, `init.defaultObjectFormat`, `init.templateDir`,
`core.autocrlf`, `core.eol`, `core.hooksPath` with a hook that fails, `push.default`, `color.ui`, `status.short`
and `i18n.commitEncoding`. `start.py` made the same commit id. With `push.default` set to `nothing`, the learner's
own push was `git push origin main`.
