# Exercise 1, Clone, change, save and push: the answer's decisions

For the trainer, and for a learner after trying. "The slides" are day 1's deck, by slide title. Every
name and number is made up for the course. No real IRS figure, date or rule is in it.

## Why the exercise changes only a text file

Day 1 teaches Git, the terminal, `javac` and `java`, and what the build and the editor report. It does not
teach learners to write or fix Java. So the exercise asks for no Java: the change is two lines of text in
`notes.txt`, and the build in step 5 runs on code nobody touched. What the learner reasons about on their
own is the Git sequence (`git status`, `git add`, `git commit`, `git push`, with `git status` around each)
and reading the build's output. They practised each command once already, on the "Your turn" slides.

## Run it

In a terminal in the exercise folder, `week-01/day-01/exercise-01-clone-build-and-push`:

```sh
sh ../answers/exercise-01-clone-build-and-push/commands.sh
```

It works in any clone. It copies the supplied start into a temporary folder, runs the commands of steps 1
to 6 there, writing the answer's two lines into `notes.txt` with `sed` where a learner uses the editor, and
ends with the check's `Done:` line. Then it removes the temporary folder. Your own folder is not touched.

Last passed: 2026-12-17, on the course team's Linux machine (OpenJDK 21, Maven through the wrapper),
outside a workstation. The check was also run on four other states: nothing done (`Not yet: 3 left`:
notes, commit, push), committed but not pushed (`Not yet: 1 left`, the unpushed commit), pushed (`Done:`),
and a Java file changed and pushed as well (`Not yet: 2 left`: another file changed, and the build fails,
with its error lines).

## The debrief questions: the trainer's answers

1. **"After your commit and before your push, which command told you the commit was only in your clone,
   `practice`, and not yet in the repository you cloned from? What did it say?"** `git status`, run
   after `git commit` and before `git push`: `Your branch is ahead of 'origin/main' by 1 commit.` After the
   push it says `Your branch is up to date with 'origin/main'.` A learner may name `git commit`'s own output:
   it says what was saved, not where, so ask which line says "not sent yet". The repository cloned from is
   `practice.git` in the default setup, or the learner's own one on GitHub; the line is the same for both.
   The question used to say "not on GitHub yet", which did not fit learners who pushed to `practice.git`.
2. **"In the build's last lines, how many tests ran, and how do you know they passed?"** One:
   `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`, then `BUILD SUCCESS`. `Failures: 0` and `Errors: 0`
   say the test passed. `BUILD SUCCESS` alone does not say a test ran: a build with no tests ends the same
   way (the slide "A build with no tests…"). So read the `Tests run` line first.
3. **"Suppose your practice repository is on GitHub and your workstation is lost. What do you still have if
   it happens after the commit but before the push, and what if it happens after the push?"** Before the
   push, only the supplied commit: yours was in the lost clone. After the push, your commit too, and you can
   clone it again. With the folder `practice.git`, both are on one machine, so neither is safe: that is why
   the question says GitHub.

## The stretch goals: what to listen for

Not checked, and not part of the debrief. A learner who finishes early works through them alone; the
trainer answers only if asked. Each was run on 2026-12-17: a second commit of `notes.txt` still ends in
`Done:`.

1. **History.** `git log --oneline` lists the newest commit first. The short id is the start of the
   commit's hash, worked out from its contents, its parent and its author and time, so two commits
   practically never share one.
2. **Diff.** `+` lines were added and `-` lines removed. After `git add`, the change is staged, so
   plain `git diff` (working files against the staged version) is empty and `git diff --staged` shows it.
3. **Ignore.** The line `target/`. Compiled files are made again from the source, differ from machine to
   machine and bloat the history. `git add .` adds every changed and new file not ignored, so a stray
   file in the folder goes in with it.
4. **Report.** `PenaltyRuleTest.txt` repeats the Tests run line. The `.xml` file is the same result for
   tools: build servers and this exercise's check read it.
5. **Wrapper.** Maven 3.9.12. Pinning the version means the same build on every machine, so "it
   builds on my machine" holds on every colleague's machine too.

## Trainer gaps

1. **The run on the Google Cloud Workstation has not been done, and nothing in VS Code was seen.** Run the
   exercise once there before the day. Look at step 1: what **File** > **New Window** and **Open Folder...**
   show there, and whether VS Code asks about trust. Look also at whether a new terminal in the second
   window starts in `practice`: steps 2 to 6 all rest on that.
2. **Git's name and email on the workstation.** If the workstation has none set, the first `git commit`
   stops with `Please tell me who you are`. "If you are stuck" covers it, but setting them in the morning's
   setup saves the class the stop.
3. **The practice repository on GitHub: not run.** `start.py <address>`, the clone, the push and the check
   were run against a second bare repository by a `file://` address, never against GitHub. To use GitHub on
   the day, each learner needs:
   - a GitHub account;
   - an empty repository of their own (no README, no license, no file) that they may push to;
   - a way for `git push` and `git clone` on the workstation to sign in to it.

   The trainer decides, and tells the class before the start: GitHub or the folder for the whole class, who
   makes the repositories, and how the workstations sign in. With no decision, every learner uses
   `practice.git`.
4. **The "Your turn" folders.** `week-01/day-01/practice` and `week-01/day-01/practice-project` are for
   slides 45, 55 and 59, not for this exercise. Both were run here (`javac`, `java`, and `./mvnw test`
   with `Tests run: 1`), not on a workstation.

## What the starting files do

- `start.py` builds `practice.git`, a bare repository whose `main` is at commit `f093120`, from
  `history/start`. The author, the date, the file modes and the LF line endings are fixed, so the id is the
  same on every machine. It reads none of the learner's Git settings for this. Changing a file in
  `history/start` changes the id, which `start.py`, `Check.java` and the README name.
- `history/start/notes.txt` is the file the learner changes. Its two lines that ask for a name and a goal
  end in a colon and nothing else, so the check can tell an empty line from a filled one.
- `history/start/pom.txt` becomes `pom.xml` in the repository. It has another name in the course folder so
  that an editor opened there does not take `history/start` for a Maven project.
- The project's Java builds and passes its one test as supplied. The check fails a commit that changes any
  file but `notes.txt`, and says which file to put back.
