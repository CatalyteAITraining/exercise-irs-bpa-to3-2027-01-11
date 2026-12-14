> Template for a Program whose exercises live in a repository. Replace each `<placeholder>`, then
> delete this line; how to make and keep the repository: [.github/MAINTAINING.md](.github/MAINTAINING.md).

# <Course title>: practice exercises

<One or two sentences: what the learner practises, and in what order to work through the days.>

All names, data and scenarios are made up for the course. Use only the supplied course data.

## Set up once

<The editor or app the learner works in, and where each command below is typed. On Windows, WSL
where the exercises use Unix shell commands.>

<!-- optional kit -->
1. Install the Codex CLI:

   ```sh
   curl -fsSL https://chatgpt.com/codex/install.sh | sh
   ```

   Then open a new terminal and sign in with `codex login`. In a hosted workspace, run
   `codex login --device-auth` instead: it gives a code to enter in your browser.

2. Install uv, which sets up the course's Python and its packages, then open a new terminal:

   ```sh
   curl -LsSf https://astral.sh/uv/install.sh | sh
   ```

3. Give Git your name and email, for your commits:

   ```sh
   git config --global user.name "Your Name"
   git config --global user.email "you@example.com"
   ```
<!-- /optional kit -->

4. Get the course, and open its folder (File > Open Folder):

   ```sh
   git clone https://github.com/GitRollTraining/<program-id>-<start-date>-exercises.git
   ```

   This makes a folder named `<program-id>-<start-date>-exercises`: the course folder. Any folder
   works: every path in the exercises is relative to the course folder or to the exercise.
   <In a hosted workspace, where to keep it so that it is kept when the workspace stops.>

<!-- optional kit -->
5. In a new terminal in the course folder, set up the environment and check it:

   ```sh
   uv sync
   uv run check_setup.py
   ```

   `uv sync` makes `.venv` with the course's Python packages; the first run needs internet access.
   `check_setup.py` checks Python, Git and the Codex CLI, then runs every cell of every notebook in a
   temporary copy of the course, with nothing sent to a model. Continue when it prints `Setup OK`.
   If it prints `Missing`, follow each line and run the check again.

6. Open the day's notebook, select **.venv** as its kernel (Select Kernel > Python Environments),
   and run its first cell. For an exercise's terminal commands, run `source .venv/bin/activate`
   first in each new terminal.
<!-- /optional kit -->

### If setup needs attention

- <Each failure a learner may meet in Set up once, and what to do about it.>
<!-- optional kit -->
- **Git name or email missing:** run the two `git config --global` commands in step 3, with your own
  details.
- **Codex CLI not signed in:** run `codex login`, or in a hosted workspace `codex login --device-auth`.
- **Python environments differ:** run `source .venv/bin/activate` in the terminal, select **.venv** as
  the notebook's kernel, and restart the kernel. In a notebook cell, `import sys; print(sys.executable)`
  should show a path inside the course folder's `.venv`.
- **A notebook cell fails in the check:** send the course team the lines under `Missing`.
<!-- /optional kit -->

## Get today's files

The course team adds and fixes days during the week. At the start of each day, in a terminal in the
course folder:

```sh
git pull
```

`git pull` downloads the new and changed files into the course folder. Your work inside an
exercise's folder stays as it is.
<!-- optional kit -->
Then run `uv sync`, which updates the course's Python packages if they changed.
<!-- /optional kit -->

If `git pull` stops and names a file you changed, such as a notebook, save your copy under a new
name, undo your change, and pull again:

```sh
cp <the path git pull names> <a new name, outside the course folder>
git restore <the path git pull names>
git pull
```

<For a Program whose learners do not use Git on day 1: how each day's files reach them instead,
such as a download link in the day's post.>

## Set up for week 1

<What week 1 changes in the environment, and its commands, each run in the course folder. Delete
this section for a week that changes nothing. Each day's README links its week's section.>

## Week 1

| Day | Notebook | Exercises |
|---|---|---|
| 1 | <the day's notebook, linked: week-01/day-01/week-01-day-01.ipynb, or the day's README> | <the day's exercises, linked: week-01/day-01/README.md> |

## Set up for week <N>

<What week N changes in the environment. One section per week that changes it.>
<!-- optional kit -->
For a week with its own Python environment, in a terminal in the course folder:

1. Get the week's files, then run its setup script:

   ```sh
   git pull
   bash reference-app/setup.sh
   ```

   The script makes the week's environment at `reference-app/.venv`, installs its packages, and
   checks them, the notebooks' kernel and Codex. Nothing is sent to a model. Continue when it prints
   `Setup OK`. If it prints `Missing`, follow each line and run the script again.

2. Turn the environment on in this terminal, and in each new one before you start Codex:

   ```sh
   source reference-app/.venv/bin/activate
   ```

   A script runs in a shell of its own, so it cannot turn the environment on in your terminal: this
   step does. Your prompt now starts with `(.venv)`.
<!-- /optional kit -->

## Week <N>

| Day | Notebook | Exercises |
|---|---|---|
| 1 | <the day's notebook, linked> | <the day's exercises, linked> |

## Start an exercise again

To discard your work in one exercise, run its reset from the course folder:

```sh
python3 reset.py <exercise folder>
```

Reset puts that folder back as it was supplied: your edits and commits in it are removed, and its
starting files are made again. Save anything you want to keep first. Other exercises and the answers
are not touched. An exercise whose one notebook is the whole exercise needs no reset: run the notebook
again from the top.

## Check your work

Each exercise says how to run its check and what `Done:` means. If you need help, its day's
`answers/<exercise folder>/` holds a worked answer: the finished files, and `decisions.md`, which
gives each change, its reason, and the line of the day's reading it rests on. Try the exercise before
you open the answer.
