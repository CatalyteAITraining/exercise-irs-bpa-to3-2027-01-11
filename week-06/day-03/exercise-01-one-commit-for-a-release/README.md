# Exercise 1: One commit for a release

**Goal:** After this exercise, you can bring a version to an environment with one commit, take it back with `git revert`, and say what a promotion commit may hold.

**Scenario:** Version 2.4.0 of the case desk runs in dev. The testers want it in test. Your team never types a version into the platform: it writes the version into Git, and the platform's tool does the rest. You promote 2.4.0, and take it back. Then you make a mistake that many teams make, on purpose, and see what it costs. The desk, its people and its data are made up.

**Where you work:** the folder `week-06/day-03/exercise-01-one-commit-for-a-release` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied case desk. `start.py` makes a small repository from it, in the folder `work`. You need no platform and no database.

**What you have:**

- `start.py`: makes `work`, a Git repository of its own with two commits. Your commits go there, and not into the course's repository.
- `desk/`: what `start.py` copies. Don't change it.
- `what-i-saw.md`: a form with three lines.
- `on-a-cluster.txt`: what a real cluster printed for such commits. You read it under "Finished early?".
- `check.py`: the check. It reads your commits, the two environments and your form.

**What you need to know first:**

- `deploy/overlays/dev` and `deploy/overlays/test` are the two environments. In each, `kustomization.yaml` holds the version, after `newTag:`.
- In `deploy/overlays/test/settings.yaml`, `SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE` says how many connections to the database each copy may hold.
- `./render test` prints the files that test would get. It sends nothing anywhere.
- `git commit -am "..."` commits every changed file that Git already knows. It leaves a new file out.
- `git revert --no-edit HEAD` makes a new commit that undoes the newest one. It wants your work committed first.
- `grep -E "image:|POOLSIZE"` keeps the lines that hold one word or the other.

**Done when:** `python3 check.py` prints a line that starts `Done:`.

It looks for these:

- One commit promotes 2.4.0 to test and changes nothing else, and a later commit takes it back with `git revert`.
- One commit holds both a promotion and 8 connections for test, on purpose, and a later commit takes it back too.
- At the end test runs 2.4.0 with 8 connections, from two separate commits, and all of it is committed.
- `what-i-saw.md` has its three lines, with three words or more in each.

### Step 1. Make the repository, and look at it

Why: before you change an environment, know what runs there.

```sh
python3 start.py
cd work
git log --oneline
git show
./render test | grep -E "image:|POOLSIZE"
```

You should see two commits. The newest changes one line for dev. Test has 5 connections, and `case-desk:2.3.0`. If `./render` says that none of kustomize, oc and kubectl is installed, tell your trainer now.

Stay in the folder `work` until step 7.

### Step 2. Promote 2.4.0 to test

Why: this one line is the whole release. The image was built and tested before.

1. Open `work/deploy/overlays/test/kustomization.yaml`. Write `2.4.0` in place of `2.3.0`, and save.
2. Read your change with `git diff`. Is it one line?
3. Commit it:

```sh
git commit -am "Promote 2.4.0 to test"
git show --stat
./render test | grep -E "image:|POOLSIZE"
```

You should see one file in the commit, and `case-desk:2.4.0`.

### Step 3. Take it back

Why: the testers found a fault. The way back must be as short as the way there.

```sh
git revert --no-edit HEAD
git log --oneline
./render test | grep -E "image:|POOLSIZE"
```

You should see four commits. The newest is `Revert "Promote 2.4.0 to test"`. Test is at `2.3.0` again.

Open `what-i-saw.md` in the exercise folder, not in `work`. Fill in the first line: test's version, its connections, and one word more, such as "as before".

### Step 4. Make the mistake, on purpose

Why: it looks harmless, and it saves a commit. See what it costs.

The fault is repaired, and 2.4.0 may go to test again. You are also asked to give test 8 connections for each copy.

1. In `work/deploy/overlays/test/kustomization.yaml`, write `2.4.0` again.
2. In `work/deploy/overlays/test/settings.yaml`, write `"8"` in place of `"5"`. Keep the quotation marks.
3. Commit both together:

```sh
git commit -am "Promote 2.4.0 to test, and more connections"
git show --stat
```

You should see two files in one commit.

### Step 5. Take that back

Why: the testers want the old version, and nothing else. What do they get?

Before you type, say what test will have: which version, how many connections?

```sh
git revert --no-edit HEAD
./render test | grep -E "image:|POOLSIZE"
```

Fill in the second line of `what-i-saw.md`. What went away that nobody wanted to lose?

### Step 6. Do it the right way

Why: work and a promotion are two decisions, so they are two commits.

Make two commits, and choose the messages yourself. The first gives test 8 connections and changes nothing else. The second promotes 2.4.0 and changes nothing else. After each one, look at it with `git show --stat`.

At the end, `./render test | grep -E "image:|POOLSIZE"` shows `8` and `2.4.0`. Fill in the third line of `what-i-saw.md`: what may a promotion commit hold, and why?

### Step 7. Check it

```sh
cd ..
python3 check.py
```

You should see a line that starts `Done:`. After `Not yet:`, each line says what is missing.

### If you are stuck

- **`fatal: not a git repository`, or a log with many commits that you don't know**: you are not in `work`. Type `pwd`. Then `cd work`.
- **`Your local changes to the following files would be overwritten`**: you have work that is not committed. `git status` names it. Commit it, or throw it away with `git restore --staged --worktree .`
- **`nothing to commit`**: you didn't save the file, or you changed the one in `desk`.
- **`Please tell me who you are`**: Git doesn't know your name yet. Type the two lines with `git config --global` from the course's first README.
- **You reverted twice, and 2.4.0 is back**: the second revert took back the first. The newest commit is called `Reapply`. Revert once more.
- **`git show` or `git log` stops at a `:`**: press **q**.
- **You took a change back by hand, or with `git reset`**: the check wants the commit that `git revert` writes. Go on from here: promote once more, and take that back with `git revert`.
- **You want to start again.** In the exercise folder, run `rm -rf work`, then `python3 start.py`. Your commits go with the old folder. To empty the form too, run `python3 ../../../reset.py week-06/day-03/exercise-01-one-commit-for-a-release` instead. It makes `work` new by itself.

### Finished early? Go further. Nothing here is checked

1. Read what a real platform did, in `on-a-cluster.txt`. In parts 1 and 2: was a new copy ready before an old one went? In part 3, the new copy never gets ready: which copies answered? An old copy shows `Error` for a moment. It ended because it was told to stop, and that isn't a fault.
2. Take back your last promotion once more, and look at test. Did the 8 connections stay? Then bring 2.4.0 back.
3. Take back an older commit: the one that brought 2.4.0 to dev. Find its short name in the log, and write it in place of `HEAD`. Which environment changed? Then take that revert back.
4. Version 2.5.0 adds a table to the database when it starts. You promote it, and take it back an hour later. What did the revert bring back, and what is still there?

### Afterwards, together

1. After the second revert, what had test lost that nobody wanted to lose?
2. When do you use `git restore`, when `git commit --amend`, and when `git revert`?
3. A colleague promotes a version, and adds a small fix to the same commit because it was quicker. What do you say?
