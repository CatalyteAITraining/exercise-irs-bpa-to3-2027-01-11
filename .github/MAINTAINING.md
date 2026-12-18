# Maintaining a Program's exercise repository

This template is for a Program whose exercises live in a repository. A Program chooses how its
exercises reach learners (a notebook, a repository folder, Markdown or a Google Doc); only a Program
that chose a repository is made from it.

The template holds no exercise. Exercises are written by the curriculum's exercise SOP,
`.agents/skills/write-exercises/references/exercises.md`, by their author, in the Program's exercise
repository. The learner-facing `README.md` at the root is a skeleton: each `<placeholder>` is replaced
for the Program, and this file is kept for whoever maintains the repository.

## The repositories, and how they connect

```
gitroll-dev/curriculum (internal)
  .agents/skills/write-exercises/references/exercises.md ... how an exercise is written and filed
  scripts/week/build_exercise_repository.py ......... builds each day's notebook
          |
          | the build reads each day's deck from
          v
gitroll-dev/program-<program-id>-<topic> (internal, trainers are collaborators)
  domains/<domain>/days/day-NN/ ......... the day's deck and extract
          |
          | build_exercise_repository.py: the day's notebook, its figures
          | the exercise's author: each exercise, its answer, the shared files
          v
GitRollTraining/<program-id>-<start-date>-exercises (PUBLIC; made from this template)
  week-NN/day-NN/ ....................... the day's notebook or notebooks, exercises, answers
          |
          | each learner, or the hosting team: git clone, into a folder named
          | after the repository (any folder works)
          v
the course folder on a learner's machine or hosted workspace
```

| Repository | Visible to | Holds | Changed by |
|---|---|---|---|
| `gitroll-dev/exercise-repository-template` | organization | the learner README skeleton, this file, `reset.py`, `.github/check_repository.py`, `.github/check_exercise_self_contained.py` (fails a pull request when an exercise starts from a learner's earlier work; a copy of the curriculum's script, never edited here) and its workflow, `.gitignore`, the optional kit | pull request here |
| `gitroll-dev/program-<program-id>-<topic>` | organization and the Program's trainers | each day's deck and extract, from which the day's notebook is built | the curriculum's skills, by pull request there |
| `GitRollTraining/<program-id>-<start-date>-exercises` | anyone | every built day, each exercise with its answer; a template repository | the build and the exercises' author, by pull request here |

One per Program, named for its first day (the target start in the curriculum's
`programs/<program-id>/program.json`). It serves the Program's first Cohort and is the template of
any later one. The program owner, 2026-10-26: "Perhaps we should make
`GitRollTraining/<program-id>-<start-date>-exercises (PUBLIC)` the template AND the default cohort
0? Since changing repo name and duplication is cheap, perhaps we can add
`GitRollTraining/<program-id>-<start-date>-<cohort-#id>-exercises (PUBLIC)` if needed, when there
are more cohorts for a specific program?" A later Cohort's copy is made only when it is scheduled:
`gh repo create GitRollTraining/<program-id>-<start-date>-<cohort-id>-exercises --public --template
GitRollTraining/<program-id>-<start-date>-exercises`.

## What a built exercise repository holds

A week is the Domain's place in the Program's `domainIds` (`programs/<program-id>/program.json` in
the curriculum); a day is the day whose extract holds the exercise's block. Days are numbered inside
each week, as the Program repository numbers them. How many notebooks a day has is the exercise
SOP's setting `notebookPer`; a day's exercises take one of the three forms below.

```
README.md                    for learners: setup, each week's setup and table, start again, check
reset.py                     restores one exercise folder (Start an exercise again)
.gitignore                   caches, .venv/, and each folder a start.py builds
.github/                     this file, the structural check and its workflow
week-01/day-01/README.md     the day's exercises, one line each; links its week's setup section,
                             ../../README.md#set-up-for-week-1
```

`notebookPer` `day`: one notebook for the day, its reading with a slot for each exercise.

```
week-01/day-01/week-01-day-01.ipynb   the day's notebook, built from the day's deck
week-01/day-01/figures/               the figures that notebook shows, written by each build
week-01/day-01/<exercise folder>/     its starting files and README.md (the learner's part);
                                      start.py where its start is a Git repository of its own
```

`notebookPer` `exercise`: one folder and one notebook per exercise, the notebook the whole exercise.

```
week-01/day-01/exercise-01-<name>/exercise.ipynb   the exercise: its text and its code cells
week-01/day-01/exercise-01-<name>/steps.py         where a notebook teaches commands: the %step
                                                   cell that runs each step and prints OK or PROBLEM
```

A README-only exercise: a folder whose `README.md` is the whole learner's part, for work done
outside a notebook (a desktop app, a browser, a terminal).

```
week-01/day-01/exercise-01-<name>/README.md        what the learner reads and does
week-01/day-01/exercise-01-<name>/<starting files>
```

Exercise folder names follow the SOP's setting `folderNames` (default: numbered,
`exercise-01-<name>`); `reset.py` finds a folder by its path from the course folder (`week-NN/day-NN/<folder>`), or by its
path from the terminal's folder, so a name such as `practice` may recur from day to day. A name alone
works only when one day has it; when two do, `reset.py` lists both and changes nothing. Every reset
line a learner sees (README, `Check.java`, `start.py`) gives the whole path. `python3 .github/check_repository.py` accepts a folder with `exercise.ipynb` or
`README.md`. A day's `practice` and `practice-*` folders hold the files for the slides' "Your turn"
steps, not an exercise: the check skips them, so they need no README of their own and no answer.

## Answers

In the exercise repository, beside the day's exercises: `week-NN/day-NN/answers/<exercise folder>/`.
The program owner, 2026-10-26: "Answer can be in the same repo. From our perspective, this is also
easier to validate and verify the exercises in the repo. The exercises are not graded, and this is
the reason why providing answers is totally fine. The goal really is to provide hints on stuff for
the students to practice." A learner's Answer line names the folder, which passes the exercise's
done check.

An answer folder holds:

| File | Holds |
|---|---|
| the finished files, or `exercise.ipynb` solved | the exercise as its done check accepts it |
| `decisions.md` | each change or answer, its reason in plain words, then the line of the day's reading (a deck slide, the curated text) it rests on, and what else the check accepts. The citations live here, so the learner's own cells stand alone |
| `commands.sh` | the answer's commands, whose run ends with a `Done:` line |
| `kept-run.md` | what the model or the coding agent returned in the author's run where the exercise is taught, with the agent's version and the date; the stand-ins replay it |

Not inside the exercise folder: a learner's `python3 -m pytest -q` there would collect the answer's
tests too. One `answers/` per day keeps each relative path between an exercise and its answer the
same. `reset.py` never touches an answer. `.github/check_repository.py`, run on every push, fails on
an exercise with no answer beside it, and on a notebook exercise whose answer has no solved
`exercise.ipynb`.

## Make a Program's exercise repository (once per Program)

1. `gh repo create GitRollTraining/<program-id>-<start-date>-exercises --public --template
   gitroll-dev/exercise-repository-template`, then clone it. If the first day moves, rename it;
   GitHub redirects the old name.
2. Fill the root `README.md`: replace each `<placeholder>`, keep one "Set up for week N" section and
   one table per week, and delete the template line at its top. Keep or delete the optional kit
   (below).
3. For a Program with `notebookPer` `day`, from a curriculum checkout:
   `python3 scripts/week/build_exercise_repository.py <program-repository> <exercise-repository>`.
   It needs a clean checkout of the Program repository at the commit to publish. Name
   `week-NN/day-NN` folders after the two paths to build only those days. Each exercise, its answer
   and the shared files are written here by their author, by the exercise SOP.
4. In the exercise repository: `python3 .github/check_repository.py` prints `OK`, and `python3 .github/check_exercise_self_contained.py .` prints a last line that starts `ok:`.
5. Verify the exercises from a fresh clone: each one's `python3 reset.py week-NN/day-NN/<exercise folder>` restores
   it, its done check on the start does not print `Done:`, and with its answer from
   `answers/<exercise folder>/` in the same day's folder it does.
6. Commit on a branch, open a pull request, merge when its checks are green.
7. Settings, General: tick "Template repository", so a later Cohort's copy can be made from it.

## Give it to learners (before day 1)

1. Each learner, or the hosting team for each workspace, clones it:
   `git clone https://github.com/GitRollTraining/<program-id>-<start-date>-exercises`, which makes a
   folder named after the repository. Any folder works: every path in the exercises is relative to
   the course folder or to the exercise. Tagging the clone (`git tag start`) is optional: `reset.py`
   restores a folder from the commit tagged `start` when there is one, else from the latest commit.
2. Each day's Classroom post links that day's folder,
   `https://github.com/GitRollTraining/<program-id>-<start-date>-exercises/tree/main/week-NN/day-NN`.

## Optional kit: Python with uv, and a terminal coding agent

`optional-kit/` is for a Program whose learners run Python and a terminal coding agent (the Codex
CLI). A Program whose learners do neither deletes `optional-kit/`, `.github/workflows/optional-kit.yml`,
and each README block between `<!-- optional kit -->` and `<!-- /optional kit -->`.

| File | What it does |
|---|---|
| `pyproject.toml`, `uv.lock` | the course's Python environment: `uv sync` makes `.venv`. No `.python-version`: under pyenv without the Python it names, `python3` stops working in every folder of the clone |
| `check_setup.py` | `uv run check_setup.py`: Python and the packages, `python3` on `PATH` from the same environment, Git 2.28 or later with a name and email (in the clone and in each repository a `start.py` built), the Codex CLI and its sign-in, then every cell of every notebook on the course's kernel, in a temporary copy. An exercise folder holding its own `reference-app/` is left to its week's check |
| `tools/stand-ins/` | `codex`, `claude` and `code`, first on `PATH` while the check runs the notebooks, so nothing is sent to a model and no agent or editor starts |
| `reference-app/` | the pattern for a week with its own environment: `setup.sh` makes `reference-app/.venv` and runs `check_setup.py`, which checks the packages, that the notebook kernel runs the terminal's Python, and Codex. A week without its own environment does not need it |
| `.github/test_setup.py` | tests of `check_setup.py`, in temporary courses, with nothing sent over the network |
| `.github/workflows/setup.yml` | the `setup` job: `uv sync --locked`, the tests, the setup check with the stand-ins, each week's `setup.sh` |

To keep it, move it to the repository root and delete the template's test of it in place:

```sh
git mv optional-kit/pyproject.toml optional-kit/uv.lock optional-kit/check_setup.py optional-kit/tools .
git mv optional-kit/reference-app .          # only if a week has its own environment
git mv optional-kit/.github/test_setup.py .github/
git mv optional-kit/.github/workflows/setup.yml .github/workflows/
git rm -r -q optional-kit .github/workflows/optional-kit.yml
```

Then add the Program's packages to `pyproject.toml`, run `uv lock`, and keep the README's
`<!-- optional kit -->` blocks.

A kit that also ships a `model.py` calling the Codex CLI looks for `codex` on `PATH`, then in
`~/.local/bin`: a notebook kernel the editor starts does not read the shell's start-up file, where
the installer adds that folder to `PATH`.

## Open, for whoever owns this next

| What | Why it is open |
|---|---|
| One runner that proves each exercise: the start is not `Done:`, the answer is, a reset restores it | step 5 of making the repository is done by hand; a runner would read each exercise's check and answer, not a recipe per exercise |
| One exercise folder on a learner's own machine as a Git repository, without the learner typing Git | every route here clones the whole course; a decision on how the folder reaches the machine comes first |

## The SOPs this follows

- `.agents/skills/write-exercises/references/exercises.md` (curriculum): what an exercise is, the
  tests it passes, and § Where a day's exercises live.
- `templates/practice-environment.md` (curriculum): the practice environment every Program writes,
  which becomes this repository's README.
- `.agents/skills/classroom-delivery/references/classroom-delivery.md` (curriculum): the day posts
  that link each day's folder.
