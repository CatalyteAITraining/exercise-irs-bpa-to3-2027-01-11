# Your workstation: a short guide

Your workstation is a computer that you open in a browser tab. It runs VS Code, the editor where you
open files, read each exercise's instructions and type commands. This guide covers what you do on it
every day, and the surprises people meet in week 1. Keep it open beside your work.

To read this guide, or any `README.md`, laid out with headings and links, click it in the Explorer and
press **Ctrl+Shift+V**.

## 1. Open the course folder

1. Select **File** > **Open Folder...**.
2. Choose `irs-bpa-to3-2027-01-11-exercises` and select **OK**. If VS Code asks whether you trust the
   authors, select **Yes**.
3. Select **Terminal** > **New Terminal**. A terminal opens at the bottom of the window.

You should see `README.md`, `WORKSTATION.md` and the folder `week-01` in the Explorer on the left, and
`pwd` in the terminal prints a path that ends in `irs-bpa-to3-2027-01-11-exercises`.

If the folder is not in the list, you have not copied the course yet. Do "Set up once" in
[README.md](README.md) first.

## 2. Get today's files

**Why:** the course team adds and fixes exercises during the week. Only a pull brings in the current
version.

At the start of each day, in a terminal in the course folder:

```sh
git switch main
git pull --no-rebase --no-edit
```

`git switch main` leaves a branch that you worked on, and nothing on it is lost. The pull's two options
keep your own commits, such as Monday's `notes.txt`, and ask no questions.

You should see `Already up to date.`, or a list of the files that changed. Then today's folder, such as
`week-01/day-02`, is in the Explorer.

If your trainer names a branch for the day's files, run these instead, with the branch's name in place
of `<branch>` (do not type `<` or `>`):

```sh
git fetch
git switch <branch>
```

`git switch main` takes you back to the course's main branch. If `git pull` or `git switch` stops and
names a file you changed, see "Get today's files" in [README.md](README.md).

## 3. Read an exercise's README

Each exercise's steps are in its `README.md`.

1. In the Explorer, open the day's folder, then the exercise's folder, and click `README.md`.
2. Press **Ctrl+Shift+V**. The README opens laid out, with clickable links.

To keep the README in view while you work, press **Ctrl+K**, let go, then press **V**: the README
opens beside the file you are editing. Copy each command from the README and paste it into the
terminal.

## 4. Add Java to VS Code, once

The workstation's VS Code has no Java extension until you add it. Step 4 of "Set up once" in
[README.md](README.md) gives the clicks: the Extensions icon (four squares), `redhat.java`,
**Install Release Version**, then **Trust Publisher & Install**.

The store the workstation uses labels Red Hat "not verified". That is only the store's label, and
installing is safe. The status bar says `Java: Ready` 10 to 20 seconds after you open a Java project.
The course needs no other extension.

## 5. Close the AI assistant's chat until week 2

The workstation comes with Gemini Code Assist, an AI assistant. Its icon on the left bar is a
four-pointed star. Week 1 uses no AI tool: you meet the assistant in week 2.

- If its chat is open on the right of the editor, close it with the **X** at its top right, or press
  **Ctrl+Alt+B**, which shows and hides that right-hand panel.
- If its chat fills the left side bar, click the Explorer icon at the top of the left bar to go back
  to your files.

If it opens again, close it again. Do not paste course code into it.

## 6. Run every command and check from the terminal

Each exercise has a check, a file named `Check.java`. Run it in the terminal, in the folder that the
README names, with the exact command the README gives. For day 1 that is:

```sh
java ../Check.java
```

run in your clone, the folder `practice` inside `exercise-01-clone-build-and-push`. The folder
`week-01/day-01/practice` is a different one, for the slides' "Your turn" steps, and has no check.

In week 4 the check is a file named `check.mjs`. You run it with `node check.mjs`, in the exercise's folder.

Do not run a check, or any other file, with a **Run** button (▶) at the top right of the editor, or
the **Run | Debug** links above `main`, if you see them (they come with an extra extension, Debugger
for Java, that the course does not need). They run the file from another folder, so the check cannot see
your work and prints `Not yet:` even when you have done it. `pwd` shows which folder your terminal is
in; the README says which folder it must be.

## 7. Day 1: make the practice repository first

The folder `practice` inside day 1's exercise folder does not come with the course. (The folder
`week-01/day-01/practice` beside the exercise is another one, for the slides.) The exercise's step 1 makes it:

```sh
cd week-01/day-01/exercise-01-clone-build-and-push
python3 start.py
git clone practice.git
cd practice
```

Steps 2 to 6 all happen inside that clone: `pwd` ends in `exercise-01-clone-build-and-push/practice`. Day 5 works the same way with its folder `work`.

## Quick fixes

| What you see | What to do |
|---|---|
| The course folder is not in **Open Folder** | Do "Set up once" in [README.md](README.md), then open the folder. |
| A README shows `#` and `**` marks | Click into it and press **Ctrl+Shift+V**. |
| VS Code marks nothing in a Java file with a mistake | Add the Java extension (section 4), and wait for `Java: Ready`. |
| Red marks in a Java file that builds | Open the exercise's own folder with **File** > **Open Folder** (on day 1, the clone `practice` inside `exercise-01-clone-build-and-push`). |
| A check prints `Not yet:` after you did the step | Run it from the terminal, in the README's folder (section 6). Then read each line under `Not yet:`: it names the step that fixes it. |
| `No such file or directory` or `Could not find or load main class` | Run `pwd`. The terminal is in another folder: `cd` into the one the README names. |
| `cd: practice: No such file or directory` on day 1 | Run `python3 start.py` and `git clone practice.git` first (section 7). |
| The terminal closed, or you cannot see it | Select **Terminal** > **New Terminal**. It starts in the folder you opened. |
| Gemini's chat is open | Close it (section 5). |
| Anything else | Ask in the chat, and give the exercise, the step number and the first line of the message you see. |
